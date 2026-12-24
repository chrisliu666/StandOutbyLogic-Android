package com.standoutbylogic.sudoku.game

/**
 * 确定性生成逻辑：FNV-1a 种子哈希 -> mulberry32 伪随机 -> 随机回溯填满解盘 -> 带唯一解校验的挖空。
 * 同一种子码在同一难度下稳定复现同一题面与答案。
 *
 * 解盘不得由固定基底盘加行列/数字重映射构造：那类对称变换会保留基底盘的
 * “相邻九宫格行/列三数成组重复”结构（2026-12-11 修复），故改用随机顺序回溯填满。
 */
object SudokuGenerator {

    private const val RETRY_PASSES = 3

    fun create(seed: String, difficulty: Difficulty): SavedGame {
        val rng = Mulberry32(hashString(seed))
        val solution = fillSolution(rng)
        val puzzle = createPuzzleWithUniqueSolution(solution, difficulty.holes, rng)
        return SavedGame(puzzle, solution, difficulty, 0L, 0L)
    }

    fun hashString(input: String): Int {
        var hash = 2166136261L.toInt()
        for (char in input) {
            hash = hash xor char.code
            hash *= 16777619
        }
        return hash
    }

    /** 随机候选顺序回溯填满 81 格；rng 决定顺序，保证同种子同解盘。 */
    private fun fillSolution(rng: Mulberry32): IntArray {
        val grid = IntArray(81)
        fillFrom(grid, 0, rng)
        return grid
    }

    private fun fillFrom(grid: IntArray, index: Int, rng: Mulberry32): Boolean {
        if (index == 81) {
            return true
        }
        val row = index / 9
        val col = index % 9
        val box = (row / 3) * 3 + col / 3
        for (value in shuffle(intArrayOf(1, 2, 3, 4, 5, 6, 7, 8, 9), rng)) {
            if (canPlace(grid, row, col, box, value)) {
                grid[index] = value
                if (fillFrom(grid, index + 1, rng)) {
                    return true
                }
            }
        }
        grid[index] = 0
        return false
    }

    private fun canPlace(grid: IntArray, row: Int, col: Int, box: Int, value: Int): Boolean {
        for (offset in 0 until 9) {
            if (grid[row * 9 + offset] == value || grid[offset * 9 + col] == value) {
                return false
            }
        }
        val boxRow = (box / 3) * 3
        val boxCol = (box % 3) * 3
        for (r in boxRow until boxRow + 3) {
            for (c in boxCol until boxCol + 3) {
                if (grid[r * 9 + c] == value) {
                    return false
                }
            }
        }
        return true
    }

    private fun createPuzzleWithUniqueSolution(solution: IntArray, targetHoles: Int, rng: Mulberry32): IntArray {
        var best: IntArray? = null
        var bestRemoved = -1
        for (pass in 0 until RETRY_PASSES) {
            val puzzle = solution.copyOf()
            var removed = 0
            val positions = shuffle(IntArray(81) { it }, rng)
            for (index in positions) {
                if (removed >= targetHoles) {
                    break
                }
                val value = puzzle[index]
                puzzle[index] = 0
                if (SudokuSolver.countSolutions(puzzle) == 1) {
                    removed += 1
                } else {
                    puzzle[index] = value
                }
            }
            if (removed > bestRemoved) {
                best = puzzle
                bestRemoved = removed
            }
            if (removed >= targetHoles) {
                break
            }
        }
        return best ?: solution.copyOf()
    }

    private fun shuffle(items: IntArray, rng: Mulberry32): IntArray {
        val output = items.copyOf()
        for (index in output.size - 1 downTo 1) {
            val swapIndex = (rng.next() * (index + 1)).toInt()
            val temp = output[index]
            output[index] = output[swapIndex]
            output[swapIndex] = temp
        }
        return output
    }

    private class Mulberry32(seed: Int) {
        private var state = seed

        fun next(): Double {
            state += 0x6D2B79F5
            var value = state
            value = (value xor (value ushr 15)) * (value or 1)
            value = value xor (value + (value xor (value ushr 7)) * (value or 61))
            return ((value xor (value ushr 14)).toLong() and 0xFFFFFFFFL).toDouble() / 4294967296.0
        }
    }
}
