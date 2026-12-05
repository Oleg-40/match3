package com.example.match3

import android.app.Activity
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
        root.setGravity(Gravity.CENTER)
        root.setPadding(60, 60, 60, 60)

        val title = TextView(this)
        title.text = "Магазин"
        title.setTextColor(Color.parseColor("#FFD277"))
        title.textSize = 30f
        title.gravity = Gravity.CENTER
        root.addView(title)

        val coins = TextView(this)
        coins.text = "Монет: ${progress.coins}   Ракет: ${progress.rockets}   Шаров: ${progress.balls}"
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
                showResult(false, cfg)
            }
        }
        gv.onRocketUsed = {
            progress.rockets -= 1
        }
        gv.onBallUsed = {progress.balls -= 1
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

        setContentView(root)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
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
