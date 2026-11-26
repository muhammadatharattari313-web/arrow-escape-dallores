package com.example.engine

import com.example.model.ArrowEntity
import com.example.model.DifficultyTier
import com.example.model.Direction
import com.example.model.GridPos
import com.example.model.NeonColor
import com.example.model.PuzzleLevel
import kotlin.math.abs
import kotlin.random.Random

object PuzzleGenerator {

    private data class LevelParams(
        val cols: Int,
        val rows: Int,
        val targetArrows: Int,
        val minLen: Int,
        val maxLen: Int,
        val turnBias: Float
    )

    fun generateLevel(levelNumber: Int): PuzzleLevel {
        val safeLevel = levelNumber.coerceAtLeast(1)
        val tier = DifficultyTier.fromLevel(safeLevel)
        val isChallenge = safeLevel % 5 == 0
        val params = paramsForLevel(safeLevel, isChallenge)

        // Try deterministic seeds until we reach the exact targetArrows and verified solvability
        var bestCandidate: PuzzleLevel? = null
        for (attempt in 0 until 12) {
            val seed = safeLevel * 7919L + 104729L + attempt * 1301L
            val candidate = generateWithSeed(
                levelNumber = safeLevel,
                tier = tier,
                isChallenge = isChallenge,
                params = params,
                random = Random(seed)
            )
            if (PuzzleEngine.isSolvable(candidate)) {
                if (candidate.arrows.size >= params.targetArrows) {
                    return candidate
                }
                if (bestCandidate == null || candidate.arrows.size > bestCandidate.arrows.size) {
                    bestCandidate = candidate
                }
            }
        }

        // If any attempt came slightly short of targetArrows on extreme density, top up with short 2-cell guaranteed-clear arrows
        val base = bestCandidate ?: generateWithSeed(
            levelNumber = safeLevel,
            tier = tier,
            isChallenge = isChallenge,
            params = params.copy(maxLen = 3),
            random = Random(safeLevel * 31337L)
        )
        return topUpToTargetArrows(base, params.targetArrows, Random(safeLevel * 4999L))
    }

    private fun paramsForLevel(
        level: Int,
        isChallenge: Boolean
    ): LevelParams {
        // Level 1 starts at 30 arrows; every subsequent level adds +2 arrows (up to 180 dense cap for tapability)
        val targetArrows = minOf(30 + (level - 1) * 2, 180)
        val extraHard = (level - 1).coerceAtMost(1000) / 1000f

        val cols = kotlin.math.ceil(kotlin.math.sqrt(targetArrows * 4.8 / 1.32)).toInt().coerceAtLeast(10)
        val rows = kotlin.math.ceil(cols * 1.32).toInt().coerceAtLeast(13)

        val maxLen = when {
            level <= 5 -> 4
            level <= 25 -> 5
            level <= 60 -> 6
            else -> 7
        }

        val turnBias = (0.65f + extraHard * 0.28f + if (isChallenge) 0.05f else 0f).coerceAtMost(0.95f)

        return LevelParams(
            cols = cols,
            rows = rows,
            targetArrows = targetArrows,
            minLen = 2,
            maxLen = maxLen,
            turnBias = turnBias
        )
    }

    private fun generateWithSeed(
        levelNumber: Int,
        tier: DifficultyTier,
        isChallenge: Boolean,
        params: LevelParams,
        random: Random
    ): PuzzleLevel {
        val cols = params.cols
        val rows = params.rows
        val totalCells = cols * rows
        val occupied = BooleanArray(totalCells)
        val rayCoverage = IntArray(totalCells)
        val placedReversed = mutableListOf<ArrowEntity>()
        val palette = NeonColor.entries

        var nextId = 1
        var consecutiveMisses = 0

        while (placedReversed.size < params.targetArrows && consecutiveMisses < 20) {
            val candidates = collectValidHeadCandidatesFast(cols, rows, occupied)
            if (candidates.isEmpty()) break

            val remainingArrowsNeeded = (params.targetArrows - placedReversed.size).coerceAtLeast(1)
            val emptyCells = occupied.count { !it }
            val avgBudgetPerArrow = emptyCells.toFloat() / remainingArrowsNeeded
            // Adapt arrow length dynamically so we always reserve enough empty cells for all remaining arrows
            val dynamicMaxLen = when {
                avgBudgetPerArrow < 2.6f -> 2
                avgBudgetPerArrow < 3.4f -> minOf(params.maxLen, 3)
                avgBudgetPerArrow < 4.4f -> minOf(params.maxLen, 4)
                else -> params.maxLen
            }

            val fillRatio = placedReversed.size.toFloat() / params.targetArrows.toFloat()
            val scoredCandidates = candidates.map { (head, dir) ->
                val neck = head - dir
                val headIdx = head.row * cols + head.col
                val neckIdx = neck.row * cols + neck.col

                var score = random.nextInt(10)
                // Strongly favor positions that block already-placed arrows' rays (deepens puzzle difficulty)
                score += (rayCoverage[headIdx] + rayCoverage[neckIdx]) * 36

                // Early placed arrows stay toward interior so outer corridors stay open for later arrows
                if (fillRatio < 0.6f) {
                    val distToCenter = abs(head.col - cols / 2f) + abs(head.row - rows / 2f)
                    score -= (distToCenter * 4).toInt()
                }

                var rayLen = 0
                var cur = head + dir
                while (cur.col in 0 until cols && cur.row in 0 until rows) {
                    rayLen++
                    cur += dir
                }
                score += minOf(rayLen, 6) * 4
                Triple(head, dir, score)
            }.sortedByDescending { it.third }

            val topSlice = scoredCandidates.take(minOf(6, scoredCandidates.size))
            val chosen = topSlice[random.nextInt(topSlice.size)]
            val head = chosen.first
            val dir = chosen.second
            val neck = head - dir

            val selfRay = HashSet<GridPos>()
            var rayCursor = head + dir
            while (rayCursor.col in 0 until cols && rayCursor.row in 0 until rows) {
                selfRay.add(rayCursor)
                rayCursor += dir
            }

            val desiredLength = if (dynamicMaxLen <= params.minLen) {
                params.minLen
            } else {
                random.nextInt(params.minLen, dynamicMaxLen + 1)
            }

            val bodyBackward = growBodyBackward(
                head = head,
                neck = neck,
                initialDir = dir.opposite(),
                desiredLength = desiredLength,
                cols = cols,
                rows = rows,
                occupied = occupied,
                rayCoverage = rayCoverage,
                selfRay = selfRay,
                turnBias = params.turnBias,
                fillRatio = fillRatio,
                random = random
            )

            if (bodyBackward.size >= 2) {
                val orderedCells = bodyBackward.asReversed()
                val color = pickHarmoniousColor(orderedCells, placedReversed, palette, cols, rows, random)
                val arrow = ArrowEntity(
                    id = nextId++,
                    cells = orderedCells,
                    direction = dir,
                    color = color
                )
                placedReversed.add(arrow)
                for (c in orderedCells) {
                    occupied[c.row * cols + c.col] = true
                }
                for (rCell in selfRay) {
                    rayCoverage[rCell.row * cols + rCell.col]++
                }
                consecutiveMisses = 0
            } else {
                consecutiveMisses++
            }
        }

        val finalArrows = placedReversed.asReversed().mapIndexed { index, arrow ->
            arrow.copy(id = index + 1)
        }

        return PuzzleLevel(
            levelNumber = levelNumber,
            cols = cols,
            rows = rows,
            arrows = finalArrows,
            tier = tier,
            isChallenge = isChallenge
        )
    }

    /**
     * If a seed fell short of [targetArrows], adds 2-cell clear-ray arrows (which always preserve solvability).
     */
    private fun topUpToTargetArrows(
        level: PuzzleLevel,
        targetArrows: Int,
        random: Random
    ): PuzzleLevel {
        if (level.arrows.size >= targetArrows) return level
        val cols = level.cols
        val rows = level.rows
        val occupied = BooleanArray(cols * rows)
        for (a in level.arrows) {
            for (c in a.cells) occupied[c.row * cols + c.col] = true
        }
        val extraArrows = mutableListOf<ArrowEntity>()
        var nextId = (level.arrows.maxOfOrNull { it.id } ?: 0) + 1
        val palette = NeonColor.entries

        while (level.arrows.size + extraArrows.size < targetArrows) {
            val candidates = collectValidHeadCandidatesFast(cols, rows, occupied)
            if (candidates.isEmpty()) break
            val (head, dir) = candidates[random.nextInt(candidates.size)]
            val neck = head - dir
            val cells = listOf(neck, head)
            val color = pickHarmoniousColor(cells, level.arrows + extraArrows, palette, cols, rows, random)
            extraArrows.add(
                ArrowEntity(
                    id = nextId++,
                    cells = cells,
                    direction = dir,
                    color = color
                )
            )
            occupied[neck.row * cols + neck.col] = true
            occupied[head.row * cols + head.col] = true
        }

        val combined = (extraArrows + level.arrows).mapIndexed { idx, arrow ->
            arrow.copy(id = idx + 1)
        }
        return level.copy(arrows = combined)
    }

    /**
     * O(cols * rows) sweep computing all unoccupied (head, dir) pairs whose forward ray to the edge is clear.
     */
    private fun collectValidHeadCandidatesFast(
        cols: Int,
        rows: Int,
        occupied: BooleanArray
    ): List<Pair<GridPos, Direction>> {
        val total = cols * rows
        val clearUp = BooleanArray(total)
        val clearDown = BooleanArray(total)
        val clearLeft = BooleanArray(total)
        val clearRight = BooleanArray(total)

        for (c in 0 until cols) {
            var blocked = false
            for (r in 0 until rows) {
                val idx = r * cols + c
                clearUp[idx] = !blocked && !occupied[idx]
                if (occupied[idx]) blocked = true
            }
            blocked = false
            for (r in rows - 1 downTo 0) {
                val idx = r * cols + c
                clearDown[idx] = !blocked && !occupied[idx]
                if (occupied[idx]) blocked = true
            }
        }

        for (r in 0 until rows) {
            var blocked = false
            for (c in 0 until cols) {
                val idx = r * cols + c
                clearLeft[idx] = !blocked && !occupied[idx]
                if (occupied[idx]) blocked = true
            }
            blocked = false
            for (c in cols - 1 downTo 0) {
                val idx = r * cols + c
                clearRight[idx] = !blocked && !occupied[idx]
                if (occupied[idx]) blocked = true
            }
        }

        val result = ArrayList<Pair<GridPos, Direction>>(total)
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val idx = r * cols + c
                if (occupied[idx]) continue
                val head = GridPos(c, r)
                if (clearUp[idx] && r + 1 < rows && !occupied[(r + 1) * cols + c]) {
                    result.add(head to Direction.UP)
                }
                if (clearDown[idx] && r - 1 >= 0 && !occupied[(r - 1) * cols + c]) {
                    result.add(head to Direction.DOWN)
                }
                if (clearLeft[idx] && c + 1 < cols && !occupied[r * cols + (c + 1)]) {
                    result.add(head to Direction.LEFT)
                }
                if (clearRight[idx] && c - 1 >= 0 && !occupied[r * cols + (c - 1)]) {
                    result.add(head to Direction.RIGHT)
                }
            }
        }
        return result
    }

    private fun growBodyBackward(
        head: GridPos,
        neck: GridPos,
        initialDir: Direction,
        desiredLength: Int,
        cols: Int,
        rows: Int,
        occupied: BooleanArray,
        rayCoverage: IntArray,
        selfRay: Set<GridPos>,
        turnBias: Float,
        fillRatio: Float,
        random: Random
    ): List<GridPos> {
        val path = mutableListOf(head, neck)
        val inPath = HashSet<GridPos>(desiredLength + 2).apply {
            add(head)
            add(neck)
        }
        var current = neck
        var prevMoveDir = initialDir

        while (path.size < desiredLength) {
            val neighbors = Direction.entries.mapNotNull { moveDir ->
                val next = current + moveDir
                if (next.col !in 0 until cols || next.row !in 0 until rows) return@mapNotNull null
                if (occupied[next.row * cols + next.col]) return@mapNotNull null
                if (next in inPath || next in selfRay) return@mapNotNull null

                var score = random.nextInt(10)
                score += rayCoverage[next.row * cols + next.col] * 32

                if (moveDir != prevMoveDir && random.nextFloat() < turnBias) {
                    score += 18
                }

                val onBorder = next.col == 0 || next.col == cols - 1 || next.row == 0 || next.row == rows - 1
                if (onBorder && fillRatio < 0.55f && rayCoverage[next.row * cols + next.col] == 0) {
                    score -= 14
                }

                var adjOccupied = 0
                for (d in Direction.entries) {
                    val adj = next + d
                    if (adj.col in 0 until cols && adj.row in 0 until rows && occupied[adj.row * cols + adj.col]) {
                        adjOccupied++
                    }
                }
                score += adjOccupied * 5
                Triple(next, moveDir, score)
            }

            if (neighbors.isEmpty()) break
            val best = neighbors.maxByOrNull { it.third } ?: break
            path.add(best.first)
            inPath.add(best.first)
            current = best.first
            prevMoveDir = best.second
        }
        return path
    }

    private fun pickHarmoniousColor(
        cells: List<GridPos>,
        existing: List<ArrowEntity>,
        palette: List<NeonColor>,
        cols: Int,
        rows: Int,
        random: Random
    ): NeonColor {
        val neighborColors = HashSet<NeonColor>()
        val cellToColor = HashMap<GridPos, NeonColor>()
        for (a in existing) {
            for (c in a.cells) cellToColor[c] = a.color
        }
        for (c in cells) {
            for (d in Direction.entries) {
                val adj = c + d
                if (adj.col in 0 until cols && adj.row in 0 until rows) {
                    cellToColor[adj]?.let { neighborColors.add(it) }
                }
            }
        }
        val distinctChoices = palette.filter { it !in neighborColors }
        return if (distinctChoices.isNotEmpty()) {
            distinctChoices[random.nextInt(distinctChoices.size)]
        } else {
            palette[random.nextInt(palette.size)]
        }
    }
}
