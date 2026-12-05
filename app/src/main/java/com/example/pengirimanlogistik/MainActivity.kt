package com.example.pengirimanlogistik

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.Locale

data class AgentOrder(
    val orderId: String,
    val category: String,
    val orderTime: String,
    val pickupTime: String,
    val weather: String,
    val traffic: String,
    val vehicleRequired: String,
    val area: String,
    val deliveryDuration: Int,
    val priorityScore: Int,
    val storeLat: Double,
    val storeLon: Double,
    val dropLat: Double,
    val dropLon: Double
)

data class HasilUjiKnapsack(
    val inputSize: Int,
    val kapasitasW: Int,
    val waktuIteratifMs: Double? = null,
    val waktuRekursifMs: Double? = null,
    val skorOptimal: Int = 0
)

enum class ModeAlgoritma(val label: String) {
    ITERATIF("Iteratif"),
    REKURSIF("Rekursif"),
    KEDUANYA("Keduanya")
}

fun calculateDistance(
    lat1: Double,
    lon1: Double,
    lat2: Double,
    lon2: Double
): Double {
    val r = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)

    val a =
        kotlin.math.sin(dLat / 2) * kotlin.math.sin(dLat / 2) +
                kotlin.math.cos(Math.toRadians(lat1)) *
                kotlin.math.cos(Math.toRadians(lat2)) *
                kotlin.math.sin(dLon / 2) * kotlin.math.sin(dLon / 2)

    val c = 2 * kotlin.math.atan2(
        kotlin.math.sqrt(a),
        kotlin.math.sqrt(1.0 - a)
    )

    return r * c
}

fun loadAgentData(context: Context): List<AgentOrder> {
    val orderList = mutableListOf<AgentOrder>()
    val inputStream =
        context.resources.openRawResource(R.raw.amazon_delivery)

    val reader = BufferedReader(InputStreamReader(inputStream))
    reader.readLine()

    reader.forEachLine { baris ->
        val kolom = baris.split(",")

        if (kolom.size >= 16) {
            val storeLat = kolom[3].trim().toDoubleOrNull() ?: 0.0
            val storeLon = kolom[4].trim().toDoubleOrNull() ?: 0.0
            val dropLat = kolom[5].trim().toDoubleOrNull() ?: 0.0
            val dropLon = kolom[6].trim().toDoubleOrNull() ?: 0.0

            val distance = calculateDistance(
                storeLat,
                storeLon,
                dropLat,
                dropLon
            )

            val orderTimeStr = kolom[8].trim()
            val pickupTimeStr = kolom[9].trim()

            val orderTime =
                if (orderTimeStr.isEmpty() ||
                    orderTimeStr.equals("NaN", ignoreCase = true)
                ) "-" else orderTimeStr

            val pickupTime =
                if (pickupTimeStr.isEmpty() ||
                    pickupTimeStr.equals("NaN", ignoreCase = true)
                ) "-" else pickupTimeStr

            val deliveryOrig = kolom[14].trim().toIntOrNull() ?: 60

            val timeScore = maxOf(0, 100 - deliveryOrig)
            val distanceScore = maxOf(0, 100 - (distance * 5).toInt())
            val priority = maxOf(1, (timeScore + distanceScore) / 2)

            val rawArea = kolom[13].trim()

            val area =
                if (rawArea.isEmpty() ||
                    rawArea.equals("NaN", ignoreCase = true)
                ) "Lainnya" else rawArea

            orderList.add(
                AgentOrder(
                    orderId = kolom[0].trim(),
                    weather = kolom[10].trim(),
                    traffic = kolom[11].trim(),
                    vehicleRequired = kolom[12].trim(),
                    area = area,
                    category = kolom[15].trim(),
                    orderTime = orderTime,
                    pickupTime = pickupTime,
                    deliveryDuration = deliveryOrig,
                    priorityScore = priority,
                    storeLat = storeLat,
                    storeLon = storeLon,
                    dropLat = dropLat,
                    dropLon = dropLon
                )
            )
        }
    }

    return orderList
}

fun solveKnapsackIterative(
    packages: List<AgentOrder>,
    maxTime: Int
): List<AgentOrder> {
    val n = packages.size

    if (n == 0 || maxTime <= 0) return emptyList()

    val dp = IntArray(maxTime + 1)
    val keep = Array(n + 1) {
        BooleanArray(maxTime + 1)
    }

    for (i in 1..n) {
        val weight = packages[i - 1].deliveryDuration
        val value = packages[i - 1].priorityScore

        for (w in maxTime downTo 0) {
            if (weight <= w) {
                if (dp[w - weight] + value > dp[w]) {
                    dp[w] = dp[w - weight] + value
                    keep[i][w] = true
                }
            }
        }
    }

    val selected = mutableListOf<AgentOrder>()
    var w = maxTime

    for (i in n downTo 1) {
        if (keep[i][w]) {
            val item = packages[i - 1]
            selected.add(item)
            w -= item.deliveryDuration
        }
    }

    return selected
}

fun solveKnapsackRecursiveScore(
    packages: List<AgentOrder>,
    n: Int,
    remainingTime: Int
): Int {
    if (n == 0 || remainingTime <= 0) return 0

    val current = packages[n - 1]
    return if (current.deliveryDuration > remainingTime) {
        solveKnapsackRecursiveScore(packages, n - 1, remainingTime)
    } else {
        val ambilPaket = current.priorityScore + solveKnapsackRecursiveScore(
            packages,
            n - 1,
            remainingTime - current.deliveryDuration
        )
        val lewatiPaket = solveKnapsackRecursiveScore(
            packages,
            n - 1,
            remainingTime
        )
        maxOf(ambilPaket, lewatiPaket)
    }
}

fun ukurWaktuEksekusiMs(blokKode: () -> Unit): Double {
    val mulai = System.nanoTime()
    blokKode()
    val selesai = System.nanoTime()
    return (selesai - mulai) / 1_000_000.0
}

fun sortMapByCustomOrder(
    stats: Map<String, Int>,
    customOrder: List<String>
): List<Pair<String, Int>> {
    val result = mutableListOf<Pair<String, Int>>()

    for (key in customOrder) {
        val match = stats.keys.find {
            it.equals(key, ignoreCase = true)
        }

        if (match != null) {
            result.add(Pair(match, stats[match]!!))
        }
    }

    val remaining = stats.filterKeys { k ->
        customOrder.none {
            it.equals(k, ignoreCase = true)
        }
    }.map {
        Pair(it.key, it.value)
    }.sortedByDescending {
        it.second
    }

    result.addAll(remaining)

    return result
}

enum class AppScreen {
    ANTREAN,
    ANALISIS,
    RIWAYAT,
    STATISTIK
}

val BrandYellow = Color(0xFFFFCA28)
val TextBlack = Color(0xFF1E1E1E)
val TextGray = Color(0xFF757575)
val BgLight = Color(0xFFF5F6F8)
val SoftYellow = Color(0xFFFFF9C4)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme(
                colorScheme = MaterialTheme.colorScheme.copy(
                    primary = BrandYellow,
                    onPrimary = TextBlack,
                    secondary = TextBlack,
                    background = BgLight
                )
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var isLoggedIn by remember {
                        mutableStateOf(false)
                    }

                    if (isLoggedIn) {
                        AgentDashboardScreen(
                            onLogout = {
                                isLoggedIn = false
                            }
                        )
                    } else {
                        LoginScreen(
                            onLoginSuccess = {
                                isLoggedIn = true
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LoginScreen(onLoginSuccess: () -> Unit) {

    var username by remember {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    var errorMessage by remember {
        mutableStateOf("")
    }

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgLight)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 4.dp
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(SoftYellow),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.ShoppingCart,
                        contentDescription = null,
                        tint = TextBlack,
                        modifier = Modifier.size(38.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    "Pengiriman Logistik",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextBlack
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    "Silakan masuk ke akun Anda",
                    color = TextGray
                )

                Spacer(modifier = Modifier.height(28.dp))

                OutlinedTextField(
                    value = username,
                    onValueChange = {
                        username = it
                        errorMessage = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text("Username")
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = {
                            focusManager.moveFocus(FocusDirection.Down)
                        }
                    ),
                    leadingIcon = {
                        Icon(
                            Icons.Default.Home,
                            contentDescription = null
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandYellow,
                        focusedLabelColor = TextBlack
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        errorMessage = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text("Password")
                    },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            keyboardController?.hide()
                            focusManager.clearFocus()
                        }
                    ),
                    leadingIcon = {
                        Icon(
                            Icons.Default.Lock,
                            contentDescription = null
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandYellow,
                        focusedLabelColor = TextBlack
                    )
                )

                if (errorMessage.isNotBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        errorMessage,
                        color = Color(0xFFD32F2F),
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        keyboardController?.hide()
                        focusManager.clearFocus()
                        if (
                            username.trim() == "admin" &&
                            password == "admin123"
                        ) {
                            errorMessage = ""
                            onLoginSuccess()
                        } else {
                            errorMessage =
                                "Username atau password salah."
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandYellow,
                        contentColor = TextBlack
                    )
                ) {
                    Text(
                        "Masuk",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgentDashboardScreen(onLogout: () -> Unit) {

    val context = LocalContext.current

    var allOrders by remember {
        mutableStateOf(loadAgentData(context))
    }

    val ordersByArea = remember(allOrders) {
        allOrders.groupBy { it.area }
    }

    val areas = remember(ordersByArea) {
        ordersByArea.keys.toList().sorted()
    }

    var selectedTabIndex by remember {
        mutableIntStateOf(0)
    }

    var dispatchedOrders by remember {
        mutableStateOf(listOf<String>())
    }

    var currentScreen by remember {
        mutableStateOf(AppScreen.ANTREAN)
    }

    var shiftCapacity by remember {
        mutableFloatStateOf(600f)
    }

    var searchQuery by remember {
        mutableStateOf("")
    }

    var showAddOrderDialog by remember {
        mutableStateOf(false)
    }

    val selectedArea = areas.getOrNull(selectedTabIndex) ?: ""

    val currentAreaOrders =
        ordersByArea[selectedArea] ?: emptyList()

    val areaTotalOrders = currentAreaOrders.size

    val areaDispatchedCount =
        currentAreaOrders.count {
            it.orderId in dispatchedOrders
        }

    val areaPendingCount =
        areaTotalOrders - areaDispatchedCount

    val pendingOrders = remember(
        currentAreaOrders,
        dispatchedOrders
    ) {
        currentAreaOrders.filter {
            it.orderId !in dispatchedOrders
        }
    }

    val optimalBatch = remember(
        pendingOrders,
        shiftCapacity
    ) {
        solveKnapsackIterative(
            pendingOrders,
            shiftCapacity.toInt()
        ).sortedByDescending {
            it.priorityScore
        }
    }

    val displayedOrders =
        if (searchQuery.isBlank()) {
            optimalBatch
        } else {
            pendingOrders.filter {
                it.orderId.contains(
                    searchQuery,
                    ignoreCase = true
                )
            }
        }

    val dispatchedAreaOrders = remember(
        currentAreaOrders,
        dispatchedOrders
    ) {
        val orderMap = currentAreaOrders.associateBy { it.orderId }
        dispatchedOrders.asReversed().mapNotNull { orderMap[it] }
    }

    val weatherStats = remember(dispatchedAreaOrders) {
        dispatchedAreaOrders
            .groupingBy { it.weather }
            .eachCount()
    }

    val trafficStats = remember(dispatchedAreaOrders) {
        dispatchedAreaOrders
            .groupingBy { it.traffic }
            .eachCount()
    }

    val categoryStats = remember(dispatchedAreaOrders) {
        dispatchedAreaOrders
            .groupingBy { it.category }
            .eachCount()
    }

    val vehicleStats = remember(dispatchedAreaOrders) {
        dispatchedAreaOrders
            .groupingBy { it.vehicleRequired }
            .eachCount()
    }

    val orderedTrafficStats = remember(trafficStats) {
        sortMapByCustomOrder(
            trafficStats,
            listOf("Jam", "High", "Medium", "Low")
        )
    }

    val orderedWeatherStats = remember(weatherStats) {
        sortMapByCustomOrder(
            weatherStats,
            listOf(
                "Stormy",
                "Sandstorms",
                "Fog",
                "Windy",
                "Cloudy",
                "Sunny"
            )
        )
    }

    val orderedCategoryStats = remember(categoryStats) {
        categoryStats.entries
            .map {
                Pair(it.key, it.value)
            }
            .sortedByDescending {
                it.second
            }
            .take(5)
    }

    val orderedVehicleStats = remember(vehicleStats) {
        vehicleStats.entries
            .map {
                Pair(it.key, it.value)
            }
            .sortedByDescending {
                it.second
            }
    }

    Scaffold(
        topBar = {
            Column {

                TopAppBar(
                    title = {
                        Text(
                            "Logistics Hub Center",
                            fontWeight = FontWeight.ExtraBold
                        )
                    },
                    actions = {
                        TextButton(
                            onClick = onLogout
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "Keluar",
                                modifier = Modifier.size(18.dp)
                            )

                            Spacer(modifier = Modifier.width(4.dp))

                            Text("Keluar")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.White,
                        titleContentColor = TextBlack
                    )
                )

                if (areas.isNotEmpty() && currentScreen != AppScreen.ANALISIS) {
                    ScrollableTabRow(
                        selectedTabIndex = selectedTabIndex,
                        containerColor = Color.White,
                        contentColor = BrandYellow,
                        edgePadding = 8.dp,
                        indicator = { tabPositions ->

                            Box(
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .wrapContentSize(
                                            Alignment.BottomStart
                                        )
                                        .offset(
                                            x = tabPositions[selectedTabIndex].left
                                        )
                                        .width(
                                            tabPositions[selectedTabIndex].width
                                        )
                                        .height(3.dp)
                                        .background(BrandYellow)
                                )
                            }
                        }
                    ) {
                        areas.forEachIndexed { index, areaName ->

                            Tab(
                                selected = selectedTabIndex == index,
                                onClick = {
                                    selectedTabIndex = index
                                    searchQuery = ""
                                },
                                text = {
                                    Text(
                                        text = areaName,
                                        fontWeight =
                                            if (selectedTabIndex == index)
                                                FontWeight.Bold
                                            else
                                                FontWeight.Normal,
                                        color =
                                            if (selectedTabIndex == index)
                                                TextBlack
                                            else
                                                TextGray
                                    )
                                }
                            )
                        }
                    }
                }
            }
        },

        floatingActionButton = {
            if (currentScreen == AppScreen.ANTREAN) {

                FloatingActionButton(
                    onClick = {
                        showAddOrderDialog = true
                    },
                    containerColor = BrandYellow,
                    contentColor = TextBlack
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Tambah Order"
                    )
                }
            }
        },

        bottomBar = {
            NavigationBar(
                containerColor = Color.White
            ) {

                NavigationBarItem(
                    selected = currentScreen == AppScreen.ANTREAN,
                    onClick = {
                        currentScreen = AppScreen.ANTREAN
                    },
                    icon = {
                        Icon(
                            Icons.Default.Home,
                            contentDescription = "Penugasan"
                        )
                    },
                    label = {
                        Text(
                            text = "Penugasan",
                            fontSize = 11.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BrandYellow,
                        selectedTextColor = TextBlack,
                        indicatorColor = SoftYellow
                    )
                )

                NavigationBarItem(
                    selected = currentScreen == AppScreen.ANALISIS,
                    onClick = {
                        currentScreen = AppScreen.ANALISIS
                    },
                    icon = {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = "Analisis AKA"
                        )
                    },
                    label = {
                        Text(
                            text = "Analisis AKA",
                            fontSize = 11.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BrandYellow,
                        selectedTextColor = TextBlack,
                        indicatorColor = SoftYellow
                    )
                )

                NavigationBarItem(
                    selected = currentScreen == AppScreen.RIWAYAT,
                    onClick = {
                        currentScreen = AppScreen.RIWAYAT
                    },
                    icon = {
                        Icon(
                            Icons.AutoMirrored.Filled.List,
                            contentDescription = "Riwayat"
                        )
                    },
                    label = {
                        Text(
                            text = "Riwayat",
                            fontSize = 11.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BrandYellow,
                        selectedTextColor = TextBlack,
                        indicatorColor = SoftYellow
                    )
                )

                NavigationBarItem(
                    selected = currentScreen == AppScreen.STATISTIK,
                    onClick = {
                        currentScreen = AppScreen.STATISTIK
                    },
                    icon = {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = "Statistik"
                        )
                    },
                    label = {
                        Text(
                            text = "Statistik",
                            fontSize = 11.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BrandYellow,
                        selectedTextColor = TextBlack,
                        indicatorColor = SoftYellow
                    )
                )
            }
        }
    ) { paddingValues ->

        when (currentScreen) {
            AppScreen.ANTREAN -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = 2.dp
                            ),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp)
                            ) {

                                Text(
                                    "Ringkasan Area: $selectedArea",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextBlack
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    DashboardMetric(
                                        "Total",
                                        "$areaTotalOrders",
                                        TextBlack
                                    )

                                    DashboardMetric(
                                        "Antrean",
                                        "$areaPendingCount",
                                        Color(0xFFD32F2F)
                                    )

                                    DashboardMetric(
                                        "Diantarkan",
                                        "$areaDispatchedCount",
                                        Color(0xFF388E3C)
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = SoftYellow
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp)
                            ) {

                                Text(
                                    "Batas Waktu Shift: ${shiftCapacity.toInt()} Menit",
                                    fontWeight = FontWeight.Bold,
                                    color = TextBlack
                                )

                                Slider(
                                    value = shiftCapacity,
                                    onValueChange = {
                                        shiftCapacity = it
                                    },
                                    valueRange = 120f..1440f,
                                    steps = 10,
                                    colors = SliderDefaults.colors(
                                        thumbColor = BrandYellow,
                                        activeTrackColor = BrandYellow,
                                        inactiveTrackColor = Color.White
                                    )
                                )
                            }
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = {
                                searchQuery = it
                            },
                            modifier = Modifier.fillMaxWidth(),
                            label = {
                                Text("Cari Order ID di Area Ini...")
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.Search,
                                    contentDescription = "Search Icon",
                                    tint = TextGray
                                )
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandYellow,
                                focusedLabelColor = TextBlack,
                                cursorColor = TextBlack
                            )
                        )
                    }

                    if (
                        displayedOrders.isEmpty() &&
                        areaPendingCount > 0 &&
                        searchQuery.isNotBlank()
                    ) {
                        item {
                            Text(
                                "Order ID '$searchQuery' tidak ditemukan di antrean.",
                                color = Color(0xFFD32F2F),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else if (
                        displayedOrders.isEmpty() &&
                        areaTotalOrders > 0
                    ) {
                        item {
                            Text(
                                "Semua paket di area $selectedArea telah ditugaskan!",
                                color = TextBlack,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    items(
                        displayedOrders,
                        key = { it.orderId }
                    ) { order ->

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = 2.dp
                            ),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp)
                            ) {

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {

                                    Column(
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = "Order #${order.orderId}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = TextBlack
                                        )

                                        Text(
                                            text = "${order.category} • ${order.deliveryDuration} mnt",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextGray
                                        )

                                        Text(
                                            text = "Lalu Lintas: ${order.traffic}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextGray
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .background(
                                                BrandYellow,
                                                RoundedCornerShape(12.dp)
                                            )
                                            .padding(
                                                horizontal = 12.dp,
                                                vertical = 6.dp
                                            )
                                    ) {
                                        Text(
                                            "Prioritas: ${order.priorityScore}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = TextBlack
                                        )
                                    }
                                }

                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 16.dp),
                                    color = BgLight
                                )

                                Row(
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        Icons.Rounded.ShoppingCart,
                                        contentDescription = "Toko",
                                        tint = BrandYellow,
                                        modifier = Modifier
                                            .size(20.dp)
                                            .padding(top = 2.dp)
                                    )

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Column {
                                        Text(
                                            "Lokasi Penjual",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = TextBlack
                                        )

                                        Text(
                                            String.format(
                                                Locale.US,
                                                "%.5f, %.5f",
                                                order.storeLat,
                                                order.storeLon
                                            ),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextGray
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Row(
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        Icons.Rounded.Place,
                                        contentDescription = "Pembeli",
                                        tint = TextBlack,
                                        modifier = Modifier
                                            .size(20.dp)
                                            .padding(top = 2.dp)
                                    )

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Column {
                                        Text(
                                            "Lokasi Pembeli",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = TextBlack
                                        )

                                        Text(
                                            String.format(
                                                Locale.US,
                                                "%.5f, %.5f",
                                                order.dropLat,
                                                order.dropLon
                                            ),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextGray
                                        )
                                    }
                                }

                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 16.dp),
                                    color = BgLight
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(
                                            text = "Cuaca: ${order.weather}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextGray
                                        )

                                        Text(
                                            text = "Order: ${order.orderTime}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextGray
                                        )
                                    }

                                    Column(
                                        horizontalAlignment = Alignment.End
                                    ) {
                                        Text(
                                            text = "Kendaraan: ${order.vehicleRequired}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextGray
                                        )

                                        Text(
                                            text = "Pickup: ${order.pickupTime}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextGray
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(20.dp))

                                Button(
                                    onClick = {
                                        if (order.orderId !in dispatchedOrders) {
                                            dispatchedOrders =
                                                dispatchedOrders + order.orderId
                                        }

                                        searchQuery = ""
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = BrandYellow
                                    )
                                ) {
                                    Text(
                                        "Tugaskan ke Kurir",
                                        color = TextBlack,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(80.dp))
                    }
                }
            }

            AppScreen.ANALISIS -> {
                AnalisisKompleksitasScreen(
                    datasetPaket = allOrders,
                    kapasitasDefault = shiftCapacity.toInt(),
                    modifier = Modifier.padding(paddingValues)
                )
            }

            AppScreen.RIWAYAT -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = 2.dp
                            ),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp)
                            ) {
                                Text(
                                    "Riwayat Penugasan: $selectedArea",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextBlack
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceAround
                                ) {
                                    DashboardMetric(
                                        "Paket Ditugaskan",
                                        "${dispatchedAreaOrders.size}",
                                        Color(0xFF388E3C)
                                    )

                                    DashboardMetric(
                                        "Total Estimasi",
                                        "${dispatchedAreaOrders.sumOf { it.deliveryDuration }} mnt",
                                        TextBlack
                                    )
                                }
                            }
                        }
                    }

                    if (dispatchedAreaOrders.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = SoftYellow
                                )
                            ) {
                                val annotatedString = buildAnnotatedString {
                                    append(
                                        "BELUM ADA PAKET YANG DITUGASKAN KE KURIR DI AREA INI. SILAKAN KEMBALI KE TAB "
                                    )

                                    pushStringAnnotation(
                                        tag = "nav_penugasan",
                                        annotation = "nav_penugasan"
                                    )

                                    withStyle(
                                        style = SpanStyle(
                                            fontWeight = FontWeight.ExtraBold,
                                            color = TextBlack
                                        )
                                    ) {
                                        append("PENUGASAN")
                                    }

                                    pop()

                                    append(
                                        " UNTUK MENUGASKAN PAKET KE KURIR."
                                    )
                                }

                                ClickableText(
                                    text = annotatedString,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = TextBlack,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    modifier = Modifier.padding(20.dp),
                                    onClick = { offset ->
                                        annotatedString
                                            .getStringAnnotations(
                                                tag = "nav_penugasan",
                                                start = offset,
                                                end = offset
                                            )
                                            .firstOrNull()
                                            ?.let {
                                                currentScreen = AppScreen.ANTREAN
                                            }
                                    }
                                )
                            }
                        }
                    } else {
                        items(
                            dispatchedAreaOrders,
                            key = { it.orderId }
                        ) { order ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                elevation = CardDefaults.cardElevation(
                                    defaultElevation = 2.dp
                                ),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color.White
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                text = "Order #${order.orderId}",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = TextBlack
                                            )

                                            Text(
                                                text = "${order.category} • ${order.deliveryDuration} mnt • Prioritas ${order.priorityScore}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextGray
                                            )

                                            Text(
                                                text = "Lalu Lintas: ${order.traffic}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextGray
                                            )
                                        }

                                        Box(
                                            modifier = Modifier
                                                .background(
                                                    Color(0xFFE8F5E9),
                                                    RoundedCornerShape(12.dp)
                                                )
                                                .padding(
                                                    horizontal = 12.dp,
                                                    vertical = 6.dp
                                                )
                                        ) {
                                            Text(
                                                "Ditugaskan",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF388E3C)
                                            )
                                        }
                                    }

                                    HorizontalDivider(
                                        modifier = Modifier.padding(vertical = 16.dp),
                                        color = BgLight
                                    )

                                    Row(
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Icon(
                                            Icons.Rounded.ShoppingCart,
                                            contentDescription = "Toko",
                                            tint = BrandYellow,
                                            modifier = Modifier
                                                .size(20.dp)
                                                .padding(top = 2.dp)
                                        )

                                        Spacer(modifier = Modifier.width(8.dp))

                                        Column {
                                            Text(
                                                "Lokasi Penjual",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Bold,
                                                color = TextBlack
                                            )

                                            Text(
                                                String.format(
                                                    Locale.US,
                                                    "%.5f, %.5f",
                                                    order.storeLat,
                                                    order.storeLon
                                                ),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextGray
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))

                                    Row(
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Icon(
                                            Icons.Rounded.Place,
                                            contentDescription = "Pembeli",
                                            tint = TextBlack,
                                            modifier = Modifier
                                                .size(20.dp)
                                                .padding(top = 2.dp)
                                        )

                                        Spacer(modifier = Modifier.width(8.dp))

                                        Column {
                                            Text(
                                                "Lokasi Pembeli",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Bold,
                                                color = TextBlack
                                            )

                                            Text(
                                                String.format(
                                                    Locale.US,
                                                    "%.5f, %.5f",
                                                    order.dropLat,
                                                    order.dropLon
                                                ),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextGray
                                            )
                                        }
                                    }

                                    HorizontalDivider(
                                        modifier = Modifier.padding(vertical = 16.dp),
                                        color = BgLight
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text(
                                                text = "Cuaca: ${order.weather}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextGray
                                            )

                                            Text(
                                                text = "Order: ${order.orderTime}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextGray
                                            )
                                        }

                                        Column(
                                            horizontalAlignment = Alignment.End
                                        ) {
                                            Text(
                                                text = "Kendaraan: ${order.vehicleRequired}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextGray
                                            )

                                            Text(
                                                text = "Pickup: ${order.pickupTime}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextGray
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))

                                    OutlinedButton(
                                        onClick = {
                                            dispatchedOrders =
                                                dispatchedOrders - order.orderId
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(44.dp),
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Text(
                                            "Batalkan Penugasan",
                                            color = Color(0xFFD32F2F),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }

            AppScreen.STATISTIK -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    item {
                        Text(
                            text = "Statistik Real-Time: $selectedArea",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextBlack
                        )
                    }

                    if (dispatchedAreaOrders.isEmpty()) {

                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = SoftYellow
                                )
                            ) {
                                val annotatedString = buildAnnotatedString {

                                    append(
                                        "BELUM ADA PAKET YANG DITUGASKAN KE KURIR DI AREA INI. SILAKAN KEMBALI KE TAB "
                                    )

                                    pushStringAnnotation(
                                        tag = "nav_penugasan",
                                        annotation = "nav_penugasan"
                                    )

                                    withStyle(
                                        style = SpanStyle(
                                            fontWeight = FontWeight.ExtraBold,
                                            color = TextBlack
                                        )
                                    ) {
                                        append("PENUGASAN")
                                    }

                                    pop()

                                    append(
                                        " DAN TUGASKAN KE KURIR UNTUK MULAI MELIHAT STATISTIK LAPANGAN."
                                    )
                                }

                                ClickableText(
                                    text = annotatedString,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = TextBlack,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    modifier = Modifier.padding(20.dp),
                                    onClick = { offset ->

                                        annotatedString
                                            .getStringAnnotations(
                                                tag = "nav_penugasan",
                                                start = offset,
                                                end = offset
                                            )
                                            .firstOrNull()
                                            ?.let {
                                                currentScreen = AppScreen.ANTREAN
                                            }
                                    }
                                )
                            }
                        }

                    } else {

                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                elevation = CardDefaults.cardElevation(2.dp),
                                colors = CardDefaults.cardColors(Color.White)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    SimpleBarChart(
                                        title = "Kebutuhan Kendaraan",
                                        data = orderedVehicleStats,
                                        barColor = BrandYellow
                                    )
                                }
                            }
                        }

                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                elevation = CardDefaults.cardElevation(2.dp),
                                colors = CardDefaults.cardColors(Color.White)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    SimpleBarChart(
                                        title = "Lalu Lintas (Terburuk -> Lancar)",
                                        data = orderedTrafficStats,
                                        barColor = Color(0xFFEF4444)
                                    )
                                }
                            }
                        }

                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                elevation = CardDefaults.cardElevation(2.dp),
                                colors = CardDefaults.cardColors(Color.White)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    SimpleBarChart(
                                        title = "Cuaca (Terburuk -> Cerah)",
                                        data = orderedWeatherStats,
                                        barColor = Color(0xFF3B82F6)
                                    )
                                }
                            }
                        }

                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                elevation = CardDefaults.cardElevation(2.dp),
                                colors = CardDefaults.cardColors(Color.White)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    SimpleBarChart(
                                        title = "Kategori Barang Tertinggi (Top 5)",
                                        data = orderedCategoryStats,
                                        barColor = Color(0xFF10B981)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddOrderDialog) {

        var inputOrderId by remember {
            mutableStateOf("")
        }

        var inputArea by remember {
            mutableStateOf(selectedArea)
        }

        var expandedAreaDropdown by remember {
            mutableStateOf(false)
        }

        var inputCategory by remember {
            mutableStateOf("")
        }

        var inputDuration by remember {
            mutableStateOf("")
        }

        AlertDialog(
            onDismissRequest = {
                showAddOrderDialog = false
            },

            title = {
                Text(
                    "Tambah Order Manual",
                    fontWeight = FontWeight.Bold
                )
            },

            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    OutlinedTextField(
                        value = inputOrderId,
                        onValueChange = {
                            inputOrderId = it
                        },
                        label = {
                            Text("Order ID")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrandYellow,
                            focusedLabelColor = TextBlack
                        )
                    )

                    ExposedDropdownMenuBox(
                        expanded = expandedAreaDropdown,
                        onExpandedChange = {
                            expandedAreaDropdown = !expandedAreaDropdown
                        }
                    ) {

                        OutlinedTextField(
                            value = inputArea,
                            onValueChange = {},
                            readOnly = true,
                            label = {
                                Text("Area Tujuan")
                            },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(
                                    expanded = expandedAreaDropdown
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandYellow,
                                focusedLabelColor = TextBlack
                            )
                        )

                        ExposedDropdownMenu(
                            expanded = expandedAreaDropdown,
                            onDismissRequest = {
                                expandedAreaDropdown = false
                            }
                        ) {

                            areas.forEach { areaSelection ->

                                DropdownMenuItem(
                                    text = {
                                        Text(areaSelection)
                                    },
                                    onClick = {
                                        inputArea = areaSelection
                                        expandedAreaDropdown = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = inputCategory,
                        onValueChange = {
                            inputCategory = it
                        },
                        label = {
                            Text("Kategori Barang")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrandYellow,
                            focusedLabelColor = TextBlack
                        )
                    )

                    OutlinedTextField(
                        value = inputDuration,
                        onValueChange = {
                            inputDuration = it
                        },
                        label = {
                            Text("Estimasi Waktu (Menit)")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrandYellow,
                            focusedLabelColor = TextBlack
                        )
                    )
                }
            },

            confirmButton = {

                Button(
                    onClick = {

                        val durationVal =
                            inputDuration.toIntOrNull() ?: 60

                        val newOrder = AgentOrder(
                            orderId = inputOrderId.ifBlank {
                                "MANUAL-${System.currentTimeMillis().toString().takeLast(6)}"
                            },
                            category = inputCategory.ifBlank {
                                "General"
                            },
                            orderTime = "Sekarang",
                            pickupTime = "-",
                            weather = "Sunny",
                            traffic = "Low",
                            vehicleRequired = "motorcycle",
                            area = inputArea.ifBlank {
                                selectedArea
                            },
                            deliveryDuration = durationVal,
                            priorityScore = maxOf(
                                1,
                                100 - durationVal
                            ),
                            storeLat = 0.0,
                            storeLon = 0.0,
                            dropLat = 0.0,
                            dropLon = 0.0
                        )

                        allOrders = allOrders + newOrder
                        showAddOrderDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandYellow
                    )
                ) {
                    Text(
                        "Simpan",
                        color = TextBlack,
                        fontWeight = FontWeight.Bold
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showAddOrderDialog = false
                    }
                ) {
                    Text(
                        "Batal",
                        color = TextGray
                    )
                }
            }
        )
    }
}

@Composable
fun AnalisisKompleksitasScreen(
    datasetPaket: List<AgentOrder>,
    kapasitasDefault: Int,
    modifier: Modifier = Modifier
) {
    var inputSizeText by remember { mutableStateOf("10") }
    var kapasitasText by remember { mutableStateOf(kapasitasDefault.toString()) }
    var modeTerpilih by remember { mutableStateOf(ModeAlgoritma.KEDUANYA) }
    var pesanError by remember { mutableStateOf("") }
    val daftarHasil = remember { mutableStateListOf<HasilUjiKnapsack>() }

    val warnaIteratif = Color(0xFF1E3A8A)
    val warnaRekursif = Color(0xFFD97706)
    val presetUkuran = listOf(5, 10, 15, 20, 25)
    val presetKapasitas = listOf(120, 300, 600, 1200)

    fun jalankanPengujian(n: Int, w: Int) {
        if (n <= 0 || n > datasetPaket.size) {
            pesanError = "Masukkan N antara 1 hingga ${datasetPaket.size}"
            return
        }
        if (w <= 0 || w > 10000) {
            pesanError = "Masukkan kapasitas W antara 1 hingga 10000 menit"
            return
        }
        if (n > 28 && modeTerpilih != ModeAlgoritma.ITERATIF) {
            pesanError = "Maksimal N = 28 untuk mode Rekursif O(2^n) agar aplikasi tidak macet"
            return
        }

        pesanError = ""
        val sampel = datasetPaket.take(n)
        var skorHasil = 0

        val waktuIter = if (modeTerpilih == ModeAlgoritma.ITERATIF || modeTerpilih == ModeAlgoritma.KEDUANYA) {
            ukurWaktuEksekusiMs {
                val terpilih = solveKnapsackIterative(sampel, w)
                skorHasil = terpilih.sumOf { it.priorityScore }
            }
        } else null

        val waktuRek = if (modeTerpilih == ModeAlgoritma.REKURSIF || modeTerpilih == ModeAlgoritma.KEDUANYA) {
            ukurWaktuEksekusiMs {
                skorHasil = solveKnapsackRecursiveScore(sampel, sampel.size, w)
            }
        } else null

        val indexLama = daftarHasil.indexOfFirst { it.inputSize == n && it.kapasitasW == w }
        if (indexLama >= 0) {
            val lama = daftarHasil[indexLama]
            daftarHasil[indexLama] = HasilUjiKnapsack(
                inputSize = n,
                kapasitasW = w,
                waktuIteratifMs = waktuIter ?: lama.waktuIteratifMs,
                waktuRekursifMs = waktuRek ?: lama.waktuRekursifMs,
                skorOptimal = skorHasil
            )
        } else {
            daftarHasil.add(
                HasilUjiKnapsack(
                    inputSize = n,
                    kapasitasW = w,
                    waktuIteratifMs = waktuIter,
                    waktuRekursifMs = waktuRek,
                    skorOptimal = skorHasil
                )
            )
            daftarHasil.sortWith(compareBy({ it.inputSize }, { it.kapasitasW }))
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Uji Kompleksitas 0/1 Knapsack",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextBlack
                    )
                    Text(
                        text = "Iteratif DP O(n·W) vs Rekursif Murni O(2^n)",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextGray
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "1. Pilih Algoritma",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextBlack
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ModeAlgoritma.entries.forEach { mode ->
                            FilterChip(
                                selected = modeTerpilih == mode,
                                onClick = { modeTerpilih = mode },
                                label = {
                                    Text(
                                        text = mode.label,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "2. Ukuran Masukan Paket (n)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextBlack
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    OutlinedTextField(
                        value = inputSizeText,
                        onValueChange = {
                            inputSizeText = it
                            pesanError = ""
                        },
                        label = { Text("Jumlah Paket (n)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrandYellow,
                            focusedLabelColor = TextBlack
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        presetUkuran.forEach { presetN ->
                            OutlinedButton(
                                onClick = {
                                    inputSizeText = presetN.toString()
                                    val wVal = kapasitasText.toIntOrNull() ?: kapasitasDefault
                                    jalankanPengujian(presetN, wVal)
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "n=$presetN",
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "3. Kapasitas Waktu Shift (W Menit)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextBlack
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    OutlinedTextField(
                        value = kapasitasText,
                        onValueChange = {
                            kapasitasText = it
                            pesanError = ""
                        },
                        label = { Text("Kapasitas Waktu (W)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrandYellow,
                            focusedLabelColor = TextBlack
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        presetKapasitas.forEach { presetW ->
                            OutlinedButton(
                                onClick = {
                                    kapasitasText = presetW.toString()
                                    val nVal = inputSizeText.toIntOrNull() ?: 10
                                    jalankanPengujian(nVal, presetW)
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "W=$presetW",
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    if (pesanError.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = pesanError,
                            color = Color(0xFFD32F2F),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = {
                                val n = inputSizeText.toIntOrNull()
                                val w = kapasitasText.toIntOrNull()
                                if (n == null || w == null) {
                                    pesanError = "Masukkan angka bulat yang valid untuk n dan W"
                                } else {
                                    jalankanPengujian(n, w)
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrandYellow,
                                contentColor = TextBlack
                            )
                        ) {
                            Text("Jalankan Uji", fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                daftarHasil.clear()
                                pesanError = ""
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Reset")
                        }
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Tabel Perbandingan Running Time",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextBlack
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    TabelPerbandinganKnapsack(daftarHasil)
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Grafik Running Time (ms)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextBlack
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    GrafikRunningTimeKnapsack(
                        data = daftarHasil,
                        warnaIteratif = warnaIteratif,
                        warnaRekursif = warnaRekursif
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun TabelPerbandinganKnapsack(data: List<HasilUjiKnapsack>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp))
            .clip(RoundedCornerShape(10.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SoftYellow)
                .padding(10.dp)
        ) {
            Text("n", Modifier.weight(0.14f), fontWeight = FontWeight.Bold, color = TextBlack, maxLines = 1, softWrap = false)
            Text("W", Modifier.weight(0.18f), fontWeight = FontWeight.Bold, color = TextBlack, maxLines = 1, softWrap = false)
            Text("Iteratif (ms)", Modifier.weight(0.26f), fontWeight = FontWeight.Bold, textAlign = TextAlign.End, color = TextBlack, maxLines = 1, softWrap = false)
            Text("Rekursif (ms)", Modifier.weight(0.26f), fontWeight = FontWeight.Bold, textAlign = TextAlign.End, color = TextBlack, maxLines = 1, softWrap = false)
            Text("Skor", Modifier.weight(0.16f), fontWeight = FontWeight.Bold, textAlign = TextAlign.End, color = TextBlack, maxLines = 1, softWrap = false)
        }

        if (data.isEmpty()) {
            Text(
                text = "Tekan preset n atau W untuk mulai menguji",
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodySmall,
                color = TextGray
            )
        } else {
            data.forEach { item ->
                val teksIter = item.waktuIteratifMs?.let { String.format(Locale.US, "%.4f", it) } ?: "-"
                val teksRek = item.waktuRekursifMs?.let { String.format(Locale.US, "%.4f", it) } ?: "-"

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Text(item.inputSize.toString(), Modifier.weight(0.14f), color = TextBlack, maxLines = 1, softWrap = false)
                    Text(item.kapasitasW.toString(), Modifier.weight(0.18f), color = TextBlack, maxLines = 1, softWrap = false)
                    Text(teksIter, Modifier.weight(0.26f), textAlign = TextAlign.End, color = TextBlack, maxLines = 1, softWrap = false)
                    Text(teksRek, Modifier.weight(0.26f), textAlign = TextAlign.End, color = TextBlack, maxLines = 1, softWrap = false)
                    Text(item.skorOptimal.toString(), Modifier.weight(0.16f), textAlign = TextAlign.End, fontWeight = FontWeight.Bold, color = TextBlack, maxLines = 1, softWrap = false)
                }
            }
        }
    }
}

@Composable
fun GrafikRunningTimeKnapsack(
    data: List<HasilUjiKnapsack>,
    warnaIteratif: Color,
    warnaRekursif: Color
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendaGrafikItem(warna = warnaIteratif, label = "Iteratif DP O(n·W)")
            LegendaGrafikItem(warna = warnaRekursif, label = "Rekursif O(2^n)")
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (data.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(BgLight, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Belum ada data grafik",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextGray
                )
            }
            return
        }

        val maxWaktu = data.maxOf {
            maxOf(it.waktuIteratifMs ?: 0.0, it.waktuRekursifMs ?: 0.0)
        }.coerceAtLeast(0.0001)

        Text(
            text = "Maks: ${String.format(Locale.US, "%.2f", maxWaktu)} ms",
            style = MaterialTheme.typography.labelSmall,
            color = TextGray
        )

        Spacer(modifier = Modifier.height(4.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
        ) {
            val paddingKiri = 16f
            val paddingBawah = 16f
            val lebarArea = size.width - paddingKiri
            val tinggiArea = size.height - paddingBawah

            drawLine(
                color = Color.LightGray,
                start = Offset(paddingKiri, 0f),
                end = Offset(paddingKiri, tinggiArea),
                strokeWidth = 3f
            )
            drawLine(
                color = Color.LightGray,
                start = Offset(paddingKiri, tinggiArea),
                end = Offset(size.width, tinggiArea),
                strokeWidth = 3f
            )

            val jarakX = if (data.size > 1) lebarArea / (data.size - 1) else lebarArea / 2f

            fun gambarKurva(ambilNilai: (HasilUjiKnapsack) -> Double?, warna: Color) {
                val path = Path()
                var titikAwal = true

                data.forEachIndexed { index, item ->
                    val nilai = ambilNilai(item) ?: return@forEachIndexed
                    val x = if (data.size > 1) paddingKiri + (index * jarakX) else paddingKiri + jarakX
                    val y = tinggiArea - ((nilai / maxWaktu).toFloat() * (tinggiArea - 16f))

                    if (titikAwal) {
                        path.moveTo(x, y)
                        titikAwal = false
                    } else {
                        path.lineTo(x, y)
                    }

                    drawCircle(
                        color = warna,
                        radius = 8f,
                        center = Offset(x, y)
                    )
                }

                drawPath(
                    path = path,
                    color = warna,
                    style = Stroke(width = 5f, cap = StrokeCap.Round)
                )
            }

            gambarKurva({ it.waktuIteratifMs }, warnaIteratif)
            gambarKurva({ it.waktuRekursifMs }, warnaRekursif)
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            data.forEach { item ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "n=${item.inputSize}",
                        fontSize = 10.sp,
                        maxLines = 1,
                        softWrap = false,
                        color = TextBlack
                    )
                    Text(
                        text = "W=${item.kapasitasW}",
                        fontSize = 10.sp,
                        maxLines = 1,
                        softWrap = false,
                        color = TextGray
                    )
                }
            }
        }
    }
}

@Composable
fun LegendaGrafikItem(warna: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .background(warna, CircleShape)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = TextBlack)
    }
}

@Composable
fun DashboardMetric(
    label: String,
    value: String,
    color: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextGray
        )

        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Black,
            color = color
        )
    }
}

@Composable
fun SimpleBarChart(
    title: String,
    data: List<Pair<String, Int>>,
    barColor: Color
) {

    val maxValue =
        data.maxOfOrNull { it.second }?.toFloat() ?: 1f

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {

        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = TextBlack
        )

        Spacer(modifier = Modifier.height(12.dp))

        data.forEach { (key, value) ->

            val label = when (key.lowercase()) {

                "jam" -> "Macet Total"
                "high" -> "Padat"
                "medium" -> "Sedang"
                "low" -> "Lancar"
                "stormy" -> "Badai"
                "sandstorms" -> "Badai Pasir"
                "fog" -> "Berkabut"
                "windy" -> "Angin Kencang"
                "cloudy" -> "Berawan"
                "sunny" -> "Cerah"
                "motorcycle" -> "Motor"
                "scooter" -> "Skuter"
                "electric_scooter" -> "Skuter Listrik"
                "nan", "" -> "Tidak Diketahui"
                else -> key
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
            ) {

                Text(
                    text = label,
                    modifier = Modifier.weight(0.38f),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextBlack,
                    maxLines = 1
                )

                Box(
                    modifier = Modifier
                        .weight(0.47f)
                        .height(12.dp)
                        .background(
                            BgLight,
                            RoundedCornerShape(6.dp)
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(
                                if (maxValue > 0)
                                    value / maxValue
                                else
                                    0f
                            )
                            .height(12.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(barColor)
                    )
                }

                Text(
                    text = value.toString(),
                    modifier = Modifier
                        .weight(0.15f)
                        .padding(start = 8.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextBlack,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}