package com.example.engine

import com.example.model.ArrowEntity
import com.example.model.GridPos
import com.example.model.PuzzleLevel

object PuzzleEngine {

    /**
     * Checks if [targetArrowId]'s forward exit ray from its head to the grid border
     * is completely clear of all other active arrows in [activeArrows].
     */
    fun isArrowClear(
        activeArrows: List<ArrowEntity>,
        targetArrowId: Int,
        cols: Int,
        rows: Int
    ): Boolean {
        return findBlockingCollision(activeArrows, targetArrowId, cols, rows) == null
    }

    /**
     * Returns the first blocking [ArrowEntity] and the exact [GridPos] where the ray collides,
     * or null if the path to the edge of the board is completely clear.
     */
    fun findBlockingCollision(
        activeArrows: List<ArrowEntity>,
        targetArrowId: Int,
        cols: Int,
        rows: Int
    ): Pair<ArrowEntity, GridPos>? {
        val target = activeArrows.firstOrNull { it.id == targetArrowId } ?: return null
        val cellOwner = HashMap<GridPos, ArrowEntity>(activeArrows.size * 6)
        for (arrow in activeArrows) {
            if (arrow.id == targetArrowId) continue
            for (cell in arrow.cells) {
                cellOwner[cell] = arrow
            }
        }

        var cursor = target.head + target.direction
        while (cursor.col in 0 until cols && cursor.row in 0 until rows) {
            val blocker = cellOwner[cursor]
            if (blocker != null) {
                return blocker to cursor
            }
            cursor += target.direction
        }
        return null
    }

    /**
     * Finds the best clear arrow to suggest for a Hint:
     * prefers an unblocked arrow whose removal immediately unblocks the most other arrows.
     */
    fun findHintArrowId(
        activeArrows: List<ArrowEntity>,
        cols: Int,
        rows: Int
    ): Int? {
        if (activeArrows.isEmpty()) return null
        val clearArrows = activeArrows.filter { isArrowClear(activeArrows, it.id, cols, rows) }
        if (clearArrows.isEmpty()) return null

        var bestId = clearArrows.first().id
        var bestScore = -1
        for (candidate in clearArrows) {
            val remaining = activeArrows.filter { it.id != candidate.id }
            val unlockedCount = remaining.count { isArrowClear(remaining, it.id, cols, rows) }
            if (unlockedCount > bestScore) {
                bestScore = unlockedCount
                bestId = candidate.id
            }
        }
        return bestId
    }

    /**
     * Verifies via greedy peeling that every arrow in [level] can exit the board.
     * Note: Because removing any clear arrow strictly shrinks the obstacle set,
     * greedy peeling is both necessary and sufficient for solvability.
     */
    fun isSolvable(level: PuzzleLevel): Boolean {
        val remaining = level.arrows.toMutableList()
        while (remaining.isNotEmpty()) {
            val nextClearIndex = remaining.indexOfFirst { arrow ->
                isArrowClear(remaining, arrow.id, level.cols, level.rows)
            }
            if (nextClearIndex == -1) return false
            remaining.removeAt(nextClearIndex)
        }
        return true
    }
}
