package com.example.match3

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.view.MotionEvent
import android.view.View
import kotlin.math.abs
import kotlin.random.Random

enum class TileType {
    JADE, COIN, LANTERN, FAN, PEONY, INGOT
}

data class Tile(
    val type: TileType,
    var isCup: Boolean = false,
    var isHoney: Boolean = false,
    var isCarpet: Boolean = false,
    var isBall: Boolean = false
)

class GameView(context: Context) : View(context) {

    companion object {
        const val N = 8
        const val SWIPE_THRESHOLD = 24f
    }

    private val random = Random(System.currentTimeMillis())
    private var board = Array(N) { arrayOfNulls<Tile>(N) }

    private var selectedRow = -1
    private var selectedCol = -1
    private var dragStartRow = -1
    private var dragStartCol = -1
    private var dragStartX = 0f
    private var dragStartY = 0f

    private var cellSize = 0f
    private var boardLeft = 0f
    private var boardTop = 0f

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 40f
        textAlign = Paint.Align.CENTER
    }
    private val smallPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FFD277")
        textSize = 26f
        textAlign = Paint.Align.CENTER
    }

    var score = 0
    var movesLeft = 25
    var collectedTiles = 0
    var cupsLeft = 0
    var honeyLeft = 0
    var carpetTotal = 0
    var carpetDone = 0

    private var cfg: LevelConfig? = null
    private var finished = false

    var onWin: (() -> Unit)? = null
    var onLose: (() -> Unit)? = null
    var onRocketUsed: (() -> Unit)? = null

    var rocketsAvailable = 0
    private var rocketMode = false

    var ballsAvailable = 0
    var onBallUsed: (() -> Unit)? = null

    var mothsAvailable = 0
    private var mothMode = false
    var onMothUsed: (() -> Unit)? = null

    var shovelsAvailable = 0
    private var shovelMode = false
    var onShovelUsed: (() -> Unit)? = null

    fun setRockets(count: Int) {
        rocketsAvailable = count
        invalidate()
    }

    fun setBalls(count: Int) {
        ballsAvailable = count
        invalidate()
    }

    fun setMoths(count: Int) {
        mothsAvailable = count
        invalidate()
    }

    fun addMoves(count: Int) {
        movesLeft += count
        finished = false
        invalidate()
    }

    fun setShovels(count: Int) {
        shovelsAvailable = count
        invalidate()
    }

    fun toggleShovelMode() {
        if (shovelsAvailable <= 0) return
        shovelMode = !shovelMode
        mothMode = false
        rocketMode = false
        invalidate()
    }

    fun toggleMothMode() {
        if (mothsAvailable <= 0) return
        mothMode = !mothMode
        shovelMode = false
        rocketMode = false
        invalidate()
    }

    fun toggleRocketMode() {
        if (rocketsAvailable <= 0) return
        rocketMode = !rocketMode
        mothMode = false
        shovelMode = false
        invalidate()
    }

    private fun fireRocket(row: Int) {
        if (rocketsAvailable <= 0) return
        if (row !in 0 until N) return
        rocketsAvailable--
        rocketMode = false

        val goalType = cfg?.goal?.tileType
        for (c in 0 until N) {
            val t = board[row][c] ?: continue
            if (!t.isCarpet) {
                t.isCarpet = true
                carpetDone++
            }
            if (goalType != null && t.type == goalType && !t.isCup && !t.isHoney) collectedTiles++
        }

        val below = row + 1
        if (below in 0 until N) {
            for (c in 0 until N) {
                if (board[below][c]?.isHoney == true) {
                    board[below][c] = Tile(TileType.values().random(random))
                    honeyLeft = (honeyLeft - 1).coerceAtLeast(0)
                }
            }
        }

        for (c in 0 until N) board[row][c] = null
        score += N * 15
        collapse()
        onRocketUsed?.invoke()
        checkState()
        invalidate()
    }

    // лопата убирает выбранную фишку и четыре соседние (крест)
    private fun useShovel(r: Int, c: Int) {
        if (shovelsAvailable <= 0) return
        if (board[r][c] == null) return
        shovelsAvailable--
        shovelMode = false
        onShovelUsed?.invoke()

        val goalType = cfg?.goal?.tileType
        val cells = listOf(r to c, r - 1 to c, r + 1 to c, r to c - 1, r to c + 1)
        for ((rr, cc) in cells) {
            if (rr !in 0 until N || cc !in 0 until N) continue
            val t = board[rr][cc] ?: continue
            if (!t.isCarpet) {
                t.isCarpet = true
                carpetDone++
            }
            if (goalType != null && t.type == goalType && !t.isCup && !t.isHoney) collectedTiles++
            board[rr][cc] = null
        }
        score += 50
        collapse()
        resolveBoard()
        checkState()
        invalidate()
    }

    // мотылёк убирает одну выбранную фишку, ход не тратится
    private fun useMoth(r: Int, c: Int) {
        if (mothsAvailable <= 0) return
        val t = board[r][c] ?: return
        mothsAvailable--
        mothMode = false
        if (!t.isCarpet) {
            t.isCarpet = true
            carpetDone++
        }
        val goalType = cfg?.goal?.tileType
        if (goalType != null && t.type == goalType && !t.isCup && !t.isHoney) collectedTiles++
        board[r][c] = null
        score += 10
        onMothUsed?.invoke()
        collapse()
        resolveBoard()
        checkState()
        invalidate()
    }

    fun startLevel(config: LevelConfig) {
        cfg = config
        score = 0
        movesLeft = config.moves
        collectedTiles = 0
        cupsLeft = config.cupsOnBoard
        honeyLeft = config.honeyOnBoard
        carpetTotal = N * N
        carpetDone = 0
        finished = false
        fillBoard(config)
        invalidate()
    }

    private fun fillBoard(config: LevelConfig) {
        for (r in 0 until N) for (c in 0 until N) {
            board[r][c] = Tile(pickType(config))
        }
        while (findLines().isNotEmpty()) {
            findLines().forEach { (r, c) -> board[r][c] = Tile(pickType(config)) }
        }

        var cups = config.cupsOnBoard
        var guard = 0
        while (cups > 0 && guard++ < 500) {
            val r = random.nextInt(3)
            val c = random.nextInt(N)
            if (board[r][c]?.isCup == false) {
                board[r][c] = Tile(TileType.JADE, isCup = true)
                cups--
            }
        }

        var honey = config.honeyOnBoard
        guard = 0
        while (honey > 0 && guard++ < 500) {
            val r = random.nextInt(N)
            val c = random.nextInt(N)
            val t = board[r][c]
            if (t != null && !t.isCup && !t.isHoney) {
                board[r][c] = Tile(t.type, isHoney = true)
                honey--
            }
        }
    }

    private fun pickType(config: LevelConfig): TileType {
        val goal = config.goal.tileType
        return if (goal != null && random.nextInt(100) < 30) goal
        else TileType.values().random(random)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        val margin = w * 0.03f
        cellSize = (w - margin * 2) / N
        boardLeft = margin
        boardTop = h * 0.16f
        textPaint.textSize = w * 0.05f
        smallPaint.textSize = w * 0.035f
    }

    override fun onDraw(canvas: Canvas) {
        canvas.drawColor(Color.parseColor("#1B1410"))
        drawHud(canvas)

        for (r in 0 until N) for (c in 0 until N) {
            val x = boardLeft + c * cellSize
            val y = boardTop + r * cellSize
            val rect = RectF(x, y, x + cellSize, y + cellSize)

            paint.color = if (r % 2 == c % 2) Color.parseColor("#2A2018") else Color.parseColor("#241B14")
            canvas.drawRect(rect, paint)

            paint.color = Color.parseColor("#5B2E1E")
            canvas.drawRect(inset(rect, cellSize * 0.04f), paint)

            val tile = board[r][c] ?: continue

            if (tile.isCarpet) {
                paint.color = Color.parseColor("#8B4A2D")
                canvas.drawRect(inset(rect, cellSize * 0.04f), paint)
                paint.color = Color.parseColor("#B87333")
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 2f
                canvas.drawRect(inset(rect, cellSize * 0.09f), paint)
                paint.style = Paint.Style.FILL
            }

            if (tile.isHoney) {
                paint.color = Color.parseColor("#E8A020")
                canvas.drawCircle(rect.centerX(), rect.centerY(), cellSize * 0.38f, paint)
                paint.color = Color.parseColor("#B87318")
                canvas.drawCircle(rect.centerX(), rect.centerY(), cellSize * 0.2f, paint)
            } else if (tile.isCup) {
                drawCup(canvas, rect)
            } else if (tile.isBall) {
                drawBall(canvas, rect)
            } else {
                drawTile(canvas, rect, tile.type)
            }

            if (r == selectedRow && c == selectedCol) {
                paint.color = Color.parseColor("#FFE4A0")
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 6f
                canvas.drawRect(inset(rect, 6f), paint)
                paint.style = Paint.Style.FILL
            }
        }
    }

    private fun drawHud(canvas: Canvas) {
        val goal = cfg?.goal ?: return
        val y1 = boardTop * 0.35f
        val y2 = boardTop * 0.80f

        textPaint.textAlign = Paint.Align.LEFT
        canvas.drawText("Ходы: $movesLeft", boardLeft, y1, textPaint)
        textPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText("Очки: $score", width - boardLeft, y1, textPaint)

        val icon = cellSize * 0.62f
        val rowH = cellSize * 0.72f
        var rowY = y2 - cellSize * 0.30f
        var rowX = boardLeft

        if (goal.scoreTarget > 0) {
            drawGoalText(canvas, rowX, rowY, "Очки $score/${goal.scoreTarget}")
            rowY += rowH
            rowX = boardLeft
        }

        if (goal.tileTarget > 0 && goal.tileType != null) {
            val r = RectF(rowX, rowY - icon / 2f, rowX + icon, rowY + icon / 2f)
            drawTile(canvas, r, goal.tileType)
            drawGoalText(canvas, rowX + icon + 12f, rowY, "$collectedTiles/${goal.tileTarget}")
            rowY += rowH
            rowX = boardLeft
        }

        if (goal.needCups) {
            drawCup(canvas, RectF(rowX, rowY - icon / 2f, rowX + icon, rowY + icon / 2f))
            drawGoalText(canvas, rowX + icon + 12f, rowY, "$cupsLeft")
            rowY += rowH
            rowX = boardLeft
        }

        if (goal.needHoney) {
            paint.color = Color.parseColor("#E8A020")
            canvas.drawCircle(rowX + icon / 2f, rowY, icon * 0.42f, paint)
            paint.color = Color.parseColor("#B87318")
            canvas.drawCircle(rowX + icon / 2f, rowY, icon * 0.22f, paint)
            drawGoalText(canvas, rowX + icon + 12f, rowY, "$honeyLeft")
            rowY += rowH
            rowX = boardLeft
        }

        if (goal.needCarpet) {
            paint.color = Color.parseColor("#8B4A2D")
            canvas.drawRect(RectF(rowX, rowY - icon / 2f, rowX + icon, rowY + icon / 2f), paint)
            paint.color = Color.parseColor("#B87333")
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 3f
            canvas.drawRect(RectF(rowX + 4f, rowY - icon / 2f + 4f, rowX + icon - 4f, rowY + icon / 2f - 4f), paint)
            paint.style = Paint.Style.FILL
            drawGoalText(canvas, rowX + icon + 12f, rowY, "$carpetDone/$carpetTotal")
        }

        val btnR = width * 0.075f
        val btnX = width - boardLeft - btnR
        val btnY = boardTop + N * cellSize + btnR + 20f
        paint.color = if (rocketMode) Color.parseColor("#FFB300") else Color.parseColor("#5B2E1E")
        canvas.drawCircle(btnX, btnY, btnR, paint)
        paint.color = Color.parseColor("#FFD277")
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 4f
        canvas.drawCircle(btnX, btnY, btnR, paint)
        paint.style = Paint.Style.FILL
        smallPaint.textAlign = Paint.Align.CENTER
        canvas.drawText("Ракета: " + rocketsAvailable, btnX, btnY + smallPaint.textSize * 0.35f, smallPaint)

        // кнопка мотылька слева от ракеты
        val mothX = btnX - btnR * 2.4f
        paint.color = if (mothMode) Color.parseColor("#FF7BD5") else Color.parseColor("#7A2E5A")
        canvas.drawCircle(mothX, btnY, btnR, paint)
        paint.color = Color.parseColor("#FFB8E0")
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 4f
        canvas.drawCircle(mothX, btnY, btnR, paint)
        paint.style = Paint.Style.FILL
        canvas.drawText("Мотылёк: " + mothsAvailable, mothX, btnY + smallPaint.textSize * 0.35f, smallPaint)

        // кнопка лопаты левее мотылька
        val shovelX = mothX - btnR * 2.4f
        paint.color = if (shovelMode) Color.parseColor("#B08D57") else Color.parseColor("#5A4632")
        canvas.drawCircle(shovelX, btnY, btnR, paint)
        paint.color = Color.parseColor("#D9BE8A")
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 4f
        canvas.drawCircle(shovelX, btnY, btnR, paint)
        paint.style = Paint.Style.FILL
        canvas.drawText("Лопата: " + shovelsAvailable, shovelX, btnY + smallPaint.textSize * 0.35f, smallPaint)
        smallPaint.textAlign = Paint.Align.LEFT
    }

    private fun drawGoalText(canvas: Canvas, x: Float, cy: Float, text: String) {
        smallPaint.textAlign = Paint.Align.LEFT
        canvas.drawText(text, x, cy + smallPaint.textSize * 0.35f, smallPaint)
    }

    private fun rocketButtonBounds(): Array<Float> {
        val btnR = width * 0.075f
        val btnX = width - boardLeft - btnR
        val btnY = boardTop + N * cellSize + btnR + 20f
        return arrayOf(btnX, btnY, btnR)
    }

    private fun mothButtonBounds(): Array<Float> {
        val b = rocketButtonBounds()
        return arrayOf(b[0] - b[2] * 2.4f, b[1], b[2])
    }

    private fun shovelButtonBounds(): Array<Float> {
        val b = rocketButtonBounds()
        return arrayOf(b[0] - b[2] * 4.8f, b[1], b[2])
    }

    private fun inset(r: RectF, d: Float): RectF = RectF(r.left + d, r.top + d, r.right - d, r.bottom - d)

    private fun drawTile(canvas: Canvas, rect: RectF, type: TileType) {
        val cx = rect.centerX()
        val cy = rect.centerY()
        val rad = minOf(rect.width(), rect.height()) * 0.36f

        when (type) {
            TileType.JADE -> {
                paint.color = Color.parseColor("#2E8B57")
                canvas.drawRoundRect(RectF(cx - rad, cy - rad, cx + rad, cy + rad), rad * 0.4f, rad * 0.4f, paint)
                paint.color = Color.parseColor("#7FD6A0")
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 3f
                canvas.drawRoundRect(RectF(cx - rad * 0.7f, cy - rad * 0.7f, cx + rad * 0.7f, cy + rad * 0.7f), rad * 0.3f, rad * 0.3f, paint)
                paint.style = Paint.Style.FILL
            }
            TileType.COIN -> {
                paint.color = Color.parseColor("#E8B923")
                canvas.drawCircle(cx, cy, rad, paint)
                paint.color = Color.parseColor("#8B6914")
                canvas.drawRect(cx - rad * 0.3f, cy - rad * 0.3f, cx + rad * 0.3f, cy + rad * 0.3f, paint)
            }
            TileType.LANTERN -> {
                paint.color = Color.parseColor("#C81E1E")
                canvas.drawOval(RectF(cx - rad, cy - rad * 0.9f, cx + rad, cy + rad * 0.9f), paint)
                paint.color = Color.parseColor("#FFD277")
                canvas.drawRect(cx - rad * 0.5f, cy - rad * 1.1f, cx + rad * 0.5f, cy - rad * 0.7f, paint)
                canvas.drawRect(cx - rad * 0.5f, cy + rad * 0.7f, cx + rad * 0.5f, cy + rad * 1.1f, paint)
            }
            TileType.FAN -> {
                val shader = RadialGradient(cx, cy + rad, rad * 1.6f,
                    intArrayOf(Color.parseColor("#E8A020"), Color.parseColor("#D8452B")), null, Shader.TileMode.CLAMP)
                paint.shader = shader
                canvas.drawArc(RectF(cx - rad, cy - rad, cx + rad, cy + rad * 1.6f), 200f, 140f, true, paint)
                paint.shader = null
            }
            TileType.PEONY -> {
                paint.color = Color.parseColor("#E86BA8")
                for (i in 0 until 5) {
                    val a = Math.toRadians(i * 72.0)
                    canvas.drawCircle(cx + (rad * 0.55f * Math.cos(a)).toFloat(), cy + (rad * 0.55f * Math.sin(a)).toFloat(), rad * 0.5f, paint)
                }
                paint.color = Color.parseColor("#FFD277")
                canvas.drawCircle(cx, cy, rad * 0.3f, paint)
            }
            TileType.INGOT -> {
                paint.color = Color.parseColor("#D9A521")
                val path = android.graphics.Path()
                path.moveTo(cx - rad, cy + rad * 0.5f)
                path.lineTo(cx - rad * 0.6f, cy - rad * 0.4f)
                path.lineTo(cx + rad * 0.6f, cy - rad * 0.4f)
                path.lineTo(cx + rad, cy + rad * 0.5f)
                path.close()
                canvas.drawPath(path, paint)
                paint.color = Color.parseColor("#F5D77A")
                canvas.drawRect(cx - rad * 0.5f, cy - rad * 0.35f, cx + rad * 0.5f, cy - rad * 0.15f, paint)
            }
        }
    }

    private fun drawCup(canvas: Canvas, rect: RectF) {
        val cx = rect.centerX()
        val cy = rect.centerY()
        val rad = minOf(rect.width(), rect.height()) * 0.30f
        paint.color = Color.parseColor("#4A90D9")
        canvas.drawRoundRect(RectF(cx - rad, cy - rad, cx + rad, cy + rad), 8f, 8f, paint)
        paint.color = Color.parseColor("#D6E9FF")
        canvas.drawRect(cx - rad * 0.7f, cy - rad * 0.85f, cx + rad * 0.7f, cy - rad * 0.65f, paint)
    }

    private fun drawBall(canvas: Canvas, rect: RectF) {
        val cx = rect.centerX()
        val cy = rect.centerY()
        val rad = minOf(rect.width(), rect.height()) * 0.40f

        val grad = RadialGradient(cx - rad * 0.3f, cy - rad * 0.3f, rad * 1.6f,
            intArrayOf(Color.parseColor("#FFFFFF"), Color.parseColor("#9B6BFF"), Color.parseColor("#4A1E8B")),
            floatArrayOf(0f, 0.5f, 1f), Shader.TileMode.CLAMP)
        paint.shader = grad
        canvas.drawCircle(cx, cy, rad, paint)
        paint.shader = null

        paint.color = Color.parseColor("#FFE066")
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 3f
        canvas.drawCircle(cx, cy, rad * 0.72f, paint)
        paint.style = Paint.Style.FILL
        paint.color = Color.parseColor("#FFFFFF")
        canvas.drawCircle(cx - rad * 0.32f, cy - rad * 0.34f, rad * 0.18f, paint)
    }

    private fun findLines(): List<Pair<Int, Int>> {
        val found = mutableSetOf<Pair<Int, Int>>()

        for (r in 0 until N) {
            var run = 1
            for (c in 1 until N) {
                val a = board[r][c]
                val b = board[r][c - 1]
                if (a != null && b != null && !a.isCup && !a.isHoney && !a.isBall && !b.isCup && !b.isHoney && !b.isBall && a.type == b.type) {
                    run++
                } else {
                    if (run >= 3) for (k in (c - run) until c) found.add(r to k)
                    run = 1
                }
            }
            if (run >= 3) for (k in (N - run) until N) found.add(r to k)
        }

        for (c in 0 until N) {
            var run = 1
            for (r in 1 until N) {
                val a = board[r][c]
                val b = board[r - 1][c]
                if (a != null && b != null && !a.isCup && !a.isHoney && !a.isBall && !b.isCup && !b.isHoney && !b.isBall && a.type == b.type) {
                    run++
                } else {
                    if (run >= 3) for (k in (r - run) until r) found.add(k to c)
                    run = 1
                }
            }
            if (run >= 3) for (k in (N - run) until N) found.add(k to c)
        }
        return found.toList()
    }

    private fun hasMove(): Boolean {
        for (r in 0 until N) for (c in 0 until N) {
            if (c + 1 < N && trySwapScore(r, c, r, c + 1) > 0) return true
            if (r + 1 < N && trySwapScore(r, c, r + 1, c) > 0) return true
        }
        return false
    }

    private fun trySwapScore(r1: Int, c1: Int, r2: Int, c2: Int): Int {
        val a = board[r1][c1] ?: return 0
        val b = board[r2][c2] ?: return 0
        if (a.isCup || a.isHoney || b.isCup || b.isHoney) return 0
        board[r1][c1] = b
        board[r2][c2] = a
        val n = findLines().size
        board[r1][c1] = a
        board[r2][c2] = b
        return n
    }

    private fun shuffleBoard() {
        val all = mutableListOf<TileType>()
        for (r in 0 until N) for (c in 0 until N) {
            val t = board[r][c]
            if (t != null && !t.isCup && !t.isHoney) all.add(t.type)
        }
        all.shuffle(random)
        var i = 0
        for (r in 0 until N) for (c in 0 until N) {
            val t = board[r][c]
            if (t != null && !t.isCup && !t.isHoney) {
                board[r][c] = Tile(all[i], isCarpet = t.isCarpet)
                i++
            }
        }
        if (!hasMove()) fillBoard(cfg ?: Levels.forNumber(1))
    }

    private fun trySwap(r1: Int, c1: Int, r2: Int, c2: Int) {
        if (finished || movesLeft <= 0) return
        val a = board[r1][c1] ?: return
        val b = board[r2][c2] ?: return
        if (a.isCup || a.isHoney || b.isCup || b.isHoney) return

        if (a.isBall || b.isBall) {
            val ballPos = if (a.isBall) r1 to c1 else r2 to c2
            val other = if (a.isBall) b else a
            movesLeft--
            explodeBall(ballPos.first, ballPos.second, other.type)
            resolveBoard()
            checkState()
            invalidate()
            return
        }

        board[r1][c1] = b
        board[r2][c2] = a

        if (findLines().isEmpty()) {
            board[r1][c1] = a
            board[r2][c2] = b
            return
        }
        movesLeft--
        resolveBoard()
        checkState()
    }

    private fun explodeBall(r: Int, c: Int, color: TileType) {
        val goalType = cfg?.goal?.tileType
        for (rr in 0 until N) for (cc in 0 until N) {
            val t = board[rr][cc] ?: continue
            if (t.type == color || (rr == r && cc == c)) {
                if (!t.isCarpet) {t.isCarpet = true
                    carpetDone++
                }
                if (goalType != null && t.type == goalType && !t.isCup && !t.isHoney) collectedTiles++
                board[rr][cc] = null
            }
        }
        for (rr in 0 until N) for (cc in 0 until N) {
            if (board[rr][cc]?.isHoney == true) {
                board[rr][cc] = Tile(TileType.values().random(random))
                honeyLeft = (honeyLeft - 1).coerceAtLeast(0)
            }
        }
        score += N * 8
        collapse()
    }

    private fun resolveBoard() {
        var guard = 0
        while (true) {
            val lines = findLines()
            if (lines.isEmpty() || guard++ > 50) break

            val honeyNearby = mutableSetOf<Pair<Int, Int>>()
            val goalType = cfg?.goal?.tileType

            for ((r, c) in lines) {
                val t = board[r][c] ?: continue
                if (!t.isCarpet) {
                    t.isCarpet = true
                    carpetDone++
                }
                if (goalType != null && t.type == goalType && !t.isCup) collectedTiles++

                for ((dr, dc) in listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)) {
                    val nr = r + dr
                    val nc = c + dc
                    if (nr in 0 until N && nc in 0 until N) {
                        if (board[nr][nc]?.isHoney == true) honeyNearby.add(nr to nc)
                    }
                }
            }

            for ((r, c) in honeyNearby) {
                board[r][c] = Tile(TileType.values().random(random))
                honeyLeft--
            }

            score += lines.size * 10

            for ((r, c) in lines) board[r][c] = null
            collapse()
        }
        if (!hasMove()) shuffleBoard()
    }

    private fun collapse() {
        for (c in 0 until N) {
            var writeRow = N - 1
            for (r in N - 1 downTo 0) {
                val t = board[r][c]
                if (t != null) {
                    board[writeRow][c] = t
                    if (writeRow != r) board[r][c] = null
                    writeRow--
                }
            }
            for (r in writeRow downTo 0) {
                board[r][c] = Tile(TileType.values().random(random))
            }
        }
        for (c in 0 until N) {
            val bottom = board[N - 1][c]
            if (bottom != null && bottom.isCup) {
                board[N - 1][c] = Tile(TileType.values().random(random))
                cupsLeft = (cupsLeft - 1).coerceAtLeast(0)
            }
        }
    }

    private fun checkState() {
        if (finished) return
        val goal = cfg?.goal ?: return

        val scoreOk = goal.scoreTarget == 0 || score >= goal.scoreTarget
        val tilesOk = goal.tileTarget == 0 || collectedTiles >= goal.tileTarget
        val cupsOk = !goal.needCups || cupsLeft <= 0
        val honeyOk = !goal.needHoney || honeyLeft <= 0
        val carpetOk = !goal.needCarpet || carpetDone >= carpetTotal

        if (scoreOk && tilesOk && cupsOk && honeyOk && carpetOk) {
            finished = true
            onWin?.invoke()
            return
        }
        if (movesLeft <= 0) {
            finished = true
            onLose?.invoke()
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (finished) return true

        if (event.actionMasked == MotionEvent.ACTION_UP) {
            val b = rocketButtonBounds()
            val dx = event.x - b[0]
            val dy = event.y - b[1]
            if (dx * dx + dy * dy <= b[2] * b[2]) {
                toggleRocketMode()
                return true
            }
            val mb = mothButtonBounds()
            val mdx = event.x - mb[0]
            val mdy = event.y - mb[1]
            if (mdx * mdx + mdy * mdy <= mb[2] * mb[2]) {
                toggleMothMode()
                return true
            }
            val sb = shovelButtonBounds()
            val sdx = event.x - sb[0]
            val sdy = event.y - sb[1]
            if (sdx * sdx + sdy * sdy <= sb[2] * sb[2]) {
                toggleShovelMode()
                return true
            }
        }

        val c = ((event.x - boardLeft) / cellSize).toInt()
        val r = ((event.y - boardTop) / cellSize).toInt()
        if (r !in 0 until N || c !in 0 until N) return true

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                if (mothMode) {
                    useMoth(r, c)
                    selectedRow = -1
                    selectedCol = -1
                    return true
                }
                if (shovelMode) {
                    useShovel(r, c)
                    selectedRow = -1
                    selectedCol = -1
                    return true
                }
                dragStartRow = r
                dragStartCol = c
                dragStartX = event.x
                dragStartY = event.y
                selectedRow = r
                selectedCol = c
            }
            MotionEvent.ACTION_MOVE -> {
                val dx = event.x - dragStartX
                val dy = event.y - dragStartY
                if (abs(dx) > SWIPE_THRESHOLD || abs(dy) > SWIPE_THRESHOLD) {
                    if (rocketMode && abs(dy) > abs(dx) && dy < 0) {
                        fireRocket(dragStartRow)
                        selectedRow = -1
                        selectedCol = -1
                        dragStartRow = -1
                        dragStartCol = -1
                        return true
                    }
                    var tr = dragStartRow
                    var tc = dragStartCol
                    if (abs(dx) > abs(dy)) tc += if (dx > 0) 1 else -1
                    else tr += if (dy > 0) 1 else -1
                    if (tr in 0 until N && tc in 0 until N) trySwap(dragStartRow, dragStartCol, tr, tc)
                    selectedRow = -1
                    selectedCol = -1
                    dragStartRow = -1
                    dragStartCol = -1
                }
            }
            MotionEvent.ACTION_UP -> {
                selectedRow = -1
                selectedCol = -1
            }
        }
        invalidate()
        return true
    }
}
