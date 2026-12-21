package com.example.streaming

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.model.ActiveMatch
import com.example.data.model.BroadcastAlert
import com.example.data.model.BroadcastAlertType
import com.example.data.model.OverlayPosition
import com.example.data.model.ReplayState
import com.example.data.model.SportType
import com.example.data.model.StreamSettings

data class LoadedLogos(
    val topLeft: Bitmap? = null,
    val topRight: Bitmap? = null,
    val third: Bitmap? = null
)

class ScoreboardOverlayRenderer(private val context: Context) {

    private val hindTypeface: Typeface by lazy {
        ResourcesCompat.getFont(context, R.font.hind_siliguri) ?: Typeface.DEFAULT_BOLD
    }
    private val scoreTypeface: Typeface by lazy {
        ResourcesCompat.getFont(context, R.font.barlow_condensed) ?: Typeface.DEFAULT_BOLD
    }

    fun renderOverlayBitmap(
        width: Int,
        height: Int,
        match: ActiveMatch?,
        settings: StreamSettings,
        alert: BroadcastAlert?,
        logos: LoadedLogos = LoadedLogos(),
        replayState: ReplayState = ReplayState(),
        replayFrame: Bitmap? = null
    ): Bitmap {
        val safeW = width.coerceAtLeast(640)
        val safeH = height.coerceAtLeast(360)
        val bitmap = Bitmap.createBitmap(safeW, safeH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

        // 1. If 10-second Replay is active and we have a buffered camera frame, draw it full-bleed first!
        if (replayState.isPlaying && replayFrame != null && !replayFrame.isRecycled) {
            drawReplayBackgroundFrame(canvas, paint, safeW, safeH, replayFrame)
        } else if (replayState.isPlaying) {
            // Subtle dark broadcast vignette for card-only replay when no camera frames exist yet
            paint.style = Paint.Style.FILL
            paint.color = Color.argb(185, 11, 15, 20)
            canvas.drawRect(0f, 0f, safeW.toFloat(), safeH.toFloat(), paint)
        }

        // 2. Corner Custom Logos (up to 3 slots)
        val hasTopRightLogo = settings.showLogosOnStream && settings.logoTopRight.enabled && logos.topRight != null
        val hasTopLeftLogo = settings.showLogosOnStream && settings.logoTopLeft.enabled && logos.topLeft != null
        val hasThirdLogo = settings.showLogosOnStream && settings.logoThird.enabled && logos.third != null

        if (settings.showLogosOnStream) {
            val scale = safeH / 720f
            val boxSize = (78f * settings.logoSizeScale.coerceIn(0.7f, 1.5f)) * scale
            val margin = 22f * scale

            if (hasTopLeftLogo) {
                drawCornerLogo(
                    canvas, paint, logos.topLeft!!,
                    RectF(margin, margin, margin + boxSize, margin + boxSize),
                    settings.showLogoBackdrop, scale
                )
            }
            if (hasTopRightLogo) {
                drawCornerLogo(
                    canvas, paint, logos.topRight!!,
                    RectF(safeW - margin - boxSize, margin, safeW - margin, margin + boxSize),
                    settings.showLogoBackdrop, scale
                )
            }
            if (hasThirdLogo) {
                // Place 3rd logo cleanly opposite the scoreboard or above right corner of bottom bar
                val thirdTop = if (settings.overlayPosition == OverlayPosition.TOP) {
                    safeH - margin - boxSize
                } else {
                    safeH - (92f * scale) - 42f * scale - boxSize
                }
                drawCornerLogo(
                    canvas, paint, logos.third!!,
                    RectF(safeW - margin - boxSize, thirdTop.coerceAtLeast(margin + boxSize + 10f * scale), safeW - margin, (thirdTop + boxSize).coerceAtLeast(margin + boxSize * 2 + 10f * scale)),
                    settings.showLogoBackdrop, scale
                )
            }
        }

        // 3. Subtle Channel Watermark pill (automatically avoids colliding with top-right logo!)
        drawChannelWatermark(canvas, paint, safeW, safeH, settings.channelName, hasTopRightLogo, settings.logoSizeScale)

        // 4. Scoreboard Bug
        if (match != null) {
            when (match.sport) {
                SportType.CRICKET -> drawCricketBug(canvas, paint, safeW, safeH, match, settings)
                SportType.FOOTBALL -> drawFootballBug(canvas, paint, safeW, safeH, match, settings)
            }
        }

        // 5. Replay Banner & Progress Bar OR Transient Boundary/Goal Alert Banner
        if (replayState.isPlaying) {
            drawReplayOverlayBanner(canvas, paint, safeW, safeH, replayState, settings.overlayPosition)
        } else if (alert != null && alert.type != BroadcastAlertType.NONE) {
            drawAlertBanner(canvas, paint, safeW, safeH, alert, settings.overlayPosition)
        }

        return bitmap
    }

    private fun drawReplayBackgroundFrame(
        canvas: Canvas,
        paint: Paint,
        w: Int,
        h: Int,
        frame: Bitmap
    ) {
        val srcRatio = frame.width.toFloat() / frame.height.coerceAtLeast(1)
        val dstRatio = w.toFloat() / h.coerceAtLeast(1)
        val srcRect = if (srcRatio > dstRatio) {
            val cropW = (frame.height * dstRatio).toInt().coerceAtMost(frame.width)
            val left = (frame.width - cropW) / 2
            Rect(left, 0, left + cropW, frame.height)
        } else {
            val cropH = (frame.width / dstRatio).toInt().coerceAtMost(frame.height)
            val top = (frame.height - cropH) / 2
            Rect(0, top, frame.width, top + cropH)
        }
        canvas.drawBitmap(frame, srcRect, Rect(0, 0, w, h), paint)

        // Subtle cool-gold broadcast border tint to signal REPLAY visually
        paint.style = Paint.Style.STROKE
        paint.color = Color.argb(190, 245, 183, 0)
        paint.strokeWidth = 8f
        canvas.drawRect(4f, 4f, w - 4f, h - 4f, paint)
        paint.style = Paint.Style.FILL
    }

    private fun drawCornerLogo(
        canvas: Canvas,
        paint: Paint,
        logo: Bitmap,
        dest: RectF,
        withBackdrop: Boolean,
        scale: Float
    ) {
        if (logo.isRecycled) return
        val cornerRadius = 14f * scale
        if (withBackdrop) {
            paint.style = Paint.Style.FILL
            paint.color = Color.argb(195, 11, 15, 20)
            canvas.drawRoundRect(dest, cornerRadius, cornerRadius, paint)
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 1.5f * scale
            paint.color = Color.argb(120, 255, 255, 255)
            canvas.drawRoundRect(dest, cornerRadius, cornerRadius, paint)
            paint.style = Paint.Style.FILL
        }

        val pad = if (withBackdrop) 7f * scale else 0f
        val innerW = (dest.width() - pad * 2).coerceAtLeast(1f)
        val innerH = (dest.height() - pad * 2).coerceAtLeast(1f)
        val bmpRatio = logo.width.toFloat() / logo.height.coerceAtLeast(1)
        val drawW: Float
        val drawH: Float
        if (bmpRatio >= 1f) {
            drawW = innerW
            drawH = innerW / bmpRatio
        } else {
            drawH = innerH
            drawW = innerH * bmpRatio
        }
        val left = dest.centerX() - drawW / 2f
        val top = dest.centerY() - drawH / 2f
        canvas.drawBitmap(logo, null, RectF(left, top, left + drawW, top + drawH), paint)
    }

    private fun drawChannelWatermark(
        canvas: Canvas,
        paint: Paint,
        w: Int,
        h: Int,
        channelName: String,
        hasTopRightLogo: Boolean,
        logoSizeScale: Float
    ) {
        val scale = h / 720f
        val text = "LIVE • ${channelName.ifBlank { "খেলা লাইভ" }}"
        paint.typeface = hindTypeface
        paint.textSize = 20f * scale
        val textW = paint.measureText(text)
        val padH = 16f * scale
        val pillH = 34f * scale
        val right = w - 22f * scale
        val top = if (hasTopRightLogo) {
            (22f + 78f * logoSizeScale.coerceIn(0.7f, 1.5f) + 10f) * scale
        } else {
            22f * scale
        }
        val rect = RectF(right - textW - padH * 2 - 14f * scale, top, right, top + pillH)

        paint.style = Paint.Style.FILL
        paint.color = Color.argb(215, 11, 15, 20)
        canvas.drawRoundRect(rect, 17f * scale, 17f * scale, paint)

        paint.color = Color.parseColor("#EF3038")
        canvas.drawCircle(rect.left + 16f * scale, rect.centerY(), 5f * scale, paint)

        paint.color = Color.WHITE
        paint.textAlign = Paint.Align.LEFT
        canvas.drawText(text, rect.left + 28f * scale, rect.centerY() + 7f * scale, paint)
    }

    private fun drawReplayOverlayBanner(
        canvas: Canvas,
        paint: Paint,
        w: Int,
        h: Int,
        replay: ReplayState,
        position: OverlayPosition
    ) {
        val scale = h / 720f

        // Top-Center Glowing REPLAY Pill with countdown
        val pillLabel = if (replay.isSlowMotion) {
            "SLOW-MO REPLAY  •  ${replay.remainingSeconds}s"
        } else {
            "REPLAY  •  ${replay.remainingSeconds}s"
        }
        paint.typeface = scoreTypeface
        paint.textSize = 28f * scale
        val pillW = paint.measureText(pillLabel) + 64f * scale
        val pillH = 44f * scale
        val pillRect = RectF((w - pillW) / 2f, 22f * scale, (w + pillW) / 2f, 22f * scale + pillH)

        paint.style = Paint.Style.FILL
        paint.color = Color.parseColor("#F5B700")
        canvas.drawRoundRect(pillRect, 22f * scale, 22f * scale, paint)

        paint.color = Color.parseColor("#EF3038")
        canvas.drawCircle(pillRect.left + 22f * scale, pillRect.centerY(), 7f * scale, paint)

        paint.color = Color.parseColor("#0B0F14")
        paint.textAlign = Paint.Align.LEFT
        canvas.drawText(pillLabel, pillRect.left + 38f * scale, pillRect.centerY() + 10f * scale, paint)

        // Headline / Last Ball / Over Card right above scoreboard
        if (replay.headline.isNotBlank()) {
            val cardW = (w * 0.66f).coerceAtMost(720f * scale)
            val cardH = 68f * scale
            val cardLeft = (w - cardW) / 2f
            val cardTop = if (position == OverlayPosition.TOP) 136f * scale else h - 208f * scale
            val cardRect = RectF(cardLeft, cardTop, cardLeft + cardW, cardTop + cardH)

            paint.color = Color.argb(232, 11, 15, 20)
            canvas.drawRoundRect(cardRect, 14f * scale, 14f * scale, paint)
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 2f * scale
            paint.color = Color.parseColor("#F5B700")
            canvas.drawRoundRect(cardRect, 14f * scale, 14f * scale, paint)
            paint.style = Paint.Style.FILL

            paint.textAlign = Paint.Align.CENTER
            paint.typeface = hindTypeface
            paint.color = Color.parseColor("#F5B700")
            paint.textSize = 24f * scale
            canvas.drawText(replay.headline, cardRect.centerX(), cardRect.top + 30f * scale, paint)

            if (replay.detail.isNotBlank()) {
                paint.color = Color.WHITE
                paint.textSize = 18f * scale
                canvas.drawText(replay.detail, cardRect.centerX(), cardRect.top + 56f * scale, paint)
            }

            // Progress bar inside bottom of replay card
            val barBg = RectF(cardRect.left + 14f * scale, cardRect.bottom - 6f * scale, cardRect.right - 14f * scale, cardRect.bottom - 2f * scale)
            paint.color = Color.argb(80, 255, 255, 255)
            canvas.drawRoundRect(barBg, 3f * scale, 3f * scale, paint)
            val barFgRight = barBg.left + barBg.width() * replay.progress.coerceIn(0f, 1f)
            paint.color = Color.parseColor("#F5B700")
            canvas.drawRoundRect(RectF(barBg.left, barBg.top, barFgRight, barBg.bottom), 3f * scale, 3f * scale, paint)
        }
        paint.textAlign = Paint.Align.LEFT
    }

    private fun drawCricketBug(
        canvas: Canvas,
        paint: Paint,
        w: Int,
        h: Int,
        match: ActiveMatch,
        settings: StreamSettings
    ) {
        val cricket = match.cricket ?: return
        val inn = cricket.activeInnings
        val scale = h / 720f
        val barH = 92f * scale
        val marginX = 28f * scale
        val top = if (settings.overlayPosition == OverlayPosition.TOP) 24f * scale else h - barH - 28f * scale
        val bgRect = RectF(marginX, top, w - marginX, top + barH)

        paint.style = Paint.Style.FILL
        paint.shader = LinearGradient(
            bgRect.left, bgRect.top, bgRect.right, bgRect.bottom,
            Color.argb(238, 11, 15, 20),
            Color.argb(230, 19, 26, 34),
            Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(bgRect, 14f * scale, 14f * scale, paint)
        paint.shader = null

        paint.color = Color.parseColor("#14C878")
        canvas.drawRoundRect(
            RectF(bgRect.left, bgRect.top, bgRect.left + 8f * scale, bgRect.bottom),
            14f * scale, 14f * scale, paint
        )

        val teamCode = if (inn.battingTeamIndex == 0) match.teamAShort else match.teamBShort
        paint.textAlign = Paint.Align.LEFT
        paint.typeface = scoreTypeface
        paint.color = Color.parseColor("#14C878")
        paint.textSize = 30f * scale
        canvas.drawText(teamCode, bgRect.left + 26f * scale, top + 37f * scale, paint)

        paint.color = Color.WHITE
        paint.textSize = 48f * scale
        canvas.drawText("${inn.runs}/${inn.wickets}", bgRect.left + 26f * scale, top + 77f * scale, paint)

        val scoreEndX = bgRect.left + 168f * scale
        paint.color = Color.parseColor("#94A3B8")
        paint.typeface = hindTypeface
        paint.textSize = 20f * scale
        canvas.drawText("OV ${inn.oversText}/${cricket.totalOvers}", scoreEndX, top + 36f * scale, paint)

        val crrText = if (inn.targetRuns != null) {
            "লক্ষ্য ${inn.targetRuns} • প্রয়োজন ${cricket.runsNeeded}"
        } else {
            "CRR ${"%.2f".format(inn.crr)}"
        }
        paint.color = Color.parseColor("#F5B700")
        canvas.drawText(crrText, scoreEndX, top + 70f * scale, paint)

        val divX = bgRect.left + (bgRect.width() * 0.42f)
        paint.color = Color.parseColor("#263241")
        paint.strokeWidth = 2f * scale
        canvas.drawLine(divX, top + 16f * scale, divX, top + barH - 16f * scale, paint)

        val batX = divX + 20f * scale
        paint.typeface = hindTypeface
        paint.textSize = 22f * scale
        inn.striker?.let { s ->
            paint.color = Color.WHITE
            canvas.drawText("${s.name}*  ${s.runs}(${s.balls})", batX, top + 38f * scale, paint)
        }
        inn.nonStriker?.let { ns ->
            paint.color = Color.parseColor("#94A3B8")
            canvas.drawText("${ns.name}  ${ns.runs}(${ns.balls})", batX, top + 72f * scale, paint)
        }

        val rightDivX = bgRect.right - 290f * scale
        paint.color = Color.parseColor("#263241")
        canvas.drawLine(rightDivX, top + 16f * scale, rightDivX, top + barH - 16f * scale, paint)

        val bowlX = rightDivX + 18f * scale
        inn.currentBowler?.let { bw ->
            paint.color = Color.parseColor("#38BDF8")
            paint.textSize = 20f * scale
            canvas.drawText(
                "${bw.name}  ${bw.wickets}-${bw.runsConceded} (${bw.oversText})",
                bowlX, top + 35f * scale, paint
            )
        }
        var bx = bowlX
        val ballRadius = 15f * scale
        val ballY = top + 65f * scale
        inn.currentOverBalls.takeLast(6).forEach { token ->
            val bgColor = when {
                token.startsWith("W") && token != "WD" -> "#EF3038"
                token == "4" -> "#F5B700"
                token == "6" -> "#14C878"
                token.startsWith("WD") || token.startsWith("NB") -> "#38BDF8"
                else -> "#263241"
            }
            paint.color = Color.parseColor(bgColor)
            canvas.drawCircle(bx + ballRadius, ballY, ballRadius, paint)

            paint.color = if (token == "4" || token == "6") Color.parseColor("#0B0F14") else Color.WHITE
            paint.textAlign = Paint.Align.CENTER
            paint.textSize = (if (token.length > 2) 11f else 15f) * scale
            paint.typeface = scoreTypeface
            canvas.drawText(token, bx + ballRadius, ballY + 5f * scale, paint)
            bx += ballRadius * 2 + 8f * scale
        }
        paint.textAlign = Paint.Align.LEFT
    }

    private fun drawFootballBug(
        canvas: Canvas,
        paint: Paint,
        w: Int,
        h: Int,
        match: ActiveMatch,
        settings: StreamSettings
    ) {
        val fb = match.football ?: return
        val scale = h / 720f
        val bugH = 58f * scale
        val bugW = 470f * scale
        val left = 24f * scale
        val top = if (settings.overlayPosition == OverlayPosition.TOP) {
            if (settings.showLogosOnStream && settings.logoTopLeft.enabled) 110f * scale else 22f * scale
        } else {
            h - bugH - 28f * scale
        }
        val rect = RectF(left, top, left + bugW, top + bugH)

        paint.style = Paint.Style.FILL
        paint.color = Color.argb(236, 11, 15, 20)
        canvas.drawRoundRect(rect, 12f * scale, 12f * scale, paint)

        paint.color = Color.parseColor("#14C878")
        canvas.drawRoundRect(RectF(left, top, left + 10f * scale, top + bugH), 12f * scale, 12f * scale, paint)

        paint.textAlign = Paint.Align.LEFT
        paint.typeface = scoreTypeface
        paint.textSize = 28f * scale
        paint.color = Color.WHITE
        canvas.drawText(match.teamAShort, left + 22f * scale, rect.centerY() + 10f * scale, paint)

        val scoreBox = RectF(left + 106f * scale, top + 6f * scale, left + 226f * scale, top + bugH - 6f * scale)
        paint.color = Color.parseColor("#14C878")
        canvas.drawRoundRect(scoreBox, 8f * scale, 8f * scale, paint)
        paint.color = Color.parseColor("#0B0F14")
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = 34f * scale
        canvas.drawText("${fb.scoreA} - ${fb.scoreB}", scoreBox.centerX(), scoreBox.centerY() + 12f * scale, paint)

        paint.textAlign = Paint.Align.LEFT
        paint.color = Color.WHITE
        paint.textSize = 28f * scale
        canvas.drawText(match.teamBShort, scoreBox.right + 16f * scale, rect.centerY() + 10f * scale, paint)

        val clockBox = RectF(rect.right - 134f * scale, top + 6f * scale, rect.right - 6f * scale, top + bugH - 6f * scale)
        paint.color = Color.parseColor("#1B2430")
        canvas.drawRoundRect(clockBox, 8f * scale, 8f * scale, paint)

        paint.textAlign = Paint.Align.CENTER
        paint.color = Color.parseColor("#F5B700")
        paint.textSize = 24f * scale
        canvas.drawText("${fb.half.badge} ${fb.clockText}", clockBox.centerX(), clockBox.centerY() + 8f * scale, paint)

        if (settings.showTickerOnStream) {
            val tickerText = "${settings.tournamentTitle} • ${match.venue}"
            paint.textAlign = Paint.Align.LEFT
            paint.typeface = hindTypeface
            paint.textSize = 18f * scale
            val tW = paint.measureText(tickerText)
            val tRect = RectF(
                left,
                if (settings.overlayPosition == OverlayPosition.TOP) rect.bottom + 8f * scale else rect.top - 34f * scale,
                left + tW + 24f * scale,
                if (settings.overlayPosition == OverlayPosition.TOP) rect.bottom + 36f * scale else rect.top - 6f * scale
            )
            paint.color = Color.argb(200, 19, 26, 34)
            canvas.drawRoundRect(tRect, 6f * scale, 6f * scale, paint)
            paint.color = Color.parseColor("#F4F7FA")
            canvas.drawText(tickerText, tRect.left + 12f * scale, tRect.centerY() + 6f * scale, paint)
        }
    }

    private fun drawAlertBanner(
        canvas: Canvas,
        paint: Paint,
        w: Int,
        h: Int,
        alert: BroadcastAlert,
        position: OverlayPosition
    ) {
        val scale = h / 720f
        val accent = when (alert.type) {
            BroadcastAlertType.FOUR, BroadcastAlertType.YELLOW_CARD -> Color.parseColor("#F5B700")
            BroadcastAlertType.SIX, BroadcastAlertType.GOAL -> Color.parseColor("#14C878")
            BroadcastAlertType.WICKET, BroadcastAlertType.RED_CARD -> Color.parseColor("#EF3038")
            else -> Color.parseColor("#38BDF8")
        }
        val textColor = when (alert.type) {
            BroadcastAlertType.FOUR, BroadcastAlertType.SIX, BroadcastAlertType.GOAL, BroadcastAlertType.YELLOW_CARD ->
                Color.parseColor("#0B0F14")
            else -> Color.WHITE
        }

        val bannerW = 420f * scale
        val bannerH = 74f * scale
        val left = (w - bannerW) / 2f
        val top = if (position == OverlayPosition.TOP) 136f * scale else h - 208f * scale
        val rect = RectF(left, top, left + bannerW, top + bannerH)

        paint.style = Paint.Style.FILL
        paint.color = accent
        canvas.drawRoundRect(rect, 16f * scale, 16f * scale, paint)

        paint.textAlign = Paint.Align.CENTER
        paint.typeface = hindTypeface
        paint.color = textColor
        paint.textSize = 30f * scale
        canvas.drawText(alert.title, rect.centerX(), rect.top + 38f * scale, paint)

        if (alert.subtitle.isNotBlank()) {
            paint.textSize = 19f * scale
            canvas.drawText(alert.subtitle, rect.centerX(), rect.top + 63f * scale, paint)
        }
        paint.textAlign = Paint.Align.LEFT
    }
}
