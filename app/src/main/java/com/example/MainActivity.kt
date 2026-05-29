package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.CustomerScreen
import com.example.ui.screens.MarketingScreen
import com.example.ui.screens.NotificationScreen
import com.example.ui.theme.*
import com.example.ui.viewmodel.JewelleryViewModel
import com.example.ui.viewmodel.WorkTab

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainDashboard()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainDashboard() {
    val context = LocalContext.current
    val viewModel: JewelleryViewModel = viewModel()
    val currentTab by viewModel.currentTab.collectAsState()

    val goldRate by viewModel.goldRate.collectAsState()
    val silverRate by viewModel.silverRate.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            Column(modifier = Modifier.background(BackgroundCream)) {
                // Top Custom Private-Salon Header matching HTML
                TopAppBar(
                    title = {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Text(
                                "Rajni Jewellers",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = FontFamily.Serif
                                ),
                                color = SlateDark,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Text(
                                "PREMIUM CRAFTSMANSHIP SINCE 1984",
                                fontSize = 8.sp,
                                color = SlateMuted,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
                )

                // Simulated gold rates ticker inside a Glass capsule
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .background(
                            color = GlassCardElevated,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .border(
                            width = 1.dp,
                            color = GlassBorderWhite,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable {
                            viewModel.randomizeRates()
                            Toast.makeText(context, "Syndicating Live Metal Rates desk...", Toast.LENGTH_SHORT).show()
                        }
                        .padding(vertical = 10.dp, horizontal = 14.dp)
                        .testTag("live_rates_ticker"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(RateGreen, shape = androidx.compose.foundation.shape.CircleShape)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "LIVE DESK",
                            fontSize = 9.sp,
                            color = SlateMuted,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "22K Gold: ₹$goldRate/g",
                            fontSize = 11.sp,
                            color = SlateDark,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Silver: ₹$silverRate/g",
                            fontSize = 11.sp,
                            color = SlateDark,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Icon(
                        Icons.Default.Refresh,
                        contentDescription = "Refresh live gold prices",
                        tint = GoldHeritage,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xF2FDFAF5), // High-opacity frosted overlay
                tonalElevation = 8.dp,
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .border(width = 0.5.dp, color = Color(0x1F000000))
            ) {
                // Tab 1: Ads CAMPAIGNS
                NavigationBarItem(
                    selected = currentTab == WorkTab.MARKETING,
                    onClick = { viewModel.selectTab(WorkTab.MARKETING) },
                    icon = { Icon(Icons.Default.Campaign, contentDescription = "Marketing Ads") },
                    label = { Text("Daily Ads", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = SlateDark,
                        selectedTextColor = SlateDark,
                        indicatorColor = OrangePeachAccent,
                        unselectedIconColor = SlateLight,
                        unselectedTextColor = SlateLight
                    )
                )

                // Tab 2: Catalog MANAGER
                NavigationBarItem(
                    selected = currentTab == WorkTab.CATALOG,
                    onClick = { viewModel.selectTab(WorkTab.CATALOG) },
                    icon = { Icon(Icons.Default.Storefront, contentDescription = "E-com Catalog") },
                    label = { Text("App Catalog", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = SlateDark,
                        selectedTextColor = SlateDark,
                        indicatorColor = OrangePeachAccent,
                        unselectedIconColor = SlateLight,
                        unselectedTextColor = SlateLight
                    )
                )

                // Tab 3: Broadcast Deck (Notifications)
                NavigationBarItem(
                    selected = currentTab == WorkTab.NOTIFICATIONS,
                    onClick = { viewModel.selectTab(WorkTab.NOTIFICATIONS) },
                    icon = { Icon(Icons.Default.NotificationsActive, contentDescription = "Engagement alerts") },
                    label = { Text("Broadcast", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = SlateDark,
                        selectedTextColor = SlateDark,
                        indicatorColor = OrangePeachAccent,
                        unselectedIconColor = SlateLight,
                        unselectedTextColor = SlateLight
                    )
                )

                // Tab 4: Private Clientele outreach 
                NavigationBarItem(
                    selected = currentTab == WorkTab.OUTREACH,
                    onClick = { viewModel.selectTab(WorkTab.OUTREACH) },
                    icon = { Icon(Icons.Default.Mail, contentDescription = "CRM Templates") },
                    label = { Text("Client CRM", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = SlateDark,
                        selectedTextColor = SlateDark,
                        indicatorColor = OrangePeachAccent,
                        unselectedIconColor = SlateLight,
                        unselectedTextColor = SlateLight
                    )
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(BackgroundCream)
        ) {
            // Ambient Orange Peach and Champagne yellow glow mesh gradient layers matching HTML spec
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        // Top-left peach gradient
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    OrangePeachAccent.copy(alpha = 0.45f),
                                    Color.Transparent
                                ),
                                center = Offset(x = size.width * -0.1f, y = size.height * 0.15f),
                                radius = size.minDimension * 0.95f
                            )
                        )
                        // Bottom-right pale gold champagne gradient
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    GoldChampagne.copy(alpha = 0.6f),
                                    Color.Transparent
                                ),
                                center = Offset(x = size.width * 1.1f, y = size.height * 0.85f),
                                radius = size.minDimension * 0.85f
                            )
                        )
                    }
            ) {
                when (currentTab) {
                    WorkTab.MARKETING -> MarketingScreen(viewModel)
                    WorkTab.CATALOG -> CatalogScreen(viewModel)
                    WorkTab.NOTIFICATIONS -> NotificationScreen(viewModel)
                    WorkTab.OUTREACH -> CustomerScreen(viewModel)
                }
            }
        }
    }
}
