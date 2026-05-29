package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.CatalogItem
import com.example.ui.theme.*
import com.example.ui.viewmodel.JewelleryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(viewModel: JewelleryViewModel) {
    val context = LocalContext.current
    val clipboardManager = remember { context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager }

    val input by viewModel.catalogInput.collectAsState()
    val isGenerating by viewModel.isGeneratingCatalog.collectAsState()
    val activeItem by viewModel.activeCatalogItem.collectAsState()
    val error by viewModel.catalogError.collectAsState()
    val history by viewModel.savedCatalogItems.collectAsState()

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
                        text = "WORKFLOW 2: CATALOG MANAGEMENT",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldHeritage,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Digital Storefront Editor",
                        style = MaterialTheme.typography.displayMedium,
                        color = BoneWhite
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Input raw jewelry components (metal carat weight, weight grams, style, or stone details) to draft premium copywriting descriptions, technical specs, and cross-selling assets instantly.",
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
                        text = "Input Raw Jewelry Details:",
                        style = MaterialTheme.typography.titleMedium,
                        color = GoldChampagne
                    )

                    OutlinedTextField(
                        value = input,
                        onValueChange = { viewModel.onCatalogInputChanged(it) },
                        placeholder = { Text("e.g. Gold Bangle, 22 grams, 22K pure heritage gold, temple antique bridal design...", color = WarmSandGray) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("catalog_details_input")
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
                        onClick = { viewModel.generateCatalog() },
                        enabled = input.isNotBlank() && !isGenerating,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("generate_catalog_button"),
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
                            Text("Styling Digital Exhibit...", fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Default.AddBusiness, contentDescription = "Merchandise")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("FORMULATE APP STORE LISTING", fontWeight = FontWeight.Bold)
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

        // --- Active Display Item ---
        activeItem?.let { item ->
            item {
                CatalogElementDisplay(item = item, onCopyClick = {
                    val fullListing = """
                        ✨ **${item.name}** ✨
                        
                        **Heritage Storefront Narrative:**
                        ${item.premiumDescription}
                        
                        **Technical Specifications:**
                        ${item.technicalSpecsMarkdown}
                        
                        **Complete The Look Cross-Selling:**
                        ${item.companionSuggestions}
                        
                        *Powered by Rajni Jewellers Catalog Manager*
                    """.trimIndent()
                    clipboardManager.setPrimaryClip(ClipData.newPlainText("Storelisting", fullListing))
                    Toast.makeText(context, "Full dynamic listing copied in Markdown!", Toast.LENGTH_SHORT).show()
                })
            }
        }

        // --- Saved Showcase Grid ---
        if (history.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.ListAlt, contentDescription = "History", tint = GoldHeritage, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "CATALOG HISTORY & ACTIVE SHOWCASE (${history.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = GoldChampagne
                    )
                }
            }

            items(history) { catalogItem ->
                var showDetailByTab by remember { mutableStateOf(false) }

                Card(
                    colors = CardDefaults.cardColors(containerColor = DeepSlateSurface.copy(alpha = 0.5f)),
                    border = BorderStroke(0.5.dp, BorderGoldGlow),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(GoldHeritage.copy(alpha = 0.15f))
                                        .padding(8.dp)
                                ) {
                                    Icon(Icons.Default.Diamond, contentDescription = "Jewel", tint = GoldHeritage, modifier = Modifier.size(18.dp))
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = catalogItem.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = BoneWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Raw: \"${catalogItem.rawDetails}\"",
                                        fontSize = 11.sp,
                                        color = WarmSandGray,
                                        maxLines = 1
                                    )
                                }
                            }

                            Row {
                                IconButton(onClick = { showDetailByTab = !showDetailByTab }) {
                                    Icon(
                                        imageVector = if (showDetailByTab) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = "Expand",
                                        tint = GoldHeritage
                                    )
                                }
                                IconButton(onClick = { viewModel.deleteCatalogItem(catalogItem.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFC54A4A))
                                }
                            }
                        }

                        AnimatedVisibility(visible = showDetailByTab) {
                            Column(
                                modifier = Modifier.padding(top = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Divider(color = BorderGoldGlow)
                                CatalogElementDisplay(item = catalogItem, onCopyClick = {
                                    val fullListing = """
                                        ✨ **${catalogItem.name}** ✨
                                        
                                        **Heritage Storefront Narrative:**
                                        ${catalogItem.premiumDescription}
                                        
                                        **Technical Specifications:**
                                        ${catalogItem.technicalSpecsMarkdown}
                                        
                                        **Complete The Look Cross-Selling:**
                                        ${catalogItem.companionSuggestions}
                                        
                                        *Powered by Rajni Jewellers Catalog Manager*
                                    """.trimIndent()
                                    clipboardManager.setPrimaryClip(ClipData.newPlainText("Storelisting", fullListing))
                                    Toast.makeText(context, "Copied in Markdown!", Toast.LENGTH_SHORT).show()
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
                            text = "Catalog history is currently empty.",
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
fun CatalogElementDisplay(
    item: CatalogItem,
    onCopyClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SlateCardVariant),
        border = BorderStroke(1.dp, GoldHeritage.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            // Header Name
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = GoldHeritage,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onCopyClick) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy Full Showcase Specs", tint = GoldHeritage)
                }
            }

            Divider(color = BorderGoldGlow)

            // Section 1: Narrative Copywrite
            Column {
                Text(text = "1. STOREFRONT NARRATIVE COPY:", fontSize = 11.sp, color = GoldChampagne, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = item.premiumDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    color = BoneWhite,
                    lineHeight = 22.sp
                )
            }

            Divider(color = BorderGoldGlow.copy(alpha = 0.5f))

            // Section 2: Technical Specifications Grid / Parser
            Column {
                Text(text = "2. TECHNICAL DATA (MARKDOWN SPEC TABLE):", fontSize = 11.sp, color = GoldChampagne, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))

                // Parse the markdown string dynamically into visual table rows
                val rows = parseMarkdownTable(item.technicalSpecsMarkdown)

                if (rows.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(0.5.dp, BorderGoldGlow, RoundedCornerShape(6.dp))
                            .clip(RoundedCornerShape(6.dp))
                    ) {
                        rows.forEachIndexed { index, pair ->
                            val rowColor = if (index % 2 == 0) CharcoalNight else DeepSlateSurface
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(rowColor)
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = pair.first,
                                    fontSize = 12.sp,
                                    color = GoldChampagne,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = pair.second,
                                    fontSize = 12.sp,
                                    color = BoneWhite,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.weight(1.2f)
                                )
                            }
                        }
                    }
                } else {
                    // Fallback to text if table parsing fails
                    Text(
                        text = item.technicalSpecsMarkdown,
                        color = BoneWhite,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CharcoalNight)
                            .padding(10.dp)
                    )
                }
            }

            Divider(color = BorderGoldGlow.copy(alpha = 0.5f))

            // Section 3: Complete the Look
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Celebration, contentDescription = "Style", tint = RoseGoldHeritage, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "3. \"COMPLETE THE LOOK\" SUGGESTIONS:", fontSize = 11.sp, color = GoldChampagne, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(CharcoalNight)
                        .padding(12.dp)
                ) {
                    Text(
                        text = item.companionSuggestions,
                        fontSize = 12.sp,
                        color = BoneWhite.copy(alpha = 0.9f),
                        lineHeight = 18.sp
                    )
                }
            }
        }
    }
}

// Simple regex parser to extract Markdown tables into clean Pair(Header, Value) rows safely
fun parseMarkdownTable(markdown: String): List<Pair<String, String>> {
    val lines = markdown.split("\n")
    val dataRows = mutableListOf<Pair<String, String>>()
    for (line in lines) {
        val trimmed = line.trim()
        if (trimmed.startsWith("|") && trimmed.endsWith("|")) {
            // Ignore headers and separators
            if (trimmed.contains("---") || trimmed.lowercase().contains("specification")) {
                continue
            }
            val segments = trimmed.split("|").map { it.trim() }.filter { it.isNotEmpty() }
            if (segments.size >= 2) {
                // Return spec metric and setting value
                dataRows.add(Pair(segments[0], segments[1]))
            }
        }
    }
    return dataRows
}
