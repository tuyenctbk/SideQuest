package com.example.util

import android.app.Activity
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.util.Log
import androidx.core.content.FileProvider
import com.example.model.StoryTrait
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

enum class TrophyCardTheme(
    val id: String,
    val bgTop: Int,
    val bgBottom: Int,
    val panelColor: Int,
    val primaryAccent: Int,
    val secondaryAccent: Int
) {
    OBSIDIAN_GUILD(
        id = "OBSIDIAN_GUILD",
        bgTop = Color.parseColor("#0D1528"),
        bgBottom = Color.parseColor("#070B14"),
        panelColor = Color.parseColor("#162138"),
        primaryAccent = Color.parseColor("#F5C451"),
        secondaryAccent = Color.parseColor("#38BDF8")
    ),
    ROYAL_GOLD(
        id = "ROYAL_GOLD",
        bgTop = Color.parseColor("#1F160A"),
        bgBottom = Color.parseColor("#0C0906"),
        panelColor = Color.parseColor("#2A1E10"),
        primaryAccent = Color.parseColor("#FACC15"),
        secondaryAccent = Color.parseColor("#34D399")
    ),
    CYBER_NEON(
        id = "CYBER_NEON",
        bgTop = Color.parseColor("#091926"),
        bgBottom = Color.parseColor("#0D0920"),
        panelColor = Color.parseColor("#11263A"),
        primaryAccent = Color.parseColor("#22D3EE"),
        secondaryAccent = Color.parseColor("#A78BFA")
    )
}

sealed class TrophyCardData {
    abstract val adventurerName: String
    abstract val streakDays: Int

    data class ArtifactCard(
        val name: String,
        val rarity: String,
        val categoryLabel: String,
        val landmarkName: String,
        val regionName: String,
        val resonanceValue: Int,
        val loreInscription: String,
        val photoBitmap: Bitmap? = null,
        val proofLabel: String? = null,
        override val adventurerName: String = "SideQuest Explorer",
        override val streakDays: Int = 0
    ) : TrophyCardData()

    data class ExpeditionCard(
        val title: String,
        val regionName: String,
        val styleTitle: String,
        val xpEarned: Long,
        val distanceMeters: Long,
        val stopsCount: Int,
        val summary: String,
        val stopsSummary: List<String>,
        val endingTrait: StoryTrait?,
        override val adventurerName: String = "SideQuest Explorer",
        override val streakDays: Int = 0
    ) : TrophyCardData()

    data class MonthlyRecapCard(
        val monthLabel: String,
        val walksCompleted: Int,
        val distanceFormatted: String,
        val totalXpEarned: Long,
        val stopsCleared: Int,
        val uniqueRegions: Int,
        val topRegion: String,
        val dominantTrait: StoryTrait?,
        val highlights: List<String>,
        override val adventurerName: String = "SideQuest Explorer",
        override val streakDays: Int = 0
    ) : TrophyCardData()
}

data class TrophyCardStrings(
    val headerTitle: String = "SIDEQUEST CHRONICLE",
    val footerSubtitle: String = "Real-World Audio RPG • Verified Collectible",
    val defaultAdventurer: String = "SideQuest Explorer",
    val expeditionBadge: String = "EXPEDITION",
    val monthlyRecapBadge: String = "MONTHLY RECAP",
    val pathBadgeFormat: String = "%1\$s PATH",
    val distanceLabel: String = "DISTANCE",
    val xpEarnedLabel: String = "XP EARNED",
    val waypointsLabel: String = "WAYPOINTS",
    val exploredTrailHeader: String = "EXPLORED TRAIL",
    val monthlyRecapHeader: String = "WALKING CHRONICLE RECAP",
    val topSectorFormat: String = "TOP SECTOR: %1\$s%2\$s",
    val monthlyHighlightsHeader: String = "EXPEDITION HIGHLIGHTS",
    val streakBadgeFormat: String = "%1\$dD STREAK",
    val distanceWalkedLabel: String = "DISTANCE WALKED",
    val totalXpEarnedLabel: String = "TOTAL XP EARNED",
    val questsCompletedLabel: String = "QUESTS COMPLETED",
    val stopsRegionsLabel: String = "STOPS • REGIONS",
    val fallbackExpeditionTitle: String = "SideQuest Expedition"
)

object RpgTrophyCardRenderer {
    private const val TAG = "RpgTrophyCardRenderer"
    const val CARD_WIDTH = 1080
    const val CARD_HEIGHT = 1440

    fun downscaleBitmapForVision(source: Bitmap, maxDimensionPx: Int = 960): Bitmap {
        val maxSide = maxOf(source.width, source.height)
        if (maxSide <= maxDimensionPx || maxSide <= 0) return source
        val scale = maxDimensionPx.toFloat() / maxSide.toFloat()
        val targetW = (source.width * scale).toInt().coerceAtLeast(1)
        val targetH = (source.height * scale).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(source, targetW, targetH, true)
    }

    fun renderCardBitmap(
        data: TrophyCardData,
        theme: TrophyCardTheme = TrophyCardTheme.OBSIDIAN_GUILD,
        strings: TrophyCardStrings = TrophyCardStrings()
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(CARD_WIDTH, CARD_HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val accentColor = when (data) {
            is TrophyCardData.ArtifactCard -> rarityAccentColor(data.rarity, theme.primaryAccent)
            is TrophyCardData.ExpeditionCard -> traitAccentColor(data.endingTrait, theme.primaryAccent)
            is TrophyCardData.MonthlyRecapCard -> traitAccentColor(data.dominantTrait, theme.primaryAccent)
        }

        // 1. Deep gradient backdrop
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, CARD_WIDTH.toFloat(), CARD_HEIGHT.toFloat(),
                theme.bgTop, theme.bgBottom, Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, CARD_WIDTH.toFloat(), CARD_HEIGHT.toFloat(), bgPaint)

        // Subtle ambient radial halo behind top hero frame
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            alpha = 32
        }
        canvas.drawCircle(CARD_WIDTH / 2f, 390f, 360f, glowPaint)

        // 2. Ornate double RPG card border + corner diamonds
        val outerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 6f
            color = accentColor
        }
        canvas.drawRoundRect(RectF(32f, 32f, CARD_WIDTH - 32f, CARD_HEIGHT - 32f), 42f, 42f, outerBorder)

        val innerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = theme.secondaryAccent
            alpha = 140
        }
        canvas.drawRoundRect(RectF(50f, 50f, CARD_WIDTH - 50f, CARD_HEIGHT - 50f), 32f, 32f, innerBorder)
        drawCornerDiamonds(canvas, accentColor)

        // 3. Top Header Crest Bar
        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.secondaryAccent
            textSize = 30f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            letterSpacing = 0.14f
        }
        canvas.drawText(strings.headerTitle, 84f, 118f, brandPaint)

        val badgeText = when (data) {
            is TrophyCardData.ArtifactCard -> data.rarity.uppercase(Locale.US)
            is TrophyCardData.ExpeditionCard -> data.endingTrait?.let { String.format(Locale.US, strings.pathBadgeFormat, it.id) } ?: strings.expeditionBadge
            is TrophyCardData.MonthlyRecapCard -> strings.monthlyRecapBadge
        }
        drawPill(
            canvas = canvas,
            rightX = CARD_WIDTH - 84f,
            centerY = 108f,
            text = badgeText,
            accentColor = accentColor
        )

        when (data) {
            is TrophyCardData.ArtifactCard -> drawArtifactContent(canvas, data, theme, accentColor)
            is TrophyCardData.ExpeditionCard -> drawExpeditionContent(canvas, data, theme, accentColor, strings)
            is TrophyCardData.MonthlyRecapCard -> drawMonthlyRecapContent(canvas, data, theme, accentColor, strings)
        }

        // 4. Footer Seal + Adventurer Name + Walking Streak Stamp
        val footerTop = CARD_HEIGHT - 160f
        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            alpha = 95
            strokeWidth = 2f
        }
        canvas.drawLine(84f, footerTop, CARD_WIDTH - 84f, footerTop, dividerPaint)

        val signerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 32f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val safeAdventurer = data.adventurerName.ifBlank { strings.defaultAdventurer }.take(28)
        canvas.drawText(safeAdventurer, 84f, footerTop + 56f, signerPaint)

        val subFooterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#94A3B8")
            textSize = 24f
        }
        canvas.drawText(strings.footerSubtitle, 84f, footerTop + 94f, subFooterPaint)

        if (data.streakDays > 0) {
            drawPill(
                canvas = canvas,
                rightX = CARD_WIDTH - 84f,
                centerY = footerTop + 68f,
                text = String.format(Locale.US, strings.streakBadgeFormat, data.streakDays),
                accentColor = Color.parseColor("#34D399")
            )
        }

        return bitmap
    }

    private fun drawArtifactContent(
        canvas: Canvas,
        data: TrophyCardData.ArtifactCard,
        theme: TrophyCardTheme,
        accentColor: Int
    ) {
        // Hero Photo / Procedural Relic Frame
        val frameRect = RectF(84f, 162f, CARD_WIDTH - 84f, 670f)
        val panelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = theme.panelColor }
        canvas.drawRoundRect(frameRect, 28f, 28f, panelPaint)

        val photo = data.photoBitmap
        if (photo != null && !photo.isRecycled) {
            canvas.save()
            val clipPath = Path().apply {
                addRoundRect(frameRect, 28f, 28f, Path.Direction.CW)
            }
            canvas.clipPath(clipPath)
            drawCenterCropBitmap(canvas, photo, frameRect)
            // Dark vignette gradient at bottom of photo for legibility
            val scrim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, frameRect.bottom - 180f, 0f, frameRect.bottom,
                    Color.TRANSPARENT, Color.argb(210, 7, 11, 20),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(frameRect, scrim)
            canvas.restore()
        } else {
            // Procedural geometric relic crest emblem
            val cx = frameRect.centerX()
            val cy = frameRect.centerY()
            val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 5f
                color = accentColor
                alpha = 180
            }
            canvas.drawCircle(cx, cy, 150f, ringPaint)
            ringPaint.strokeWidth = 2f
            ringPaint.alpha = 110
            canvas.drawCircle(cx, cy, 190f, ringPaint)

            val diamond = Path().apply {
                moveTo(cx, cy - 110f)
                lineTo(cx + 85f, cy)
                lineTo(cx, cy + 110f)
                lineTo(cx - 85f, cy)
                close()
            }
            val fillDiamond = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accentColor
                alpha = 48
            }
            canvas.drawPath(diamond, fillDiamond)
            canvas.drawPath(diamond, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 4f
                color = accentColor
            })

            val monogramPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 92f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            }
            val initial = data.name.firstOrNull()?.uppercase() ?: "R"
            canvas.drawText(initial, cx, cy + 32f, monogramPaint)
        }

        val frameStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = accentColor
            alpha = 190
        }
        canvas.drawRoundRect(frameRect, 28f, 28f, frameStroke)

        if (!data.proofLabel.isNullOrBlank()) {
            drawPill(
                canvas = canvas,
                rightX = frameRect.right - 22f,
                centerY = frameRect.bottom - 42f,
                text = data.proofLabel.uppercase(Locale.US),
                accentColor = Color.parseColor("#34D399")
            )
        }

        // Artifact Title & Landmark Subtitle
        val titleTop = 716f
        val titleEnd = drawMultilineText(
            canvas = canvas,
            text = data.name,
            x = 84f,
            y = titleTop,
            width = CARD_WIDTH - 168,
            textSize = 54f,
            color = Color.WHITE,
            bold = true,
            maxLines = 2
        )

        val locationText = listOf(data.landmarkName, data.regionName)
            .filter { it.isNotBlank() }
            .joinToString(" • ")
        val locEnd = drawMultilineText(
            canvas = canvas,
            text = locationText,
            x = 84f,
            y = titleEnd + 12f,
            width = CARD_WIDTH - 168,
            textSize = 30f,
            color = accentColor,
            bold = false,
            maxLines = 1
        )

        // Stat Tiles Row
        val statTop = locEnd + 28f
        val tileW = (CARD_WIDTH - 168f - 24f) / 2f
        drawStatBox(
            canvas = canvas,
            rect = RectF(84f, statTop, 84f + tileW, statTop + 116f),
            panelColor = theme.panelColor,
            accentColor = accentColor,
            value = "+${data.resonanceValue}",
            label = "RELIC RESONANCE"
        )
        drawStatBox(
            canvas = canvas,
            rect = RectF(84f + tileW + 24f, statTop, CARD_WIDTH - 84f, statTop + 116f),
            panelColor = theme.panelColor,
            accentColor = theme.secondaryAccent,
            value = data.categoryLabel.take(16),
            label = "ARTIFACT CLASS"
        )

        // Lore Inscription Parchment Panel
        val loreTop = statTop + 144f
        val loreRect = RectF(84f, loreTop, CARD_WIDTH - 84f, CARD_HEIGHT - 192f)
        canvas.drawRoundRect(loreRect, 22f, 22f, panelPaint)
        canvas.drawRoundRect(
            loreRect,
            22f,
            22f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 2f
                color = accentColor
                alpha = 90
            }
        )
        drawMultilineText(
            canvas = canvas,
            text = "\"${data.loreInscription.ifBlank { "Recovered on a real-world SideQuest expedition." }}\"",
            x = loreRect.left + 32f,
            y = loreRect.top + 30f,
            width = (loreRect.width() - 64f).toInt(),
            textSize = 29f,
            color = Color.parseColor("#E2E8F0"),
            bold = false,
            maxLines = 5
        )
    }

    private fun drawExpeditionContent(
        canvas: Canvas,
        data: TrophyCardData.ExpeditionCard,
        theme: TrophyCardTheme,
        accentColor: Int,
        strings: TrophyCardStrings
    ) {
        val panelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = theme.panelColor }

        // Hero Banner Panel
        val bannerRect = RectF(84f, 168f, CARD_WIDTH - 84f, 470f)
        canvas.drawRoundRect(bannerRect, 28f, 28f, panelPaint)
        canvas.drawRoundRect(
            bannerRect,
            28f,
            28f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 3f
                color = accentColor
                alpha = 180
            }
        )

        val personaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.secondaryAccent
            textSize = 28f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(data.styleTitle.uppercase(Locale.US), 120f, 232f, personaPaint)

        val titleEnd = drawMultilineText(
            canvas = canvas,
            text = data.title.ifBlank { strings.fallbackExpeditionTitle },
            x = 120f,
            y = 252f,
            width = CARD_WIDTH - 240,
            textSize = 54f,
            color = Color.WHITE,
            bold = true,
            maxLines = 2
        )

        drawMultilineText(
            canvas = canvas,
            text = data.regionName,
            x = 120f,
            y = titleEnd + 14f,
            width = CARD_WIDTH - 240,
            textSize = 30f,
            color = accentColor,
            bold = false,
            maxLines = 1
        )

        // 3 Hero Stat Boxes: Distance / XP / Waypoints
        val statTop = 508f
        val gap = 20f
        val boxW = (CARD_WIDTH - 168f - gap * 2f) / 3f
        val distText = if (data.distanceMeters >= 1000L) {
            String.format(Locale.US, "%.2f km", data.distanceMeters / 1000.0)
        } else {
            "${data.distanceMeters} m"
        }
        drawStatBox(
            canvas,
            RectF(84f, statTop, 84f + boxW, statTop + 140f),
            theme.panelColor,
            theme.secondaryAccent,
            distText,
            strings.distanceLabel
        )
        drawStatBox(
            canvas,
            RectF(84f + boxW + gap, statTop, 84f + boxW * 2f + gap, statTop + 140f),
            theme.panelColor,
            accentColor,
            "+${data.xpEarned}",
            strings.xpEarnedLabel
        )
        drawStatBox(
            canvas,
            RectF(84f + (boxW + gap) * 2f, statTop, CARD_WIDTH - 84f, statTop + 140f),
            theme.panelColor,
            Color.parseColor("#34D399"),
            "${data.stopsCount}",
            strings.waypointsLabel
        )

        // Waypoints Trail List
        val trailTop = 684f
        val trailRect = RectF(84f, trailTop, CARD_WIDTH - 84f, 976f)
        canvas.drawRoundRect(trailRect, 24f, 24f, panelPaint)
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            letterSpacing = 0.08f
        }
        canvas.drawText(strings.exploredTrailHeader, 118f, trailTop + 48f, headerPaint)

        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#34D399") }
        val stopPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 31f
        }
        val stops = data.stopsSummary.ifEmpty { listOf(data.regionName) }.take(4)
        stops.forEachIndexed { idx, stopName ->
            val y = trailTop + 104f + idx * 52f
            canvas.drawCircle(132f, y - 10f, 9f, dotPaint)
            canvas.drawText(stopName.take(36), 160f, y, stopPaint)
        }

        // Chronicle Summary Box
        val summaryTop = 1006f
        val summaryRect = RectF(84f, summaryTop, CARD_WIDTH - 84f, CARD_HEIGHT - 192f)
        canvas.drawRoundRect(summaryRect, 24f, 24f, panelPaint)
        drawMultilineText(
            canvas = canvas,
            text = data.summary.ifBlank { "Completed a real-world walking expedition in ${data.regionName}." },
            x = summaryRect.left + 32f,
            y = summaryRect.top + 30f,
            width = (summaryRect.width() - 64f).toInt(),
            textSize = 29f,
            color = Color.parseColor("#E2E8F0"),
            bold = false,
            maxLines = 6
        )
    }

    private fun drawMonthlyRecapContent(
        canvas: Canvas,
        data: TrophyCardData.MonthlyRecapCard,
        theme: TrophyCardTheme,
        accentColor: Int,
        strings: TrophyCardStrings
    ) {
        val panelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = theme.panelColor }

        // Hero Banner: Month Title + Top Region Crest
        val heroRect = RectF(84f, 174f, CARD_WIDTH - 84f, 444f)
        canvas.drawRoundRect(heroRect, 28f, 28f, panelPaint)
        canvas.drawRoundRect(
            heroRect,
            28f,
            28f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 3f
                color = accentColor
            }
        )

        val eyebrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.secondaryAccent
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            letterSpacing = 0.1f
        }
        canvas.drawText(strings.monthlyRecapHeader, 122f, 232f, eyebrowPaint)

        drawMultilineText(
            canvas = canvas,
            text = data.monthLabel.uppercase(Locale.getDefault()),
            x = 122f,
            y = 256f,
            width = CARD_WIDTH - 244,
            textSize = 54f,
            color = Color.WHITE,
            bold = true,
            maxLines = 2
        )

        val regionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            textSize = 28f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val traitSuffix = data.dominantTrait?.let { "  •  " + String.format(Locale.US, strings.pathBadgeFormat, it.id) }.orEmpty()
        canvas.drawText(String.format(Locale.US, strings.topSectorFormat, data.topRegion.take(26), traitSuffix), 122f, 412f, regionPaint)

        // 2x2 Monthly Stat Grid
        val gap = 22f
        val boxW = (CARD_WIDTH - 168f - gap) / 2f
        val row1Top = 478f
        val row2Top = 648f
        val boxH = 148f

        drawStatBox(
            canvas = canvas,
            rect = RectF(84f, row1Top, 84f + boxW, row1Top + boxH),
            panelColor = theme.panelColor,
            accentColor = theme.secondaryAccent,
            value = data.distanceFormatted,
            label = strings.distanceWalkedLabel
        )
        drawStatBox(
            canvas = canvas,
            rect = RectF(84f + boxW + gap, row1Top, CARD_WIDTH - 84f, row1Top + boxH),
            panelColor = theme.panelColor,
            accentColor = accentColor,
            value = "+${data.totalXpEarned}",
            label = strings.totalXpEarnedLabel
        )
        drawStatBox(
            canvas = canvas,
            rect = RectF(84f, row2Top, 84f + boxW, row2Top + boxH),
            panelColor = theme.panelColor,
            accentColor = Color.parseColor("#34D399"),
            value = "${data.walksCompleted}",
            label = strings.questsCompletedLabel
        )
        drawStatBox(
            canvas = canvas,
            rect = RectF(84f + boxW + gap, row2Top, CARD_WIDTH - 84f, row2Top + boxH),
            panelColor = theme.panelColor,
            accentColor = Color.parseColor("#F59E0B"),
            value = "${data.stopsCleared} / ${data.uniqueRegions.coerceAtLeast(1)}R",
            label = strings.stopsRegionsLabel
        )

        // Monthly Highlights Panel
        val highlightsTop = 834f
        val highlightsRect = RectF(84f, highlightsTop, CARD_WIDTH - 84f, CARD_HEIGHT - 192f)
        canvas.drawRoundRect(highlightsRect, 26f, 26f, panelPaint)
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            textSize = 27f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            letterSpacing = 0.08f
        }
        canvas.drawText(strings.monthlyHighlightsHeader, 122f, highlightsTop + 54f, headerPaint)

        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = theme.secondaryAccent }
        val itemPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 33f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val items = data.highlights.ifEmpty { listOf("First steps logged in ${data.topRegion}") }.take(3)
        items.forEachIndexed { idx, highlight ->
            val y = highlightsTop + 124f + idx * 78f
            canvas.drawCircle(138f, y - 11f, 10f, dotPaint)
            canvas.drawText(highlight.take(32), 168f, y, itemPaint)
        }
    }

    private fun drawStatBox(
        canvas: Canvas,
        rect: RectF,
        panelColor: Int,
        accentColor: Int,
        value: String,
        label: String
    ) {
        canvas.drawRoundRect(rect, 20f, 20f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = panelColor })
        canvas.drawRoundRect(
            rect,
            20f,
            20f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 2f
                color = accentColor
                alpha = 115
            }
        )
        val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            textSize = 40f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val lblPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#94A3B8")
            textSize = 21f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(value, rect.centerX(), rect.centerY() + 6f, valPaint)
        canvas.drawText(label, rect.centerX(), rect.bottom - 24f, lblPaint)
    }

    private fun drawPill(
        canvas: Canvas,
        rightX: Float,
        centerY: Float,
        text: String,
        accentColor: Int
    ) {
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            letterSpacing = 0.06f
        }
        val w = textPaint.measureText(text) + 46f
        val h = 50f
        val rect = RectF(rightX - w, centerY - h / 2f, rightX, centerY + h / 2f)
        canvas.drawRoundRect(
            rect,
            25f,
            25f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accentColor
                alpha = 38
            }
        )
        canvas.drawRoundRect(
            rect,
            25f,
            25f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 2f
                color = accentColor
            }
        )
        canvas.drawText(text, rect.left + 23f, centerY + 9f, textPaint)
    }

    private fun drawCornerDiamonds(canvas: Canvas, color: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
        val points = listOf(
            50f to 50f,
            (CARD_WIDTH - 50f) to 50f,
            50f to (CARD_HEIGHT - 50f),
            (CARD_WIDTH - 50f) to (CARD_HEIGHT - 50f)
        )
        points.forEach { (x, y) ->
            val p = Path().apply {
                moveTo(x, y - 10f)
                lineTo(x + 10f, y)
                lineTo(x, y + 10f)
                lineTo(x - 10f, y)
                close()
            }
            canvas.drawPath(p, paint)
        }
    }

    private fun drawCenterCropBitmap(canvas: Canvas, bitmap: Bitmap, dest: RectF) {
        val srcW = bitmap.width.toFloat().coerceAtLeast(1f)
        val srcH = bitmap.height.toFloat().coerceAtLeast(1f)
        val dstRatio = dest.width() / dest.height()
        val srcRatio = srcW / srcH
        val srcRect = if (srcRatio > dstRatio) {
            val newW = (srcH * dstRatio).toInt()
            val left = ((bitmap.width - newW) / 2).coerceAtLeast(0)
            Rect(left, 0, left + newW, bitmap.height)
        } else {
            val newH = (srcW / dstRatio).toInt()
            val top = ((bitmap.height - newH) / 2).coerceAtLeast(0)
            Rect(0, top, bitmap.width, top + newH)
        }
        canvas.drawBitmap(bitmap, srcRect, dest, Paint(Paint.FILTER_BITMAP_FLAG))
    }

    private fun drawMultilineText(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        width: Int,
        textSize: Float,
        color: Int,
        bold: Boolean,
        maxLines: Int
    ): Float {
        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            this.textSize = textSize
            this.typeface = Typeface.create(Typeface.DEFAULT, if (bold) Typeface.BOLD else Typeface.NORMAL)
        }
        val layout = StaticLayout.Builder
            .obtain(text, 0, text.length, tp, width.coerceAtLeast(100))
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setMaxLines(maxLines)
            .setEllipsize(android.text.TextUtils.TruncateAt.END)
            .build()
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
        return y + layout.height
    }

    private fun rarityAccentColor(rarity: String, fallback: Int): Int = when (rarity.uppercase(Locale.US)) {
        "LEGENDARY", "MYTHIC" -> Color.parseColor("#F5C451")
        "EPIC" -> Color.parseColor("#38BDF8")
        "RARE" -> Color.parseColor("#34D399")
        else -> fallback
    }

    private fun traitAccentColor(trait: StoryTrait?, fallback: Int): Int = when (trait) {
        StoryTrait.BOLD -> Color.parseColor("#F59E0B")
        StoryTrait.SCHOLARLY -> Color.parseColor("#38BDF8")
        StoryTrait.COVERT -> Color.parseColor("#34D399")
        StoryTrait.MYSTIC -> Color.parseColor("#A78BFA")
        null -> fallback
    }

    fun saveAndShareCard(
        context: Context,
        bitmap: Bitmap,
        fileStem: String,
        shareCaption: String,
        chooserTitle: String
    ): Boolean {
        return try {
            val dir = File(context.cacheDir, "trophy_cards").apply { mkdirs() }
            val safeName = fileStem.lowercase(Locale.US)
                .replace(Regex("[^a-z0-9]+"), "_")
                .trim('_')
                .ifBlank { "sidequest_trophy" }
            val outFile = File(dir, "${safeName}_${System.currentTimeMillis()}.png")
            FileOutputStream(outFile).use { fos ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 95, fos)
            }
            dir.listFiles()
                ?.sortedByDescending { it.lastModified() }
                ?.drop(10)
                ?.forEach { it.delete() }
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, shareCaption)
                clipData = ClipData.newRawUri("", uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(intent, chooserTitle).apply {
                if (context !is Activity) {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }
            context.startActivity(chooser)
            true
        } catch (e: Exception) {
            Log.w(TAG, "Image share failed, falling back to text share", e)
            try {
                val fallback = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, shareCaption)
                }
                val fallbackChooser = Intent.createChooser(fallback, chooserTitle).apply {
                    if (context !is Activity) {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                }
                context.startActivity(fallbackChooser)
            } catch (_: Exception) {
            }
            false
        }
    }
}
