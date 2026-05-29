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
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.CustomerMessage
import com.example.ui.theme.*
import com.example.ui.viewmodel.JewelleryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerScreen(viewModel: JewelleryViewModel) {
    val context = LocalContext.current
    val clipboardManager = remember { context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager }

    val input by viewModel.customerInput.collectAsState()
    val isGenerating by viewModel.isGeneratingCustomer.collectAsState()
    val activeMessage by viewModel.activeCustomerMessage.collectAsState()
    val error by viewModel.customerError.collectAsState()
    val history by viewModel.savedCustomerMessages.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- Header Block ---
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DeepSlateSurface),
                border = BorderStroke(1.dp, BorderGoldGlow),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "WORKFLOW 4: CUSTOMER RELATIONSHIP",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldHeritage,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Private Client Outreach",
                        style = MaterialTheme.typography.displayMedium,
                        color = BoneWhite
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Enter client context (milestones, name, past purchases, or current orders) to draft respectful, tailored relationship templates for WhatsApp or Email channels.",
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
                        text = "Describe Client Context & Situation:",
                        style = MaterialTheme.typography.titleMedium,
                        color = GoldChampagne
                    )

                    OutlinedTextField(
                        value = input,
                        onValueChange = { viewModel.onCustomerInputChanged(it) },
                        placeholder = { Text("e.g. Mrs. Sharma's 25th Wedding Anniversary, purchased diamond necklace last wedding season...", color = WarmSandGray) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("outreach_prompt_input")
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
                        onClick = { viewModel.generateCustomerMessage() },
                        enabled = input.isNotBlank() && !isGenerating,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("generate_outreach_button"),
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
                            Text("Drafting Majestic Copies...", fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Default.CardMembership, contentDescription = "Client relations")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("DRAFT PERSONALIZED OUTREACH", fontWeight = FontWeight.Bold)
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

        // --- Active Outreach Templates ---
        activeMessage?.let { msg ->
            item {
                Text(
                    text = "DRAFTED CLIENT OUTREACH FILES",
                    style = MaterialTheme.typography.titleMedium,
                    color = GoldHeritage
                )
                Spacer(modifier = Modifier.height(10.dp))

                CustomerOutreachDisplay(
                    msg = msg,
                    onCopyToClipboard = { text, label ->
                        clipboardManager.setPrimaryClip(ClipData.newPlainText("Template text", text))
                        Toast.makeText(context, "$label Copied!", Toast.LENGTH_SHORT).show()
                    },
                    onShareOutreach = { text ->
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, text)
                        }
                        context.startActivity(Intent.createChooser(intent, "Send draft via"))
                    }
                )
            }
        }

        // --- Historical Conversation Archive Logs ---
        if (history.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Forum, contentDescription = "Conversations", tint = GoldHeritage, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "SAVED CONVERSATION LOGS (${history.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = GoldChampagne
                    )
                }
            }

            items(history) { msgItem ->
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
                                Icon(Icons.Default.ContactMail, contentDescription = "Bespoke contact", tint = GoldHeritage, modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = msgItem.clientContext,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = BoneWhite,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                Text(
                                    text = "3 channels tailored",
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
                                IconButton(onClick = { viewModel.deleteCustomerMessage(msgItem.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFC54A4A))
                                }
                            }
                        }

                        // Expanded History Display
                        AnimatedVisibility(visible = expanded) {
                            Column(
                                modifier = Modifier.padding(top = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Divider(color = BorderGoldGlow)
                                CustomerOutreachDisplay(
                                    msg = msgItem,
                                    onCopyToClipboard = { text, label ->
                                        clipboardManager.setPrimaryClip(ClipData.newPlainText("history", text))
                                        Toast.makeText(context, "$label Copied!", Toast.LENGTH_SHORT).show()
                                    },
                                    onShareOutreach = { text ->
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, text)
                                        }
                                        context.startActivity(Intent.createChooser(intent, "Send via"))
                                    }
                                )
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
                            text = "No customer messages stored inside logs.",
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
fun CustomerOutreachDisplay(
    msg: CustomerMessage,
    onCopyToClipboard: (String, String) -> Unit,
    onShareOutreach: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Option 1: Milestone festival greeting
        OutreachChannelCard(
            channelIcon = Icons.Default.Celebration,
            channelTitle = "1. PERSONALIZED FESTIVAL / ANNIVERSARY GREETING",
            messageBody = msg.festivalGreeting,
            onCopy = { onCopyToClipboard(msg.festivalGreeting, "Anniversary wish template") },
            onShare = { onShareOutreach(msg.festivalGreeting) }
        )

        // Option 2: Showroom Try-on Invite
        OutreachChannelCard(
            channelIcon = Icons.Default.VideoCall,
            channelTitle = "2. SHOWROOM & VIRTUAL CONSULTATION INVITE",
            messageBody = msg.showroomInvitation,
            onCopy = { onCopyToClipboard(msg.showroomInvitation, "Bespoke Invitation copy") },
            onShare = { onShareOutreach(msg.showroomInvitation) }
        )

        // Option 3: Loyalty points or special custom progress
        OutreachChannelCard(
            channelIcon = Icons.Default.ReceiptLong,
            channelTitle = "3. CUSTOM FAMILY DESIGN & LOYALTY SUMMARY",
            messageBody = msg.orderLoyaltyUpdate,
            onCopy = { onCopyToClipboard(msg.orderLoyaltyUpdate, "Loyalty status copy") },
            onShare = { onShareOutreach(msg.orderLoyaltyUpdate) }
        )
    }
}

@Composable
fun OutreachChannelCard(
    channelIcon: androidx.compose.ui.graphics.vector.ImageVector,
    channelTitle: String,
    messageBody: String,
    onCopy: () -> Unit,
    onShare: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SlateCardVariant),
        border = BorderStroke(1.dp, GoldHeritage.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(channelIcon, contentDescription = "Channel Icon", tint = GoldHeritage, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = channelTitle,
                        fontWeight = FontWeight.Bold,
                        color = GoldChampagne,
                        fontSize = 11.sp
                    )
                }
                Row {
                    IconButton(onClick = onCopy, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy text", tint = GoldHeritage, modifier = Modifier.size(14.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    IconButton(onClick = onShare, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Share, contentDescription = "Share", tint = GoldHeritage, modifier = Modifier.size(14.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(CharcoalNight)
                    .padding(12.dp)
            ) {
                Text(
                    text = messageBody,
                    fontSize = 12.sp,
                    color = BoneWhite,
                    lineHeight = 18.sp
                )
            }
        }
    }
}
