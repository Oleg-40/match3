package com.example.match3

import android.app.Activity
import android.os.Bundle
import android.view.WindowManager
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.graphics.Color
import android.view.Gravity

class MainActivity : Activity() {

    private lateinit var progress: Progress
    private var gameView: GameView? = null
    private var levelNumber = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        progress = Progress(this)
        levelNumber = progress.unlockedLevel
        showLevel()
    }

    private fun showLevel() {
        val cfg = Levels.forNumber(levelNumber)

        val root = FrameLayout(this)
        val gv = GameView(this)
        gameView = gv
        gv.startLevel(cfg)
        gv.onWin = {
            runOnUiThread {
                progress.coins += cfg.coinsForClear
                progress.unlockedLevel = (levelNumber + 1).coerceAtMost(Levels.TOTAL)
                showResult(true, cfg)
            }
        }
        gv.onLose = {
            runOnUiThread {
                progress.spendLife()
                showResult(false, cfg)
            }
        }
        root.addView(gv, FrameLayout.LayoutParams(-1, -1))

        val back = Button(this)
        back.text = "Меню"
        back.setTextColor(Color.WHITE)
        back.setBackgroundColor(Color.parseColor("#3A2A1E"))
        back.setOnClickListener { finish() }
        val lp = FrameLayout.LayoutParams(220, 110)
        lp.gravity = Gravity.BOTTOM or Gravity.END
        lp.setMargins(0, 0, 30, 30)
        root.addView(back, lp)

        setContentView(root)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    private fun showResult(win: Boolean, cfg: LevelConfig) {
        val root = FrameLayout(this)

        val panel = LinearLayout(this)
        panel.orientation = LinearLayout.VERTICAL
        panel.gravity = Gravity.CENTER
        panel.setPadding(60, 80, 60, 80)
        panel.setBackgroundColor(Color.parseColor("#1B1410"))

        val title = TextView(this)
        title.text = if (win) "Уровень пройден" else "Ходы кончились"
        title.setTextColor(Color.parseColor("#FFD277"))
        title.textSize = 30f
        title.gravity = Gravity.CENTER
        panel.addView(title)

        val info = TextView(this)
        info.text = if (win) "+${cfg.coinsForClear} монет" else "Жизни: ${progress.lives()} из 5"
        info.setTextColor(Color.WHITE)
        info.textSize = 20f
        info.gravity = Gravity.CENTER
        info.setPadding(0, 30, 0, 30)
        panel.addView(info)

        val btn = Button(this)
        btn.text = if (win) "Дальше" else "Заново"
        btn.setTextColor(Color.WHITE)
        btn.setBackgroundColor(Color.parseColor("#8B4A2D"))
        btn.setOnClickListener {
            if (win) levelNumber = (levelNumber + 1).coerceAtMost(Levels.TOTAL)
            showLevel()
        }
        panel.addView(btn)

        root.addView(panel, FrameLayout.LayoutParams(-1, -1))
        setContentView(root)
    }
}
