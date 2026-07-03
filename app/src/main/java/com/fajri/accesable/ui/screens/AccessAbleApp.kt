package com.fajri.accesable.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Vibrator
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.*
import androidx.compose.animation.core.*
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fajri.accesable.database.ReminderEntity
import com.fajri.accesable.database.TransactionEntity
import com.fajri.accesable.database.ContactEntity
import com.fajri.accesable.ui.theme.*
import com.fajri.accesable.viewmodel.MainViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageFormat
import android.graphics.Rect
import android.graphics.YuvImage
import java.io.ByteArrayOutputStream
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import android.graphics.Paint
import android.graphics.Typeface
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy

@Composable
fun AccessAbleApp(viewModel: MainViewModel) {
    var showSplash by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(2000) // Beautiful splash delay
        showSplash = false
    }

    if (showSplash) {
        SplashScreen()
    } else {
        MainContainer(viewModel)
    }
}

@Composable
fun SplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AccessBlue),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(Color.White)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = com.fajri.accesable.R.drawable.app_icon_foreground),
                    contentDescription = "AccessAble Logo",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "AccessAble",
                style = MaterialTheme.typography.displayLarge.copy(color = Color.White),
                fontWeight = FontWeight.Black
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Asisten Aksesibilitas Pintar",
                style = MaterialTheme.typography.titleMedium.copy(color = AccessBlueLight),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(48.dp))

            CircularProgressIndicator(color = Color.White, strokeWidth = 4.dp)
        }

        Text(
            text = "Created By Khaerul Fajri",
            style = MaterialTheme.typography.labelLarge.copy(color = Color.White.copy(alpha = 0.8f)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainContainer(viewModel: MainViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val isVoiceEnabled by viewModel.isVoiceEnabled.collectAsStateWithLifecycle()
    val isAlarmActive by viewModel.isAlarmActive.collectAsStateWithLifecycle()
    val activeAlarmTitle by viewModel.activeAlarmTitle.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccessibilityNew,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = "AccessAble",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.toggleVoiceEnabled() }
                    ) {
                        Icon(
                            imageVector = if (isVoiceEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                            contentDescription = if (isVoiceEnabled) "Matikan Suara" else "Aktifkan Suara",
                            tint = Color.White
                        )
                    }
                    IconButton(
                        onClick = { viewModel.speakOut("Aplikasi AccessAble. Dikembangkan oleh Khaerul Fajri.") }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Informasi Aplikasi",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AccessBlue
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                val items = listOf(
                    Triple("dashboard", Icons.Default.GridView, "Menu"),
                    Triple("pengeluaran", Icons.Default.Wallet, "Keuangan"),
                    Triple("reminder", Icons.Default.Alarm, "Pengingat"),
                    Triple("komunikasi", Icons.Default.VolumeUp, "Bicara"),
                    Triple("darurat", Icons.Default.Warning, "Darurat")
                )

                items.forEach { (route, icon, label) ->
                    val selected = currentScreen == route || (route == "dashboard" && currentScreen == "scan")
                    NavigationBarItem(
                        selected = selected,
                        onClick = { viewModel.navigateTo(route) },
                        icon = {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                modifier = Modifier.size(28.dp),
                                tint = if (selected) AccessBlue else TextLight
                            )
                        },
                        label = {
                            Text(
                                text = label,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 12.sp,
                                color = if (selected) AccessBlue else TextLight
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = AccessBlueLight.copy(alpha = 0.5f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(CleanBackground)
        ) {
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(220))
                },
                label = "ScreenNavigation"
            ) { target ->
                when (target) {
                    "dashboard" -> DashboardScreen(viewModel)
                    "scan" -> ScanUangScreen(viewModel)
                    "pengeluaran" -> PengeluaranScreen(viewModel)
                    "reminder" -> ReminderScreen(viewModel)
                    "komunikasi" -> KomunikasiScreen(viewModel)
                    "darurat" -> DaruratScreen(viewModel)
                    "profil" -> ProfilScreen(viewModel)
                    else -> DashboardScreen(viewModel)
                }
            }
        }
    }

    // Active Alarm Overlays (Req: Mengeluarkan nada dering jika jadwal sudah sesuai)
    if (isAlarmActive) {
        Dialog(onDismissRequest = { viewModel.stopAlarm() }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = AccessRed),
                modifier = Modifier.padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Alarm,
                        contentDescription = "Alarm Pengingat",
                        tint = Color.White,
                        modifier = Modifier.size(72.dp)
                    )
                    Text(
                        text = "WAKTUNYA KEGIATAN!",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = activeAlarmTitle,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { viewModel.stopAlarm() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = AccessRed),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("BERHENTI / MATIKAN ALARM", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ========================= FITUR 1: SCAN RUPIAH SCREEN
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanUangScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val scanResult by viewModel.scanResult.collectAsStateWithLifecycle()
    val scanWord by viewModel.scanWord.collectAsStateWithLifecycle()
    val isScanning by viewModel.isScanning.collectAsStateWithLifecycle()
    val selectedSimulatedRupiah by viewModel.selectedSimulatedRupiah.collectAsStateWithLifecycle()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            launcher.launch(Manifest.permission.CAMERA)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = { viewModel.navigateTo("dashboard") },
                colors = ButtonDefaults.textButtonColors(contentColor = AccessBlue)
            ) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                Spacer(modifier = Modifier.width(4.dp))
                Text("KEMBALI KE MENU", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Simulation selection row (Req: Nominal scan uang sesuai yang discan)
        Text(
            text = "SIMULASI LEMBARAN RUPIAH:",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = TextLight,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Left
        )
        Spacer(modifier = Modifier.height(4.dp))
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val nominalList = listOf("Otomatis", "Rp 100.000", "Rp 50.000", "Rp 20.000", "Rp 10.000", "Rp 5.000", "Rp 2.000", "Rp 1.000")
            items(nominalList) { item ->
                val isSelected = item == selectedSimulatedRupiah
                val chipColor = when (item) {
                    "Rp 100.000" -> Color(0xFFFCE4EC) // Light Red
                    "Rp 50.000" -> Color(0xFFE3F2FD) // Light Blue
                    "Rp 20.000" -> Color(0xFFE8F5E9) // Light Green
                    "Rp 10.000" -> Color(0xFFF3E5F5) // Light Purple
                    "Rp 5.000" -> Color(0xFFFFF3E0) // Light Orange
                    "Rp 2.000" -> Color(0xFFECEFF1) // Light Gray
                    "Rp 1.000" -> Color(0xFFEFEBE9) // Light Brown
                    else -> AccessBlueLight
                }
                val textColor = when (item) {
                    "Rp 100.000" -> Color(0xFFC2185B)
                    "Rp 50.000" -> Color(0xFF1976D2)
                    "Rp 20.000" -> Color(0xFF388E3C)
                    "Rp 10.000" -> Color(0xFF7B1FA2)
                    "Rp 5.000" -> Color(0xFFF57C00)
                    "Rp 2.000" -> Color(0xFF455A64)
                    "Rp 1.000" -> Color(0xFF5D4037)
                    else -> AccessBlue
                }

                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.setSelectedSimulatedRupiah(item) },
                    label = { Text(item, fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = textColor,
                        selectedLabelColor = Color.White,
                        containerColor = chipColor,
                        labelColor = textColor
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .border(4.dp, AccessBlue, RoundedCornerShape(24.dp))
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            if (hasCameraPermission) {
                CameraXPreview()
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(
                        Icons.Default.CameraAlt,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.6f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Izin Kamera Dibutuhkan",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { launcher.launch(Manifest.permission.CAMERA) },
                        colors = ButtonDefaults.buttonColors(containerColor = AccessBlue)
                    ) {
                        Text("Aktifkan Kamera")
                    }
                }
            }

            if (isScanning) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .background(Color.Red)
                        .align(Alignment.Center)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CardBackground),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "HASIL PINDAI",
                    fontSize = 14.sp,
                    color = TextLight,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = scanResult ?: "Arahkan kamera ke uang...",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (scanResult != null && scanResult != "Sedang memindai...") AccessGreen else TextDark
                )

                if (scanWord != null) {
                    Text(
                        text = scanWord!!,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextLight
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { viewModel.startScanning() },
                        enabled = !isScanning,
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .testTag("scan_again_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = AccessBlue)
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("PINDAI UANG", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { viewModel.speakScanResult() },
                        enabled = scanResult != null && !isScanning,
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AccessGreen)
                    ) {
                        Icon(Icons.Default.VolumeUp, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("BACAKAN", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun CameraXPreview() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }

    AndroidView(
        factory = { ctx ->
            val previewView = PreviewView(ctx).apply {
                scaleType = PreviewView.ScaleType.FILL_CENTER
            }
            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        cameraSelector,
                        preview
                    )
                } catch (exc: Exception) {
                    Log.e("CameraPreview", "Binding failed", exc)
                }
            }, ContextCompat.getMainExecutor(ctx))
            previewView
        },
        modifier = Modifier.fillMaxSize()
    )
}

// ========================= FITUR 2: PENGELUARAN HARIAN SCREEN
@Composable
fun PengeluaranScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val balance by viewModel.balance.collectAsStateWithLifecycle()
    val totalIncome by viewModel.totalIncome.collectAsStateWithLifecycle()
    val totalExpense by viewModel.totalExpense.collectAsStateWithLifecycle()

    val isRecognizerListening by viewModel.isRecognizerListening.collectAsStateWithLifecycle()
    val recognizedText by viewModel.recognizedText.collectAsStateWithLifecycle()

    var showAddDialog by remember { mutableStateOf(false) }

    var hasRecordAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val recordAudioLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasRecordAudioPermission = granted
        if (granted) {
            viewModel.startVoiceInputForTransaction()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = AccessBlue),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "SALDO SEKARANG",
                    color = AccessBlueLight,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Rp ${formatNominal(balance)}",
                    color = Color.White,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Black
                )

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.2f))
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Pemasukan", color = AccessBlueLight, fontSize = 12.sp)
                        Text("Rp ${formatNominal(totalIncome)}", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(modifier = Modifier
                        .width(1.dp)
                        .height(40.dp)
                        .background(Color.White.copy(alpha = 0.2f)))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Pengeluaran", color = AccessBlueLight, fontSize = 12.sp)
                        Text("Rp ${formatNominal(totalExpense)}", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Riwayat Transaksi",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark
            )
            TextButton(
                onClick = { showAddDialog = true },
                colors = ButtonDefaults.textButtonColors(contentColor = AccessBlue)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Text("MANUAL", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(modifier = Modifier.weight(1f)) {
            if (transactions.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Belum ada riwayat keuangan.", color = TextLight, fontSize = 16.sp)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(transactions) { tx ->
                        TransactionItem(tx, onDelete = { viewModel.deleteTransaction(tx.id) })
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = {
                    if (hasRecordAudioPermission) {
                        viewModel.startVoiceInputForTransaction()
                    } else {
                        recordAudioLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(64.dp)
                    .clip(RoundedCornerShape(16.dp)),
                colors = ButtonDefaults.buttonColors(containerColor = AccessBlue)
            ) {
                Icon(
                    imageVector = Icons.Default.Mic,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("REKAM SUARA", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }

    // Speech recognition popup overlay (Req: Rekam suara finansial)
    if (isRecognizerListening) {
        Dialog(onDismissRequest = { viewModel.stopAlarm() }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                modifier = Modifier.padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        "Perekam Suara Aktif 🎙️",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccessBlue
                    )
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .background(AccessBlueLight, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Mic,
                            contentDescription = null,
                            tint = AccessBlue,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                    Text(
                        text = recognizedText,
                        textAlign = TextAlign.Center,
                        color = TextDark,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Contoh ucapan:\n'Beli bakso dua puluh ribu rupiah'\n'Terima uang jajan seratus ribu'",
                        textAlign = TextAlign.Center,
                        color = TextLight,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        var txTitle by remember { mutableStateOf("") }
        var txAmount by remember { mutableStateOf("") }
        var txType by remember { mutableStateOf("EXPENSE") }

        Dialog(onDismissRequest = { showAddDialog = false }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                modifier = Modifier.padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        "Tambah Keuangan",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CleanBackground, RoundedCornerShape(12.dp))
                            .padding(4.dp)
                    ) {
                        Button(
                            onClick = { txType = "EXPENSE" },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (txType == "EXPENSE") AccessRed else Color.Transparent,
                                contentColor = if (txType == "EXPENSE") Color.White else TextDark
                            ),
                            elevation = null
                        ) {
                            Text("Pengeluaran")
                        }
                        Button(
                            onClick = { txType = "INCOME" },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (txType == "INCOME") AccessGreen else Color.Transparent,
                                contentColor = if (txType == "INCOME") Color.White else TextDark
                            ),
                            elevation = null
                        ) {
                            Text("Pemasukan")
                        }
                    }

                    OutlinedTextField(
                        value = txTitle,
                        onValueChange = { txTitle = it },
                        label = { Text("Nama Pengeluaran / Sumber") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = txAmount,
                        onValueChange = { txAmount = it },
                        label = { Text("Jumlah (Rp)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { showAddDialog = false }) {
                            Text("BATAL", color = TextLight)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val amt = txAmount.toDoubleOrNull() ?: 0.0
                                if (txTitle.isNotEmpty() && amt > 0.0) {
                                    viewModel.addTransaction(txTitle, amt, txType)
                                    showAddDialog = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AccessBlue)
                        ) {
                            Text("SIMPAN")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TransactionItem(transaction: TransactionEntity, onDelete: () -> Unit) {
    val isExpense = transaction.type == "EXPENSE"
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            color = if (isExpense) AccessRedLight else AccessGreenLight,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isExpense) Icons.Default.TrendingDown else Icons.Default.TrendingUp,
                        contentDescription = null,
                        tint = if (isExpense) AccessRed else AccessGreen
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = transaction.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = TextDark
                    )
                    Text(
                        text = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()).format(Date(transaction.timestamp)),
                        fontSize = 12.sp,
                        color = TextLight
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${if (isExpense) "-" else "+"} Rp ${formatNominal(transaction.amount)}",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = if (isExpense) AccessRed else AccessGreen
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = TextLight)
                }
            }
        }
    }
}

// ========================= FITUR 3: SMART REMINDER SCREEN (Aktivitas Saja)
@Composable
fun ReminderScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val reminders by viewModel.reminders.collectAsStateWithLifecycle()

    val isRecognizerListening by viewModel.isRecognizerListening.collectAsStateWithLifecycle()
    val recognizedText by viewModel.recognizedText.collectAsStateWithLifecycle()

    var showAddDialog by remember { mutableStateOf(false) }

    var hasRecordAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val recordAudioLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasRecordAudioPermission = granted
        if (granted) {
            viewModel.startVoiceInputForReminder()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Req: Hapus semua kategori, buat di dalam "Aktivitas" saja.
        Text(
            text = "DAFTAR REMINDER AKTIVITAS",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = AccessBlue,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Box(modifier = Modifier.weight(1f)) {
            if (reminders.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Belum ada reminder terjadwal.", color = TextLight, fontSize = 16.sp)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(reminders) { rm ->
                        ReminderItem(
                            reminder = rm,
                            onToggle = { viewModel.toggleReminder(rm) },
                            onDelete = { viewModel.deleteReminder(rm.id) }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = {
                    if (hasRecordAudioPermission) {
                        viewModel.startVoiceInputForReminder()
                    } else {
                        recordAudioLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(64.dp)
                    .clip(RoundedCornerShape(16.dp)),
                colors = ButtonDefaults.buttonColors(containerColor = AccessBlue)
            ) {
                Icon(
                    imageVector = Icons.Default.Mic,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("REKAM JADWAL", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = { showAddDialog = true },
                modifier = Modifier
                    .height(64.dp)
                    .width(100.dp)
                    .clip(RoundedCornerShape(16.dp)),
                colors = ButtonDefaults.buttonColors(containerColor = AccessGreen)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(28.dp))
            }
        }
    }

    // Voice record overlay dialog for Reminder (Req: Tambah jadwal dengan suara)
    if (isRecognizerListening) {
        Dialog(onDismissRequest = { viewModel.stopAlarm() }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                modifier = Modifier.padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        "Rekam Jadwal Aktif 🎙️",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccessBlue
                    )
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .background(AccessBlueLight, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Mic,
                            contentDescription = null,
                            tint = AccessBlue,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                    Text(
                        text = recognizedText,
                        textAlign = TextAlign.Center,
                        color = TextDark,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Ucapkan aktivitas dan jam:\n'Olahraga jam enam pagi'\n'Minum obat jam delapan malam'",
                        textAlign = TextAlign.Center,
                        color = TextLight,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        var remTitle by remember { mutableStateOf("") }
        var remTime by remember { mutableStateOf("08:00") }

        Dialog(onDismissRequest = { showAddDialog = false }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                modifier = Modifier.padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        "Tambah Reminder",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )

                    OutlinedTextField(
                        value = remTitle,
                        onValueChange = { remTitle = it },
                        label = { Text("Nama Pengingat / Aktivitas") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = remTime,
                        onValueChange = { remTime = it },
                        label = { Text("Waktu (contoh: 08:00)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { showAddDialog = false }) {
                            Text("BATAL", color = TextLight)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (remTitle.isNotEmpty()) {
                                    // Req: Put everything in "Aktivitas" category
                                    viewModel.addReminder(remTitle, "Aktivitas", remTime)
                                    showAddDialog = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AccessBlue)
                        ) {
                            Text("SIMPAN")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReminderItem(reminder: ReminderEntity, onToggle: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(
                            color = AccessGreen.copy(alpha = 0.15f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = AccessGreen,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = reminder.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = TextDark
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Aktivitas",
                            fontSize = 12.sp,
                            color = AccessGreen,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Jam ${reminder.time}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextLight
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(
                    checked = reminder.isEnabled,
                    onCheckedChange = { onToggle() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = AccessBlue
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = TextLight)
                }
            }
        }
    }
}

// ========================= FITUR 4: KOMUNIKASI AKSESIBEL SCREEN
@Composable
fun KomunikasiScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val mode by viewModel.komunikasiMode.collectAsStateWithLifecycle()
    val sttText by viewModel.sttText.collectAsStateWithLifecycle()
    val isSttListening by viewModel.isSttListening.collectAsStateWithLifecycle()
    val ttsText by viewModel.ttsText.collectAsStateWithLifecycle()

    var hasRecordAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val recordAudioLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasRecordAudioPermission = granted
        if (granted) {
            viewModel.startRealTimeStt()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(16.dp))
                .padding(4.dp)
        ) {
            Button(
                onClick = { viewModel.setKomunikasiMode("STT") },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (mode == "STT") AccessBlue else Color.Transparent,
                    contentColor = if (mode == "STT") Color.White else TextDark
                ),
                elevation = null,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Suara ➔ Teks", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = { viewModel.setKomunikasiMode("TTS") },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (mode == "TTS") AccessBlue else Color.Transparent,
                    contentColor = if (mode == "TTS") Color.White else TextDark
                ),
                elevation = null,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Teks ➔ Suara", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (mode == "STT") {
            Card(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "Hasil Teks Real Time",
                            fontWeight = FontWeight.Bold,
                            color = TextLight,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = sttText.ifEmpty { "Tekan tombol mikrofon di bawah lalu mulai berbicara..." },
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (sttText.isEmpty()) TextLight else TextDark,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.verticalScroll(rememberScrollState())
                        )
                    }

                    if (isSttListening) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.height(60.dp)
                        ) {
                            val infiniteTransition = rememberInfiniteTransition(label = "Waves")
                            for (i in 1..8) {
                                val heightMultiplier by infiniteTransition.animateFloat(
                                    initialValue = 10f,
                                    targetValue = 60f,
                                    animationSpec = infiniteRepeatable(
                                        animation = tween(300 + (i * 50), easing = FastOutSlowInEasing),
                                        repeatMode = RepeatMode.Reverse
                                    ),
                                    label = "WaveHeight"
                                )
                                Box(
                                    modifier = Modifier
                                        .width(6.dp)
                                        .height(heightMultiplier.dp)
                                        .background(AccessBlue, RoundedCornerShape(3.dp))
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Button(
                            onClick = { viewModel.clearStt() },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = CleanBackground, contentColor = TextDark)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("BERSIHKAN", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    if (hasRecordAudioPermission) {
                        viewModel.startRealTimeStt()
                    } else {
                        recordAudioLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape),
                colors = ButtonDefaults.buttonColors(containerColor = AccessBlue)
            ) {
                Icon(
                    imageVector = Icons.Default.Mic,
                    contentDescription = "Mulai Rekam Suara",
                    modifier = Modifier.size(36.dp),
                    tint = Color.White
                )
            }
        } else {
            Card(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedTextField(
                        value = ttsText,
                        onValueChange = { viewModel.updateTtsText(it) },
                        placeholder = { Text("Ketik kata atau kalimat di sini untuk dibacakan...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        textStyle = TextStyle(fontSize = 20.sp, color = TextDark),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AccessBlue,
                            unfocusedBorderColor = CleanBackground
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Saran Kalimat Cepat:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextLight)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val presets = listOf(
                                "Tolong ambilkan air",
                                "Bantu saya ke toilet",
                                "Saya butuh istirahat",
                                "Terima kasih banyak",
                                "Saya merasa sakit"
                            )
                            presets.forEach { text ->
                                Box(
                                    modifier = Modifier
                                        .background(AccessBlueLight, RoundedCornerShape(12.dp))
                                        .clickable {
                                            viewModel.updateTtsText(text)
                                            viewModel.speakOut(text)
                                        }
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Text(text, color = AccessBlueDark, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = { viewModel.speakTtsText() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .clip(RoundedCornerShape(16.dp)),
                colors = ButtonDefaults.buttonColors(containerColor = AccessBlue)
            ) {
                Icon(Icons.Default.VolumeUp, contentDescription = null, modifier = Modifier.size(28.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("BACAKAN SUARA", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ========================= FITUR 5: EMERGENCY HELP SCREEN (Dynamic SOS & Location)
@Composable
fun DaruratScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val isSosActive by viewModel.isSosActive.collectAsStateWithLifecycle()
    val currentLocation by viewModel.currentLocationString.collectAsStateWithLifecycle()
    val contacts by viewModel.contacts.collectAsStateWithLifecycle()

    val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator

    var showAddContactDialog by remember { mutableStateOf(false) }

    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasLocationPermission = granted
        if (granted) {
            viewModel.updateLocation()
        }
    }

    // Req: GPS Location auto update on start
    LaunchedEffect(Unit) {
        if (hasLocationPermission) {
            viewModel.updateLocation()
        } else {
            locationLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                "MENU DARURAT",
                fontSize = 14.sp,
                color = AccessRed,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Butuh bantuan darurat? Tekan tombol SOS besar di bawah.",
                fontSize = 16.sp,
                color = TextLight,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(230.dp)
                .clickable {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        vibrator?.vibrate(android.os.VibrationEffect.createOneShot(500, android.os.VibrationEffect.DEFAULT_AMPLITUDE))
                    } else {
                        vibrator?.vibrate(500)
                    }
                    viewModel.triggerSos()
                }
        ) {
            val infiniteTransition = rememberInfiniteTransition(label = "SosPulse")
            val scale by infiniteTransition.animateFloat(
                initialValue = 1f,
                targetValue = 1.3f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "SosScale"
            )
            val alpha by infiniteTransition.animateFloat(
                initialValue = 0.4f,
                targetValue = 0f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "SosAlpha"
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .scale(scale)
                    .background(AccessRed.copy(alpha = alpha), CircleShape)
            )

            Box(
                modifier = Modifier
                    .size(170.dp)
                    .background(AccessRed, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isSosActive) "SOS!!" else "SOS",
                    color = Color.White,
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.MyLocation, contentDescription = null, tint = AccessBlue)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Lokasi Terakhir Anda (GPS)", fontSize = 12.sp, color = TextLight)
                            Text(currentLocation, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextDark, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { viewModel.shareCurrentLocation() },
                        colors = ButtonDefaults.buttonColors(containerColor = AccessBlue)
                    ) {
                        Text("KIRIM", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Req: Nomor telepon kontak SOS bisa ditambahkan & dihapus kapan pun oleh pengguna
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Kontak Cepat Darurat:", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextLight)
                TextButton(
                    onClick = { showAddContactDialog = true },
                    colors = ButtonDefaults.textButtonColors(contentColor = AccessBlue)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("TAMBAH", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }

            if (contacts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Belum ada kontak darurat.", color = TextLight, fontSize = 14.sp)
                }
            } else {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(contacts) { contact ->
                        Card(
                            modifier = Modifier
                                .width(140.dp)
                                .clickable {
                                    val intent = Intent(Intent.ACTION_DIAL).apply {
                                        data = Uri.parse("tel:${contact.phone}")
                                    }
                                    context.startActivity(intent)
                                    viewModel.speakOut("Menghubungi nomor telepon ${contact.name}")
                                },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = CardBackground)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Phone, contentDescription = null, tint = AccessGreen, modifier = Modifier.size(24.dp))
                                    IconButton(
                                        onClick = { viewModel.deleteEmergencyContact(contact) },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = AccessRed, modifier = Modifier.size(16.dp))
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(contact.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextDark, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(contact.phone, fontSize = 11.sp, color = TextLight, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddContactDialog) {
        var newContactName by remember { mutableStateOf("") }
        var newContactPhone by remember { mutableStateOf("") }

        Dialog(onDismissRequest = { showAddContactDialog = false }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                modifier = Modifier.padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        "Tambah Kontak Darurat",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )

                    OutlinedTextField(
                        value = newContactName,
                        onValueChange = { newContactName = it },
                        label = { Text("Nama") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = newContactPhone,
                        onValueChange = { newContactPhone = it },
                        label = { Text("Nomor Telepon") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { showAddContactDialog = false }) {
                            Text("BATAL", color = TextLight)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (newContactName.isNotEmpty() && newContactPhone.isNotEmpty()) {
                                    viewModel.addEmergencyContact(newContactName, newContactPhone)
                                    showAddContactDialog = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AccessBlue)
                        ) {
                            Text("SIMPAN")
                        }
                    }
                }
            }
        }
    }
}

// ========================= MAIN DASHBOARD SCREEN (FITUR 1-5 HUB)
@Composable
fun DashboardScreen(viewModel: MainViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = CardBackground),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(CleanBackground)
                        .padding(8.dp)
                ) {
                    Image(
                        painter = painterResource(id = com.fajri.accesable.R.drawable.app_icon_foreground),
                        contentDescription = "AccessAble Logo",
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        "AccessAble",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = AccessBlue
                    )
                    Text(
                        "Aplikasi pendamping aktivitas harian untuk penyandang disabilitas & lansia.",
                        fontSize = 13.sp,
                        color = TextLight,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = AccessBlueLight.copy(alpha = 0.4f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Selamat Datang 👋",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = AccessBlueDark
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Ada yang bisa AccessAble bantu hari ini?",
                    fontSize = 15.sp,
                    color = TextDark
                )
            }
        }

        Text(
            text = "FITUR UTAMA",
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = TextLight,
            modifier = Modifier.padding(top = 4.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DashboardGridCard(
                title = "Scan Uang",
                description = "Deteksi nominal uang kertas",
                icon = Icons.Default.CameraAlt,
                color = AccessBlue,
                bgColor = AccessBlueLight.copy(alpha = 0.4f),
                modifier = Modifier.weight(1f),
                onClick = { viewModel.navigateTo("scan") }
            )

            DashboardGridCard(
                title = "Keuangan",
                description = "Pencatatan saldo harian",
                icon = Icons.Default.Wallet,
                color = AccessGreen,
                bgColor = AccessGreenLight,
                modifier = Modifier.weight(1f),
                onClick = { viewModel.navigateTo("pengeluaran") }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DashboardGridCard(
                title = "Reminder",
                description = "Pengingat obat & aktivitas",
                icon = Icons.Default.Alarm,
                color = AccessOrange,
                bgColor = AccessOrangeLight,
                modifier = Modifier.weight(1f),
                onClick = { viewModel.navigateTo("reminder") }
            )

            DashboardGridCard(
                title = "Komunikasi",
                description = "Suara ➔ Teks & Teks ➔ Suara",
                icon = Icons.Default.Sms,
                color = AccessPurple,
                bgColor = AccessPurpleLight,
                modifier = Modifier.weight(1f),
                onClick = { viewModel.navigateTo("komunikasi") }
            )
        }

        Button(
            onClick = { viewModel.navigateTo("darurat") },
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .clip(RoundedCornerShape(16.dp)),
            colors = ButtonDefaults.buttonColors(containerColor = AccessRed)
        ) {
            Icon(Icons.Default.Warning, contentDescription = null, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("SOS DARURAT", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { viewModel.navigateTo("profil") },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardBackground),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(AccessBlueLight, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = AccessBlueDark)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Profil Pengguna", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Created By Khaerul Fajri", fontSize = 12.sp, color = TextLight)
                    }
                }
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextLight)
            }
        }
    }
}

@Composable
fun DashboardGridCard(
    title: String,
    description: String,
    icon: ImageVector,
    color: Color,
    bgColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(145.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(bgColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(28.dp)
                )
            }

            Column {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = TextDark
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    fontSize = 11.sp,
                    color = TextLight,
                    lineHeight = 14.sp
                )
            }
        }
    }
}

// ========================= PROFIL SCREEN (ACCESSIBLE DETAILS)
@Composable
fun ProfilScreen(viewModel: MainViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .size(110.dp)
                    .background(AccessBlueLight, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Person,
                    contentDescription = null,
                    tint = AccessBlue,
                    modifier = Modifier.size(56.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                "AccessAble User",
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = TextDark
            )
            Text(
                "Pengguna Prioritas",
                fontSize = 14.sp,
                color = TextLight
            )

            Spacer(modifier = Modifier.height(32.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    ProfileMenuRow(
                        title = "Pengaturan Suara (TTS)",
                        icon = Icons.Default.VolumeUp,
                        onClick = { viewModel.speakOut("Membuka Pengaturan Suara. Bahasa default saat ini adalah Bahasa Indonesia.") }
                    )
                    HorizontalDivider(color = CleanBackground)
                    ProfileMenuRow(
                        title = "Bahasa Aplikasi (Indonesia)",
                        icon = Icons.Default.Language,
                        onClick = { viewModel.speakOut("Bahasa aplikasi disetel ke Bahasa Indonesia.") }
                    )
                    HorizontalDivider(color = CleanBackground)
                    ProfileMenuRow(
                        title = "Tentang Aplikasi",
                        icon = Icons.Default.Info,
                        onClick = { viewModel.speakOut("Aplikasi AccessAble Versi 1.0. Dibuat Oleh Khaerul Fajri.") }
                    )
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = AccessBlueLight.copy(alpha = 0.2f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "PENGEMBANG APLIKASI",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = AccessBlueDark
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Khaerul Fajri",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextDark
                )
                Text(
                    "Senior Android Engineer + UI/UX Designer",
                    fontSize = 13.sp,
                    color = TextLight
                )
            }
        }
    }
}

@Composable
fun ProfileMenuRow(title: String, icon: ImageVector, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = AccessBlue)
            Spacer(modifier = Modifier.width(12.dp))
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = TextDark)
        }
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextLight)
    }
}

fun formatNominal(amount: Double): String {
    return String.format(Locale.US, "%,.0f", amount).replace(",", ".")
}
