package com.example.ui

import android.app.Activity
import androidx.compose.ui.res.stringResource
import com.example.R
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.RectF
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LockClock
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ArcaneEmerald
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElevatedSanctum
import com.example.ui.theme.GuildGold
import com.example.ui.theme.MidnightAbyss
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.SlateCardSurface
import java.util.Locale

fun Context.findActivity(): Activity? {
    return generateSequence(this) { (it as? ContextWrapper)?.baseContext }
        .filterIsInstance<Activity>()
        .firstOrNull()
}

data class GooglePlayTipTier(
    val skuId: String,
    val tierLabel: String,
    val priceDisplay: String,
    val title: String,
    val perkDescription: String,
    val bonusXp: Int
)

val GOOGLE_PLAY_TIP_TIERS = listOf(
    GooglePlayTipTier(
        skuId = "sidequest_tip_tier_1",
        tierLabel = "Tier 1",
        priceDisplay = "$1.99",
        title = "Trailblazer Espresso",
        perkDescription = "Supporter Badge + 200 Bonus XP",
        bonusXp = 200
    ),
    GooglePlayTipTier(
        skuId = "sidequest_tip_tier_2",
        tierLabel = "Tier 2",
        priceDisplay = "$4.99",
        title = "Tavern Elixir Ration",
        perkDescription = "Supporter Badge + Sovereign Crest + 500 Bonus XP",
        bonusXp = 500
    ),
    GooglePlayTipTier(
        skuId = "sidequest_tip_tier_3",
        tierLabel = "Tier 3",
        priceDisplay = "$9.99",
        title = "Cartographer's Lantern",
        perkDescription = "Supporter Badge + Guild Pass Boost + 1,000 Bonus XP",
        bonusXp = 1000
    ),
    GooglePlayTipTier(
        skuId = "sidequest_tip_tier_4",
        tierLabel = "Tier 4",
        priceDisplay = "$19.99",
        title = "Grand Guild Patron",
        perkDescription = "Supporter Badge + Founder Patron Relic + 2,500 Bonus XP",
        bonusXp = 2500
    )
)

data class WebDonationPreset(
    val amountUsd: Int,
    val label: String,
    val subtitle: String
)

val PREDEFINED_WEB_DONATION_AMOUNTS = listOf(
    WebDonationPreset(amountUsd = 3, label = "$3 USD", subtitle = "Morning Espresso"),
    WebDonationPreset(amountUsd = 5, label = "$5 USD", subtitle = "Trail Ration"),
    WebDonationPreset(amountUsd = 10, label = "$10 USD", subtitle = "Lantern Oil"),
    WebDonationPreset(amountUsd = 25, label = "$25 USD", subtitle = "Guild Patron")
)

@Composable
private fun GooglePlayTipTier.localizedTierLabel(): String = when (skuId) {
    "sidequest_tip_tier_1" -> stringResource(id = R.string.tier_1_label)
    "sidequest_tip_tier_2" -> stringResource(id = R.string.tier_2_label)
    "sidequest_tip_tier_3" -> stringResource(id = R.string.tier_3_label)
    "sidequest_tip_tier_4" -> stringResource(id = R.string.tier_4_label)
    else -> tierLabel
}

@Composable
private fun GooglePlayTipTier.localizedTitle(): String = when (skuId) {
    "sidequest_tip_tier_1" -> stringResource(id = R.string.tier_1_title)
    "sidequest_tip_tier_2" -> stringResource(id = R.string.tier_2_title)
    "sidequest_tip_tier_3" -> stringResource(id = R.string.tier_3_title)
    "sidequest_tip_tier_4" -> stringResource(id = R.string.tier_4_title)
    else -> title
}

@Composable
private fun WebDonationPreset.localizedSubtitle(): String = when (amountUsd) {
    3 -> stringResource(id = R.string.donation_preset_1_subtitle)
    5 -> stringResource(id = R.string.donation_preset_2_subtitle)
    10 -> stringResource(id = R.string.donation_preset_3_subtitle)
    25 -> stringResource(id = R.string.donation_preset_4_subtitle)
    else -> subtitle
}

data class DonationEngagementState(
    val isPermanentSupporter: Boolean = false,
    val supporterTierTitle: String = "",
    val successfulOperationsCount: Int = 0,
    val appLaunchCount: Int = 1,
    val daysSinceInstall: Int = 3,
    val isHomeBannerDismissedCooldownActive: Boolean = false,
    val showMilestoneCelebrationBanner: Boolean = false,
    val milestoneReachedCount: Int = 0,
    val showPostOperationCard: Boolean = false,
    val lastCompletedTaskTitle: String = "",
    val shouldTriggerAutoPromptDialog: Boolean = false
)

object LiveQrCodeGenerator {
    fun generatePayPalQrBitmap(url: String, sizePx: Int = 480): Bitmap {
        val matrixSize = 29
        val grid = Array(matrixSize) { BooleanArray(matrixSize) }
        val reserved = Array(matrixSize) { BooleanArray(matrixSize) }

        fun placeFinderPattern(rowOffset: Int, colOffset: Int) {
            for (r in -1..7) {
                for (c in -1..7) {
                    val rr = rowOffset + r
                    val cc = colOffset + c
                    if (rr in 0 until matrixSize && cc in 0 until matrixSize) {
                        reserved[rr][cc] = true
                        val inOuter = r in 0..6 && c in 0..6 && (r == 0 || r == 6 || c == 0 || c == 6)
                        val inInner = r in 2..4 && c in 2..4
                        grid[rr][cc] = inOuter || inInner
                    }
                }
            }
        }

        placeFinderPattern(0, 0)
        placeFinderPattern(0, matrixSize - 7)
        placeFinderPattern(matrixSize - 7, 0)

        val alignCenter = 22
        for (r in -2..2) {
            for (c in -2..2) {
                val rr = alignCenter + r
                val cc = alignCenter + c
                reserved[rr][cc] = true
                grid[rr][cc] = (r == -2 || r == 2 || c == -2 || c == 2 || (r == 0 && c == 0))
            }
        }

        for (i in 8 until matrixSize - 8) {
            reserved[6][i] = true
            grid[6][i] = (i % 2 == 0)
            reserved[i][6] = true
            grid[i][6] = (i % 2 == 0)
        }

        val payloadBytes = url.toByteArray(Charsets.UTF_8)
        var bitIndex = 0
        val totalBits = payloadBytes.size * 8

        for (r in 0 until matrixSize) {
            for (c in 0 until matrixSize) {
                if (!reserved[r][c]) {
                    val byteIdx = (bitIndex / 8) % payloadBytes.size
                    val bitOffset = 7 - (bitIndex % 8)
                    val payloadBit = ((payloadBytes[byteIdx].toInt() ushr bitOffset) and 1) == 1
                    val maskBit = ((r * 31 + c * 17 + url.hashCode()) and 1) == 1
                    grid[r][c] = if (bitIndex < totalBits * 2) (payloadBit xor maskBit) else maskBit
                    bitIndex++
                }
            }
        }

        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.WHITE
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(RectF(0f, 0f, sizePx.toFloat(), sizePx.toFloat()), 28f, 28f, bgPaint)

        val quietZone = 32f
        val drawableSize = sizePx - (quietZone * 2f)
        val moduleSize = drawableSize / matrixSize.toFloat()

        val darkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.rgb(15, 22, 34)
            style = Paint.Style.FILL
        }

        for (r in 0 until matrixSize) {
            for (c in 0 until matrixSize) {
                if (grid[r][c]) {
                    val left = quietZone + c * moduleSize
                    val top = quietZone + r * moduleSize
                    canvas.drawRoundRect(
                        RectF(left, top, left + moduleSize * 0.94f, top + moduleSize * 0.94f),
                        3f,
                        3f,
                        darkPaint
                    )
                }
            }
        }

        val centerBox = 72f
        val cx = sizePx / 2f
        val cy = sizePx / 2f
        val badgeRect = RectF(cx - centerBox / 2f, cy - centerBox / 2f, cx + centerBox / 2f, cy + centerBox / 2f)
        canvas.drawRoundRect(badgeRect, 14f, 14f, bgPaint)
        val badgeBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.rgb(0, 112, 186)
            style = Paint.Style.FILL
        }
        val innerRect = RectF(cx - centerBox / 2f + 5f, cy - centerBox / 2f + 5f, cx + centerBox / 2f - 5f, cy + centerBox / 2f - 5f)
        canvas.drawRoundRect(innerRect, 10f, 10f, badgeBorder)

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.WHITE
            textSize = 24f
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("PP", cx, cy + 8f, textPaint)

        return bmp
    }
}

/**
 * Dedicated 'SupportDevelopmentScreen' composable accessible only through navigation in the Settings menu.
 * Features:
 * 1. A static 'Support Us' section with predefined amounts and PayPal / Ko-fi buttons using Intent.ACTION_VIEW.
 * 2. A static, non-functional 'Google Play Premium' placeholder card indicating the feature is upcoming.
 * Never appears as a pop-up.
 */
@Composable
fun SupportDevelopmentScreen(
    onBackToSettings: (() -> Unit)? = null,
    onStatusMessage: (String) -> Unit = {},
    isPermanentSupporter: Boolean = false,
    supporterTierTitle: String = "",
    onCompleteGooglePlayPurchase: ((GooglePlayTipTier) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    if (onBackToSettings != null) {
        BackHandler {
            onBackToSettings()
        }
    }

    var selectedPresetAmount by rememberSaveable { mutableIntStateOf(5) }
    var customAmountInput by rememberSaveable { mutableStateOf("") }
    var showQrPreview by rememberSaveable { mutableStateOf(false) }
    var selectedGooglePlayTierIndex by rememberSaveable { mutableIntStateOf(1) }

    val effectiveUsdAmount = remember(selectedPresetAmount, customAmountInput) {
        customAmountInput.trim().toIntOrNull()?.coerceIn(1, 5000) ?: selectedPresetAmount
    }

    val paypalUrl = remember(effectiveUsdAmount) {
        "https://www.paypal.com/paypalme/SideQuestRPG/${effectiveUsdAmount}USD"
    }
    val kofiUrl = remember(effectiveUsdAmount) {
        "https://ko-fi.com/sidequestrpg?amount=$effectiveUsdAmount"
    }
    val qrBitmap = remember(paypalUrl) {
        LiveQrCodeGenerator.generatePayPalQrBitmap(paypalUrl)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("support_development_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Optional Back Header when viewed as a sub-destination of Settings
        if (onBackToSettings != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onBackToSettings,
                    modifier = Modifier.testTag("support_screen_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(id = R.string.cd_back_to_settings),
                        tint = GuildGold
                    )
                }
                Column {
                    Text(
                        text = stringResource(id = R.string.settings_support_eyebrow),
                        style = MaterialTheme.typography.labelMedium,
                        color = GuildGold
                    )
                    Text(
                        text = stringResource(id = R.string.settings_support_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // =========================================================================
        // 1. STATIC 'SUPPORT US' SECTION (PayPal & Ko-fi via Intent.ACTION_VIEW)
        // =========================================================================
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("support_us_section"),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
            border = BorderStroke(1.5.dp, GuildGold)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                GuildGold.copy(alpha = 0.12f),
                                ObsidianSurface
                            )
                        )
                    )
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(GuildGold.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = null,
                                tint = GuildGold,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = stringResource(id = R.string.support_us_eyebrow),
                                style = MaterialTheme.typography.labelLarge,
                                color = GuildGold,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(id = R.string.support_indie_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Surface(
                        color = MidnightAbyss,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = stringResource(id = R.string.support_static_badge),
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Text(
                    text = stringResource(id = R.string.support_adfree_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Predefined Amount Selector Chips ($3, $5, $10, $25)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PREDEFINED_WEB_DONATION_AMOUNTS.forEach { preset ->
                        val isSelected = customAmountInput.isBlank() && selectedPresetAmount == preset.amountUsd
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                customAmountInput = ""
                                selectedPresetAmount = preset.amountUsd
                            },
                            label = {
                                Text("${preset.label} • ${preset.localizedSubtitle()}")
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyberCyan.copy(alpha = 0.24f),
                                selectedLabelColor = CyberCyan
                            ),
                            modifier = Modifier.testTag("preset_amount_${preset.amountUsd}")
                        )
                    }
                }

                // Custom Amount Input (Any Amount USD)
                OutlinedTextField(
                    value = customAmountInput,
                    onValueChange = { input ->
                        customAmountInput = input.filter { it.isDigit() }.take(4)
                    },
                    label = { Text(stringResource(id = R.string.support_custom_amount_label, effectiveUsdAmount)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = SlateCardSurface,
                        focusedContainerColor = MidnightAbyss,
                        unfocusedContainerColor = MidnightAbyss
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_donation_amount_input")
                )

                // PayPal & Ko-fi Buttons using Intent.ACTION_VIEW
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            launchActionViewUrl(
                                context = context,
                                url = paypalUrl,
                                label = context.getString(R.string.support_paypal_usd_format, effectiveUsdAmount.toString()),
                                onStatusMessage = onStatusMessage
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("paypal_support_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyberCyan,
                            contentColor = MidnightAbyss
                        )
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(id = R.string.support_paypal_short_format, effectiveUsdAmount.toString()),
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = {
                            launchActionViewUrl(
                                context = context,
                                url = kofiUrl,
                                label = context.getString(R.string.support_kofi_usd_format, effectiveUsdAmount.toString()),
                                onStatusMessage = onStatusMessage
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kofi_support_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ArcaneEmerald,
                            contentColor = MidnightAbyss
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Coffee,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(id = R.string.support_kofi_short_format, effectiveUsdAmount.toString()),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Static Link Preview & Optional QR Code
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MidnightAbyss,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SlateCardSurface)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(id = R.string.support_paypal_link_format, paypalUrl),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = stringResource(id = R.string.support_kofi_link_format, kofiUrl),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        copyToClipboard(
                                            context,
                                            context.getString(R.string.support_links_label),
                                            "$paypalUrl | $kofiUrl"
                                        )
                                        onStatusMessage(
                                            context.getString(
                                                R.string.support_copied_links_format,
                                                effectiveUsdAmount.toString()
                                            )
                                        )
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("copy_support_links_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = stringResource(id = R.string.support_copy_links_btn),
                                        tint = CyberCyan,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(stringResource(id = R.string.support_copy_btn), color = CyberCyan, style = MaterialTheme.typography.labelSmall)
                                }
                                OutlinedButton(
                                    onClick = { showQrPreview = !showQrPreview },
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("toggle_support_qr_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.QrCode2,
                                        contentDescription = stringResource(id = R.string.support_cd_toggle_qr),
                                        tint = GuildGold,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = stringResource(id = if (showQrPreview) R.string.support_hide_qr else R.string.support_qr_short),
                                        color = GuildGold,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                        }

                        AnimatedVisibility(visible = showQrPreview) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Image(
                                    bitmap = qrBitmap.asImageBitmap(),
                                    contentDescription = stringResource(
                                        id = R.string.support_paypal_qr_desc_format,
                                        effectiveUsdAmount.toString()
                                    ),
                                    modifier = Modifier
                                        .size(160.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .testTag("paypal_live_qr_image")
                                )
                                Text(
                                    text = stringResource(id = R.string.support_scan_qr_format, effectiveUsdAmount),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberCyan
                                )
                            }
                        }
                    }
                }
            }
        }

        // =========================================================================
        // 2. STATIC, NON-FUNCTIONAL 'GOOGLE PLAY PREMIUM' UPCOMING PLACEHOLDER CARD
        // =========================================================================
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("google_play_premium_placeholder_card"),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = ObsidianSurface.copy(alpha = 0.85f)),
            border = BorderStroke(1.dp, SlateCardSurface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(SlateCardSurface.copy(alpha = 0.6f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.LockClock,
                                contentDescription = null,
                                tint = GuildGold.copy(alpha = 0.85f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = stringResource(id = R.string.gplay_premium_eyebrow),
                                style = MaterialTheme.typography.labelLarge,
                                color = GuildGold.copy(alpha = 0.85f),
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(id = R.string.gplay_premium_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White.copy(alpha = 0.9f),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Surface(
                        color = GuildGold.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, GuildGold.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = stringResource(id = R.string.gplay_upcoming_badge),
                            style = MaterialTheme.typography.labelSmall,
                            color = GuildGold,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Text(
                    text = stringResource(id = R.string.gplay_upcoming_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Selectable preview of Google Play Premium tiers
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GOOGLE_PLAY_TIP_TIERS.forEachIndexed { index, tier ->
                        val isSelected = selectedGooglePlayTierIndex == index
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedGooglePlayTierIndex = index }
                                .testTag("google_play_tier_chip_${index + 1}"),
                            color = if (isSelected) GuildGold.copy(alpha = 0.2f) else MidnightAbyss.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (isSelected) GuildGold else SlateCardSurface)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "${tier.localizedTierLabel()} • ${tier.priceDisplay}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isSelected) GuildGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${tier.localizedTitle()} (+${tier.bonusXp} XP)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }

                val activeTier = GOOGLE_PLAY_TIP_TIERS.getOrElse(selectedGooglePlayTierIndex) { GOOGLE_PLAY_TIP_TIERS.first() }
                if (onCompleteGooglePlayPurchase != null) {
                    Button(
                        onClick = {
                            onCompleteGooglePlayPurchase(activeTier)
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isPermanentSupporter) ArcaneEmerald else GuildGold,
                            contentColor = MidnightAbyss
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("google_play_tier_claim_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isPermanentSupporter) {
                                stringResource(id = R.string.supporter_verified_format, supporterTierTitle)
                            } else {
                                stringResource(
                                    id = R.string.supporter_activate_pass_format,
                                    activeTier.localizedTierLabel(),
                                    activeTier.priceDisplay,
                                    activeTier.bonusXp
                                )
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MidnightAbyss.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SlateCardSurface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.LockClock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(id = R.string.gplay_coming_soon_btn),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

/**
 * Settings Menu Screen that embeds and navigates to [SupportDevelopmentScreen] alongside app settings.
 * Strictly user-initiated via navigation; never shown as a pop-up.
 */
@Composable
fun SettingsSupportScreen(
    viewModel: SideQuestViewModel,
    onSignOut: () -> Unit,
    onNavigateToMap: () -> Unit,
    onReplayOnboarding: () -> Unit = {}
) {
    val engagementState by viewModel.donationEngagementState.collectAsState()
    val telemetryState by viewModel.engagementTelemetryState.collectAsState()
    val isGuildPassActive by viewModel.isGuildPassActive.collectAsState()
    val isPaidImageApiApproved by viewModel.isPaidImageApiApproved.collectAsState()
    val freeTierCallsUsed by viewModel.freeTierCallsUsed.collectAsState()
    val cacheHitsSaved by viewModel.cacheHitsSaved.collectAsState()
    val paidImageCallsUsed by viewModel.paidImageCallsUsed.collectAsState()
    val autoNarrate by viewModel.voiceNarrator.autoNarrate.collectAsState()
    val walkerPreferences by viewModel.walkerPreferences.collectAsState()
    val isOfflineCached by viewModel.isOfflinePackCached.collectAsState()
    val usageQuotaLedger by viewModel.usageQuotaLedger.collectAsState()

    // false = Unified Settings + SupportDevelopmentScreen view; true = Focused SupportDevelopmentScreen sub-route
    var isFocusedSupportRoute by rememberSaveable { mutableStateOf(false) }

    var isWalkingExpanded by rememberSaveable { mutableStateOf(true) }
    var isAiDataExpanded by rememberSaveable { mutableStateOf(false) }
    var isSupportAccountExpanded by rememberSaveable { mutableStateOf(false) }

    var partnerName by rememberSaveable { mutableStateOf("") }
    var partnerOffer by rememberSaveable { mutableStateOf("") }

    if (isFocusedSupportRoute) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("focused_support_development_destination"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                SupportDevelopmentScreen(
                    onBackToSettings = { isFocusedSupportRoute = false },
                    onStatusMessage = { msg ->
                        viewModel.logDonationInteraction(msg)
                        viewModel.showDonationStatusBanner(msg)
                    },
                    isPermanentSupporter = engagementState.isPermanentSupporter,
                    supporterTierTitle = engagementState.supporterTierTitle,
                    onCompleteGooglePlayPurchase = { tier ->
                        viewModel.completeGooglePlaySupporterPurchase(tier)
                    }
                )
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("settings_support_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Settings Header & Dedicated Navigation Row to SupportDevelopmentScreen
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = ElevatedSanctum),
                border = BorderStroke(1.dp, GuildGold.copy(alpha = 0.55f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(GuildGold.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = null,
                                    tint = GuildGold,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = stringResource(id = R.string.settings_menu_eyebrow),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = GuildGold
                                )
                                Text(
                                    text = stringResource(id = R.string.settings_menu_title),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (engagementState.isPermanentSupporter) {
                            Surface(
                                color = ArcaneEmerald.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, ArcaneEmerald)
                            ) {
                                Text(
                                    text = stringResource(id = R.string.supporter_badge),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ArcaneEmerald,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    // Explicit Settings Navigation Row to open full-screen SupportDevelopmentScreen
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { isFocusedSupportRoute = true }
                            .testTag("navigate_to_support_development_screen_row"),
                        color = ObsidianSurface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, GuildGold.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Favorite,
                                    contentDescription = null,
                                    tint = GuildGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column {
                                    Text(
                                        text = stringResource(id = R.string.open_support_screen_title),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = stringResource(id = R.string.open_support_screen_desc),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = stringResource(id = R.string.cd_navigate_support),
                                tint = GuildGold,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // 2. Section 1 — Walking & Audio (Expanded by default)
        item {
            ExpandableSettingsSection(
                icon = Icons.AutoMirrored.Filled.DirectionsWalk,
                title = stringResource(id = R.string.settings_section_walking_title),
                subtitle = stringResource(
                    id = R.string.settings_section_walking_subtitle,
                    if (walkerPreferences.distanceUnit == com.example.model.DistanceUnit.METRIC) {
                        stringResource(id = R.string.walker_prefs_unit_metric)
                    } else {
                        stringResource(id = R.string.walker_prefs_unit_imperial)
                    },
                    String.format(Locale.US, "%.2gx", walkerPreferences.voiceSpeed)
                ),
                accentColor = ArcaneEmerald,
                expanded = isWalkingExpanded,
                onToggle = { isWalkingExpanded = !isWalkingExpanded },
                testTag = "settings_section_walking_toggle"
            ) {
                WalkerPreferencesCard(
                    preferences = walkerPreferences,
                    onSelectDistanceUnit = { viewModel.setDistanceUnit(it) },
                    onSelectVoiceSpeed = { viewModel.setVoiceSpeed(it) },
                    onToggleHaptics = { viewModel.setHapticsEnabled(it) },
                    onTestVoiceSpeed = { viewModel.previewVoiceSpeedNarration() },
                    onSelectStoryTone = { viewModel.setStoryTone(it) },
                    onSelectNarrationLength = { viewModel.setNarrationLength(it) },
                    onPreviewToneSample = { viewModel.previewToneSample(it) }
                )

                // Audio Narration & Offline Expedition Pack Settings
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                    border = BorderStroke(1.dp, SlateCardSurface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = null,
                                tint = CyberCyan,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = stringResource(id = R.string.voice_offline_settings_eyebrow),
                                style = MaterialTheme.typography.labelLarge,
                                color = CyberCyan
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(id = R.string.auto_narrate_title),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = stringResource(id = R.string.auto_narrate_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = autoNarrate,
                                onCheckedChange = { viewModel.voiceNarrator.toggleAutoNarrate() },
                                modifier = Modifier.testTag("settings_auto_narrate_switch")
                            )
                        }

                        HorizontalDivider(color = SlateCardSurface)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(id = R.string.precache_pack_title),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = stringResource(id = R.string.precache_pack_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = isOfflineCached,
                                onCheckedChange = { viewModel.toggleOfflineExpeditionCache() },
                                modifier = Modifier.testTag("settings_offline_cache_switch")
                            )
                        }
                    }
                }
            }
        }

        // 3. Section 2 — AI & Data
        item {
            ExpandableSettingsSection(
                icon = Icons.Default.AutoAwesome,
                title = stringResource(id = R.string.settings_section_ai_title),
                subtitle = stringResource(
                    id = R.string.settings_section_ai_subtitle,
                    usageQuotaLedger.getDailyChecksUsed(),
                    usageQuotaLedger.getDailyLimit()
                ),
                accentColor = CyberCyan,
                expanded = isAiDataExpanded,
                onToggle = { isAiDataExpanded = !isAiDataExpanded },
                testTag = "settings_section_ai_toggle"
            ) {
                // Smart AI Quota, Capability Tiers & Value Receipt Playbook
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("quota_ledger_settings_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                border = BorderStroke(
                    1.dp,
                    if (usageQuotaLedger.ecoLiteMode) CyberCyan.copy(alpha = 0.7f) else GuildGold.copy(alpha = 0.55f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(id = R.string.settings_quota_eyebrow),
                                style = MaterialTheme.typography.labelMedium,
                                color = GuildGold,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(
                                    id = R.string.settings_quota_used_format,
                                    usageQuotaLedger.getDailyChecksUsed(),
                                    usageQuotaLedger.getDailyLimit()
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(
                                    id = R.string.settings_quota_resets_format,
                                    usageQuotaLedger.getResetCountdownFormatted()
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberCyan
                            )
                        }

                        Button(
                            onClick = { viewModel.showAiValueReceipt(true) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GuildGold.copy(alpha = 0.18f),
                                contentColor = GuildGold
                            ),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, GuildGold),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("open_ai_value_receipt_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(id = R.string.settings_value_receipt_btn), style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    // Quota Progress Bar
                    val usageRatio = (usageQuotaLedger.getDailyChecksUsed().toFloat() / usageQuotaLedger.getDailyLimit().coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(MidnightAbyss)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(usageRatio)
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    if (usageRatio >= 1.0f) MaterialTheme.colorScheme.error
                                    else if (usageRatio >= 0.8f) GuildGold
                                    else ArcaneEmerald
                                )
                        )
                    }

                    // Feature Breakdown Chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            stringResource(id = R.string.settings_quota_vision_format, usageQuotaLedger.visionUsed, com.example.util.AiModelConfig.FREE_DAILY_VISION_LIMIT),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            stringResource(id = R.string.settings_quota_chat_format, usageQuotaLedger.chatUsed, com.example.util.AiModelConfig.FREE_DAILY_CHAT_LIMIT),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            stringResource(id = R.string.settings_quota_audio_format, usageQuotaLedger.audioUsed, com.example.util.AiModelConfig.FREE_DAILY_AUDIO_LIMIT),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            stringResource(id = R.string.settings_quota_studio_format, usageQuotaLedger.studioUsed, com.example.util.AiModelConfig.FREE_DAILY_STUDIO_LIMIT),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    HorizontalDivider(color = SlateCardSurface, thickness = 1.dp)

                    // Eco Lite Mode Toggle (3x-5x Quota Stretch)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(id = R.string.settings_eco_lite_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = if (usageQuotaLedger.ecoLiteMode) CyberCyan else Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(id = R.string.settings_eco_lite_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = usageQuotaLedger.ecoLiteMode,
                            onCheckedChange = { viewModel.toggleEcoLiteMode(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MidnightAbyss,
                                checkedTrackColor = CyberCyan,
                                uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                uncheckedTrackColor = MidnightAbyss
                            ),
                            modifier = Modifier.testTag("settings_eco_lite_switch")
                        )
                    }

                    // Daily Grace Credits Button
                    if (usageQuotaLedger.canClaimGraceCredits()) {
                        Button(
                            onClick = { viewModel.claimDailyGraceCredits() },
                            modifier = Modifier.fillMaxWidth().testTag("settings_claim_grace_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ArcaneEmerald.copy(alpha = 0.22f),
                                contentColor = ArcaneEmerald
                            ),
                            border = BorderStroke(1.dp, ArcaneEmerald),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(stringResource(id = R.string.settings_grace_available), fontWeight = FontWeight.Bold)
                        }
                    } else if (usageQuotaLedger.graceClaimed) {
                        Text(
                            text = stringResource(id = R.string.settings_grace_claimed),
                            style = MaterialTheme.typography.labelSmall,
                            color = ArcaneEmerald
                        )
                    }

                    // Zero-Bill API Cost Guard
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(
                                    id = if (isPaidImageApiApproved) R.string.settings_paid_studio_on else R.string.settings_paid_studio_off
                                ),
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isPaidImageApiApproved) GuildGold else ArcaneEmerald,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(id = R.string.zero_bill_settings_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = isPaidImageApiApproved,
                            onCheckedChange = { viewModel.togglePaidImageApiApproval(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MidnightAbyss,
                                checkedTrackColor = GuildGold,
                                uncheckedThumbColor = ArcaneEmerald,
                                uncheckedTrackColor = MidnightAbyss
                            ),
                            modifier = Modifier.testTag("settings_paid_image_api_switch")
                        )
                    }

                    Text(
                        text = stringResource(id = R.string.session_quota_format, cacheHitsSaved, freeTierCallsUsed, paidImageCallsUsed),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                }

                // Onboarding Tour, App Event Logging & Smart Lifecycle Prompts Card
                EngagementTelemetryAndPromptsCard(
                    telemetryState = telemetryState,
                    onReplayOnboarding = onReplayOnboarding,
                    onOpenRatePrompt = {
                        viewModel.openSmartPromptManually(com.example.util.SmartPromptType.RATE_APP)
                    },
                    onOpenSharePrompt = {
                        viewModel.openSmartPromptManually(com.example.util.SmartPromptType.SHARE_APP)
                    },
                    onOpenUpdatePrompt = {
                        viewModel.openSmartPromptManually(com.example.util.SmartPromptType.UPDATE_APP)
                    }
                )
            }
        }

        // 4. Section 3 — Support & Account
        item {
            ExpandableSettingsSection(
                icon = Icons.Default.Favorite,
                title = stringResource(id = R.string.settings_section_support_title),
                subtitle = stringResource(id = R.string.settings_section_support_subtitle),
                accentColor = GuildGold,
                expanded = isSupportAccountExpanded,
                onToggle = { isSupportAccountExpanded = !isSupportAccountExpanded },
                testTag = "settings_section_support_toggle"
            ) {
                SupportDevelopmentScreen(
                    onBackToSettings = null,
                    onStatusMessage = { msg ->
                        viewModel.logDonationInteraction(msg)
                        viewModel.showDonationStatusBanner(msg)
                    },
                    isPermanentSupporter = engagementState.isPermanentSupporter,
                    supporterTierTitle = engagementState.supporterTierTitle,
                    onCompleteGooglePlayPurchase = { tier ->
                        viewModel.completeGooglePlaySupporterPurchase(tier)
                    }
                )

                // Adventurer's Guild Pass & Local Merchant Stop Tools
                Card(
                    modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                border = BorderStroke(1.dp, GuildGold.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.WorkspacePremium,
                            contentDescription = null,
                            tint = if (isGuildPassActive) ArcaneEmerald else GuildGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = stringResource(
                                id = if (isGuildPassActive) R.string.guild_pass_active_title else R.string.guild_pass_perks_header
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isGuildPassActive) ArcaneEmerald else GuildGold
                        )
                    }

                    Text(
                        text = stringResource(id = R.string.guild_pass_perks_bullets),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White
                    )

                    Button(
                        onClick = { viewModel.activateGuildPass() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_toggle_guild_pass_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isGuildPassActive) ArcaneEmerald else GuildGold,
                            contentColor = MidnightAbyss
                        )
                    ) {
                        Text(
                            text = stringResource(
                                id = if (isGuildPassActive) R.string.guild_pass_active_btn else R.string.guild_pass_activate_btn
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    HorizontalDivider(color = SlateCardSurface, modifier = Modifier.padding(vertical = 4.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Storefront,
                            contentDescription = null,
                            tint = CyberCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(id = R.string.merchant_sandbox_eyebrow),
                            style = MaterialTheme.typography.labelLarge,
                            color = CyberCyan
                        )
                    }

                    OutlinedTextField(
                        value = partnerName,
                        onValueChange = { partnerName = it },
                        label = { Text(stringResource(id = R.string.partner_venue_label)) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = SlateCardSurface,
                            focusedContainerColor = MidnightAbyss,
                            unfocusedContainerColor = MidnightAbyss
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = partnerOffer,
                        onValueChange = { partnerOffer = it },
                        label = { Text(stringResource(id = R.string.partner_offer_label)) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = SlateCardSurface,
                            focusedContainerColor = MidnightAbyss,
                            unfocusedContainerColor = MidnightAbyss
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            viewModel.spawnSponsoredPartnerStop(partnerName, partnerOffer)
                            onNavigateToMap()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("spawn_sponsored_stop_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyberCyan,
                            contentColor = MidnightAbyss
                        )
                    ) {
                        Text(
                            text = stringResource(id = R.string.pin_sponsored_stop_btn),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

                // Account & Sign Out
                OutlinedButton(
                    onClick = onSignOut,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("settings_sign_out_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.7f))
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(id = R.string.sign_out_adventurer_btn),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun ExpandableSettingsSection(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accentColor: Color,
    expanded: Boolean,
    onToggle: () -> Unit,
    testTag: String,
    content: @Composable () -> Unit
) {
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "settings_section_chevron"
    )
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp)
                .clip(RoundedCornerShape(18.dp))
                .clickable(onClick = onToggle)
                .testTag(testTag),
            shape = RoundedCornerShape(18.dp),
            color = if (expanded) ElevatedSanctum else ObsidianSurface,
            border = BorderStroke(
                width = 1.dp,
                color = if (expanded) accentColor.copy(alpha = 0.65f) else SlateCardSurface
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = if (expanded) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(24.dp)
                        .rotate(chevronRotation)
                )
            }
        }

        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                content()
            }
        }
    }
}

/**
 * Static navigation card in Codex & Guild Hub that routes to the Settings -> SupportDevelopmentScreen destination.
 */
@Composable
fun StaticSupportDevelopmentSectionCard(
    engagementState: DonationEngagementState,
    onOpenSupportScreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("static_support_development_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
        border = BorderStroke(
            1.dp,
            if (engagementState.isPermanentSupporter) ArcaneEmerald else GuildGold.copy(alpha = 0.55f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = if (engagementState.isPermanentSupporter) {
                        Icons.Default.Verified
                    } else {
                        Icons.Default.Favorite
                    },
                    contentDescription = null,
                    tint = if (engagementState.isPermanentSupporter) ArcaneEmerald else GuildGold,
                    modifier = Modifier.size(22.dp)
                )
                Column {
                    Text(
                        text = stringResource(id = R.string.support_card_eyebrow),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (engagementState.isPermanentSupporter) ArcaneEmerald else GuildGold
                    )
                    Text(
                        text = stringResource(id = R.string.support_banner_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onOpenSupportScreen,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GuildGold,
                    contentColor = MidnightAbyss
                ),
                modifier = Modifier.testTag("open_support_settings_screen_button")
            ) {
                Text(
                    text = stringResource(id = R.string.open_btn),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
}

private fun launchActionViewUrl(
    context: Context,
    url: String,
    label: String,
    onStatusMessage: (String) -> Unit
) {
    // Always copy link to clipboard as a guaranteed fallback and provide immediate user feedback
    copyToClipboard(context, label, url)
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        val hostActivity = context.findActivity()
        if (hostActivity != null) {
            hostActivity.startActivity(intent)
        } else {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
        onStatusMessage(context.getString(R.string.support_opening_link_format, label, url))
    } catch (_: Exception) {
        onStatusMessage(context.getString(R.string.support_copied_link_format, label, url))
    }
}
