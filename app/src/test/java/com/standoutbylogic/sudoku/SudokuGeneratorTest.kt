package com.standoutbylogic.sudoku

import com.standoutbylogic.sudoku.game.Difficulty
import com.standoutbylogic.sudoku.game.SudokuGenerator
import com.standoutbylogic.sudoku.game.SudokuSolver
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SudokuGeneratorTest {

    @Test
    fun sameSeedProducesSamePuzzleAndSolution() {
        val first = SudokuGenerator.create("STANDOUT-20261030-AAAAAA", Difficulty.HARD)
        val second = SudokuGenerator.create("STANDOUT-20261030-AAAAAA", Difficulty.HARD)
        assertArrayEquals(first.puzzle, second.puzzle)
        assertArrayEquals(first.solution, second.solution)
        assertEquals(Difficulty.HARD, first.difficulty)
    }

    @Test
    fun everyDifficultyHasUniqueSolution() {
        for (difficulty in Difficulty.values()) {
            val game = SudokuGenerator.create("UNIQUE-${difficulty.name}-42", difficulty)
            assertEquals(
                "难度 ${difficulty.label} 的题面应只有唯一解",
                1,
                SudokuSolver.countSolutions(game.puzzle)
            )
            assertValidGrid(game.solution)
            for (index in 0 until 81) {
                if (game.puzzle[index] != 0) {
                    assertEquals(game.solution[index], game.puzzle[index])
                }
            }
            val holes = game.puzzle.count { it == 0 }
            assertTrue("挖空数不应超过目标", holes <= difficulty.holes)
            assertTrue("挖空数过少: $holes", holes >= difficulty.holes - 6)
        }
    }

    @Test
    fun differentSeedsProduceDifferentPuzzles() {
        val first = SudokuGenerator.create("STANDOUT-DIFF-1", Difficulty.EASY)
        val second = SudokuGenerator.create("STANDOUT-DIFF-2", Difficulty.EASY)
        assertTrue(!first.puzzle.contentEquals(second.puzzle))
    }

    /**
     * 回归：解盘不得保留“相邻九宫格行/列三数成组重复”结构。
     * 旧算法（固定基底盘 + 数字重映射 + 带内行列洗牌）200/200 命中该结构，
     * 随机回溯生成后应基本不出现（每对水平相邻九宫格共享同一套行三数集合，
     * 且每对垂直相邻九宫格共享同一套列三数集合）。
     */
    @Test
    fun solutionDoesNotRepeatTripleGroupsAcrossNeighborBoxes() {
        for (i in 0 until 30) {
            val seed = "PATTERN-REGRESSION-$i"
            val game = SudokuGenerator.create(seed, Difficulty.EXPERT)
            assertFalse(
                "种子 $seed 的解盘仍存在相邻九宫格三数重复结构",
                hasNeighborTriplePattern(game.solution)
            )
        }
    }

    private fun hasNeighborTriplePattern(grid: IntArray): Boolean {
        for (band in 0 until 3) {
            for (col in 0 until 2) {
                if (boxRowGroups(grid, band, col) != boxRowGroups(grid, band, col + 1)) {
                    return false
                }
            }
        }
        for (stack in 0 until 3) {
            for (row in 0 until 2) {
                if (boxColGroups(grid, row, stack) != boxColGroups(grid, row + 1, stack)) {
                    return false
                }
            }
        }
        return true
    }

    private fun boxRowGroups(grid: IntArray, boxRow: Int, boxCol: Int): List<List<Int>> =
        (0 until 3).map { r ->
            (0 until 3).map { c -> grid[(boxRow * 3 + r) * 9 + boxCol * 3 + c] }.sorted()
        }.sortedBy { it.joinToString(",") }

    private fun boxColGroups(grid: IntArray, boxRow: Int, boxCol: Int): List<List<Int>> =
        (0 until 3).map { c ->
            (0 until 3).map { r -> grid[(boxRow * 3 + r) * 9 + boxCol * 3 + c] }.sorted()
        }.sortedBy { it.joinToString(",") }

    private fun assertValidGrid(grid: IntArray) {
        assertEquals(81, grid.size)
        for (row in 0 until 9) {
            val values = (0 until 9).map { grid[row * 9 + it] }.toSet()
            assertEquals((1..9).toSet(), values)
        }
        for (col in 0 until 9) {
            val values = (0 until 9).map { grid[it * 9 + col] }.toSet()
            assertEquals((1..9).toSet(), values)
        }
        for (boxRow in 0..2) {
            for (boxCol in 0..2) {
                val values = HashSet<Int>()
                for (row in 0..2) {
                    for (col in 0..2) {
                        values.add(grid[(boxRow * 3 + row) * 9 + boxCol * 3 + col])
                    }
                }
                assertEquals((1..9).toSet(), values)
            }
        }
    }
}
