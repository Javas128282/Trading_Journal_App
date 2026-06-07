package com.example

import android.app.Application
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.Trade
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.AiAnalysisState
import com.example.ui.viewmodel.TradingViewModel
import com.example.ui.viewmodel.TradingViewModelFactory
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.Calendar
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke

fun Modifier.bounceClick() = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.90f else 1.0f,
        animationSpec = spring(
            dampingRatio = 0.7f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "bounceScale"
    )

    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

// Custom modern colors for dark thematic vibe
val ColorSlateBg = Color(0xFF0F172A)      // Dark cosmic slate
val ColorSurfaceSlate = Color(0xFF1E293B) // Dark surface slate
val ColorPrimaryIndigo = Color(0xFF6366F1)// Radiant Indigo
val ColorEmeraldWin = Color(0xFF10B981)   // High contrasting Win accent
val ColorCrimsonLoss = Color(0xFFEF4444)  // High contrasting Loss accent
val ColorGoldAccent = Color(0xFFF59E0B)   // Yellow psychological alert
val ColorTextLight = Color(0xFFF8FAFC)    // Pure high contrast light text
val ColorTextMuted = Color(0xFF94A3B8)    // Soft slate text

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme(darkTheme = true) { // Enforce dark theme for sleek financial trading dashboard
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = ColorSlateBg
                ) {
                    TradeJournalApp()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TradeJournalApp() {
    val context = LocalContext.current
    val app = context.applicationContext as Application
    val viewModel: TradingViewModel = viewModel(
        factory = TradingViewModelFactory(app)
    )

    val trades by viewModel.allTrades.collectAsState()
    val aiState by viewModel.aiAnalysisState.collectAsState()

    var selectedTab by remember { mutableStateOf(0) } // 0: Ringkasan, 1: Daftar Trade, 2: Evaluasi AI
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ColorSlateBg,
        bottomBar = {
            NavigationBar(
                containerColor = ColorSurfaceSlate,
                tonalElevation = 8.dp,
                modifier = Modifier.testTag("main_navigation")
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Ringkasan"
                        )
                    },
                    label = { Text("Ringkasan", fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemColors(),
                    modifier = Modifier.bounceClick()
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Daftar Trade"
                        )
                    },
                    label = { Text("Trades", fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemColors(),
                    modifier = Modifier.bounceClick()
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Face,
                            contentDescription = "Evaluasi AI"
                        )
                    },
                    label = { Text("Coach AI", fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemColors(),
                    modifier = Modifier.bounceClick()
                )
            }
        },
        floatingActionButton = {
            if (selectedTab != 2) {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = ColorPrimaryIndigo,
                    contentColor = ColorTextLight,
                    modifier = Modifier
                        .bounceClick()
                        .padding(bottom = 16.dp)
                        .testTag("add_trade_fab")
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Tambah Trade")
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Main background glow
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        // Top gradient aura
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(ColorPrimaryIndigo.copy(alpha = 0.15f), Color.Transparent),
                                center = Offset(size.width / 2f, 0f),
                                radius = size.width * 0.8f
                            )
                        )
                    }
            )

            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // Header Bar
                HeaderComponent()

                Divider(color = ColorSurfaceSlate.copy(alpha = 0.5f), thickness = 1.dp)

                // Tab Screen Routing
                when (selectedTab) {
                    0 -> DashboardScreen(trades = trades)
                    1 -> TradeListScreen(trades = trades, onDeleteTrade = { viewModel.deleteTrade(it) })
                    2 -> AiCoachScreen(
                        trades = trades,
                        aiState = aiState,
                        onAnalyzeClick = { viewModel.triggerAiAnalysis() },
                        onResetClick = { viewModel.clearAiState() }
                    )
                }
            }

            // Slide Up/Scrollable Dialog
            if (showAddDialog) {
                AddTradeDialog(
                    onDismiss = { showAddDialog = false },
                    onSave = { ticker, type, qty, entry, exit, setup, emotion, notes ->
                        viewModel.addTrade(
                            ticker = ticker,
                            tradeType = type,
                            quantity = qty,
                            entryPrice = entry,
                            exitPrice = exit,
                            setup = setup,
                            emotion = emotion,
                            notes = notes
                        )
                        showAddDialog = false
                        Toast.makeText(context, "Transaksi $ticker berhasil disimpan!", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }
}

@Composable
fun NavigationBarItemColors() = NavigationBarItemDefaults.colors(
    selectedIconColor = ColorPrimaryIndigo,
    selectedTextColor = ColorPrimaryIndigo,
    indicatorColor = ColorPrimaryIndigo.copy(alpha = 0.15f),
    unselectedIconColor = ColorTextMuted,
    unselectedTextColor = ColorTextMuted
)

@Composable
fun HeaderComponent() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(ColorEmeraldWin, CircleShape)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "JURNAL TRADING CERDAS",
                    style = MaterialTheme.typography.labelMedium,
                    color = ColorPrimaryIndigo,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
            }
            Text(
                text = "Dashboard Trader Pro",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = ColorTextLight
            )
        }
    }
}

// FORMATTERS
fun formatCurrency(amount: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
    // Fallback if formatting doesn't handle symbol custom spacing elegantly
    return formatter.format(amount).replace("Rp", "Rp ").substringBefore(",")
}

fun formatPrice(value: Double): String {
    return if (value % 1.0 == 0.0) {
        String.format("%,.0f", value)
    } else {
        String.format("%,.2f", value)
    }
}

@Composable
fun GrowthCurveChart(trades: List<Trade>) {
    val sortedTrades = remember(trades) {
        trades.sortedBy { it.date }
    }
    
    // Compute cumulative balance
    val cumulativePnL = remember(sortedTrades) {
        var current = 0.0
        val history = mutableListOf<Double>()
        history.add(0.0) // initial baseline
        sortedTrades.forEach { trade ->
            current += trade.getPnl()
            history.add(current)
        }
        history
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = ColorSurfaceSlate),
        border = BorderStroke(1.dp, ColorSurfaceSlate.copy(alpha = 0.6f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "Kurva Pertumbuhan Ekuitas (Growth Curve)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ColorTextLight
            )
            Text(
                text = "Akumulasi pergerakan saldo PnL dari waktu ke waktu",
                style = MaterialTheme.typography.bodySmall,
                color = ColorTextMuted,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            if (cumulativePnL.size <= 1) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Statistik kurva akan muncul setelah Anda menginput transaksi.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ColorTextMuted,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                val minVal = cumulativePnL.minOrNull() ?: 0.0
                val maxVal = cumulativePnL.maxOrNull() ?: 0.0
                val range = maxVal - minVal
                val heightPadding = if (range == 0.0) 10.0 else range * 0.15
                val adjustedMin = minVal - heightPadding
                val adjustedMax = maxVal + heightPadding
                val adjustedRange = adjustedMax - adjustedMin

                val colorGrowth = if ((cumulativePnL.lastOrNull() ?: 0.0) >= 0.0) ColorEmeraldWin else ColorCrimsonLoss

                // Current Total
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Ekuitas Akhir",
                            style = MaterialTheme.typography.labelSmall,
                            color = ColorTextMuted
                        )
                        Text(
                            text = (if (cumulativePnL.last() >= 0.0) "+" else "") + formatPrice(cumulativePnL.last()),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = colorGrowth
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Max & Min PnL",
                            style = MaterialTheme.typography.labelSmall,
                            color = ColorTextMuted
                        )
                        Text(
                            text = "H: " + formatPrice(maxVal) + " | L: " + formatPrice(minVal),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = ColorTextLight
                        )
                    }
                }

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .background(ColorSlateBg.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 16.dp)
                ) {
                    val width = size.width
                    val height = size.height

                    val stepX = width / (cumulativePnL.size - 1)
                    val points = cumulativePnL.mapIndexed { idx, value ->
                        val x = idx * stepX
                        val yFraction = if (adjustedRange == 0.0) 0.5f else ((value - adjustedMin) / adjustedRange).toFloat()
                        val y = height - (yFraction * height)
                        Offset(x, y)
                    }

                    // Draw baseline (0.0 PnL)
                    val zeroFraction = if (adjustedRange == 0.0) 0.5f else ((0.0 - adjustedMin) / adjustedRange).toFloat()
                    val zeroY = height - (zeroFraction * height)
                    if (zeroY in 0f..height) {
                        drawLine(
                            color = ColorSurfaceSlate,
                            start = Offset(0f, zeroY),
                            end = Offset(width, zeroY),
                            strokeWidth = 2f,
                            cap = StrokeCap.Round
                        )
                    }

                    // Build path for stroke
                    val strokePath = Path().apply {
                        if (points.isNotEmpty()) {
                            moveTo(points[0].x, points[0].y)
                            for (i in 1 until points.size) {
                                cubicTo(
                                    (points[i-1].x + points[i].x) / 2, points[i-1].y,
                                    (points[i-1].x + points[i].x) / 2, points[i].y,
                                    points[i].x, points[i].y
                                )
                            }
                        }
                    }

                    // Build path for fill
                    val fillPath = Path().apply {
                        if (points.isNotEmpty()) {
                            moveTo(points[0].x, height)
                            lineTo(points[0].x, points[0].y)
                            for (i in 1 until points.size) {
                                cubicTo(
                                    (points[i-1].x + points[i].x) / 2, points[i-1].y,
                                    (points[i-1].x + points[i].x) / 2, points[i].y,
                                    points[i].x, points[i].y
                                )
                            }
                            lineTo(points.last().x, height)
                            close()
                        }
                    }

                    // Draw gradient fill
                    val gradient = Brush.verticalGradient(
                        colors = listOf(
                            colorGrowth.copy(alpha = 0.35f),
                            Color.Transparent
                        )
                    )
                    drawPath(path = fillPath, brush = gradient)

                    // Draw line
                    drawPath(
                        path = strokePath,
                        color = colorGrowth,
                        style = Stroke(width = 8f, cap = StrokeCap.Round)
                    )

                    // Draw dots for actual records
                    points.forEachIndexed { index, offset ->
                        if (cumulativePnL.size < 35 || index == 0 || index == points.size - 1) {
                            drawCircle(
                                color = ColorTextLight,
                                radius = 4f,
                                center = offset
                            )
                            drawCircle(
                                color = colorGrowth,
                                radius = 3f,
                                center = offset
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdvancedAnalyticsSection(trades: List<Trade>) {
    val closedTrades = remember(trades) { trades }
    val totalTrades = closedTrades.size

    val wins = closedTrades.filter { it.getPnl() > 0.0 }
    val losses = closedTrades.filter { it.getPnl() < 0.0 }

    val maxWin = remember(wins) {
        if (wins.isNotEmpty()) wins.maxOf { it.getPnl() } else 0.0
    }
    val maxLoss = remember(losses) {
        if (losses.isNotEmpty()) losses.minOf { it.getPnl() } else 0.0
    }

    val avgWin = remember(wins) {
        if (wins.isNotEmpty()) wins.sumOf { it.getPnl() } / wins.size else 0.0
    }
    val avgLoss = remember(losses) {
        if (losses.isNotEmpty()) losses.sumOf { it.getPnl() } / losses.size else 0.0
    }

    val profitFactor = remember(wins, losses) {
        val totalWinVal = wins.sumOf { it.getPnl() }
        val totalLossVal = losses.sumOf { it.getPnl() }
        val absLoss = if (totalLossVal < 0) -totalLossVal else totalLossVal
        if (absLoss > 0) totalWinVal / absLoss else if (totalWinVal > 0) Double.POSITIVE_INFINITY else 1.0
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = ColorSurfaceSlate),
        border = BorderStroke(1.dp, ColorSurfaceSlate.copy(alpha = 0.6f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "Metrik Kinerja Lanjutan",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ColorTextLight
            )
            Text(
                text = "Detail statistik keberhasilan dan toleransi risiko perdagangan",
                style = MaterialTheme.typography.bodySmall,
                color = ColorTextMuted,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            if (totalTrades == 0) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Metrik lanjutan akan terisi setelah transaksi tercatat.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ColorTextMuted
                    )
                }
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                ) {
                    // Max Win Card
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = ColorSlateBg.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Profit Maksimal", style = MaterialTheme.typography.labelSmall, color = ColorTextMuted)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (maxWin > 0) "+" + formatPrice(maxWin) else "-",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = ColorEmeraldWin
                            )
                        }
                    }

                    // Max Loss Card
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = ColorSlateBg.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Rugi Maksimal", style = MaterialTheme.typography.labelSmall, color = ColorTextMuted)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (maxLoss < 0) formatPrice(maxLoss) else "-",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = ColorCrimsonLoss
                            )
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                ) {
                    // Avg Win Card
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = ColorSlateBg.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Rerata Profit", style = MaterialTheme.typography.labelSmall, color = ColorTextMuted)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (avgWin > 0) "+" + formatPrice(avgWin) else "-",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = ColorEmeraldWin
                            )
                        }
                    }

                    // Avg Loss Card
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = ColorSlateBg.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Rerata Rugi", style = MaterialTheme.typography.labelSmall, color = ColorTextMuted)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (avgLoss < 0) formatPrice(avgLoss) else "-",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = ColorCrimsonLoss
                            )
                        }
                    }
                }

                // Profit Factor Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ColorSlateBg.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Profit Factor",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = ColorTextLight
                        )
                        Text(
                            text = "Rasio total keuntungan terhadap total kerugian",
                            style = MaterialTheme.typography.labelSmall,
                            color = ColorTextMuted
                        )
                    }

                    val pfText = when {
                        profitFactor == Double.POSITIVE_INFINITY -> "∞"
                        profitFactor == 1.0 && wins.isEmpty() && losses.isEmpty() -> "1.00"
                        else -> String.format("%.2f", profitFactor)
                    }

                    val pfColor = when {
                        profitFactor >= 2.0 -> ColorEmeraldWin
                        profitFactor >= 1.0 -> ColorGoldAccent
                        else -> ColorCrimsonLoss
                    }

                    Box(
                        modifier = Modifier
                            .background(pfColor.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = pfText,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = pfColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TradingCalendarSection(trades: List<Trade>) {
    var currentMonth by remember { mutableStateOf(Calendar.getInstance()) }
    var selectedDay by remember { mutableStateOf<Int?>(null) }

    val monthFormat = remember { SimpleDateFormat("MMMM yyyy", Locale("id", "ID")) }

    // Calendar setup
    val firstDayOfMonthCal = remember(currentMonth) {
        (currentMonth.clone() as Calendar).apply {
            set(Calendar.DAY_OF_MONTH, 1)
        }
    }
    val firstDayOfWeek = firstDayOfMonthCal.get(Calendar.DAY_OF_WEEK) // Sunday is 1
    val daysInMonth = firstDayOfMonthCal.getActualMaximum(Calendar.DAY_OF_MONTH)

    // Calculate lists of days
    val totalCells = (firstDayOfWeek - 1) + daysInMonth
    // Ensure standard weeks
    val totalRows = (totalCells + 6) / 7

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = ColorSurfaceSlate),
        border = BorderStroke(1.dp, ColorSurfaceSlate.copy(alpha = 0.6f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Calendar Title
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Kalender Trading",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ColorTextLight
                    )
                    Text(
                        text = "Visualisasi performa harian",
                        style = MaterialTheme.typography.bodySmall,
                        color = ColorTextMuted
                    )
                }

                // Nav Buttons
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(
                        onClick = {
                            val prev = (currentMonth.clone() as Calendar).apply { add(Calendar.MONTH, -1) }
                            currentMonth = prev
                            selectedDay = null
                        },
                        modifier = Modifier
                            .size(32.dp)
                            .background(ColorSlateBg, CircleShape)
                            .bounceClick()
                    ) {
                        Text("<", color = ColorTextLight, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = monthFormat.format(currentMonth.time),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = ColorTextLight
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            val next = (currentMonth.clone() as Calendar).apply { add(Calendar.MONTH, 1) }
                            currentMonth = next
                            selectedDay = null
                        },
                        modifier = Modifier
                            .size(32.dp)
                            .background(ColorSlateBg, CircleShape)
                            .bounceClick()
                    ) {
                        Text(">", color = ColorTextLight, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Weekday Headings
            val weekdays = listOf("Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                weekdays.forEach { dayName ->
                    Text(
                        text = dayName,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall,
                        color = ColorTextMuted,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Calendar Grid Days
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                for (row in 0 until totalRows) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        for (col in 0 until 7) {
                            val cellIndex = row * 7 + col
                            val dayNumber = cellIndex - (firstDayOfWeek - 2)

                            if (dayNumber in 1..daysInMonth) {
                                // Match trades on this exact date
                                val tradesOnDay = trades.filter { trade ->
                                    val tradeCal = Calendar.getInstance().apply { timeInMillis = trade.date }
                                    tradeCal.get(Calendar.YEAR) == currentMonth.get(Calendar.YEAR) &&
                                    tradeCal.get(Calendar.MONTH) == currentMonth.get(Calendar.MONTH) &&
                                    tradeCal.get(Calendar.DAY_OF_MONTH) == dayNumber
                                }

                                val dailyPnL = tradesOnDay.sumOf { it.getPnl() }
                                val cellBgColor = when {
                                    tradesOnDay.isEmpty() -> Color.Transparent
                                    dailyPnL > 0.0 -> ColorEmeraldWin.copy(alpha = 0.15f)
                                    dailyPnL < 0.0 -> ColorCrimsonLoss.copy(alpha = 0.15f)
                                    else -> ColorPrimaryIndigo.copy(alpha = 0.15f)
                                }
                                val cellBorderColor = when {
                                    selectedDay == dayNumber -> ColorPrimaryIndigo
                                    tradesOnDay.isNotEmpty() -> if (dailyPnL >= 0.0) ColorEmeraldWin else ColorCrimsonLoss
                                    else -> Color.Transparent
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .padding(2.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(cellBgColor)
                                        .border(1.dp, cellBorderColor, RoundedCornerShape(8.dp))
                                        .clickable {
                                            selectedDay = if (selectedDay == dayNumber) null else dayNumber
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = dayNumber.toString(),
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (tradesOnDay.isNotEmpty() || selectedDay == dayNumber) FontWeight.Bold else FontWeight.Normal,
                                            color = if (tradesOnDay.isNotEmpty()) ColorTextLight else ColorTextMuted
                                        )
                                        if (tradesOnDay.isNotEmpty()) {
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Box(
                                                modifier = Modifier
                                                    .size(4.dp)
                                                    .background(
                                                        if (dailyPnL >= 0.0) ColorEmeraldWin else ColorCrimsonLoss,
                                                        CircleShape
                                                    )
                                            )
                                        }
                                    }
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                            }
                        }
                    }
                }
            }

            // Clicked Day Detail Summary Pane
            selectedDay?.let { dayNum ->
                val tradesOnDay = trades.filter { trade ->
                    val tradeCal = Calendar.getInstance().apply { timeInMillis = trade.date }
                    tradeCal.get(Calendar.YEAR) == currentMonth.get(Calendar.YEAR) &&
                    tradeCal.get(Calendar.MONTH) == currentMonth.get(Calendar.MONTH) &&
                    tradeCal.get(Calendar.DAY_OF_MONTH) == dayNum
                }

                Spacer(modifier = Modifier.height(16.dp))
                Divider(color = ColorSlateBg, thickness = 1.dp)
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Jurnal - Tanggal $dayNum ${monthFormat.format(currentMonth.time)}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = ColorTextLight,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                if (tradesOnDay.isEmpty()) {
                    Text(
                        text = "Tidak ada transaksi tercatat pada tanggal ini.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ColorTextMuted
                    )
                } else {
                    val dayNetPnL = tradesOnDay.sumOf { it.getPnl() }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${tradesOnDay.size} Transaksi",
                            style = MaterialTheme.typography.bodySmall,
                            color = ColorTextMuted
                        )
                        Text(
                            text = "Net: " + (if (dayNetPnL >= 0.0) "+" else "") + formatPrice(dayNetPnL),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = if (dayNetPnL >= 0.0) ColorEmeraldWin else ColorCrimsonLoss
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        tradesOnDay.forEach { trade ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(ColorSlateBg.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = trade.ticker,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = ColorTextLight
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Box(
                                            modifier = Modifier
                                                .background(
                                                    color = if (trade.tradeType == "LONG") ColorEmeraldWin.copy(alpha = 0.2f) else ColorCrimsonLoss.copy(alpha = 0.2f),
                                                    shape = RoundedCornerShape(4.dp)
                                                )
                                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = trade.tradeType,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (trade.tradeType == "LONG") ColorEmeraldWin else ColorCrimsonLoss
                                            )
                                        }
                                    }
                                    Text(
                                        text = "Setup: ${trade.setup}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ColorTextMuted
                                    )
                                }
                                Text(
                                    text = (if (trade.getPnl() >= 0.0) "+" else "") + formatPrice(trade.getPnl()),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (trade.getPnl() >= 0.0) ColorEmeraldWin else ColorCrimsonLoss
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---------------- DASHBOARD (TAB 0) ----------------
@Composable
fun DashboardScreen(trades: List<Trade>) {
    val scrollState = rememberScrollState()

    // Calculated fields
    val totalTrades = trades.size
    val closedTrades = trades // all seed are closed
    val winningTrades = closedTrades.filter { it.getPnl() >= 0.0 }
    val losingTrades = closedTrades.filter { it.getPnl() < 0.0 }

    val winRate = if (totalTrades > 0) {
        (winningTrades.size.toDouble() / totalTrades.toDouble()) * 100
    } else 0.0

    val totalPnL = closedTrades.sumOf { it.getPnl() }
    val averagePnL = if (totalTrades > 0) totalPnL / totalTrades else 0.0

    // Setup performance grouping
    val setupPerformance = remember(trades) {
        trades.groupBy { it.setup }.mapValues { entry ->
            val setupTrades = entry.value
            val winsOnSetup = setupTrades.filter { it.getPnl() >= 0 }
            val netSetupPnL = setupTrades.sumOf { it.getPnl() }
            val setupWinRate = (winsOnSetup.size.toDouble() / setupTrades.size.toDouble()) * 100
            Triple(setupTrades.size, netSetupPnL, setupWinRate)
        }.toList().sortedByDescending { it.second.second }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // PNL BANNER
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(16.dp, RoundedCornerShape(24.dp), ambientColor = ColorPrimaryIndigo),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = ColorSurfaceSlate),
            border = BorderStroke(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        ColorPrimaryIndigo.copy(alpha = 0.5f),
                        if (totalPnL >= 0) ColorEmeraldWin.copy(alpha = 0.3f) else ColorCrimsonLoss.copy(alpha = 0.3f)
                    )
                )
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "AKUMULASI PROFIT & RUGI (PnL Net)",
                    style = MaterialTheme.typography.labelMedium,
                    color = ColorTextMuted,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = (if (totalPnL >= 0) "+" else "") + formatCurrency(totalPnL),
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Black,
                    color = if (totalPnL >= 0) ColorEmeraldWin else ColorCrimsonLoss,
                    fontSize = 32.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .background(
                            color = if (totalPnL >= 0) ColorEmeraldWin.copy(alpha = 0.1f) else ColorCrimsonLoss.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(100.dp)
                        )
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = if (totalPnL >= 0) Icons.Default.Check else Icons.Default.Close,
                        contentDescription = null,
                        tint = if (totalPnL >= 0) ColorEmeraldWin else ColorCrimsonLoss,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (totalPnL >= 0) "Kinerja Portofolio Sehat" else "Kinerja Melemah - Butuh Evaluasi",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (totalPnL >= 0) ColorEmeraldWin else ColorCrimsonLoss
                    )
                }
            }
        }

        // STATS CONTAINER GRID (2 COLUMNS)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                StatCard(
                    title = "Win Rate %",
                    value = String.format("%.1f%%", winRate),
                    subtitle = "${winningTrades.size} Menang / ${losingTrades.size} Kalah",
                    modifier = Modifier.weight(1f),
                    color = ColorPrimaryIndigo
                )
                StatCard(
                    title = "Total Trades",
                    value = totalTrades.toString(),
                    subtitle = "Latihan Konsistensi",
                    modifier = Modifier.weight(1f),
                    color = ColorTextLight
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                StatCard(
                    title = "Rerata PnL",
                    value = (if (averagePnL >= 0) "+" else "") + formatPrice(averagePnL),
                    subtitle = "Net per transaksi",
                    modifier = Modifier.weight(1f),
                    color = if (averagePnL >= 0) ColorEmeraldWin else ColorCrimsonLoss
                )
                StatCard(
                    title = "Setup Unggulan",
                    value = if (setupPerformance.isNotEmpty()) setupPerformance.first().first else "-",
                    subtitle = "Profit tertinggi",
                    modifier = Modifier.weight(1f),
                    color = ColorGoldAccent
                )
            }
        }

        // GROWTH CURVE CHART
        GrowthCurveChart(trades = trades)

        // ADVANCED ANALYTICS METRICS
        AdvancedAnalyticsSection(trades = trades)

        // INTERACTIVE TRADING CALENDAR
        TradingCalendarSection(trades = trades)

        // SETUP PERFORMANCE DISTRIBUTION
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = ColorSurfaceSlate)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Performa Berdasarkan Setup",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ColorTextLight
                )
                Text(
                    text = "Pantau strategi dengan probabilitas keberhasilan tertinggi",
                    style = MaterialTheme.typography.bodySmall,
                    color = ColorTextMuted,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                if (setupPerformance.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Belum ada transaksi. Tekan FAB (+) di kanan bawah untuk mencatat trade baru.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ColorTextMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    setupPerformance.forEach { (setupName, stats) ->
                        val count = stats.first
                        val pnl = stats.second
                        val wr = stats.third

                        Column(modifier = Modifier.padding(vertical = 8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .background(
                                                color = if (pnl >= 0) ColorEmeraldWin else ColorCrimsonLoss,
                                                shape = CircleShape
                                            )
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = setupName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = ColorTextLight
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "($count trade)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ColorTextMuted
                                    )
                                }
                                Text(
                                    text = (if (pnl >= 0) "+" else "") + formatPrice(pnl),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (pnl >= 0) ColorEmeraldWin else ColorCrimsonLoss
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            // Simple Custom Bar
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(CircleShape)
                                    .background(ColorSlateBg)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(fraction = (wr / 100).toFloat())
                                        .fillMaxHeight()
                                        .clip(CircleShape)
                                        .background(
                                            brush = Brush.linearGradient(
                                                listOf(ColorPrimaryIndigo, if (pnl >= 0) ColorEmeraldWin else ColorCrimsonLoss)
                                            )
                                        )
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Text(
                                    text = "Win Rate: ${String.format("%.0f%%", wr)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ColorTextMuted
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    subtitle: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ColorSurfaceSlate),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, style = MaterialTheme.typography.labelSmall, color = ColorTextMuted, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = color)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = ColorTextMuted)
        }
    }
}

// ---------------- LIST OF TRADES (TAB 1) ----------------
@Composable
fun TradeListScreen(
    trades: List<Trade>,
    onDeleteTrade: (Trade) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var filterType by remember { mutableStateOf("ALL") } // "ALL", "LONG", "SHORT"
    var filterSetup by remember { mutableStateOf("ALL") } // "ALL", setups...

    val filteredTrades = remember(trades, searchQuery, filterType, filterSetup) {
        trades.filter {
            val matchesSearch = it.ticker.contains(searchQuery, ignoreCase = true) ||
                    it.notes.contains(searchQuery, ignoreCase = true)
            val matchesType = filterType == "ALL" || it.tradeType == filterType
            val matchesSetup = filterSetup == "ALL" || it.setup == filterSetup
            matchesSearch && matchesType && matchesSetup
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // Search & Filters Header
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            placeholder = { Text("Cari aset atau catatan jurnal...", color = ColorTextMuted) },
            leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = ColorTextMuted) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = ColorSurfaceSlate,
                unfocusedContainerColor = ColorSurfaceSlate,
                focusedBorderColor = ColorPrimaryIndigo,
                unfocusedBorderColor = ColorSurfaceSlate,
                focusedTextColor = ColorTextLight,
                unfocusedTextColor = ColorTextLight
            ),
            shape = RoundedCornerShape(16.dp),
            singleLine = true
        )

        // FILTER BUTTON ROWS
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("ALL", "LONG", "SHORT").forEach { type ->
                val isSelected = filterType == type
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) ColorPrimaryIndigo else ColorSurfaceSlate)
                        .bounceClick()
                        .clickable { filterType = type }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = type,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) ColorTextLight else ColorTextMuted
                    )
                }
            }
        }

        // Setup Quick Switcher Label
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Filter Setup:", style = MaterialTheme.typography.labelMedium, color = ColorTextMuted, fontWeight = FontWeight.Bold)
            var showSetupFiltersDropdown by remember { mutableStateOf(false) }
            Box {
                Row(
                    modifier = Modifier
                        .background(ColorSurfaceSlate, RoundedCornerShape(8.dp))
                        .bounceClick()
                        .clickable { showSetupFiltersDropdown = !showSetupFiltersDropdown }
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = filterSetup, style = MaterialTheme.typography.bodySmall, color = ColorTextLight, fontWeight = FontWeight.Bold)
                    Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null, tint = ColorTextLight)
                }

                if (showSetupFiltersDropdown) {
                    androidx.compose.material3.DropdownMenu(
                        expanded = showSetupFiltersDropdown,
                        onDismissRequest = { showSetupFiltersDropdown = false },
                        modifier = Modifier.background(ColorSurfaceSlate)
                    ) {
                        listOf("ALL", "Breakout", "Pullback", "Support/Resistance", "Trend Following", "Reversal", "Other").forEach { setup ->
                            androidx.compose.material3.DropdownMenuItem(
                                text = { Text(setup, color = ColorTextLight) },
                                onClick = {
                                    filterSetup = setup
                                    showSetupFiltersDropdown = false
                                }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (filteredTrades.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = ColorTextMuted
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Tidak ada transaksi yang cocok dengan filter aktif.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ColorTextMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filteredTrades, key = { it.id }) { trade ->
                    TradeListItem(
                        trade = trade,
                        onDeleteClick = { onDeleteTrade(trade) }
                    )
                }
            }
        }
    }
}

@Composable
fun TradeListItem(
    trade: Trade,
    onDeleteClick: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val isWin = trade.getPnl() >= 0

    val emotionColor = when (trade.emotion) {
        "Calm" -> ColorEmeraldWin
        "Disciplined" -> ColorPrimaryIndigo
        "Anxious" -> ColorGoldAccent
        "Greedy" -> ColorCrimsonLoss
        "FOMO" -> Color(0xFFC084FC) // Purple
        else -> ColorTextMuted
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .testTag("trade_card_${trade.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ColorSurfaceSlate),
        border = BorderStroke(
            width = if (expanded) 1.dp else 0.dp,
            color = if (isWin) ColorEmeraldWin.copy(alpha = 0.4f) else ColorCrimsonLoss.copy(alpha = 0.4f)
        )
    ) {
        Column(
            modifier = Modifier
                .bounceClick()
                .clickable { expanded = !expanded }
                .padding(16.dp)
        ) {
            // Main Closed View
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .background(
                                color = if (trade.tradeType == "LONG") ColorEmeraldWin.copy(alpha = 0.15f) else ColorCrimsonLoss.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = trade.tradeType,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (trade.tradeType == "LONG") ColorEmeraldWin else ColorCrimsonLoss,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = trade.ticker,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = ColorTextLight
                        )
                        Text(
                            text = trade.setup,
                            style = MaterialTheme.typography.bodySmall,
                            color = ColorTextMuted
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    val pnlText = (if (isWin) "+" else "") + formatPrice(trade.getPnl())
                    Text(
                        text = pnlText,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Black,
                        color = if (isWin) ColorEmeraldWin else ColorCrimsonLoss
                    )
                    Text(
                        text = "${String.format("%.1f%%", trade.getRoiPercent())} ROI",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isWin) ColorEmeraldWin.copy(alpha = 0.8f) else ColorCrimsonLoss.copy(alpha = 0.8f)
                    )
                }
            }

            // Expanding Drawer Details
            if (expanded) {
                Spacer(modifier = Modifier.height(14.dp))
                Divider(color = ColorSlateBg, thickness = 1.dp)
                Spacer(modifier = Modifier.height(12.dp))

                // Detail Grid Row
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("Entry Price", style = MaterialTheme.typography.labelSmall, color = ColorTextMuted)
                            Text(formatPrice(trade.entryPrice), style = MaterialTheme.typography.bodyMedium, color = ColorTextLight, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Exit Price", style = MaterialTheme.typography.labelSmall, color = ColorTextMuted)
                            Text(formatPrice(trade.exitPrice), style = MaterialTheme.typography.bodyMedium, color = ColorTextLight, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Volume (Size)", style = MaterialTheme.typography.labelSmall, color = ColorTextMuted)
                            Text(formatPrice(trade.quantity), style = MaterialTheme.typography.bodyMedium, color = ColorTextLight, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Metadata row containing Date and Emotion Tag
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID"))
                        Text(
                            text = sdf.format(Date(trade.date)),
                            style = MaterialTheme.typography.bodySmall,
                            color = ColorTextMuted
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Psikologi: ", style = MaterialTheme.typography.bodySmall, color = ColorTextMuted)
                            Box(
                                modifier = Modifier
                                    .background(emotionColor.copy(alpha = 0.15f), RoundedCornerShape(100.dp))
                                    .border(1.dp, emotionColor.copy(alpha = 0.4f), RoundedCornerShape(100.dp))
                                    .padding(horizontal = 10.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = trade.emotion,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = emotionColor,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Trade notes written by programmer/trader
                    if (trade.notes.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(ColorSlateBg, RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Column {
                                Text("Catatan Trading:", style = MaterialTheme.typography.labelSmall, color = ColorPrimaryIndigo, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = trade.notes,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ColorTextLight
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    // Action Buttons (Delete)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        IconButton(
                            onClick = onDeleteClick,
                            modifier = Modifier
                                .bounceClick()
                                .testTag("delete_trade_${trade.id}")
                                .background(ColorCrimsonLoss.copy(alpha = 0.15f), CircleShape)
                                .size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Hapus",
                                tint = ColorCrimsonLoss,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val sdf = SimpleDateFormat("dd MMM", Locale("id", "ID"))
                    Text(
                        text = sdf.format(Date(trade.date)) + " • " + trade.emotion,
                        style = MaterialTheme.typography.labelSmall,
                        color = ColorTextMuted
                    )
                    Icon(
                        imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = ColorTextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

// ---------------- COACH AI COUNSELLOR SCREEN (TAB 2) ----------------
@Composable
fun AiCoachScreen(
    trades: List<Trade>,
    aiState: AiAnalysisState,
    onAnalyzeClick: () -> Unit,
    onResetClick: () -> Unit
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // AI intro banner
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(8.dp, RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = ColorSurfaceSlate),
            border = BorderStroke(1.dp, ColorPrimaryIndigo.copy(alpha = 0.4f))
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(ColorPrimaryIndigo.copy(alpha = 0.2f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Face,
                        contentDescription = null,
                        tint = ColorPrimaryIndigo,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = "Asisten Psikologi & Setup AI",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ColorTextLight
                    )
                    Text(
                        text = "Biarkan Gemini menganalisis kelemahan eksekusi, keserakahan, fomo, dan efektivitas setup Anda.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ColorTextMuted
                    )
                }
            }
        }

        // Logic UI Switching
        when (aiState) {
            is AiAnalysisState.Idle -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Jurnal Trading Anda siap dianalisis!",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ColorTextLight
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Sebanyak ${trades.size} transaksi terkumpul di database untuk dievaluasi oleh Gemini AI milik Google.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ColorTextMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = onAnalyzeClick,
                        colors = ButtonDefaults.buttonColors(containerColor = ColorPrimaryIndigo),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .bounceClick()
                            .fillMaxWidth(0.8f)
                            .height(52.dp)
                            .testTag("ai_analyze_button"),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
                    ) {
                        Text("Analisis Kinerja dengan AI", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = ColorTextLight)
                    }
                }
            }

            is AiAnalysisState.Loading -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Custom breathing pulse/loader
                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .background(ColorPrimaryIndigo.copy(alpha = 0.2f), CircleShape)
                            .drawBehind {
                                drawCircle(
                                    color = ColorPrimaryIndigo,
                                    radius = size.minDimension / 2.3f,
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f)
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Loading",
                            tint = ColorPrimaryIndigo,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "Gemini sedang membaca pola akun Anda...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ColorTextLight,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Meneliti setup teratas & pengaruh emosi...",
                        style = MaterialTheme.typography.bodySmall,
                        color = ColorTextMuted
                    )

                    // Helpful Tips panel while loading
                    Spacer(modifier = Modifier.height(24.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(0.9f),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = ColorSurfaceSlate)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = ColorGoldAccent)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                "Tips Coach: Jangan pernah merisikoan modal lebih dari 2% per transaksi demi psikologi trading yang sehat.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ColorTextLight
                            )
                        }
                    }
                }
            }

            is AiAnalysisState.Success -> {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Laporan Analisis Gemini AI",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = ColorPrimaryIndigo
                        )
                        TextButton(
                            onClick = onResetClick,
                            modifier = Modifier.bounceClick()
                        ) {
                            Text("Reset Analisis", color = ColorCrimsonLoss, fontWeight = FontWeight.Bold)
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth().testTag("ai_result_card"),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = ColorSurfaceSlate),
                        border = BorderStroke(1.dp, ColorEmeraldWin.copy(alpha = 0.3f))
                    ) {
                        MarkdownText(
                            text = aiState.adviceMarkdown,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            }

            is AiAnalysisState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 30.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Gagal",
                        tint = ColorCrimsonLoss,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Analisis Gagal",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ColorTextLight
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = aiState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = ColorCrimsonLoss,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = onAnalyzeClick,
                        colors = ButtonDefaults.buttonColors(containerColor = ColorPrimaryIndigo),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.bounceClick()
                    ) {
                        Text("Coba Lagi", color = ColorTextLight, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// Custom Markdown component inside Compose for optimal flexibility and speed
@Composable
fun MarkdownText(text: String, modifier: Modifier = Modifier) {
    val lines = text.split("\n")
    Column(modifier = modifier) {
        for (line in lines) {
            when {
                line.startsWith("###") -> {
                    Text(
                        text = line.substringAfter("###").trim().removeSuffix("**").removePrefix("**"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = ColorPrimaryIndigo,
                        fontSize = 18.sp,
                        modifier = Modifier.padding(top = 14.dp, bottom = 6.dp)
                    )
                }
                line.startsWith("##") -> {
                    Text(
                        text = line.substringAfter("##").trim().removeSuffix("**").removePrefix("**"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = ColorGoldAccent,
                        fontSize = 20.sp,
                        modifier = Modifier.padding(top = 18.dp, bottom = 8.dp)
                    )
                }
                line.startsWith("#") -> {
                    Text(
                        text = line.substringAfter("#").trim().removeSuffix("**").removePrefix("**"),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Black,
                        color = ColorTextLight,
                        modifier = Modifier.padding(top = 22.dp, bottom = 10.dp)
                    )
                }
                line.startsWith("-") || line.startsWith("*") -> {
                    Row(
                        modifier = Modifier.padding(start = 8.dp).padding(vertical = 3.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "• ",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = ColorPrimaryIndigo
                        )
                        Text(
                            text = parseBoldText(line.removePrefix("-").removePrefix("*").trim()),
                            style = MaterialTheme.typography.bodyMedium,
                            color = ColorTextLight
                        )
                    }
                }
                line.trim().matches(Regex("^\\d+\\..*")) -> {
                    val number = line.substringBefore(".")
                    val content = line.substringAfter(".")
                    Row(
                        modifier = Modifier.padding(start = 8.dp).padding(vertical = 3.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "$number. ",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = ColorPrimaryIndigo
                        )
                        Text(
                            text = parseBoldText(content.trim()),
                            style = MaterialTheme.typography.bodyMedium,
                            color = ColorTextLight
                        )
                    }
                }
                line.trim().isEmpty() -> {
                    Spacer(modifier = Modifier.height(6.dp))
                }
                else -> {
                    Text(
                        text = parseBoldText(line.trim()),
                        style = MaterialTheme.typography.bodyMedium,
                        color = ColorTextLight,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
            }
        }
    }
}

fun parseBoldText(text: String): androidx.compose.ui.text.AnnotatedString {
    return buildAnnotatedString {
        var currentText = text
        val parts = currentText.split("**")
        for (i in parts.indices) {
            if (i % 2 == 1) {
                withStyle(style = SpanStyle(fontWeight = FontWeight.Black, color = ColorPrimaryIndigo)) {
                    append(parts[i])
                }
            } else {
                append(parts[i])
            }
        }
    }
}

// ---------------- DIALOG ADD TRANSACTION ----------------
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AddTradeDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, Double, Double, Double, String, String, String) -> Unit
) {
    var ticker by remember { mutableStateOf("") }
    var tradeType by remember { mutableStateOf("LONG") } // "LONG" (Buy), "SHORT" (Sell)
    var quantity by remember { mutableStateOf("") }
    var entryPrice by remember { mutableStateOf("") }
    var exitPrice by remember { mutableStateOf("") }
    var setup by remember { mutableStateOf("Pullback") }
    var emotion by remember { mutableStateOf("Calm") }
    var notes by remember { mutableStateOf("") }

    val setups = listOf("Breakout", "Pullback", "Support/Resistance", "Trend Following", "Reversal", "Other")
    val emotions = listOf("Calm", "Disciplined", "Anxious", "Greedy", "FOMO")

    var tickerError by remember { mutableStateOf(false) }
    var quantityError by remember { mutableStateOf(false) }
    var entryError by remember { mutableStateOf(false) }
    var exitError by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.95f)
                .padding(16.dp)
                .clip(RoundedCornerShape(24.dp))
                .shadow(24.dp),
            color = ColorSurfaceSlate
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header of dialog
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Catat Transaksi Baru",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = ColorTextLight
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.bounceClick()
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Tutup", tint = ColorTextMuted)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // TYPE TOGGLE ROW (LONG vs SHORT)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (tradeType == "LONG") ColorEmeraldWin else ColorSlateBg)
                            .border(1.dp, if (tradeType == "LONG") ColorEmeraldWin else ColorSurfaceSlate, RoundedCornerShape(12.dp))
                            .bounceClick()
                            .clickable { tradeType = "LONG" }
                            .padding(vertical = 12.dp)
                            .testTag("dialog_type_long"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Beli (LONG)", fontWeight = FontWeight.Bold, color = if (tradeType == "LONG") ColorSlateBg else ColorEmeraldWin)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (tradeType == "SHORT") ColorCrimsonLoss else ColorSlateBg)
                            .border(1.dp, if (tradeType == "SHORT") ColorCrimsonLoss else ColorSurfaceSlate, RoundedCornerShape(12.dp))
                            .bounceClick()
                            .clickable { tradeType = "SHORT" }
                            .padding(vertical = 12.dp)
                            .testTag("dialog_type_short"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Jual (SHORT)", fontWeight = FontWeight.Bold, color = if (tradeType == "SHORT") ColorSlateBg else ColorCrimsonLoss)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Asset Ticker Input
                OutlinedTextField(
                    value = ticker,
                    onValueChange = {
                        ticker = it
                        tickerError = false
                    },
                    label = { Text("Kode Aset (Ticker, e.g. BBCA, BTCUSD)") },
                    modifier = Modifier.fillMaxWidth().testTag("add_input_ticker"),
                    isError = tickerError,
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = ColorTextLight,
                        unfocusedTextColor = ColorTextLight,
                        focusedBorderColor = ColorPrimaryIndigo,
                        unfocusedBorderColor = ColorSlateBg
                    )
                )
                if (tickerError) {
                    Text("Kode aset tidak boleh kosong", color = ColorCrimsonLoss, style = MaterialTheme.typography.bodySmall)
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Volume / Qty Input
                OutlinedTextField(
                    value = quantity,
                    onValueChange = {
                        quantity = it
                        quantityError = false
                    },
                    label = { Text("Kuantitas (Lot / Unit)") },
                    modifier = Modifier.fillMaxWidth().testTag("add_input_quantity"),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = quantityError,
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = ColorTextLight,
                        unfocusedTextColor = ColorTextLight,
                        focusedBorderColor = ColorPrimaryIndigo,
                        unfocusedBorderColor = ColorSlateBg
                    )
                )
                if (quantityError) {
                    Text("Masukkan angka valid kuantitas", color = ColorCrimsonLoss, style = MaterialTheme.typography.bodySmall)
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Entry Price Input
                OutlinedTextField(
                    value = entryPrice,
                    onValueChange = {
                        entryPrice = it
                        entryError = false
                    },
                    label = { Text("Harga Entry (Beli / Short)") },
                    modifier = Modifier.fillMaxWidth().testTag("add_input_entry"),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = entryError,
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = ColorTextLight,
                        unfocusedTextColor = ColorTextLight,
                        focusedBorderColor = ColorPrimaryIndigo,
                        unfocusedBorderColor = ColorSlateBg
                    )
                )
                if (entryError) {
                    Text("Masukkan angka valid harga entry", color = ColorCrimsonLoss, style = MaterialTheme.typography.bodySmall)
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Exit Price Input
                OutlinedTextField(
                    value = exitPrice,
                    onValueChange = {
                        exitPrice = it
                        exitError = false
                    },
                    label = { Text("Harga Exit (Jual / Cover)") },
                    modifier = Modifier.fillMaxWidth().testTag("add_input_exit"),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = exitError,
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = ColorTextLight,
                        unfocusedTextColor = ColorTextLight,
                        focusedBorderColor = ColorPrimaryIndigo,
                        unfocusedBorderColor = ColorSlateBg
                    )
                )
                if (exitError) {
                    Text("Masukkan angka valid harga exit", color = ColorCrimsonLoss, style = MaterialTheme.typography.bodySmall)
                }

                Spacer(modifier = Modifier.height(16.dp))

                // SETUP PICKER (DROPDOWN-STYLE SELECTOR ROW)
                Text(
                    text = "Algoritma/Setup Strategi",
                    style = MaterialTheme.typography.bodySmall,
                    color = ColorTextMuted,
                    fontWeight = FontWeight.Bold
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    setups.forEach { s ->
                        val isSelected = setup == s
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) ColorPrimaryIndigo.copy(alpha = 0.2f) else ColorSlateBg)
                                .border(1.dp, if (isSelected) ColorPrimaryIndigo else Color.Transparent, RoundedCornerShape(8.dp))
                                .bounceClick()
                                .clickable { setup = s }
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = s,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) ColorPrimaryIndigo else ColorTextLight
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // EMOTION PSYCHOLOGY STATE ROW
                Text(
                    text = "Kondisi Mental / Psikologi",
                    style = MaterialTheme.typography.bodySmall,
                    color = ColorTextMuted,
                    fontWeight = FontWeight.Bold
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    emotions.forEach { em ->
                        val isSelected = emotion == em
                        val color = when (em) {
                            "Calm" -> ColorEmeraldWin
                            "Disciplined" -> ColorPrimaryIndigo
                            "Anxious" -> ColorGoldAccent
                            "Greedy" -> ColorCrimsonLoss
                            "FOMO" -> Color(0xFFC084FC)
                            else -> ColorTextMuted
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (isSelected) color.copy(alpha = 0.2f) else ColorSlateBg)
                                .border(1.dp, if (isSelected) color else Color.Transparent, RoundedCornerShape(20.dp))
                                .bounceClick()
                                .clickable { emotion = em }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = em,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isSelected) color else ColorTextLight
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Notes Description Field
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Asumsi Narasi / Catatan & Kesalahan Emosional") },
                    modifier = Modifier.fillMaxWidth().height(100.dp).testTag("add_input_notes"),
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = ColorTextLight,
                        unfocusedTextColor = ColorTextLight,
                        focusedBorderColor = ColorPrimaryIndigo,
                        unfocusedBorderColor = ColorSlateBg
                    )
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Dialog Action Buttons: Cancel and Save
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.bounceClick()
                    ) {
                        Text("Batal", color = ColorTextMuted, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            var valid = true
                            if (ticker.trim().isEmpty()) {
                                tickerError = true
                                valid = false
                            }
                            val qtyVal = quantity.toDoubleOrNull()
                            if (qtyVal == null || qtyVal <= 0) {
                                quantityError = true
                                valid = false
                            }
                            val entVal = entryPrice.toDoubleOrNull()
                            if (entVal == null || entVal <= 0) {
                                entryError = true
                                valid = false
                            }
                            val extVal = exitPrice.toDoubleOrNull()
                            if (extVal == null || extVal < 0) {
                                exitError = true
                                valid = false
                            }

                            if (valid) {
                                onSave(ticker, tradeType, qtyVal!!, entVal!!, extVal!!, setup, emotion, notes)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ColorPrimaryIndigo),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .bounceClick()
                            .testTag("dialog_save_button")
                    ) {
                        Text("Simpan Transaksi", color = ColorTextLight, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
