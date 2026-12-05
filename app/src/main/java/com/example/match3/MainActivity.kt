package com.example.match3

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.WindowManager
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.concurrent.TimeUnit

class MainActivity : Activity() {

    private lateinit var progress: Progress
    private var levelRoot: FrameLayout? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        progress = Progress(this)
        showMenu()
    }

    private fun showMenu() {
        val root = FrameLayout(this)
        root.setBackgroundColor(Color.parseColor("#1B1410"))

        val col = LinearLayout(this)
        col.orientation = LinearLayout.VERTICAL
        col.gravity = Gravity.CENTER
        col.setPadding(60, 60, 60, 60)

        val title = TextView(this)
        title.text = "Сокровища императора"
        title.setTextColor(Color.parseColor("#FFD277"))
        title.textSize = 32f
        title.gravity = Gravity.CENTER
        col.addView(title)

        val coins = TextView(this)
        coins.text = "Монет: ${progress.coins}"
        coins.setTextColor(Color.WHITE)
        coins.textSize = 22f
        coins.gravity = Gravity.CENTER
        coins.setPadding(0, 30, 0, 10)
        col.addView(coins)

        val lives = TextView(this)
        lives.text = "Жизней: ${progress.lives()} из ${Progress.MAX_LIVES}"
        lives.setTextColor(Color.WHITE)
        lives.textSize = 20f
        lives.gravity = Gravity.CENTER
        lives.setPadding(0, 0, 0, 30)
        col.addView(lives)

        col.addView(button("Играть", "#8B4A2D") { showPlay() })
        col.addView(button("Уровни", "#5B2E1E") { showLevels() })
        col.addView(button("Магазин", "#3A2A1E") { showShop() })
        col.addView(button("Корона", "#B8860B") { showCrown() })
        val palaceBuilt = Palace.palace().count { progress.isBuilt(it.id) }
        val gardenBuilt = Palace.garden().count { progress.isBuilt(it.id) }
        col.addView(button("Дворец: $palaceBuilt из ${Palace.palace().size}", "#4A6B8A") { showPalace() })
        col.addView(button("Сад: $gardenBuilt из ${Palace.garden().size}", "#4A7A4A") { showGarden() })

        root.addView(col, FrameLayout.LayoutParams(-1, -1))
        setContentView(root)
    }

    private fun button(text: String, color: String, action: () -> Unit): Button {
        val b = Button(this)
        b.text = text
        b.setTextColor(Color.WHITE)
        b.setBackgroundColor(Color.parseColor(color))
        b.textSize = 18f
        b.setOnClickListener { action() }
        val lp = LinearLayout.LayoutParams(-1, 130)
        lp.setMargins(0, 12, 0, 12)
        b.layoutParams = lp
        return b
    }

    private fun showLevels() {
        val scroll = ScrollView(this)
        val grid = LinearLayout(this)
        grid.orientation = LinearLayout.VERTICAL
        grid.setPadding(30, 30, 30, 30)

        val header = TextView(this)
        header.text = "Уровни   Монет: ${progress.coins}"
        header.setTextColor(Color.parseColor("#FFD277"))
        header.textSize = 22f
        header.setPadding(10, 10, 10, 30)
        grid.addView(header)

        val perRow = 5
        var row: LinearLayout? = null
        for (i in 1..Levels.TOTAL) {
            if ((i - 1) % perRow == 0) {
                row = LinearLayout(this)
                row.orientation = LinearLayout.HORIZONTAL
                row.setPadding(0, 8, 0, 8)
                grid.addView(row)
            }
            val btn = Button(this)
            btn.text = "$i"
            btn.textSize = 16f
            val unlocked = i <= progress.unlockedLevel
            btn.isEnabled = unlocked
            btn.setTextColor(if (unlocked) Color.WHITE else Color.parseColor("#7A6A5A"))
            btn.setBackgroundColor(if (i == progress.unlockedLevel) Color.parseColor("#FFB300")
                else if (unlocked) Color.parseColor("#8B4A2D")
                else Color.parseColor("#2A2018")
            )
            val lp = LinearLayout.LayoutParams(0, 120, 1f)
            lp.setMargins(6, 0, 6, 0)
            btn.layoutParams = lp
            btn.setOnClickListener { startLevel(i) }
            row?.addView(btn)
        }

        grid.addView(button("Назад", "#3A2A1E") { showMenu() })

        scroll.addView(grid)
        setContentView(scroll)
    }

    private fun showShop() {
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setBackgroundColor(Color.parseColor("#1B1410"))
        root.gravity = Gravity.CENTER
        root.setPadding(60, 60, 60, 60)

        val title = TextView(this)
        title.text = "Магазин"
        title.setTextColor(Color.parseColor("#FFD277"))
        title.textSize = 30f
        title.gravity = Gravity.CENTER
        root.addView(title)

        val coins = TextView(this)
        coins.text = "Монет: ${progress.coins}\nРакет: ${progress.rockets}   Шаров: ${progress.balls}\nМотыльков: ${progress.moths}   Лопат: ${progress.shovels}"
        coins.setTextColor(Color.WHITE)
        coins.textSize = 20f
        coins.gravity = Gravity.CENTER
        coins.setPadding(0, 30, 0, 30)
        root.addView(coins)

        val rocketInfo = TextView(this)
        rocketInfo.text = "Ракета убирает верхний ряд фишек.\nНажмите кнопку ракеты в игре, затем свайпните вверх."
        rocketInfo.setTextColor(Color.parseColor("#C8B8A8"))
        rocketInfo.textSize = 16f
        rocketInfo.gravity = Gravity.CENTER
        rocketInfo.setPadding(0, 0, 0, 20)
        root.addView(rocketInfo)

        val ballInfo = TextView(this)
        ballInfo.text = "Шар уничтожает все фишки одного цвета.\nНажмите на шар и свайпните на любую фишку."
        ballInfo.setTextColor(Color.parseColor("#C8B8A8"))
        ballInfo.textSize = 16f
        ballInfo.gravity = Gravity.CENTER
        ballInfo.setPadding(0, 0, 0, 20)
        root.addView(ballInfo)

        val mothInfo = TextView(this)
        mothInfo.text = "Мотылёк убирает одну выбранную фишку.\nНажмите мотылька в игре, затем коснитесь фишки."
        mothInfo.setTextColor(Color.parseColor("#C8B8A8"))
        mothInfo.textSize = 16f
        mothInfo.gravity = Gravity.CENTER
        mothInfo.setPadding(0, 0, 0, 20)
        root.addView(mothInfo)

        val shovelInfo = TextView(this)
        shovelInfo.text = "Лопата убирает фишку и четырёх соседей крестом.\nНажмите лопату в игре, затем коснитесь фишки."
        shovelInfo.setTextColor(Color.parseColor("#C8B8A8"))
        shovelInfo.textSize = 16f
        shovelInfo.gravity = Gravity.CENTER
        shovelInfo.setPadding(0, 0, 0, 20)
        root.addView(shovelInfo)

        root.addView(button("Купить лопату — ${Progress.SHOVEL_PRICE}", "#8A6A3E") {
            if (progress.buyShovel()) showShop()
        })

        root.addView(button("Купить мотылька — ${Progress.MOTH_PRICE}", "#A8577B") {
            if (progress.buyMoth()) showShop()
        })

        root.addView(button("Купить шар — ${Progress.BALL_PRICE}", "#6B4A9E") {
            if (progress.buyBall()) showShop()
        })

        root.addView(button("Купить ракету — ${Progress.ROCKET_PRICE}", "#8B4A2D") {
            if (progress.buyRocket()) showShop()
        })

        val canTake = progress.canTakeHourlyCoins()
        root.addView(button(if (canTake) "Забрать 50 монет" else "50 монет — раз в час", "#5B2E1E") {
            if (progress.takeHourlyCoins()) showShop()
        })

        root.addView(button("Назад", "#3A2A1E") { showMenu() })

        setContentView(root)
    }

    private fun showPalace() = showZone("Дворец", "palace", "#4A6B8A")

    private fun showGarden() = showZone("Сад", "garden", "#4A7A4A")

    private fun showZone(titleText: String, zone: String, accent: String) {
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setBackgroundColor(Color.parseColor("#1B1410"))
        root.setPadding(40, 40, 40, 40)

        val zoneItems = Palace.items.filter { it.zone == zone }
        val builtHere = zoneItems.count { progress.isBuilt(it.id) }

        val title = TextView(this)
        title.text = "$titleText: $builtHere из ${zoneItems.size}"
        title.setTextColor(Color.parseColor("#FFD277"))
        title.textSize = 26f
        title.gravity = Gravity.CENTER
        title.setPadding(0, 10, 0, 10)
        root.addView(title)

        val coins = TextView(this)
        coins.text = "Монет: ${progress.coins}"
        coins.setTextColor(Color.WHITE)
        coins.textSize = 20f
        coins.gravity = Gravity.CENTER
        coins.setPadding(0, 0, 0, 24)
        root.addView(coins)

        for (item in zoneItems) {
            val built = progress.isBuilt(item.id)
            val opened = progress.unlockedLevel >= item.levelNeeded

            val b = Button(this)
            b.textSize = 16f
            when {
                built -> {
                    b.text = "${item.name} — готово"
                    b.setTextColor(Color.parseColor("#FFD700"))
                    b.setBackgroundColor(Color.parseColor("#3A2A1E"))
                    b.isEnabled = false
                }
                !opened -> {
                    b.text = "${item.name} — с ${item.levelNeeded} уровня"
                    b.setTextColor(Color.parseColor("#7A6A5A"))
                    b.setBackgroundColor(Color.parseColor("#2A2018"))
                    b.isEnabled = false
                }
                else -> {
                    b.text = "Построить ${item.name} — ${item.price}"
                    b.setTextColor(Color.WHITE)
                    b.setBackgroundColor(Color.parseColor(accent))
                    b.setOnClickListener { confirmBuild(item, zone, titleText, accent) }
                }
            }
            val lp = LinearLayout.LayoutParams(-1, 120)
            lp.setMargins(0, 6, 0, 6)
            b.layoutParams = lp
            root.addView(b)
        }

        root.addView(button("Назад", "#3A2A1E") { showMenu() })

        val scroll = ScrollView(this)
        scroll.addView(root)
        setContentView(scroll)
    }

    private fun confirmBuild(item: PalaceItem, zone: String, titleText: String, accent: String) {
        AlertDialog.Builder(this)
            .setTitle(item.name)
            .setMessage("Построить за ${item.price} монет?")
            .setPositiveButton("Построить") { _, _ ->
                progress.build(item)
                showZone(titleText, zone, accent)
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun showCrown() {
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setBackgroundColor(Color.parseColor("#1B1410"))
        root.gravity = Gravity.CENTER
        root.setPadding(60, 60, 60, 60)

        val crown = TextView(this)
        crown.text = "Корона"
        crown.setTextColor(Color.parseColor("#FFD700"))
        crown.textSize = 42f
        crown.gravity = Gravity.CENTER
        root.addView(crown)

        val coins = TextView(this)
        coins.text = "Монет: ${progress.coins}"
        coins.setTextColor(Color.WHITE)
        coins.textSize = 22f
        coins.gravity = Gravity.CENTER
        coins.setPadding(0, 30, 0, 30)
        root.addView(coins)

        val hint = TextView(this)
        hint.text = "Открывается раз в 2 часа.\nВнутри от 5 до 150 монет."
        hint.setTextColor(Color.parseColor("#C8B8A8"))
        hint.textSize = 16f
        hint.gravity = Gravity.CENTER
        hint.setPadding(0, 0, 0, 30)
        root.addView(hint)

        val can = progress.canOpenCrown()
        root.addView(button(if (can) "Открыть корону" else "Ждать ещё " + crownTimeLeft(), "#B8860B") {
            if (!can) return@button
            val prize = progress.openCrown()
            if (prize > 0) showCrownPrize(prize)
        })

        root.addView(button("Назад", "#3A2A1E") { showMenu() })

        setContentView(root)
    }

    private fun crownTimeLeft(): String {
        val s = progress.crownSecondsLeft()
        val h = s / 3600
        val m = (s % 3600) / 60
        return if (h > 0) "$h ч $m мин" else "$m мин"
    }

    private fun showCrownPrize(prize: Int) {
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setBackgroundColor(Color.parseColor("#1B1410"))
        root.gravity = Gravity.CENTER
        root.setPadding(60, 60, 60, 60)

        val t = TextView(this)
        t.text = "+$prize монет"
        t.setTextColor(Color.parseColor("#FFD700"))
        t.textSize = 40f
        t.gravity = Gravity.CENTER
        root.addView(t)

        val c = TextView(this)
        c.text = "Теперь у вас ${progress.coins} монет"
        c.setTextColor(Color.WHITE)
        c.textSize = 20f
        c.gravity = Gravity.CENTER
        c.setPadding(0, 30, 0, 40)
        root.addView(c)

        root.addView(button("Забрать", "#B8860B") { showCrown() })

        setContentView(root)
    }

    private fun showPlay() {
        if (progress.lives() <= 0) {
            showResult(false, Levels.forNumber(progress.unlockedLevel), noLives = true)
            return
        }
        startLevel(progress.unlockedLevel)
    }

    private fun startLevel(level: Int) {
        if (progress.lives() <= 0) {
            showMenu()
            return
        }
        val cfg = Levels.forNumber(level)
        progress.spendLife()

        val root = FrameLayout(this)
        val gv = GameView(this)
        gv.startLevel(cfg)
        gv.setRockets(progress.rockets)
        gv.setBalls(progress.balls)
        gv.setMoths(progress.moths)
        gv.setShovels(progress.shovels)

        gv.onWin = {
            runOnUiThread {
                val extra = gv.movesLeft * 5
                progress.coins += cfg.coinsForClear + extra
                progress.unlockedLevel = (level + 1).coerceAtMost(Levels.TOTAL)
                showResult(true, cfg, bonus = extra)
            }
        }
        gv.onLose = {
            runOnUiThread {
                showNoMoves(gv, cfg)
            }
        }
        gv.onRocketUsed = {
            progress.rockets -= 1
        }
        gv.onBallUsed = {
            progress.balls -= 1
        }
        gv.onMothUsed = {
            progress.moths -= 1
        }
        gv.onShovelUsed = {
            progress.shovels -= 1
        }

        root.addView(gv, FrameLayout.LayoutParams(-1, -1))

        val back = Button(this)
        back.text = "Выход"
        back.setTextColor(Color.WHITE)
        back.setBackgroundColor(Color.parseColor("#3A2A1E"))
        back.setOnClickListener { showMenu() }
        val lp = FrameLayout.LayoutParams(200, 110)
        lp.gravity = Gravity.BOTTOM or Gravity.START
        lp.setMargins(30, 0, 0, 30)
        root.addView(back, lp)

        levelRoot = root
        setContentView(root)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    private fun showNoMoves(gv: GameView, cfg: LevelConfig) {
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setBackgroundColor(Color.parseColor("#1B1410"))
        root.gravity = Gravity.CENTER
        root.setPadding(60, 80, 60, 80)

        val title = TextView(this)
        title.text = "Ходы кончились"
        title.setTextColor(Color.parseColor("#FFD277"))
        title.textSize = 28f
        title.gravity = Gravity.CENTER
        root.addView(title)

        val info = TextView(this)
        info.text = "Можно продолжить: +${Progress.EXTRA_MOVES} ходов за ${Progress.EXTRA_MOVES_PRICE} монет\nУ вас ${progress.coins} монет"
        info.setTextColor(Color.WHITE)
        info.textSize = 17f
        info.gravity = Gravity.CENTER
        info.setPadding(0, 30, 0, 30)
        root.addView(info)

        val canBuy = progress.coins >= Progress.EXTRA_MOVES_PRICE
        root.addView(button(if (canBuy) "+${Progress.EXTRA_MOVES} ходов за ${Progress.EXTRA_MOVES_PRICE}" else "Не хватает монет", "#8B4A2D") {
            if (!canBuy) return@button
            progress.coins -= Progress.EXTRA_MOVES_PRICE
            gv.addMoves(Progress.EXTRA_MOVES)
            levelRoot?.let { setContentView(it) }
        })

        root.addView(button("В меню", "#3A2A1E") { showMenu() })

        setContentView(root)
    }

    private fun showResult(win: Boolean, cfg: LevelConfig, noLives: Boolean = false, bonus: Int = 0) {
        val root = FrameLayout(this)
        root.setBackgroundColor(Color.parseColor("#1B1410"))

        val panel = LinearLayout(this)
        panel.orientation = LinearLayout.VERTICAL
        panel.gravity = Gravity.CENTER
        panel.setPadding(60, 80, 60, 80)

        val title = TextView(this)
        title.text = when {
            noLives -> "Жизни кончились"
            win -> "Уровень пройден"
            else -> "Ходы кончились"
        }
        title.setTextColor(Color.parseColor("#FFD277"))
        title.textSize = 28f
        title.gravity = Gravity.CENTER
        panel.addView(title)

        val info = TextView(this)
        info.text = when {
            noLives -> "Следующая жизнь через " + infoNextLife()
            win -> "+${cfg.coinsForClear + bonus} монет (из них $bonus за оставшиеся ходы)"
            else -> "Жизней осталось: ${progress.lives()}\nСледующая через: " + infoNextLife()
        }
        info.setTextColor(Color.WHITE)
        info.textSize = 17f
        info.gravity = Gravity.CENTER
        info.setPadding(0, 30, 0, 30)
        panel.addView(info)

        panel.addView(button(if (win) "Дальше" else "В меню", "#8B4A2D") {
            if (win) startLevel((cfg.number + 1).coerceAtMost(Levels.TOTAL)) else showMenu()
        })
        panel.addView(button("Меню", "#3A2A1E") { showMenu() })

        root.addView(panel, FrameLayout.LayoutParams(-1, -1))
        setContentView(root)
    }

    private fun infoNextLife(): String {
        val ms = progress.nextLifeInMs()
        if (ms <= 0) return "можно играть"
        val m = TimeUnit.MILLISECONDS.toMinutes(ms)
        val h = m / 60
        val rem = m % 60
        return if (h > 0) "$h ч $rem мин" else "$rem мин"
    }
}
