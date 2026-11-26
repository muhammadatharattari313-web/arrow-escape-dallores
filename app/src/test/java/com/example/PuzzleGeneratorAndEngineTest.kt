package com.example

import com.example.engine.PuzzleEngine
import com.example.engine.PuzzleGenerator
import com.example.model.DifficultyTier
import com.example.model.GridPos
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PuzzleGeneratorAndEngineTest {

    @Test
    fun `level 1 has minimum 30 arrows and increases by +2 per level`() {
        val level1 = PuzzleGenerator.generateLevel(1)
        val level2 = PuzzleGenerator.generateLevel(2)
        val level3 = PuzzleGenerator.generateLevel(3)
        val level4 = PuzzleGenerator.generateLevel(4)
        val level5 = PuzzleGenerator.generateLevel(5)
        val level10 = PuzzleGenerator.generateLevel(10)
        val level25 = PuzzleGenerator.generateLevel(25)

        assertEquals(30, level1.arrows.size)
        assertEquals(32, level2.arrows.size)
        assertEquals(34, level3.arrows.size)
        assertEquals(36, level4.arrows.size)
        assertEquals(38, level5.arrows.size)
        assertEquals(48, level10.arrows.size)
        assertEquals(78, level25.arrows.size)
    }

    @Test
    fun `levels across all tiers up to 2050 are non-overlapping and solvable`() {
        val sampleLevels = listOf(
            1, 2, 3, 4, 5, 10,
            11, 25, 50,
            51, 100, 200,
            201, 350, 500,
            501, 750, 1000,
            1001, 1500, 1999, 2000, 2050
        )

        for (lvlNum in sampleLevels) {
            val level = PuzzleGenerator.generateLevel(lvlNum)
            assertTrue("Level $lvlNum should have >= 30 arrows", level.arrows.size >= 30)

            // Verify zero overlapping grid cells across all arrows
            val seenCells = HashSet<GridPos>()
            for (arrow in level.arrows) {
                assertTrue("Arrow must have >= 2 cells", arrow.cells.size >= 2)
                for (cell in arrow.cells) {
                    assertTrue(
                        "Cell $cell in bounds on level $lvlNum",
                        cell.col in 0 until level.cols && cell.row in 0 until level.rows
                    )
                    assertTrue("No overlapping cell $cell on level $lvlNum", seenCells.add(cell))
                }
            }

            assertTrue("Level $lvlNum must be solvable", PuzzleEngine.isSolvable(level))
        }
    }

    @Test
    fun `difficulty tiers and challenge stages map accurately`() {
        assertEquals(DifficultyTier.EASY, DifficultyTier.fromLevel(1))
        assertEquals(DifficultyTier.NORMAL, DifficultyTier.fromLevel(15))
        assertEquals(DifficultyTier.MEDIUM, DifficultyTier.fromLevel(100))
        assertEquals(DifficultyTier.HARD, DifficultyTier.fromLevel(300))
        assertEquals(DifficultyTier.EXPERT, DifficultyTier.fromLevel(750))
        assertEquals(DifficultyTier.MASTER, DifficultyTier.fromLevel(2000))
        assertTrue(PuzzleGenerator.generateLevel(15).isChallenge)
    }

    @Test
    fun `hint returns a valid clear arrow on level 1`() {
        val level1 = PuzzleGenerator.generateLevel(1)
        val hintId = PuzzleEngine.findHintArrowId(level1.arrows, level1.cols, level1.rows)
        assertNotNull(hintId)
        assertTrue(PuzzleEngine.isArrowClear(level1.arrows, hintId!!, level1.cols, level1.rows))
    }
}
