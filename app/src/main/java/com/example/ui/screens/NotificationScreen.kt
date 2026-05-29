package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.NotificationDraft
import com.example.ui.theme.*
import com.example.ui.viewmodel.JewelleryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationScreen(viewModel: JewelleryViewModel) {
    val context = LocalContext.current
    val clipboardManager = remember { context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager }

    val input by viewModel.notificationInput.collectAsState()
    val isGenerating by viewModel.isGeneratingNotifications.collectAsState()
    val activeDraft by viewModel.activeNotificationDraft.collectAsState()
    val error by viewModel.notificationError.collectAsState()
    val history by viewModel.savedNotificationDrafts.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- Header Banner ---
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DeepSlateSurface),
                border = BorderStroke(1.dp, BorderGoldGlow),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "WORKFLOW 3: BROADCAST DECK",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldHeritage,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "VIP Engagement Engine",
                        style = MaterialTheme.typography.displayMedium,
                        color = BoneWhite
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Compose highly engaging alerts and digital banners under 120 characters designed to drive immediate conversions for your jewelry store.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarmSandGray
                    )
                }
            }
        }

        // --- Core Input Field ---
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateCardVariant),
                border = BorderStroke(1.dp, BorderGoldGlow),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Notification Topic or Pricing Drop:",
                        style = MaterialTheme.typography.titleMedium,
                        color = GoldChampagne
                    )

                    OutlinedTextField(
                        value = input,
                        onValueChange = { viewModel.onNotificationInputChanged(it) },
                        placeholder = { Text("e.g. Gold prices dropped by ₹120; push the 10-month savings scheme...", color = WarmSandGray) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("notifications_prompt_input")
                            .minimumInteractiveComponentSize(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldHeritage,
                            unfocusedBorderColor = BorderGoldGlow,
                            focusedTextColor = BoneWhite,
                            unfocusedTextColor = BoneWhite,
                            focusedContainerColor = CharcoalNight,
                            unfocusedContainerColor = CharcoalNight
                        ),
                        maxLines = 3
                    )

                    Button(
                        onClick = { viewModel.generateNotificationDraft() },
                        enabled = input.isNotBlank() && !isGenerating,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("generate_notifications_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldHeritage,
                            contentColor = CharcoalNight,
                            disabledContainerColor = WarmSandGray.copy(alpha = 0.3f),
                            disabledContentColor = WarmSandGray
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        if (isGenerating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = CharcoalNight,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Styling Broadcast Frames...", fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Default.CellTower, contentDescription = "Broadcast")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("COMPOSE ENGAGEMENT ALERTS", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // --- Error States ---
        if (error != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF2C1916)),
                    border = BorderStroke(1.dp, Color(0xFFE25C5C).copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Info, contentDescription = "Warning", tint = Color(0xFFE25C5C))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = error ?: "",
                            color = Color(0xFFFFD1D1),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // --- Active Mockup Preview ---
        activeDraft?.let { draft ->
            item {
                Text(
                    text = "MOBILE LOCKSCREEN PREVIEW",
                    style = MaterialTheme.typography.titleMedium,
                    color = GoldHeritage
                )
                Spacer(modifier = Modifier.height(10.dp))

                ActiveMockupPreview(draft = draft, onCopy = { text, label ->
                    clipboardManager.setPrimaryClip(ClipData.newPlainText("alert", text))
                    Toast.makeText(context, "$label Copied!", Toast.LENGTH_SHORT).show()
                })
            }
        }

        // --- Historical Draft Archive Logs ---
        if (history.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.BookmarkBorder, contentDescription = "History", tint = GoldHeritage, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "SAVED BROADCASTS LOGGER (${history.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = GoldChampagne
                    )
                }
            }

            items(history) { draftItem ->
                var expanded by remember { mutableStateOf(false) }

                Card(
                    colors = CardDefaults.cardColors(containerColor = DeepSlateSurface.copy(alpha = 0.5f)),
                    border = BorderStroke(0.5.dp, BorderGoldGlow),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(GoldHeritage.copy(alpha = 0.15f))
                                    .padding(8.dp)
                            ) {
                                Icon(Icons.Default.NotificationsActive, contentDescription = "Alert", tint = GoldHeritage, modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = draftItem.topicPrompt,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = BoneWhite,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                Text(
                                    text = "Contains 3 alert variations",
                                    fontSize = 11.sp,
                                    color = WarmSandGray
                                )
                            }
                            Row {
                                IconButton(onClick = { expanded = !expanded }) {
                                    Icon(
                                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = "Expand",
                                        tint = GoldHeritage
                                    )
                                }
                                IconButton(onClick = { viewModel.deleteNotificationDraft(draftItem.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFC54A4A))
                                }
                            }
                        }

                        AnimatedVisibility(visible = expanded) {
                            Column(
                                modifier = Modifier.padding(top = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Divider(color = BorderGoldGlow)
                                ActiveMockupPreview(draft = draftItem, onCopy = { text, label ->
                                    clipboardManager.setPrimaryClip(ClipData.newPlainText("alert", text))
                                    Toast.makeText(context, "$label Copied!", Toast.LENGTH_SHORT).show()
                                })
                            }
                        }
                    }
                }
            }
        } else {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.HourglassEmpty,
                            contentDescription = "Empty",
                            tint = WarmSandGray.copy(alpha = 0.5f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No saved notifications inside logger.",
                            color = WarmSandGray,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ActiveMockupPreview(
    draft: NotificationDraft,
    onCopy: (String, String) -> Unit
) {
    var selectedMode by remember { mutableStateOf(0) } // 0 = Push Notifications, 1 = In-App Banners

    // Fallbacks to guarantee that banners never show blank even for historical items
    val liveBannerText = draft.liveRateBanner.ifBlank { "📈 High Alert: Gold rates declined to ₹6,240/gm. Secure this special metal threshold today in-app!" }
    val savingBannerText = draft.savingSchemeBanner.ifBlank { "⭐ Monthly Shubh Sanchay: Save systematically in 24K digital gold. Enjoy an 11th installment discount milestone." }
    val vipBannerText = draft.vipInvitationBanner.ifBlank { "📹 Royal Atelier Tour: Embark on a personal face-time design walk-through with our lead jeweler." }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // High-end custom segmented switcher capsule (highly reliable, no external tab dependency)
        Row(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .background(Color(0x1F000000), shape = RoundedCornerShape(50.dp))
                .border(0.5.dp, BorderGoldGlow.copy(alpha = 0.4f), shape = RoundedCornerShape(50.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            val modes = listOf("💬 PUSH ALERTS (120ch)", "🎨 IN-APP BANNERS")
            modes.forEachIndexed { index, title ->
                val isSelected = selectedMode == index
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50.dp))
                        .background(if (isSelected) OrangePeachAccent else Color.Transparent)
                        .clickable { selectedMode = index }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isSelected) SlateDark else SlateMuted,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Smartphone simulator container
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, BorderGoldGlow, RoundedCornerShape(24.dp))
                .background(CharcoalNight, RoundedCornerShape(24.dp))
                .padding(1.dp),
            colors = CardDefaults.cardColors(containerColor = CharcoalNight),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Phone Notch
                Box(
                    modifier = Modifier
                        .width(100.dp)
                        .height(18.dp)
                        .clip(RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp))
                        .background(Color.Black)
                )

                if (selectedMode == 0) {
                    // --- MODE A: LOCKSCREEN PUSH ALERTS ---
                    Text(
                        text = "09:41",
                        fontSize = 36.sp,
                        color = SlateDark,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif
                    )
                    Text(
                        text = "FRIDAY, MAY 29",
                        fontSize = 11.sp,
                        color = SlateMuted,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    LockscreenNotificationCard(
                        title = "📉 LIVE METAL RATES UPDATE",
                        message = draft.liveRateAlert,
                        onCopy = { onCopy(draft.liveRateAlert, "Live Rate push text") }
                    )

                    LockscreenNotificationCard(
                        title = "🛡️ SHUBH SANCHAY SCHEME",
                        message = draft.savingScheme,
                        onCopy = { onCopy(draft.savingScheme, "Gold Savings push text") }
                    )

                    LockscreenNotificationCard(
                        title = "📹 EXCLUSIVE DESIGN VIRTUAL LIVE",
                        message = draft.vipInvitation,
                        onCopy = { onCopy(draft.vipInvitation, "VIP Video Call push text") }
                    )

                } else {
                    // --- MODE B: IN-APP BRANDING BANNERS ---
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "RAJNIPORTAL",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = SlateDark,
                            letterSpacing = 1.sp
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(GoldHeritage.copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "STOREFRONT AD DECK",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Black,
                                color = GoldHeritage
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Banner 1: Live pricing drop
                    InAppBannerPromoCard(
                        tag = "LIVE RATE FLUIDITY",
                        content = liveBannerText,
                        badgeColor = RateGreen,
                        buttonLabel = "SECURE CURRENT GOLD PRICE",
                        icon = Icons.Default.TrendingDown,
                        onCopy = { onCopy(liveBannerText, "Live rate banner copy") }
                    )

                    // Banner 2: Savings Scheme / Milestone
                    InAppBannerPromoCard(
                        tag = "SHUBH SANCHAY ACCRUAL",
                        content = savingBannerText,
                        badgeColor = GoldHeritage,
                        buttonLabel = "ALLOCATE MONTHLY DEPOSIT",
                        icon = Icons.Default.Savings,
                        onCopy = { onCopy(savingBannerText, "Savings banner copy") }
                    )

                    // Banner 3: VIP Consultation
                    InAppBannerPromoCard(
                        tag = "CREATIVE ATELIER VIRTUAL",
                        content = vipBannerText,
                        badgeColor = RoseGoldHeritage,
                        buttonLabel = "CONNECT WITH RESIDENT DESIGNER",
                        icon = Icons.Default.Videocam,
                        onCopy = { onCopy(vipBannerText, "VIP Video consultation banner copy") }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (selectedMode == 0) "• Tap any notification card above to copy text copy •" else "• Tap copy icon to archive banner texts for marketing desks •",
                    fontSize = 10.sp,
                    color = SlateLight,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun InAppBannerPromoCard(
    tag: String,
    content: String,
    badgeColor: Color,
    buttonLabel: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onCopy: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, GlassBorderWhite, RoundedCornerShape(18.dp)),
        colors = CardDefaults.cardColors(containerColor = GlassCardElevated),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header tag with copy launcher
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(badgeColor, shape = CircleShape)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = tag,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        color = SlateMuted,
                        letterSpacing = 1.sp
                    )
                }
                IconButton(
                    onClick = onCopy,
                    modifier = Modifier.size(18.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy banner text",
                        tint = SlateLight,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }

            // Headline + Description combined text
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(badgeColor.copy(alpha = 0.12f), shape = RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = tag,
                        tint = badgeColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = content,
                    fontSize = 12.sp,
                    color = SlateDark,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 16.sp,
                    modifier = Modifier.weight(1f)
                )
            }

            // Real CTA Action Button (under dynamic lighting scheme)
            Button(
                onClick = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SlateDark,
                    contentColor = BackgroundCream
                ),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Text(
                    text = buttonLabel,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LockscreenNotificationCard(
    title: String,
    message: String,
    onCopy: () -> Unit
) {
    Card(
        onClick = onCopy,
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize(),
        colors = CardDefaults.cardColors(containerColor = DeepSlateSurface.copy(alpha = 0.85f)),
        border = BorderStroke(0.5.dp, BorderGoldGlow.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(GoldHeritage)
                    ) {
                        Icon(
                            Icons.Default.Star,
                            contentDescription = "Gold emblem",
                            tint = CharcoalNight,
                            modifier = Modifier.size(10.dp).align(Alignment.Center)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Rajni Jewellers Store".uppercase(),
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = GoldChampagne
                    )
                }
                Text(text = "now", fontSize = 10.sp, color = WarmSandGray)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = GoldHeritage
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = message,
                    fontSize = 12.sp,
                    color = BoneWhite,
                    modifier = Modifier.weight(1f),
                    lineHeight = 16.sp
                )
                Icon(
                    Icons.Default.ContentCopy,
                    contentDescription = "Copy text snippet",
                    tint = GoldHeritage.copy(alpha = 0.6f),
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}
