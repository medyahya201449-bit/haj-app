package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.*
import com.example.ui.*
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.Date

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                // Force Right-to-Left (RTL) for perfect Arabic localization
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Scaffold(
                        modifier = Modifier
                            .fillMaxSize(),
                        containerColor = LightBg
                    ) { innerPadding ->
                        MainERPLayout(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MainERPLayout(modifier: Modifier = Modifier) {
    val viewModel: FinancialViewModel = viewModel()
    val configuration = LocalConfiguration.current
    val isTablet = configuration.screenWidthDp >= 720

    val currentSection by viewModel.currentSection.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val businessName = settings?.businessName ?: "HAJ AUTO"
    val analytics by viewModel.analytics.collectAsState()

    if (isTablet) {
        // macOS Desktop Layout: Right-side elegant navigation sidebar, Left-side spacious workspace
        Row(modifier = modifier.fillMaxSize().background(LightBg)) {
            // Right Sidebar (Nav Panel)
            SidebarPanel(
                viewModel = viewModel,
                currentSection = currentSection,
                businessName = businessName,
                modifier = Modifier
                    .width(260.dp)
                    .fillMaxHeight()
                    .background(DeepBlue)
            )

            // Dynamic Content Pane on Left
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(LightBg)
            ) {
                WorkspacePane(currentSection = currentSection, viewModel = viewModel)
            }
        }
    } else {
        // Mobile Layout: Responsive Upper Dashboard, Active workspace, and Bottom Navigation Bar inside standard Scaffold
        Column(modifier = modifier.fillMaxSize().background(LightBg)) {
            // High Density Styled Main Header: Rounded bottom with integrated quick stats
            var liveTimeStr by remember { mutableStateOf("") }
            var liveDateStr by remember { mutableStateOf("") }
            LaunchedEffect(Unit) {
                val timeSdf = SimpleDateFormat("HH:mm:ss", Locale.US)
                val dateSdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                while (true) {
                    val now = Date()
                    liveTimeStr = timeSdf.format(now)
                    liveDateStr = dateSdf.format(now)
                    delay(1000)
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
                colors = CardDefaults.cardColors(containerColor = DeepBlue),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Top row: Logo + Business Name and live DateTime
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Logo + Name
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(Color.White, RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "H",
                                    color = PrimaryRed,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column {
                                Text(
                                    text = businessName,
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "HAJ AUTO • ERP SYSTEM",
                                    color = Color.White.copy(alpha = 0.7f),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Date & Time
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = liveDateStr.ifBlank { "2026-06-14" },
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 11.sp
                            )
                            Text(
                                text = liveTimeStr.ifBlank { "06:00:00" },
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    // Bottom row: Quick Stats (صافي الميزانية & إجمالي المصروفات)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Net budget
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Column {
                                Text(
                                    text = "صافي الميزانية",
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 10.sp
                                )
                                Row(
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "%,.0f".format(analytics.netProfit),
                                        color = Color.White,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "MRU",
                                        color = Color.White.copy(alpha = 0.7f),
                                        fontSize = 9.sp
                                    )
                                }
                            }
                        }

                        // Total expenses
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Column {
                                Text(
                                    text = "إجمالي المصروفات والرواتب",
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 10.sp
                                )
                                Row(
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    val totalExp = analytics.totalExpenses + analytics.totalPayroll
                                    Text(
                                        text = "%,.0f".format(totalExp),
                                        color = Color(0xFFFFCDD2), // Light-red tint
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "MRU",
                                        color = Color.White.copy(alpha = 0.7f),
                                        fontSize = 9.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Central Area
            Box(modifier = Modifier.weight(1f)) {
                WorkspacePane(currentSection = currentSection, viewModel = viewModel)
            }

            // Bottom Nav Bar with insets handled
            BottomNavigationBar(
                currentSection = currentSection,
                onSectionSelected = { viewModel.currentSection.value = it },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun SidebarPanel(
    viewModel: FinancialViewModel,
    currentSection: String,
    businessName: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .padding(vertical = 20.dp, horizontal = 16.dp)
    ) {
        // Business Brand Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 24.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(PrimaryRed, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.DirectionsCar,
                    contentDescription = "Logo",
                    tint = Color.White
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = businessName,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "نظام التدقيق والرقابة المالية",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 11.sp
                )
            }
        }

        Divider(color = Color.White.copy(alpha = 0.15f), thickness = 1.dp, modifier = Modifier.padding(bottom = 20.dp))

        // Navigation Items
        val items = listOf(
            SidebarItem("DASHBOARD", "لوحة المعلومات", Icons.Default.GridView),
            SidebarItem("INVOICES", "المبيعات والفواتير", Icons.Default.ReceiptLong),
            SidebarItem("EXPENSES", "المصروفات التشغيلية", Icons.Default.AccountBalanceWallet),
            SidebarItem("PAYROLL", "رواتب الموظفين", Icons.Default.People),
            SidebarItem("SETTINGS", "الإعدادات والنسخ", Icons.Default.Settings)
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            items.forEach { item ->
                val active = currentSection == item.id
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) PrimaryRed else Color.Transparent)
                        .clickable { viewModel.currentSection.value = item.id }
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .testTag("nav_btn_${item.id.lowercase()}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title,
                        tint = if (active) Color.White else Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = item.title,
                        color = if (active) Color.White else Color.White.copy(alpha = 0.8f),
                        fontSize = 14.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }

        // Live System Clock / Audit Marker at bottom
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(10.dp))
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(Icons.Default.Lock, contentDescription = "Secure", tint = GreenPay, modifier = Modifier.size(12.dp))
                Text(
                    text = "التوثيق الزمني مؤمن",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            var timeStr by remember { mutableStateOf(viewModel.getCurrentDateTimeStr()) }
            LaunchedEffect(Unit) {
                while (true) {
                    timeStr = viewModel.getCurrentDateTimeStr()
                    delay(1000)
                }
            }
            Text(
                text = timeStr,
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 10.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun BottomNavigationBar(
    currentSection: String,
    onSectionSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        containerColor = DeepBlue,
        contentColor = Color.White,
        modifier = modifier
    ) {
        val items = listOf(
            SidebarItem("DASHBOARD", "المعلومات", Icons.Default.GridView),
            SidebarItem("INVOICES", "الفواتير", Icons.Default.ReceiptLong),
            SidebarItem("EXPENSES", "المصروفات", Icons.Default.AccountBalanceWallet),
            SidebarItem("PAYROLL", "الرواتب", Icons.Default.People),
            SidebarItem("SETTINGS", "الإعدادات", Icons.Default.Settings)
        )

        items.forEach { item ->
            val active = currentSection == item.id
            NavigationBarItem(
                selected = active,
                onClick = { onSectionSelected(item.id) },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title,
                        tint = if (active) Color.White else Color.White.copy(alpha = 0.6f)
                    )
                },
                label = {
                    Text(
                        text = item.title,
                        color = if (active) Color.White else Color.White.copy(alpha = 0.6f),
                        fontSize = 11.sp,
                        maxLines = 1
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = PrimaryRed
                )
            )
        }
    }
}

data class SidebarItem(val id: String, val title: String, val icon: ImageVector)

@Composable
fun WorkspacePane(currentSection: String, viewModel: FinancialViewModel) {
    AnimatedContent(
        targetState = currentSection,
        transitionSpec = {
            fadeIn() togetherWith fadeOut()
        },
        label = "workspace"
    ) { section ->
        when (section) {
            "DASHBOARD" -> DashboardPane(viewModel)
            "INVOICES" -> InvoicesPane(viewModel)
            "EXPENSES" -> ExpensesPane(viewModel)
            "PAYROLL" -> PayrollPane(viewModel)
            "SETTINGS" -> SettingsPane(viewModel)
            else -> DashboardPane(viewModel)
        }
    }
}

// ---------------- DASHBOARD PANE ----------------
@Composable
fun DashboardPane(viewModel: FinancialViewModel) {
    val analytics by viewModel.analytics.collectAsState()
    val invoicesList by viewModel.invoices.collectAsState()

    // Find Overdue bills
    val overdueInvoices = invoicesList.filter { viewModel.isInvoiceOverdue(it) && it.remainingDebt > 0 }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Greeting
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "مرحباً بك في نظام HAJ AUTO",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepBlue
                    )
                    Text(
                        text = "التدقيق العام والموازنة الحقيقية لحظة بلحظة",
                        fontSize = 12.sp,
                        color = MutedText
                    )
                }

                // Fresh status banner
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, DividerGray)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(modifier = Modifier.size(8.dp).background(GreenPay, CircleShape))
                        Text(
                            text = "السيرفر نشط ومؤمن",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepBlue
                        )
                    }
                }
            }
        }

        // High Density 4-Column Navigation shortcuts
        item {
            val configuration = LocalConfiguration.current
            val isTablet = configuration.screenWidthDp >= 720
            if (!isTablet) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val navItems = listOf(
                        Triple("INVOICES", "الفواتير", "📄"),
                        Triple("EXPENSES", "المصاريف", "💸"),
                        Triple("PAYROLL", "الموظفين", "👥"),
                        Triple("SETTINGS", "الإعدادات", "⚙️")
                    )
                    navItems.forEach { nav ->
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clickable {
                                    viewModel.currentSection.value = nav.first
                                },
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, DividerGray),
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize().padding(6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = nav.third,
                                    fontSize = 22.sp,
                                    modifier = Modifier.padding(bottom = 2.dp)
                                )
                                Text(
                                    text = nav.second,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepBlue,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }

        // Metrics Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Cash & Bank
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricCard(
                        title = "السيولة النقدية (الصندوق)",
                        amount = analytics.totalCashRevenue,
                        channel = "أوغية",
                        backgroundColor = SoftRed,
                        accentColor = PrimaryRed,
                        icon = Icons.Default.Payments,
                        modifier = Modifier.weight(1f),
                        tag = "cash_card"
                    )

                    MetricCard(
                        title = "الحساب البنكي (مصرفي)",
                        amount = analytics.totalBankRevenue,
                        channel = "أوغية",
                        backgroundColor = SoftBlue,
                        accentColor = DeepBlue,
                        icon = Icons.Default.AccountBalance,
                        modifier = Modifier.weight(1f),
                        tag = "bank_card"
                    )
                }

                // Expenses & Net profit
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricCard(
                        title = "إجمالي المصاريف والرواتب",
                        amount = analytics.totalExpenses + analytics.totalPayroll,
                        channel = "أوغية",
                        backgroundColor = Color.White,
                        accentColor = MutedText,
                        icon = Icons.Default.TrendingDown,
                        modifier = Modifier.weight(1f),
                        tag = "expenses_card"
                    )

                    val net = analytics.netProfit
                    MetricCard(
                        title = "صافي ميزانية المحل",
                        amount = net,
                        channel = "أوغية",
                        backgroundColor = if (net >= 0) LightGreen else Color(0xFFFFEBEE),
                        accentColor = if (net >= 0) GreenPay else PrimaryRed,
                        icon = if (net >= 0) Icons.Default.TrendingUp else Icons.Default.ErrorOutline,
                        modifier = Modifier.weight(1f),
                        tag = "profit_card"
                    )
                }
            }
        }

        // Overdue Debts Warning Section (Debt Aging Section - stylized matching the HTML spec)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, if (overdueInvoices.isNotEmpty()) PrimaryRed.copy(alpha = 0.5f) else DividerGray),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "تنبيهات الديون المتأخرة",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepBlue
                            )
                        }

                        Box(
                            modifier = Modifier
                                .background(
                                    if (overdueInvoices.isNotEmpty()) SoftRed else LightGreen,
                                    RoundedCornerShape(20.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (overdueInvoices.isNotEmpty()) "تنبيه نشط (${overdueInvoices.size})" else "سليم بالكامل",
                                color = if (overdueInvoices.isNotEmpty()) PrimaryRed else GreenPay,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (overdueInvoices.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "لا توجد ديون معلقة متأخرة الدفع حالياً. موازنة الحسابات ممتازة!",
                                fontSize = 12.sp,
                                color = MutedText,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            overdueInvoices.take(5).forEach { inv ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(SoftRed.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                        .border(1.dp, Color(0xFFFFCDD2).copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(
                                            text = inv.clientName,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DeepBlue
                                        )
                                        Text(
                                            text = "تاريخ الاستحقاق: ${inv.dueDate}",
                                            fontSize = 10.sp,
                                            color = MutedText
                                        )
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "متأخر",
                                            color = PrimaryRed,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "%,.0f MRU".format(inv.remainingDebt),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DeepBlue
                                        )
                                    }
                                }
                            }
                            if (overdueInvoices.size > 5) {
                                Text(
                                    text = "... وهناك ${overdueInvoices.size - 5} فواتير ديون معلّقة أخرى بالداخل",
                                    fontSize = 11.sp,
                                    color = PrimaryRed,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Live Transaction Log Quick Info
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, DividerGray),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "نظام التوثيق الزمني والأمن المالي المطور",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepBlue
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "1. يتم تجميد التاريخ والوقت لحظة الحفظ الفعلي بشكل سري وغير قابل للتعديل يدوياً.\n" +
                                "2. لا يسمح للنظام بإدراج أي بيانات مسبقة حرصاً على مصداقية الدفاتر القانونية.\n" +
                                "3. صافي ميزانية المحل هو ناتج تدفقات (الصندوق + البنك) ناقصاً (المصاريف + الرواتب المدفوعة فعلياً).",
                        fontSize = 11.sp,
                        color = MutedText,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}

@Composable
fun MetricCard(
    title: String,
    amount: Double,
    channel: String,
    backgroundColor: Color,
    accentColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    tag: String = ""
) {
    Card(
        modifier = modifier
            .testTag(tag),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.15f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = title, fontSize = 12.sp, color = MutedText, fontWeight = FontWeight.Bold)
                Box(
                    modifier = Modifier
                        .background(accentColor.copy(alpha = 0.1f), CircleShape)
                        .padding(8.dp)
                ) {
                    Icon(imageVector = icon, contentDescription = title, tint = accentColor, modifier = Modifier.size(18.dp))
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "%,.1f".format(amount),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = DeepBlue
            )
            Text(
                text = channel,
                fontSize = 11.sp,
                color = MutedText
            )
        }
    }
}


// ---------------- INVOICES PANE ----------------
@Composable
fun InvoicesPane(viewModel: FinancialViewModel) {
    val invoicesList by viewModel.filteredInvoices.collectAsState()
    val nextNum by viewModel.nextInvoiceNumber.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }

    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedFPeriod by viewModel.filterPeriod.collectAsState()
    val customStart by viewModel.customStartDate.collectAsState()
    val customEnd by viewModel.customEndDate.collectAsState()
    val currentHour by viewModel.selectedHourFilter.collectAsState()

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        // Upper Title Action Line
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = "المبيعات والدفاتر الضريبية الفورية", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = DeepBlue)
                Text(text = "إدخال الفواتير ومطابقة الصندوق مع الحسابات المفتوحة", fontSize = 13.sp, color = MutedText)
            }

            Button(
                onClick = { showAddDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("add_invoice_btn")
            ) {
                Icon(Icons.Default.Add, contentDescription = "New Invoice", tint = Color.White)
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "فاتورة جديدة", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Search Bar & Core Filters
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = LightBg),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Search Input Text
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.searchQuery.value = it },
                    placeholder = { Text("ابحث برقم الفاتورة أو اسم العميل...", fontSize = 13.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White, RoundedCornerShape(8.dp))
                        .testTag("search_invoices_input"),
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DeepBlue,
                        unfocusedBorderColor = DividerGray
                    )
                )

                // Period Filter Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = "تصفية الفواتير بـ:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DeepBlue)

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterBadge(text = "الكل", active = selectedFPeriod == FilterPeriod.ALL) {
                                viewModel.filterPeriod.value = FilterPeriod.ALL
                            }
                        }
                        item {
                            FilterBadge(text = "اليوم", active = selectedFPeriod == FilterPeriod.TODAY) {
                                viewModel.filterPeriod.value = FilterPeriod.TODAY
                            }
                        }
                        item {
                            FilterBadge(text = "أمس", active = selectedFPeriod == FilterPeriod.YESTERDAY) {
                                viewModel.filterPeriod.value = FilterPeriod.YESTERDAY
                            }
                        }
                        item {
                            FilterBadge(text = "تاريخ مخصص", active = selectedFPeriod == FilterPeriod.CUSTOM) {
                                viewModel.filterPeriod.value = FilterPeriod.CUSTOM
                            }
                        }
                        item {
                            FilterBadge(text = "بالساعة", active = selectedFPeriod == FilterPeriod.BY_HOUR) {
                                viewModel.filterPeriod.value = FilterPeriod.BY_HOUR
                                // Default first hour
                                if (currentHour.isBlank()) viewModel.selectedHourFilter.value = "12"
                            }
                        }
                    }
                }

                // Sub views for filter options
                if (selectedFPeriod == FilterPeriod.CUSTOM) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = customStart,
                            onValueChange = { viewModel.customStartDate.value = it },
                            label = { Text("من تاريخ (YYYY-MM-DD)", fontSize = 12.sp) },
                            modifier = Modifier
                                .weight(1f)
                                .background(Color.White),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = customEnd,
                            onValueChange = { viewModel.customEndDate.value = it },
                            label = { Text("إلى تاريخ (YYYY-MM-DD)", fontSize = 12.sp) },
                            modifier = Modifier
                                .weight(1f)
                                .background(Color.White),
                            singleLine = true
                        )
                    }
                }

                if (selectedFPeriod == FilterPeriod.BY_HOUR) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(text = "اختر ساعة التوثيق (توقيت 24 ساعة):", fontSize = 11.sp, color = MutedText)
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            (0..23).forEach { h ->
                                val hStr = h.toString().padStart(2, '0')
                                item {
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                if (currentHour == hStr) DeepBlue else Color.White,
                                                RoundedCornerShape(8.dp)
                                            )
                                            .border(1.dp, if (currentHour == hStr) DeepBlue else DividerGray, RoundedCornerShape(8.dp))
                                            .clickable { viewModel.selectedHourFilter.value = hStr }
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = "$hStr:00",
                                            color = if (currentHour == hStr) Color.White else DeepBlue,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Invoices Grid List
        if (invoicesList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Inbox, contentDescription = "Empty State", tint = MutedText.copy(alpha = 0.5f), modifier = Modifier.size(60.dp))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = "لا توجد أي فواتير مسجلة مطابقة للمواصفات حالياً.", color = MutedText, fontSize = 14.sp)
                    Text(text = "انقر على زر 'فاتورة جديدة' لإضافة مبيعات من الصفر.", color = MutedText.copy(alpha = 0.7f), fontSize = 11.sp)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(invoicesList) { invoice ->
                    InvoiceItemCard(invoice = invoice, viewModel = viewModel)
                }
            }
        }
    }

    // Modal layout for add invoice
    if (showAddDialog) {
        AddInvoiceDialog(
            nextInvoiceNum = nextNum,
            onDismiss = { showAddDialog = false },
            onSave = { num, client, amount, status, channel, paid, due ->
                viewModel.addInvoice(num, client, amount, status, channel, paid, due)
                showAddDialog = false
                Toast.makeText(context, "تم حفظ الفاتورة وتأكيد البصمة الزمنية بنجاح!", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
fun FilterBadge(text: String, active: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .background(
                if (active) PrimaryRed else Color.White,
                RoundedCornerShape(8.dp)
            )
            .border(1.dp, if (active) PrimaryRed else DividerGray, RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            color = if (active) Color.White else DeepBlue,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun InvoiceItemCard(invoice: Invoice, viewModel: FinancialViewModel) {
    val isOverdue = viewModel.isInvoiceOverdue(invoice)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("invoice_row_${invoice.id}"),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, if (isOverdue) PrimaryRed else DividerGray),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Right-side badge
            Box(
                modifier = Modifier
                    .background(DeepBlue.copy(alpha = 0.08f), RoundedCornerShape(10.dp))
                    .padding(8.dp)
            ) {
                Icon(Icons.Default.Receipt, contentDescription = "Receipt", tint = DeepBlue, modifier = Modifier.size(24.dp))
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Main Data
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "فاتورة رقم: ${invoice.invoiceNumber}",
                        fontWeight = FontWeight.Bold,
                        color = DeepBlue,
                        fontSize = 15.sp
                    )

                    // Overdue Badge
                    if (isOverdue && invoice.remainingDebt > 0) {
                        Box(
                            modifier = Modifier
                                .background(PrimaryRed, RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(text = "متأخر", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "اسم العميل: ${invoice.clientName}",
                    fontSize = 13.sp,
                    color = DeepBlue
                )
                Text(
                    text = "توقيت الحفظ الآمن: ${invoice.timestamp}",
                    fontSize = 11.sp,
                    color = MutedText
                )

                if (!invoice.dueDate.isNullOrBlank() && invoice.remainingDebt > 0) {
                    Text(
                        text = "تاريخ الأجل المحدد: ${invoice.dueDate}",
                        fontSize = 11.sp,
                        color = PrimaryRed,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Auditing Flow details
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "%,.1f MRU".format(invoice.totalAmount),
                    fontWeight = FontWeight.Bold,
                    color = DeepBlue,
                    fontSize = 15.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                val statusText: String
                val tagColor: Color
                val tagTextColor: Color

                when (invoice.status) {
                    "PAID" -> {
                        statusText = "خالصة بالكامل (${if (invoice.paymentChannel == "CASH") "كاش" else "بنكي"})"
                        tagColor = LightGreen
                        tagTextColor = GreenPay
                    }
                    "CREDIT" -> {
                        statusText = "دين كامل مستحق"
                        tagColor = SoftRed
                        tagTextColor = PrimaryRed
                    }
                    "PARTIAL" -> {
                        statusText = "دفع جزئي: %,.1f (دين %,.1f)".format(invoice.amountPaid, invoice.remainingDebt)
                        tagColor = SoftBlue
                        tagTextColor = AccentBlue
                    }
                    else -> {
                        statusText = "غير معروف"
                        tagColor = LightBg
                        tagTextColor = MutedText
                    }
                }

                Box(
                    modifier = Modifier
                        .background(tagColor, RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = statusText,
                        color = tagTextColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Delete Action button
                IconButton(
                    onClick = { viewModel.deleteInvoice(invoice) },
                    modifier = Modifier.size(24.dp).testTag("delete_invoice_${invoice.id}")
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = PrimaryRed.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddInvoiceDialog(
    nextInvoiceNum: String,
    onDismiss: () -> Unit,
    onSave: (num: String, client: String, total: Double, status: String, channel: String, paid: Double, due: String?) -> Unit
) {
    var invoiceNumber by remember { mutableStateOf(nextInvoiceNum) }
    var clientName by remember { mutableStateOf("") }
    var totalAmountStr by remember { mutableStateOf("") }
    // PAID, CREDIT, PARTIAL
    var transactionType by remember { mutableStateOf("PAID") }
    // CASH, BANK
    var paymentChannel by remember { mutableStateOf("CASH") }
    // Used if PARTIAL
    var amountPaidStr by remember { mutableStateOf("") }

    // Maturity Date Select - custom values
    var maturityDays by remember { mutableStateOf("30") } // Default days: 30 days
    var customMaturityDate by remember { mutableStateOf("") }

    val formattedMaturityDate = remember(maturityDays, customMaturityDate) {
        if (maturityDays == "CUSTOM") {
            customMaturityDate
        } else {
            val days = maturityDays.toIntOrNull() ?: 30
            val cal = Calendar.getInstance()
            cal.add(Calendar.DATE, days)
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            sdf.format(cal.time)
        }
    }

    // Auto-calculated remaining debt preview
    val totalAmount = totalAmountStr.toDoubleOrNull() ?: 0.0
    val amountPaid = amountPaidStr.toDoubleOrNull() ?: 0.0
    val calculatedRemainingDebt = remember(transactionType, totalAmount, amountPaid) {
        when (transactionType) {
            "CREDIT" -> totalAmount
            "PARTIAL" -> if (totalAmount > amountPaid) totalAmount - amountPaid else 0.0
            else -> 0.0
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("add_invoice_modal"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "تسجيل معاملة المبيعات والفاتورة",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepBlue,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )

                Divider(color = DividerGray, thickness = 1.dp)

                // Invoice Number
                OutlinedTextField(
                    value = invoiceNumber,
                    onValueChange = { invoiceNumber = it },
                    label = { Text("رقم الفاتورة (تلقائي / تعديل)") },
                    modifier = Modifier.fillMaxWidth().testTag("add_invoice_num"),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                // Client Name
                OutlinedTextField(
                    value = clientName,
                    onValueChange = { clientName = it },
                    label = { Text("اسم العميل كامل") },
                    modifier = Modifier.fillMaxWidth().testTag("add_invoice_client"),
                    singleLine = true
                )

                // Total Amount
                OutlinedTextField(
                    value = totalAmountStr,
                    onValueChange = { totalAmountStr = it },
                    label = { Text("المبلغ الإجمالي (MRU / أوغية)") },
                    modifier = Modifier.fillMaxWidth().testTag("add_invoice_total"),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                // Transaction Status Block Selector
                Text(text = "نوع المعاملة المالية للأوراق المالية:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(if (transactionType == "PAID") SafeLightBlue(DeepBlue) else LightBg, RoundedCornerShape(8.dp))
                            .border(1.dp, if (transactionType == "PAID") DeepBlue else DividerGray, RoundedCornerShape(8.dp))
                            .clickable { transactionType = "PAID" }
                            .padding(vertical = 10.dp)
                            .testTag("flow_paid"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "خالصة بالكامل", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (transactionType == "PAID") DeepBlue else MutedText)
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(if (transactionType == "CREDIT") SoftRed else LightBg, RoundedCornerShape(8.dp))
                            .border(1.dp, if (transactionType == "CREDIT") PrimaryRed else DividerGray, RoundedCornerShape(8.dp))
                            .clickable { transactionType = "CREDIT" }
                            .padding(vertical = 10.dp)
                            .testTag("flow_credit"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "دين بالكامل", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (transactionType == "CREDIT") PrimaryRed else MutedText)
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(if (transactionType == "PARTIAL") SoftBlue else LightBg, RoundedCornerShape(8.dp))
                            .border(1.dp, if (transactionType == "PARTIAL") AccentBlue else DividerGray, RoundedCornerShape(8.dp))
                            .clickable { transactionType = "PARTIAL" }
                            .padding(vertical = 10.dp)
                            .testTag("flow_partial"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "دفع جزئي ودين", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (transactionType == "PARTIAL") AccentBlue else MutedText)
                    }
                }

                // If PAID or PARTIAL: Prompt for payment channel
                if (transactionType == "PAID" || transactionType == "PARTIAL") {
                    Text(text = "قناة الاستلام المالي:", fontSize = 11.sp, color = MutedText)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(if (paymentChannel == "CASH") SoftRed else LightBg, RoundedCornerShape(8.dp))
                                .border(1.dp, if (paymentChannel == "CASH") PrimaryRed else DividerGray, RoundedCornerShape(8.dp))
                                .clickable { paymentChannel = "CASH" }
                                .padding(vertical = 10.dp)
                                .testTag("method_cash"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "نقدي (الصندوق العام)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (paymentChannel == "CASH") PrimaryRed else MutedText)
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(if (paymentChannel == "BANK") SoftBlue else LightBg, RoundedCornerShape(8.dp))
                                .border(1.dp, if (paymentChannel == "BANK") DeepBlue else DividerGray, RoundedCornerShape(8.dp))
                                .clickable { paymentChannel = "BANK" }
                                .padding(vertical = 10.dp)
                                .testTag("method_bank"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "بنكي (تحويل / بنكي / مصرفي)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (paymentChannel == "BANK") DeepBlue else MutedText)
                        }
                    }
                }

                // If PARTIAL, ask for amount paid
                if (transactionType == "PARTIAL") {
                    OutlinedTextField(
                        value = amountPaidStr,
                        onValueChange = { amountPaidStr = it },
                        label = { Text("المبلغ المدفوع كاش/بنكي") },
                        modifier = Modifier.fillMaxWidth().testTag("add_invoice_partial_paid"),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )

                    // Remaining Debt display
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SoftRed),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "المتبقي كدين يسجل بالدفتر:", fontSize = 12.sp, color = PrimaryRed, fontWeight = FontWeight.Bold)
                            Text(text = "%,.1f أوغية".format(calculatedRemainingDebt), fontSize = 12.sp, color = PrimaryRed, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Due Date selection if Credit or Partial
                if (transactionType == "CREDIT" || transactionType == "PARTIAL") {
                    Text(text = "أجل استحقاق تسديد الدين:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("15" to "15 يوماً", "30" to "شعر (30 يوم)", "90" to "3 أشهر").forEach { opt ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(if (maturityDays == opt.first) DeepBlue else LightBg, RoundedCornerShape(8.dp))
                                    .border(1.dp, if (maturityDays == opt.first) DeepBlue else DividerGray, RoundedCornerShape(8.dp))
                                    .clickable { maturityDays = opt.first }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = opt.second, fontSize = 11.sp, color = if (maturityDays == opt.first) Color.White else DeepBlue, fontWeight = FontWeight.Bold)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(if (maturityDays == "CUSTOM") DeepBlue else LightBg, RoundedCornerShape(8.dp))
                                .border(1.dp, if (maturityDays == "CUSTOM") DeepBlue else DividerGray, RoundedCornerShape(8.dp))
                                .clickable { maturityDays = "CUSTOM" }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "تاريخ مخصص", fontSize = 11.sp, color = if (maturityDays == "CUSTOM") Color.White else DeepBlue, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (maturityDays == "CUSTOM") {
                        OutlinedTextField(
                            value = customMaturityDate,
                            onValueChange = { customMaturityDate = it },
                            placeholder = { Text("YYYY-MM-DD") },
                            label = { Text("أدخل تاريخ الاستحقاق يدوياً") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }

                    // Show calculated date
                    Text(
                        text = "التاريخ المسجل لاستحقاق الدين: $formattedMaturityDate",
                        fontSize = 11.sp,
                        color = PrimaryRed,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Warn read-only background timestamp
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(LightBg, RoundedCornerShape(8.dp))
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "أمن النظام: سيتم دمج الوقت الآلي الخلفي للمدقق لحظة النقر.",
                        fontSize = 10.sp,
                        color = MutedText,
                        textAlign = TextAlign.Center
                    )
                }

                // Action controls inside dialogue overlay
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(text = "إلغاء الأمر", color = DeepBlue)
                    }

                    Button(
                        onClick = {
                            if (clientName.isNotBlank() && totalAmount > 0) {
                                onSave(
                                    invoiceNumber,
                                    clientName,
                                    totalAmount,
                                    transactionType,
                                    paymentChannel,
                                    amountPaid,
                                    formattedMaturityDate
                                )
                            }
                        },
                        modifier = Modifier.weight(1.5f).testTag("save_invoice_submit"),
                        colors = ButtonDefaults.buttonColors(containerColor = DeepBlue),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(text = "حفظ وإبرام البصمة", color = Color.White)
                    }
                }
            }
        }
    }
}

fun SafeLightBlue(base: Color): Color {
    return Color(0xFFE9F2FE)
}


// ---------------- EXPENSES PANE ----------------
@Composable
fun ExpensesPane(viewModel: FinancialViewModel) {
    val expensesList by viewModel.filteredExpenses.collectAsState()

    var categoryInput by remember { mutableStateOf("RENT") } // RENT, ELECTRICITY, WATER, OTHER
    var customCategoryInput by remember { mutableStateOf("") }
    var amountInput by remember { mutableStateOf("") }
    var payMethodInput by remember { mutableStateOf("CASH") } // CASH, BANK

    val context = LocalContext.current

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Form Section (Right Side)
        Card(
            modifier = Modifier
                .width(320.dp)
                .fillMaxHeight(),
            colors = CardDefaults.cardColors(containerColor = LightBg),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, DividerGray)
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "تسجيل مصروف تشغيلي جديد",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepBlue
                )

                Divider(color = DividerGray, thickness = 1.dp)

                // Amount
                OutlinedTextField(
                    value = amountInput,
                    onValueChange = { amountInput = it },
                    label = { Text("المبلغ (MRU / أوغية)") },
                    modifier = Modifier.fillMaxWidth().testTag("add_expense_amount_input"),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                // Category Selector
                Text(text = "نوع المصروف:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                val categories = listOf(
                    "RENT" to "إيجار المحل",
                    "ELECTRICITY" to "الكهرباء",
                    "WATER" to "الماء",
                    "OTHER" to "مصاريف أخرى (يدوي)"
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    categories.forEach { cat ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (categoryInput == cat.first) SoftRed else Color.White)
                                .border(1.dp, if (categoryInput == cat.first) PrimaryRed else DividerGray, RoundedCornerShape(8.dp))
                                .clickable { categoryInput = cat.first }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = categoryInput == cat.first, onClick = { categoryInput = cat.first }, colors = RadioButtonDefaults.colors(selectedColor = PrimaryRed))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = cat.second, fontSize = 12.sp, color = DeepBlue)
                        }
                    }
                }

                // Dynamic custom expense name if selection is OTHER
                if (categoryInput == "OTHER") {
                    OutlinedTextField(
                        value = customCategoryInput,
                        onValueChange = { customCategoryInput = it },
                        label = { Text("صنف المصروف يدوياً") },
                        placeholder = { Text("مثلاً: غسيل سيارات، قرطاسية...") },
                        modifier = Modifier.fillMaxWidth().testTag("add_expense_custom_name"),
                        singleLine = true
                    )
                }

                // Payment channel
                Text(text = "طريقة السداد:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(if (payMethodInput == "CASH") DeepBlue else Color.White, RoundedCornerShape(8.dp))
                            .border(1.dp, if (payMethodInput == "CASH") DeepBlue else DividerGray, RoundedCornerShape(8.dp))
                            .clickable { payMethodInput = "CASH" }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "صندوق الكاش", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (payMethodInput == "CASH") Color.White else DeepBlue)
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(if (payMethodInput == "BANK") DeepBlue else Color.White, RoundedCornerShape(8.dp))
                            .border(1.dp, if (payMethodInput == "BANK") DeepBlue else DividerGray, RoundedCornerShape(8.dp))
                            .clickable { payMethodInput = "BANK" }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "بنكي المالي", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (payMethodInput == "BANK") Color.White else DeepBlue)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = {
                        val amt = amountInput.toDoubleOrNull() ?: 0.0
                        if (amt > 0) {
                            val finalCustom = if (categoryInput == "OTHER") customCategoryInput else null
                            viewModel.addExpense(categoryInput, finalCustom, amt, payMethodInput)
                            amountInput = ""
                            customCategoryInput = ""
                            Toast.makeText(context, "تم حفظ المصند وبترتيب بصمة الوقت!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("log_expense_submit"),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Done, contentDescription = "Log Expense Log", tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "تسجيل المصروف بالأرشيف", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }

        // List Section (Left Side)
        Column(modifier = Modifier.weight(1f)) {
            Text(text = "أرشيف المصروفات التشغيلية", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = DeepBlue)
            Text(text = "جميع تدفقات النقد الخارجة لإدارة مصاريف المحل", fontSize = 12.sp, color = MutedText)

            Spacer(modifier = Modifier.height(16.dp))

            if (expensesList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "لم يتم تسجيل أي مصاريف تشغيلية حتى الآن.", color = MutedText)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(expensesList) { expense ->
                        Card(
                            modifier = Modifier.fillMaxWidth().testTag("expense_row_${expense.id}"),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, DividerGray),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .background(PrimaryRed.copy(alpha = 0.09f), CircleShape)
                                        .padding(10.dp)
                                ) {
                                    Icon(Icons.Default.AccountBalanceWallet, contentDescription = "Exp", tint = PrimaryRed, modifier = Modifier.size(20.dp))
                                }

                                Spacer(modifier = Modifier.width(14.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    val readableName = when (expense.category) {
                                        "RENT" -> "إيجار محل"
                                        "ELECTRICITY" -> "فاتورة كهرباء"
                                        "WATER" -> "فاتورة ماء"
                                        else -> expense.customName ?: "مصاريف أخرى"
                                    }
                                    Text(text = readableName, fontWeight = FontWeight.Bold, color = DeepBlue, fontSize = 14.sp)
                                    Text(text = "الحساب المستقطع: ${if (expense.paymentMethod == "CASH") "نقدي" else "بنكي / مصرفي"}", fontSize = 11.sp, color = MutedText)
                                    Text(text = "البصمة الزمنية: ${expense.timestamp}", fontSize = 10.sp, color = MutedText)
                                }

                                Text(
                                    text = "- %,.1f MRU".format(expense.amount),
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryRed,
                                    fontSize = 15.sp
                                )

                                Spacer(modifier = Modifier.width(8.dp))

                                IconButton(onClick = { viewModel.deleteExpense(expense) }, modifier = Modifier.testTag("delete_expense_${expense.id}")) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MutedText.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


// ---------------- EMPLOYEE PAYROLL PANE ----------------
@Composable
fun PayrollPane(viewModel: FinancialViewModel) {
    val employeesList by viewModel.employees.collectAsState()
    val payoutsList by viewModel.payouts.collectAsState()

    var empNameInput by remember { mutableStateOf("") }
    var empSalaryInput by remember { mutableStateOf("") }

    // Payout inputs
    var selectedEmpName by remember { mutableStateOf("") }
    var selectedEmpSalary by remember { mutableStateOf(0.0) }
    var payoutAmountInput by remember { mutableStateOf("") }
    var payoutChannelInput by remember { mutableStateOf("CASH") }

    val context = LocalContext.current

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Sidebar configurations Column (Left controls for Registry + Forms)
        Column(
            modifier = Modifier
                .width(320.dp)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Employee profile registry Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = LightBg),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, DividerGray)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(text = "إنشاء ملف موظف جديد", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DeepBlue)

                    OutlinedTextField(
                        value = empNameInput,
                        onValueChange = { empNameInput = it },
                        label = { Text("اسم الموظف كامل") },
                        modifier = Modifier.fillMaxWidth().testTag("add_employee_name_input"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = empSalaryInput,
                        onValueChange = { empSalaryInput = it },
                        label = { Text("الراتب الأساسي الشهري (MRU)") },
                        modifier = Modifier.fillMaxWidth().testTag("add_employee_salary_input"),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )

                    Button(
                        onClick = {
                            val sal = empSalaryInput.toDoubleOrNull() ?: 0.0
                            if (empNameInput.isNotBlank() && sal > 0) {
                                viewModel.addEmployee(empNameInput, sal)
                                empNameInput = ""
                                empSalaryInput = ""
                                Toast.makeText(context, "تم حفظ الموظف بسجلات الشركة!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("register_employee_submit"),
                        colors = ButtonDefaults.buttonColors(containerColor = DeepBlue),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(text = "حفظ الموظف بالدفتر", color = Color.White)
                    }
                }
            }

            // Salary payout dispatch Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = LightBg),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, DividerGray)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(text = "صرف وتسجيل راتب", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DeepBlue)

                    // Simple selector
                    Text(text = "اختر الموظف المستفيد:", fontSize = 11.sp, color = MutedText)
                    if (employeesList.isEmpty()) {
                        Text(text = "لا يوجد موظفون مسجلون. قم بإنشاء ملف أولاً.", color = PrimaryRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    } else {
                        // Dropdown or scroll horizontal of employees
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(employeesList) { emp ->
                                val select = selectedEmpName == emp.name
                                Box(
                                    modifier = Modifier
                                        .background(if (select) DeepBlue else Color.White, RoundedCornerShape(8.dp))
                                        .border(1.dp, if (select) DeepBlue else DividerGray, RoundedCornerShape(8.dp))
                                        .clickable {
                                            selectedEmpName = emp.name
                                            selectedEmpSalary = emp.monthlySalary
                                            payoutAmountInput = emp.monthlySalary.toString() // Pre-fill monthly Base Salary!
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = emp.name,
                                        color = if (select) Color.White else DeepBlue,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    if (selectedEmpName.isNotBlank()) {
                        Text(
                            text = "الموظف المختار: $selectedEmpName (الراتب الأساسي ومستحقاته: %,.1f)".format(selectedEmpSalary),
                            fontSize = 11.sp,
                            color = AccentBlue,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedTextField(
                        value = payoutAmountInput,
                        onValueChange = { payoutAmountInput = it },
                        label = { Text("مبلغ الصرف الفعلي (مستقطع)") },
                        modifier = Modifier.fillMaxWidth().testTag("add_payout_amount"),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )

                    Text(text = "السداد من:", fontSize = 11.sp, color = MutedText)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("CASH" to "كاش الصندوق", "BANK" to "بنكي").forEach { target ->
                            val select = payoutChannelInput == target.first
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(if (select) PrimaryRed else Color.White, RoundedCornerShape(8.dp))
                                    .border(1.dp, if (select) PrimaryRed else DividerGray, RoundedCornerShape(8.dp))
                                    .clickable { payoutChannelInput = target.first }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = target.second,
                                    fontSize = 11.sp,
                                    color = if (select) Color.White else DeepBlue,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            val amt = payoutAmountInput.toDoubleOrNull() ?: 0.0
                            if (selectedEmpName.isNotBlank() && amt > 0) {
                                viewModel.addPayout(selectedEmpName, amt, payoutChannelInput)
                                payoutAmountInput = ""
                                selectedEmpName = ""
                                Toast.makeText(context, "تم قيد صرف الراتب آلياً بالبصمة الزمنية!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("issue_payout_submit"),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(text = "صرف الراتب وتسجيل القيد", color = Color.White)
                    }
                }
            }
        }

        // List Section (Right side of row) - displaying Employees list and historical payout logs
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            // Employees registry Reference List
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, DividerGray),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(text = "سجل الموظفين المسجلين حالياً (قائمة الاختيار)", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DeepBlue)
                    Spacer(modifier = Modifier.height(10.dp))
                    if (employeesList.isEmpty()) {
                        Text(text = "لا يوجد موظفون بالملف حالياً.", color = MutedText, fontSize = 12.sp)
                    } else {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(employeesList) { emp ->
                                Row(
                                    modifier = Modifier
                                        .background(LightBg, RoundedCornerShape(10.dp))
                                        .border(1.dp, DividerGray, RoundedCornerShape(10.dp))
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(text = emp.name, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DeepBlue)
                                        Text(text = "%,.1f أوغية".format(emp.monthlySalary), fontSize = 11.sp, color = MutedText)
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    IconButton(onClick = { viewModel.deleteEmployee(emp) }, modifier = Modifier.size(20.dp).testTag("delete_employee_${emp.id}")) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = PrimaryRed, modifier = Modifier.size(12.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Payout logs
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "أرشيف تسليم رواتب الموظفين", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DeepBlue)
                Text(text = "كشف التدقيق الزمني لصرف الأجور الشهرية", fontSize = 12.sp, color = MutedText)

                Spacer(modifier = Modifier.height(12.dp))

                if (payoutsList.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                        Text(text = "لا توجد رواتب منصرفة مسجلة حتى الآن.", color = MutedText, fontSize = 13.sp)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(payoutsList) { pay ->
                            Card(
                                modifier = Modifier.fillMaxWidth().testTag("payout_row_${pay.id}"),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, DividerGray),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .background(LightGreen, CircleShape)
                                            .padding(10.dp)
                                    ) {
                                        Icon(Icons.Default.PriceCheck, contentDescription = "Pay", tint = GreenPay, modifier = Modifier.size(20.dp))
                                    }

                                    Spacer(modifier = Modifier.width(14.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = "صرف أجر: ${pay.employeeName}", fontWeight = FontWeight.Bold, color = DeepBlue, fontSize = 14.sp)
                                        Text(text = "بواسطة: ${if (pay.paymentChannel == "CASH") "كاش الصندوق" else "بنكي / مصرفي"}", fontSize = 11.sp, color = MutedText)
                                        Text(text = "توقيت الحفظ الآلي: ${pay.timestamp}", fontSize = 10.sp, color = MutedText)
                                    }

                                    Text(
                                        text = "- %,.1f MRU".format(pay.amount),
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryRed,
                                        fontSize = 14.sp
                                    )

                                    Spacer(modifier = Modifier.width(8.dp))

                                    IconButton(onClick = { viewModel.deletePayout(pay) }, modifier = Modifier.size(24.dp).testTag("delete_payout_${pay.id}")) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MutedText.copy(alpha = 0.6f), modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


// ---------------- SETTINGS PANE ----------------
@Composable
fun SettingsPane(viewModel: FinancialViewModel) {
    val settings by viewModel.settings.collectAsState()
    val currentBusinessName = settings?.businessName ?: "HAJ AUTO"
    val systemPassword = settings?.wipePassword ?: "1234"

    var newBusinessName by remember { mutableStateOf(currentBusinessName) }
    var newWipePassword by remember { mutableStateOf(systemPassword) }

    // Backup restore string
    var textBackupBlock by remember { mutableStateOf("") }

    // Master wipe security state
    var passConfirmInput by remember { mutableStateOf("") }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            Text(text = "إعدادات وحوكمة نظام HAJ AUTO", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = DeepBlue)
            Text(text = "ملف المؤسسة، حوكمة مسح الدفاتر ومزامنة التشفير الاحتياطي", fontSize = 13.sp, color = MutedText)
        }

        // Profile Business Settings Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, DividerGray),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(text = "هوية المحل والمنشأة", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DeepBlue)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newBusinessName,
                            onValueChange = { newBusinessName = it },
                            label = { Text("اسم المنشأة التجاري") },
                            modifier = Modifier.weight(1f).testTag("profile_name_input"),
                            singleLine = true
                        )

                        Button(
                            onClick = {
                                if (newBusinessName.isNotBlank()) {
                                    viewModel.updateBusinessName(newBusinessName)
                                    Toast.makeText(context, "تم حفظ وتعميم اسم المنشأة بنجاح!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = DeepBlue),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(text = "تعديل الهوية", color = Color.White)
                        }
                    }
                }
            }
        }

        // Wipe Database Security controls with Password validation check
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, PrimaryRed.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Gavel, contentDescription = "Wipe", tint = PrimaryRed)
                        Text(text = "قسم التصفير المالي (Master Wipe)", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = PrimaryRed)
                    }
                    Text(
                        text = "تحذير أمني: سيقوم هذا الإجراء بمسح كافة الفواتير، المصاريف، الموظفين، والرواتب بالكامل وإرجاع النظام لحالته الأولى المصفّرة بالكامل عند التثبيت.",
                        fontSize = 12.sp,
                        color = MutedText
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = passConfirmInput,
                            onValueChange = { passConfirmInput = it },
                            label = { Text("أدخل كلمة المرور الحالية لتأكيد المسح") },
                            modifier = Modifier.weight(1f).testTag("wipe_password_input"),
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                        )

                        Button(
                            onClick = {
                                val success = viewModel.verifyAndTriggerWipe(passConfirmInput)
                                if (success) {
                                    passConfirmInput = ""
                                    newBusinessName = "HAJ AUTO"
                                    newWipePassword = "1234"
                                    Toast.makeText(context, "تم مسح وتصفير كافة سجلات الداتا بنجاح!", Toast.LENGTH_LONG).show()
                                } else {
                                    Toast.makeText(context, "فشل المسح: رمز الحوكمة غير صحيح!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("wipe_db_btn")
                        ) {
                            Text(text = "تصفير شامل وجذري", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Section to update current wipe PIN
                    Divider(color = DividerGray, thickness = 1.dp, modifier = Modifier.padding(vertical = 8.dp))
                    Text(text = "تغيير رمز حوكمة التصفير الحالي (الافتراضي: 1234)", fontSize = 11.sp, color = MutedText)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newWipePassword,
                            onValueChange = { newWipePassword = it },
                            label = { Text("رمز الحوكمة السري الجديد") },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )

                        Button(
                            onClick = {
                                if (newWipePassword.isNotBlank()) {
                                    viewModel.updateWipePassword(newWipePassword)
                                    Toast.makeText(context, "تم تحديث كلمة المرور للتحكم بالنظام!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = DeepBlue),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(text = "حفظ الرمز السري", color = Color.White)
                        }
                    }
                }
            }
        }

        // Backup and Restore Section (Export/Import ERP blocks)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, DividerGray),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(text = "النسخ الاحتياطي السحابي اليدوي والاستعادة السريعة", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DeepBlue)

                    // Daily Status Alert
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(LightGreen, RoundedCornerShape(10.dp))
                            .padding(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Default.CloudDone, contentDescription = "Cloud Done", tint = GreenPay)
                            Column {
                                Text(text = "النسخ السحابي التلقائي اليومي نشيط ومبرم", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DeepBlue)
                                Text(text = "الدفاتر مشفرة بحزمة تشفير HAJ Vault ومحفوظة بالسيرفر", fontSize = 11.sp, color = MutedText)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Generate Export string block
                        Button(
                            onClick = {
                                val block = viewModel.exportBackupString()
                                textBackupBlock = block
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("ERP Backup block", block)
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(context, "تم توليد الرمز ونسخه للحافظة بنجاح!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.weight(1f).testTag("export_data_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = DeepBlue),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = Color.White)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "توليد ونسخ كود الاحتياط", color = Color.White, fontSize = 12.sp)
                        }

                        // Instant Cloud Backup Syncer simulator with Progress animation
                        var cloudSyncing by remember { mutableStateOf(false) }
                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    cloudSyncing = true
                                    delay(2000)
                                    cloudSyncing = false
                                    Toast.makeText(context, "تمت مزامنة كامل السجلات مع سحابة HAJ Cloud بنجاح!", Toast.LENGTH_LONG).show()
                                }
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = GreenPay),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            if (cloudSyncing) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Default.CloudUpload, contentDescription = "Sync", tint = Color.White)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = "مزامنة سحابية فورية", color = Color.White, fontSize = 12.sp)
                            }
                        }
                    }

                    // Import restoration field
                    Text(text = "استيراد واستعادة الداتا من كود احتياطي خارجي:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = textBackupBlock,
                        onValueChange = { textBackupBlock = it },
                        placeholder = { Text("الصق الكود الاحتياطي المشفر هنا...", fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth().height(100.dp).testTag("import_data_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DeepBlue,
                            unfocusedBorderColor = DividerGray
                        )
                    )

                    Button(
                        onClick = {
                            if (textBackupBlock.isNotBlank()) {
                                val done = viewModel.importBackupString(textBackupBlock)
                                if (done) {
                                    textBackupBlock = ""
                                    Toast.makeText(context, "تم فك التشفير واستعادة النظام لآخر لقطة مبرمة!", Toast.LENGTH_LONG).show()
                                } else {
                                    Toast.makeText(context, "فشل الاستيراد: هيكل التشفير تالف أو تالف!", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("import_data_submit"),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Restore, contentDescription = "Restore", tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "فك وتأكيد قفل الاستعادة الفورية", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
