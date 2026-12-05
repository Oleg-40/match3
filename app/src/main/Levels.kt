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

    const val TOTAL = 500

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
                        needCarpet = false,
                        needCups = true,
                        cupsTarget = cups,
                        needHoney = true
                    ),
                    coinsForClear = 70 + rnd.nextInt(40)
                )
            }

            number in 201..500 -> {
                val type = TileType.values()[rnd.nextInt(6)]
                val cups = 3 + rnd.nextInt(3)
                val honey = 3 + rnd.nextInt(3)
                LevelConfig(
                    number = number,
                    moves = 45 + rnd.nextInt(6),
                    cupsOnBoard = cups,
                    honeyOnBoard = honey,
                    goal = LevelGoal(
                        tileType = type,
                        tileTarget = 30 + rnd.nextInt(10),
                        needCarpet = false,
                        needCups = true,
                        cupsTarget = cups,
                        needHoney = true
                    ),
                    coinsForClear = 100 + rnd.nextInt(40)
                )
            }

            else -> forNumber(500)
        }
    }
}

data class PalaceItem(
    val id: String,
    val name: String,
    val levelNeeded: Int,
    val price: Int,
    val zone: String = "palace"
)

object Palace {
    val items = listOf(
        PalaceItem("gate", "Ворота", 5, 200),
        PalaceItem("fountain", "Фонтан", 10, 250),
        PalaceItem("garden", "Сад", 20, 300),
        PalaceItem("bench", "Беседка", 30, 350),
        PalaceItem("bridge", "Мост", 45, 400),
        PalaceItem("statue", "Статуя", 60, 450),
        PalaceItem("pond", "Пруд", 80, 500),
        PalaceItem("tower", "Башня", 100, 550),
        PalaceItem("hall", "Зал", 130, 600),
        PalaceItem("library", "Библиотека", 160, 650),
        PalaceItem("chapel", "Часовня", 200, 700),
        PalaceItem("balcony", "Балкон", 250, 750),
        PalaceItem("stable", "Конюшня", 320, 800),
        PalaceItem("throne", "Тронный зал", 400, 900),

        // сад
        PalaceItem("path", "Дорожка", 8, 150, "garden"),
        PalaceItem("flowerbed", "Клумба", 15, 200, "garden"),
        PalaceItem("trees", "Аллея деревьев", 25, 250, "garden"),
        PalaceItem("gazebo", "Ротонда", 40, 350, "garden"),
        PalaceItem("hedge", "Живая изгородь", 55, 400, "garden"),
        PalaceItem("lamp", "Фонари", 75, 450, "garden"),
        PalaceItem("roses", "Розарий", 95, 500, "garden"),
        PalaceItem("maze", "Лабиринт", 120, 550, "garden"),
        PalaceItem("orchard", "Фруктовый сад", 150, 600, "garden"),
        PalaceItem("vineyard", "Виноградник", 190, 650, "garden"),
        PalaceItem("waterfall", "Водопад", 240, 700, "garden"),
        PalaceItem("aviary", "Птичник", 300, 750, "garden"),
        PalaceItem("grotto", "Грот", 380, 850, "garden"),
        PalaceItem("terrace", "Садовая терраса", 450, 900, "garden")
    )

    fun palace() = items.filter { it.zone == "palace" }
    fun garden() = items.filter { it.zone == "garden" }

    fun builtIn(zone: String, isBuilt: (String) -> Boolean): Int =
        items.filter { it.zone == zone }.count { isBuilt(it.id) }
}

class Progress(context: Context) {

    companion object {
        const val MAX_LIVES = 5
        const val LIFE_MS = 60L * 60L * 1000L
        const val COIN_GRANT_MS = 60L * 60L * 1000L
        const val COIN_GRANT = 50
        const val ROCKET_PRICE = 500
        const val BALL_PRICE = 300
        const val MOTH_PRICE = 100
        const val SHOVEL_PRICE = 150
        const val EXTRA_MOVES_PRICE = 100
        const val EXTRA_MOVES = 5
        const val CROWN_COOLDOWN_MS = 2L * 60L * 60L * 1000L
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

    var moths: Int
        get() = prefs.getInt("moths", 0)
        set(v) = prefs.edit().putInt("moths", v.coerceAtLeast(0)).apply()

    var shovels: Int
        get() = prefs.getInt("shovels", 0)
        set(v) = prefs.edit().putInt("shovels", v.coerceAtLeast(0)).apply()

    fun buyShovel(): Boolean {
        if (coins < SHOVEL_PRICE) return false
        coins -= SHOVEL_PRICE
        shovels += 1
        return true
    }

    fun buyMoth(): Boolean {
        if (coins < MOTH_PRICE) return false
        coins -= MOTH_PRICE
        moths += 1
        return true
    }

    fun isBuilt(id: String): Boolean = prefs.getBoolean("built_$id", false)

    fun builtCount(): Int = Palace.items.count { isBuilt(it.id) }

    fun build(item: PalaceItem): Boolean {
        if (isBuilt(item.id)) return false
        if (unlockedLevel < item.levelNeeded) return false
        if (coins < item.price) return false
        coins -= item.price
        prefs.edit().putBoolean("built_" + item.id, true).apply()
        return true
    }

    fun canOpenCrown(): Boolean =
        System.currentTimeMillis() - prefs.getLong("crownAt", 0L) >= CROWN_COOLDOWN_MS

    fun crownSecondsLeft(): Long {
        val left = CROWN_COOLDOWN_MS - (System.currentTimeMillis() - prefs.getLong("crownAt", 0L))
        return (left / 1000L).coerceAtLeast(0L)
    }

    fun openCrown(): Int {
        if (!canOpenCrown()) return 0
        val roll = Random.nextInt(100)
        val prize = when {
            roll < 5 -> 150
            roll < 15 -> 125
            roll < 35 -> 100
            roll < 55 -> 70
            roll < 75 -> 40
            roll < 95 -> 20
            else -> 5
        }
        coins += prize
        prefs.edit().putLong("crownAt", System.currentTimeMillis()).apply()
        return prize
    }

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
