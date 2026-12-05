package com.example.match3

import android.content.Context
import kotlin.random.Random

data class LevelGoal(
    val scoreTarget: Int = 0,
    val tileType: TileType? = null,
    val tileTarget: Int = 0,
    val needCarpet: Boolean = false,
    val needCups: Boolean = false,
    val cupsTarget: Int = 0,
    val needHoney: Boolean = false
)

data class LevelConfig(
    val number: Int,
    val moves: Int,
    val cupsOnBoard: Int,
    val honeyOnBoard: Int,
    val goal: LevelGoal,
    val coinsForClear: Int
)

object Levels {

    const val TOTAL = 200

    fun forNumber(number: Int): LevelConfig {
        val rnd = Random(number.toLong() * 7919L)

        return when {
            number in 1..10 -> {
                val type = TileType.values()[rnd.nextInt(6)]
                LevelConfig(
                    number = number,
                    moves = 22 + rnd.nextInt(6),
                    cupsOnBoard = 0,
                    honeyOnBoard = 0,
                    goal = LevelGoal(
                        scoreTarget = 300 + (number - 1) * 40,
                        tileType = type,
                        tileTarget = 15 + rnd.nextInt(10)
                    ),
                    coinsForClear = 20 + rnd.nextInt(20)
                )
            }

            number in 11..20 -> {
                val type = TileType.values()[rnd.nextInt(6)]
                LevelConfig(
                    number = number,
                    moves = 24 + rnd.nextInt(6),
                    cupsOnBoard = 0,
                    honeyOnBoard = 0,
                    goal = LevelGoal(
                        scoreTarget = 500 + (number - 11) * 60,
                        tileType = type,
                        tileTarget = 20 + rnd.nextInt(10),
                        needCarpet = true
                    ),
                    coinsForClear = 30 + rnd.nextInt(20)
                )
            }

            number in 21..70 -> {
                val type = TileType.values()[rnd.nextInt(6)]
                val cups = 3 + rnd.nextInt(4)
                LevelConfig(
                    number = number,
                    moves = 26 + rnd.nextInt(6),
                    cupsOnBoard = cups,
                    honeyOnBoard = 0,
                    goal = LevelGoal(
                        tileType = type,
                        tileTarget = 20 + rnd.nextInt(15),
                        needCarpet = true,
                        needCups = true,
                        cupsTarget = cups
                    ),
                    coinsForClear = 40 + rnd.nextInt(25)
                )
            }

            number in 71..80 -> LevelConfig(
                number = number,
                moves = 24 + rnd.nextInt(5),
                cupsOnBoard = 0,
                honeyOnBoard = 4 + rnd.nextInt(3),
                goal = LevelGoal(needCarpet = true, needHoney = true),
                coinsForClear = 50 + rnd.nextInt(25)
            )

            number in 81..90 -> {
                val type = TileType.values()[rnd.nextInt(6)]
                LevelConfig(
                    number = number,
                    moves = 26 + rnd.nextInt(5),
                    cupsOnBoard = 0,
                    honeyOnBoard = 5 + rnd.nextInt(3),
                    goal = LevelGoal(
                        tileType = type,
                        tileTarget = 25 + rnd.nextInt(10),
                        needCarpet = true,
                        needHoney = true),
                    coinsForClear = 60 + rnd.nextInt(25)
                )
            }

            number in 91..200 -> {val type = TileType.values()[rnd.nextInt(6)]
                val cups = 3 + rnd.nextInt(3)
                val honey = 5 + rnd.nextInt(4)
                LevelConfig(
                    number = number,
                    moves = 30 + rnd.nextInt(6),
                    cupsOnBoard = cups,
                    honeyOnBoard = honey,
                    goal = LevelGoal(
                        tileType = type,
                        tileTarget = 30 + rnd.nextInt(15),
                        needCarpet = true,
                        needCups = true,
                        cupsTarget = cups,
                        needHoney = true
                    ),
                    coinsForClear = 70 + rnd.nextInt(40)
                )
            }

            else -> forNumber(200 + (number - 1) % 200)
        }
    }
}

class Progress(context: Context) {

    companion object {
        const val MAX_LIVES = 5
        const val LIFE_MS = 60L * 60L * 1000L
        const val COIN_GRANT_MS = 60L * 60L * 1000L
        const val COIN_GRANT = 50
        const val ROCKET_PRICE = 500
        const val BALL_PRICE = 300
    }

    private val prefs = context.getSharedPreferences("match3", Context.MODE_PRIVATE)

    var unlockedLevel: Int
        get() = prefs.getInt("unlocked", 1).coerceAtLeast(1)
        set(v) = prefs.edit().putInt("unlocked", v.coerceIn(1, Levels.TOTAL)).apply()

    var coins: Int
        get() = prefs.getInt("coins", 0)
        set(v) = prefs.edit().putInt("coins", v.coerceAtLeast(0)).apply()

    fun lives(): Int {
        refillLives()
        return prefs.getInt("lives", MAX_LIVES)
    }

    fun nextLifeInMs(): Long {
        refillLives()
        val lostAt = prefs.getLong("lifeLostAt", 0L)
        if (prefs.getInt("lives", MAX_LIVES) >= MAX_LIVES) return 0L
        val passed = System.currentTimeMillis() - lostAt
        return (LIFE_MS - passed).coerceAtLeast(0L)
    }

    fun spendLife(): Boolean {
        refillLives()
        val cur = prefs.getInt("lives", MAX_LIVES)
        if (cur <= 0) return false
        val now = System.currentTimeMillis()
        if (cur == MAX_LIVES) prefs.edit().putLong("lifeLostAt", now).apply()
        prefs.edit().putInt("lives", cur - 1).apply()
        return true
    }

    private fun refillLives() {
        val cur = prefs.getInt("lives", MAX_LIVES)
        if (cur >= MAX_LIVES) {
            prefs.edit().putLong("lifeLostAt", 0L).apply()
            return
        }
        val lostAt = prefs.getLong("lifeLostAt", 0L)
        if (lostAt == 0L) {
            prefs.edit().putLong("lifeLostAt", System.currentTimeMillis()).apply()
            return
        }
        val passed = System.currentTimeMillis() - lostAt
        val gained = (passed / LIFE_MS).toInt()
        if (gained <= 0) return

        val newLives = (cur + gained).coerceAtMost(MAX_LIVES)
        val remainder = passed % LIFE_MS
        prefs.edit()
            .putInt("lives", newLives)
            .putLong("lifeLostAt", if (newLives >= MAX_LIVES) 0L else System.currentTimeMillis() - remainder)
            .apply()
    }

    fun canTakeHourlyCoins(): Boolean =
        System.currentTimeMillis() - prefs.getLong("coinTakenAt", 0L) >= COIN_GRANT_MS

    fun takeHourlyCoins(): Boolean {
        if (!canTakeHourlyCoins()) return false
        coins += COIN_GRANT
        prefs.edit().putLong("coinTakenAt", System.currentTimeMillis()).apply()
        return true
    }

    var balls: Int
        get() = prefs.getInt("balls", 0)
        set(v) = prefs.edit().putInt("balls", v.coerceAtLeast(0)).apply()

    fun buyBall(): Boolean {
        if (coins < BALL_PRICE) return false
        coins -= BALL_PRICE
        balls += 1
        return true
    }

    fun buyRocket(): Boolean {
        if (coins < ROCKET_PRICE) return false
        coins -= ROCKET_PRICE
        prefs.edit().putInt("rockets", rockets + 1).apply()
        return true
    }

    var rockets: Int
        get() = prefs.getInt("rockets", 0)
        set(v) = prefs.edit().putInt("rockets", v.coerceAtLeast(0)).apply()
}
