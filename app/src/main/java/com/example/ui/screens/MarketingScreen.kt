package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.MarketingPost
import com.example.ui.theme.*
import com.example.ui.viewmodel.JewelleryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketingScreen(viewModel: JewelleryViewModel) {
    val context = LocalContext.current
    val clipboardManager = remember { context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager }

    val input by viewModel.marketingInput.collectAsState()
    val isGenerating by viewModel.isGeneratingMarketing.collectAsState()
    val activeCampaign by viewModel.activeCampaign.collectAsState()
    val error by viewModel.marketingError.collectAsState()
    val history by viewModel.savedMarketingPosts.collectAsState()

    // Group history by theme for a beautiful categorized historical interface
    val historyByTheme = remember(history) {
        history.groupBy { it.themePrompt }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- Intro Header ---
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DeepSlateSurface),
                border = BorderStroke(1.dp, BorderGoldGlow),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "WORKFLOW 1: DAILY CAMPAIGNS",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldHeritage,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Creative Director Engine",
                        style = MaterialTheme.typography.displayMedium,
                        color = BoneWhite
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Enter a core collection theme, occasion, or gemstone idea below to instantly receive 5 tailored AI visual prompts and rich advertising copies targeting different audience buckets.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarmSandGray
                    )
                }
            }
        }

        // --- Core Input Panel ---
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
                        text = "Enter Creative Theme:",
                        style = MaterialTheme.typography.titleMedium,
                        color = GoldChampagne
                    )

                    OutlinedTextField(
                        value = input,
                        onValueChange = { viewModel.onMarketingInputChanged(it) },
                        placeholder = { Text("e.g. Handmade Antique Choker for Royal Weddings...", color = WarmSandGray) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("marketing_prompt_input")
                            .minimumInteractiveComponentSize(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldHeritage,
                            unfocusedBorderColor = BorderGoldGlow,
                            focusedTextColor = BoneWhite,
                            unfocusedTextColor = BoneWhite,
                            focusedContainerColor = CharcoalNight,
                            unfocusedContainerColor = CharcoalNight
                        ),
                        singleLine = false,
                        maxLines = 4
                    )

                    Button(
                        onClick = { viewModel.generateMarketing() },
                        enabled = input.isNotBlank() && !isGenerating,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("generate_campaign_button"),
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
                            Text("Formulating Masterpieces...", fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = "Generate")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("GENERATE 5 DISTINCT ADS", fontWeight = FontWeight.Bold)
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
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // --- Active Generated Results (The 5 Ads Horizontal Scroll) ---
        activeCampaign?.let { ads ->
            item {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "CAMPAIGN OUTPUTS (${ads.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = GoldHeritage
                        )
                        IconButton(onClick = { viewModel.clearMarketingHistory() }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Reset", tint = WarmSandGray)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(ads) { ad ->
                            AdConceptCard(ad = ad, onCopyPrompt = {
                                clipboardManager.setPrimaryClip(ClipData.newPlainText("AI prompt", ad.visualDescription))
                                Toast.makeText(context, "Visual AI Prompt copied!", Toast.LENGTH_SHORT).show()
                            }, onCopyCopy = {
                                clipboardManager.setPrimaryClip(ClipData.newPlainText("Ad Copy", ad.adCopyText))
                                Toast.makeText(context, "Slogan & Copied Ad Text!", Toast.LENGTH_SHORT).show()
                            }, onWhatsAppShare = {
                                val whatsappIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, "✨ *${ad.bucket} Campaign - Rajni Jewellers* ✨\n\n${ad.adCopyText}")
                                    setPackage("com.whatsapp")
                                }
                                try {
                                    context.startActivity(whatsappIntent)
                                } catch (ex: Exception) {
                                    // Fallback to general sharing
                                    val shareIntent = Intent.createChooser(Intent().apply {
                                        action = Intent.ACTION_SEND
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, ad.adCopyText)
                                    }, "Share Campaign Copy")
                                    context.startActivity(shareIntent)
                                }
                            })
                        }
                    }
                }
            }
        }

        // --- Saved History Vault (Accordion Style) ---
        if (historyByTheme.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.CloudQueue, contentDescription = "Cloud", tint = GoldHeritage, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "SAVED CAMPAIGNS VAULT",
                        style = MaterialTheme.typography.titleMedium,
                        color = GoldChampagne
                    )
                }
            }

            items(historyByTheme.entries.toList()) { (themePrompt, posts) ->
                var expanded by remember { mutableStateOf(false) }

                Card(
                    colors = CardDefaults.cardColors(containerColor = DeepSlateSurface.copy(alpha = 0.5f)),
                    border = BorderStroke(0.5.dp, BorderGoldGlow),
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = themePrompt,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = BoneWhite,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                Text(
                                    text = "${posts.size} specialized ad variations generated",
                                    fontSize = 11.sp,
                                    color = WarmSandGray
                                )
                            }
                            IconButton(onClick = { expanded = !expanded }) {
                                Icon(
                                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = "Expand",
                                    tint = GoldHeritage
                                )
                            }
                        }

                        AnimatedVisibility(visible = expanded) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(top = 8.dp)
                            ) {
                                posts.forEach { post ->
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = SlateCardVariant),
                                        border = BorderStroke(0.5.dp, BorderGoldGlow.copy(alpha = 0.2f))
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "Ad ${post.adNumber}: ${post.bucket}",
                                                    color = GoldHeritage,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp
                                                )
                                                Row {
                                                    IconButton(onClick = {
                                                        clipboardManager.setPrimaryClip(ClipData.newPlainText("Copied Text", post.adCopyText))
                                                        Toast.makeText(context, "Copied ad text!", Toast.LENGTH_SHORT).show()
                                                    }, modifier = Modifier.size(24.dp)) {
                                                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = WarmSandGray, modifier = Modifier.size(14.dp))
                                                    }
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    IconButton(onClick = { viewModel.deleteMarketingPost(post.id) }, modifier = Modifier.size(24.dp)) {
                                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFC54A4A), modifier = Modifier.size(14.dp))
                                                    }
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = post.adCopyText,
                                                color = BoneWhite.copy(alpha = 0.8f),
                                                fontSize = 11.sp,
                                                maxLines = 3
                                            )
                                        }
                                    }
                                }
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
                            text = "No previous campaigns inside Vault yet.",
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
fun AdConceptCard(
    ad: MarketingPost,
    onCopyPrompt: () -> Unit,
    onCopyCopy: () -> Unit,
    onWhatsAppShare: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(310.dp)
            .heightIn(min = 400.dp, max = 550.dp),
        colors = CardDefaults.cardColors(containerColor = DeepSlateSurface),
        border = BorderStroke(1.dp, GoldHeritage.copy(alpha = 0.4f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                // Header badge representing target audience
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "AD #${ad.adNumber}",
                        fontWeight = FontWeight.Bold,
                        color = GoldHeritage,
                        fontSize = 14.sp
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(GoldHeritage.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = ad.bucket.uppercase(),
                            color = GoldHeritage,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Section 1: Cinematic Art Direction Details
                Text(
                    text = "VISUAL AI COMPOSITION PROMPT:",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = WarmSandGray
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(CharcoalNight)
                        .padding(10.dp)
                        .height(115.dp)
                ) {
                    Column(verticalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxHeight()) {
                        Text(
                            text = ad.visualDescription,
                            color = BoneWhite.copy(alpha = 0.9f),
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            maxLines = 4,
                            fontFamily = FontFamily.Monospace
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(
                                onClick = onCopyPrompt,
                                colors = ButtonDefaults.textButtonColors(contentColor = GoldHeritage),
                                modifier = Modifier.height(32.dp).padding(0.dp)
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy Prompt", modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("COPY PROMPT", fontSize = 10.sp)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Section 2: Copy Slogan and Social text details
                Text(
                    text = "ADVERTISING COPY & TAGLINES:",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = WarmSandGray
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(SlateCardVariant)
                        .padding(10.dp)
                        .height(150.dp)
                ) {
                    Column(verticalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxHeight()) {
                        Text(
                            text = ad.adCopyText,
                            color = BoneWhite,
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            maxLines = 7
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(
                                onClick = onCopyCopy,
                                colors = ButtonDefaults.textButtonColors(contentColor = GoldHeritage),
                                modifier = Modifier.height(32.dp).padding(0.dp)
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy Text", modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("COPY COPYWRITING", fontSize = 10.sp)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action section
            Button(
                onClick = onWhatsAppShare,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF25D366), // Official WhatsApp brand color
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Share, contentDescription = "WhatsApp", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("SHARE DIRECTLY VIA WHATSAPP", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
