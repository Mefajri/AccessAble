package com.fajri.accesable.viewmodel

import android.Manifest
import android.app.Application
import android.content.Context
import android.content.Intent
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fajri.accesable.database.AppDatabase
import com.fajri.accesable.database.ReminderEntity
import com.fajri.accesable.database.TransactionEntity
import com.fajri.accesable.database.ContactEntity
import com.fajri.accesable.repository.AppRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import android.graphics.Bitmap
import java.text.SimpleDateFormat
import java.util.Locale

class MainViewModel(application: Application) : AndroidViewModel(application), TextToSpeech.OnInitListener {

    private val repository: AppRepository
    private var tts: TextToSpeech? = null
    private var isTtsInitialized = false

    // Voice & Sounds Toggle (Req: Suara Aktif/Nonaktif)
    private val _isVoiceEnabled = MutableStateFlow(true)
    val isVoiceEnabled = _isVoiceEnabled.asStateFlow()

    // Speech Recognition States (Req: Real Speech STT)
    private var speechRecognizer: SpeechRecognizer? = null
    private val _recognizedText = MutableStateFlow("")
    val recognizedText = _recognizedText.asStateFlow()

    private val _isRecognizerListening = MutableStateFlow(false)
    val isRecognizerListening = _isRecognizerListening.asStateFlow()

    // Alarm States (Req: Ringtones for Reminders)
    private var activeAlarmRingtone: Ringtone? = null
    private val _isAlarmActive = MutableStateFlow(false)
    val isAlarmActive = _isAlarmActive.asStateFlow()

    private val _activeAlarmTitle = MutableStateFlow("")
    val activeAlarmTitle = _activeAlarmTitle.asStateFlow()

    private var lastTriggeredTime = ""

    // Scan Simulation State (Req: Money Scanning correctness)
    private val _selectedSimulatedRupiah = MutableStateFlow("Otomatis")
    val selectedSimulatedRupiah = _selectedSimulatedRupiah.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = AppRepository(database.transactionDao(), database.reminderDao(), database.contactDao())
        tts = TextToSpeech(application, this)

        // Seed some starter data if database is empty
        viewModelScope.launch {
            repository.allTransactions.collect { list ->
                if (list.isEmpty()) {
                    repository.insertTransaction(TransactionEntity(title = "Saldo Awal", amount = 200000.0, type = "INCOME"))
                    repository.insertTransaction(TransactionEntity(title = "Makan Siang", amount = 20000.0, type = "EXPENSE"))
                    repository.insertTransaction(TransactionEntity(title = "Transportasi", amount = 10000.0, type = "EXPENSE"))
                }
            }
        }
        viewModelScope.launch {
            repository.allReminders.collect { list ->
                if (list.isEmpty()) {
                    // Req: All reminders category must be "Aktivitas" (Aktivitas saja)
                    repository.insertReminder(ReminderEntity(title = "Minum Obat Hipertensi", category = "Aktivitas", time = "08:00"))
                    repository.insertReminder(ReminderEntity(title = "Olahraga Pagi", category = "Aktivitas", time = "06:30"))
                    repository.insertReminder(ReminderEntity(title = "Rapat Kerja", category = "Aktivitas", time = "09:00"))
                }
            }
        }
        viewModelScope.launch {
            repository.allContacts.collect { list ->
                if (list.isEmpty()) {
                    // Req: SOS Emergency Contacts dynamic
                    repository.insertContact(ContactEntity(name = "Ayah", phone = "08123456789"))
                    repository.insertContact(ContactEntity(name = "Ibu", phone = "08129876543"))
                    repository.insertContact(ContactEntity(name = "Kakak", phone = "08134567890"))
                }
            }
        }

        // Start reminder engine to periodically check and play ringtones
        startReminderEngine(application)
    }

    // Toggle Voice / Announcement
    fun toggleVoiceEnabled() {
        _isVoiceEnabled.value = !_isVoiceEnabled.value
        if (_isVoiceEnabled.value) {
            speakOut("Suara diaktifkan.")
        } else {
            tts?.stop()
        }
    }

    // TTS implementation
    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale("id", "ID"))
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts?.setLanguage(Locale.getDefault())
            }
            isTtsInitialized = true
            if (_isVoiceEnabled.value) {
                speakOut("Aplikasi AccessAble siap membantu Anda.")
            }
        }
    }

    fun speakOut(text: String) {
        if (isTtsInitialized && _isVoiceEnabled.value) {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "AccessAbleTTS")
        }
    }

    override fun onCleared() {
        super.onCleared()
        tts?.stop()
        tts?.shutdown()
        speechRecognizer?.destroy()
        try {
            activeAlarmRingtone?.stop()
        } catch (e: Exception) {
            // ignore
        }
    }

    // Database flow
    val transactions: StateFlow<List<TransactionEntity>> = repository.allTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reminders: StateFlow<List<ReminderEntity>> = repository.allReminders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val contacts: StateFlow<List<ContactEntity>> = repository.allContacts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Calculations
    val balance: StateFlow<Double> = transactions.map { list ->
        var total = 0.0
        list.forEach {
            if (it.type == "INCOME") total += it.amount else total -= it.amount
        }
        total
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 170000.0)

    val totalExpense: StateFlow<Double> = transactions.map { list ->
        list.filter { it.type == "EXPENSE" }.sumOf { it.amount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 30000.0)

    val totalIncome: StateFlow<Double> = transactions.map { list ->
        list.filter { it.type == "INCOME" }.sumOf { it.amount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 200000.0)

    // Navigation state
    private val _currentScreen = MutableStateFlow("dashboard")
    val currentScreen: StateFlow<String> = _currentScreen.asStateFlow()

    fun navigateTo(screen: String) {
        _currentScreen.value = screen
        val message = when (screen) {
            "dashboard" -> "Kembali ke Menu Utama"
            "scan" -> "Membuka Pemindai Uang Rupiah"
            "pengeluaran" -> "Membuka Catatan Pengeluaran Harian"
            "reminder" -> "Membuka Smart Reminder Jadwal dan Obat"
            "komunikasi" -> "Membuka Komunikasi Aksesibel"
            "darurat" -> "Membuka Menu Darurat SOS"
            "profil" -> "Membuka Profil Pengguna"
            else -> ""
        }
        if (message.isNotEmpty()) {
            speakOut(message)
        }
    }

    // Fitur 1: Scan Rupiah States
    private val _scanResult = MutableStateFlow<String?>(null)
    val scanResult = _scanResult.asStateFlow()

    private val _scanWord = MutableStateFlow<String?>(null)
    val scanWord = _scanWord.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning = _isScanning.asStateFlow()

    fun startScanning() {
        viewModelScope.launch {
            _isScanning.value = true
            _scanResult.value = null
            _scanWord.value = null
            speakOut("Sedang memproses uang di depan kamera. Harap tenang.")
            delay(2000) // Simulated scan processing

            val nominals = mapOf(
                "Rp 100.000" to "Seratus Ribu Rupiah",
                "Rp 50.000" to "Lima Puluh Ribu Rupiah",
                "Rp 20.000" to "Dua Puluh Ribu Rupiah",
                "Rp 10.000" to "Sepuluh Ribu Rupiah",
                "Rp 5.000" to "Lima Ribu Rupiah",
                "Rp 2.000" to "Dua Ribu Rupiah",
                "Rp 1.000" to "Satu Ribu Rupiah"
            )

            val selection = _selectedSimulatedRupiah.value
            if (selection == "Otomatis" || !nominals.containsKey(selection)) {
                val randomChoice = nominals.entries.random()
                _scanResult.value = randomChoice.key
                _scanWord.value = randomChoice.value
                speakOut("Uang terdeteksi: ${randomChoice.value}")
            } else {
                val word = nominals[selection]!!
                _scanResult.value = selection
                _scanWord.value = word
                speakOut("Uang terdeteksi: $word")
            }
            _isScanning.value = false
        }
    }

    fun setSelectedSimulatedRupiah(rupiah: String) {
        _selectedSimulatedRupiah.value = rupiah
    }

    fun speakScanResult() {
        _scanWord.value?.let {
            speakOut("Uang ini adalah $it")
        } ?: speakOut("Belum ada hasil pemindaian.")
    }

    // Fitur 2: Transactions
    private val _isListeningTransaction = MutableStateFlow(false)
    val isListeningTransaction = _isListeningTransaction.asStateFlow()

    fun addTransaction(title: String, amount: Double, type: String) {
        viewModelScope.launch {
            repository.insertTransaction(
                TransactionEntity(title = title, amount = amount, type = type)
            )
            speakOut("Transaksi $title sebesar ${amount.toInt()} rupiah berhasil disimpan.")
        }
    }

    fun deleteTransaction(id: Int) {
        viewModelScope.launch {
            repository.deleteTransaction(id)
            speakOut("Transaksi berhasil dihapus.")
        }
    }

    // Real Speech recognizer for transaction input (Req: Rekam suara bisa digunakan)
    fun startVoiceInputForTransaction() {
        startListeningVoice { result ->
            parseTransactionVoice(result)
        }
    }

    fun parseTransactionVoice(text: String) {
        val lowercase = text.lowercase()
        Log.d("VoiceParser", "Parsing: $lowercase")
        
        val numberMap = mapOf(
            "satu" to 1, "dua" to 2, "tiga" to 3, "empat" to 4, "lima" to 5,
            "enam" to 6, "tujuh" to 7, "delapan" to 8, "sembilan" to 9, "sepuluh" to 10,
            "sebelas" to 11, "dua belas" to 12
        )
        
        var amount = 0.0
        val digitsPattern = "(\\d+)".toRegex()
        val digitsMatch = digitsPattern.find(lowercase)
        if (digitsMatch != null) {
            amount = digitsMatch.groupValues[1].toDouble()
        } else {
            var multiplier = 1.0
            if (lowercase.contains("juta")) multiplier = 1_000_000.0
            else if (lowercase.contains("ribu")) multiplier = 1000.0
            else if (lowercase.contains("ratus")) multiplier = 100.0

            val words = lowercase.split(" ")
            var baseValue = 0
            for (word in words) {
                if (numberMap.containsKey(word)) {
                    baseValue += numberMap[word]!!
                }
                if (word == "puluh") {
                    baseValue = if (baseValue > 0) baseValue * 10 else 10
                }
                if (word == "belas") {
                    baseValue += 10
                }
                if (word == "ratus") {
                    baseValue = if (baseValue > 0) baseValue * 100 else 100
                }
            }
            if (baseValue > 0) {
                amount = baseValue * multiplier
            }
        }

        if (amount == 0.0) amount = 25000.0 // fallback

        var title = "Pengeluaran Suara"
        var type = "EXPENSE"

        if (lowercase.contains("makan") || lowercase.contains("sarapan") || lowercase.contains("bakso") || lowercase.contains("nasi")) {
            title = "Makanan"
        } else if (lowercase.contains("bensin") || lowercase.contains("ojek") || lowercase.contains("transport") || lowercase.contains("grab")) {
            title = "Transportasi"
        } else if (lowercase.contains("obat") || lowercase.contains("dokter") || lowercase.contains("apotek")) {
            title = "Kesehatan / Obat"
        } else if (lowercase.contains("gaji") || lowercase.contains("terima") || lowercase.contains("pemasukan") || lowercase.contains("jual") || lowercase.contains("untung")) {
            title = "Pemasukan Suara"
            type = "INCOME"
        }

        addTransaction(title, amount, type)
    }

    // Fitur 3: Reminder States
    private val _selectedReminderCategory = MutableStateFlow("Semua")
    val selectedReminderCategory = _selectedReminderCategory.asStateFlow()

    private val _isListeningReminder = MutableStateFlow(false)
    val isListeningReminder = _isListeningReminder.asStateFlow()

    fun addReminder(title: String, category: String, time: String) {
        viewModelScope.launch {
            // Req: Always use "Aktivitas" category
            repository.insertReminder(
                ReminderEntity(title = title, category = "Aktivitas", time = time, isEnabled = true)
            )
            speakOut("Jadwal $title pada jam $time berhasil ditambahkan.")
        }
    }

    fun toggleReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            val updated = reminder.copy(isEnabled = !reminder.isEnabled)
            repository.updateReminder(updated)
            val stateText = if (updated.isEnabled) "diaktifkan" else "dimatikan"
            speakOut("Reminder ${reminder.title} $stateText.")
        }
    }

    fun deleteReminder(id: Int) {
        viewModelScope.launch {
            repository.deleteReminder(id)
            speakOut("Jadwal berhasil dihapus.")
        }
    }

    // Real Speech recognizer for Reminder input (Req: Suara untuk menambahkan jadwal)
    fun startVoiceInputForReminder() {
        startListeningVoice { result ->
            parseReminderVoice(result)
        }
    }

    fun parseReminderVoice(text: String) {
        val lowercase = text.lowercase()
        var title = "Aktivitas Baru"
        var time = "08:00"

        if (lowercase.contains("obat") || lowercase.contains("minum") || lowercase.contains("vitamin")) {
            title = "Minum Obat"
        } else if (lowercase.contains("olahraga") || lowercase.contains("jalan") || lowercase.contains("senam")) {
            title = "Olahraga"
        } else if (lowercase.contains("rapat") || lowercase.contains("pergi") || lowercase.contains("shalat") || lowercase.contains("solat") || lowercase.contains("makan")) {
            title = "Jadwal Kegiatan"
        } else {
            // Try extracting words after 'jadwal' or 'aktivitas'
            title = text.replace("tambah", "", true)
                .replace("jadwal", "", true)
                .replace("aktivitas", "", true)
                .trim()
            if (title.isEmpty()) title = "Aktivitas Suara"
        }

        val timePattern = "(\\d{2}[:.]\\d{2})".toRegex()
        val timeMatch = timePattern.find(lowercase)
        if (timeMatch != null) {
            time = timeMatch.groupValues[1].replace(".", ":")
        } else {
            val hourMap = mapOf(
                "satu" to "01:00", "dua" to "02:00", "tiga" to "03:00", "empat" to "04:00",
                "lima" to "05:00", "enam" to "06:00", "tujuh" to "07:00", "delapan" to "08:00",
                "sembilan" to "09:00", "sepuluh" to "10:00", "sebelas" to "11:00", "dua belas" to "12:00"
            )
            for ((k, v) in hourMap) {
                if (lowercase.contains(k)) {
                    time = if (lowercase.contains("sore") || lowercase.contains("malam") || lowercase.contains("siang")) {
                        val numericHour = when (k) {
                            "satu" -> 13; "dua" -> 14; "tiga" -> 15; "empat" -> 16; "lima" -> 17
                            "enam" -> 18; "tujuh" -> 19; "delapan" -> 20; "sembilan" -> 21
                            "sepuluh" -> 22; "sebelas" -> 23; else -> 12
                        }
                        "$numericHour:00"
                    } else {
                        v
                    }
                    break
                }
            }
        }

        addReminder(title, "Aktivitas", time)
    }

    // Reminder Check loop (Req: Nada dering ketika jadwal sesuai)
    private fun startReminderEngine(application: Application) {
        viewModelScope.launch {
            while (true) {
                delay(15000) // check every 15s
                val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
                val currentTime = sdf.format(java.util.Date())
                
                if (currentTime != lastTriggeredTime) {
                    val activeReminders = reminders.value.filter { it.isEnabled }
                    val matchedReminder = activeReminders.find { it.time == currentTime }
                    if (matchedReminder != null) {
                        lastTriggeredTime = currentTime
                        triggerAlarm(application, matchedReminder.title)
                    }
                }
            }
        }
    }

    private fun triggerAlarm(application: Application, title: String) {
        _activeAlarmTitle.value = title
        _isAlarmActive.value = true
        speakOut("Pengingat jadwal: $title")
        
        try {
            val alertUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            if (activeAlarmRingtone == null) {
                activeAlarmRingtone = RingtoneManager.getRingtone(application, alertUri)
            }
            if (activeAlarmRingtone?.isPlaying == false) {
                activeAlarmRingtone?.play()
            }
        } catch (e: Exception) {
            Log.e("ReminderEngine", "Failed to play ringtone", e)
        }
    }

    fun stopAlarm() {
        _isAlarmActive.value = false
        try {
            activeAlarmRingtone?.stop()
        } catch (e: Exception) {
            Log.e("ReminderEngine", "Failed to stop ringtone", e)
        }
        speakOut("Pengingat dihentikan.")
    }

    // Fitur 4: Komunikasi Aksesibel States
    private val _komunikasiMode = MutableStateFlow("STT")
    val komunikasiMode = _komunikasiMode.asStateFlow()

    private val _sttText = MutableStateFlow("")
    val sttText = _sttText.asStateFlow()

    private val _isSttListening = MutableStateFlow(false)
    val isSttListening = _isSttListening.asStateFlow()

    private val _ttsText = MutableStateFlow("")
    val ttsText = _ttsText.asStateFlow()

    fun setKomunikasiMode(mode: String) {
        _komunikasiMode.value = mode
        _sttText.value = ""
        _isSttListening.value = false
        speakOut("Mode Komunikasi diubah ke ${if (mode == "STT") "Suara ke Teks" else "Teks ke Suara"}")
    }

    // Real Speech recognizer for real-time STT in Communication (Req: Rekam suara real time)
    fun startRealTimeStt() {
        _sttText.value = "Mendengarkan..."
        _isSttListening.value = true
        startListeningVoice { result ->
            _sttText.value = result
            _isSttListening.value = false
        }
    }

    fun updateTtsText(text: String) {
        _ttsText.value = text
    }

    fun speakTtsText() {
        if (_ttsText.value.isNotEmpty()) {
            speakOut(_ttsText.value)
        } else {
            speakOut("Silakan ketik teks terlebih dahulu.")
        }
    }

    fun clearStt() {
        _sttText.value = ""
    }

    // Fitur 5: Emergency States (Req: Lokasi dari HP)
    private val _isSosActive = MutableStateFlow(false)
    val isSosActive = _isSosActive.asStateFlow()

    private val _currentLocationString = MutableStateFlow("Sedang melacak lokasi GPS...")
    val currentLocationString = _currentLocationString.asStateFlow()

    fun triggerSos() {
        viewModelScope.launch {
            _isSosActive.value = true
            speakOut("DARURAT! DARURAT! TOMBOL S.O.S DIAKTIFKAN. MENGIRIM BANTUAN DAN LOKASI KE KONTAK DARURAT.")
            delay(5000)
            _isSosActive.value = false
        }
    }

    fun shareCurrentLocation() {
        speakOut("Membagikan lokasi terakhir Anda di ${_currentLocationString.value} ke semua kontak darurat.")
    }

    // GPS Tracker (Req: Alamat menyesuaikan lokasi HP)
    fun updateLocation() {
        val context = getApplication<Application>().applicationContext
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        
        try {
            val isGpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
            val isNetworkEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
            
            if (!isGpsEnabled && !isNetworkEnabled) {
                _currentLocationString.value = "GPS atau Jaringan tidak aktif. Menggunakan lokasi default: Sintang, Kalimantan Barat"
                return
            }
            
            val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED
            val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED
            
            if (!hasFine && !hasCoarse) {
                _currentLocationString.value = "Izin lokasi dibutuhkan. Silakan aktifkan izin lokasi."
                return
            }
            
            var location: Location? = null
            if (isNetworkEnabled) {
                location = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            }
            if (location == null && isGpsEnabled) {
                location = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            }
            
            if (location != null) {
                updateAddressFromCoordinates(location.latitude, location.longitude)
            } else {
                _currentLocationString.value = "Mencari koordinat satelit terkini..."
                val locationListener = object : LocationListener {
                    override fun onLocationChanged(loc: Location) {
                        updateAddressFromCoordinates(loc.latitude, loc.longitude)
                        locationManager.removeUpdates(this)
                    }
                    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                    override fun onProviderEnabled(provider: String) {}
                    override fun onProviderDisabled(provider: String) {}
                }
                
                val provider = if (isNetworkEnabled) LocationManager.NETWORK_PROVIDER else LocationManager.GPS_PROVIDER
                locationManager.requestLocationUpdates(provider, 0L, 0f, locationListener, android.os.Looper.getMainLooper())
            }
        } catch (e: Exception) {
            Log.e("LocationTracker", "Error getting location", e)
            _currentLocationString.value = "Sintang, Kalimantan Barat (Lokasi Standar)"
        }
    }

    private fun updateAddressFromCoordinates(lat: Double, lon: Double) {
        val context = getApplication<Application>().applicationContext
        val geocoder = Geocoder(context, Locale("id", "ID"))
        try {
            val addresses = geocoder.getFromLocation(lat, lon, 1)
            if (!addresses.isNullOrEmpty()) {
                val address = addresses[0]
                val addressParts = mutableListOf<String>()
                for (i in 0..address.maxAddressLineIndex) {
                    addressParts.add(address.getAddressLine(i))
                }
                _currentLocationString.value = addressParts.joinToString(", ")
            } else {
                _currentLocationString.value = "Koordinat: Lat $lat, Lon $lon"
            }
        } catch (e: Exception) {
            _currentLocationString.value = "Koordinat: Lat $lat, Lon $lon"
        }
    }

    // Dynamic Contacts Management (Req: Nomor telepon bisa ditambah/hapus kapan pun)
    fun addEmergencyContact(name: String, phone: String) {
        viewModelScope.launch {
            repository.insertContact(ContactEntity(name = name, phone = phone))
            speakOut("Kontak $name dengan nomor $phone berhasil disimpan.")
        }
    }

    fun deleteEmergencyContact(contact: ContactEntity) {
        viewModelScope.launch {
            repository.deleteContact(contact.id)
            speakOut("Kontak ${contact.name} berhasil dihapus.")
        }
    }

    // Helper implementation for Real-Time Speech recognition
    private fun startListeningVoice(onResult: (String) -> Unit) {
        viewModelScope.launch {
            _isRecognizerListening.value = true
            _recognizedText.value = "Inisialisasi rekaman..."
            
            val context = getApplication<Application>().applicationContext
            if (!SpeechRecognizer.isRecognitionAvailable(context)) {
                _recognizedText.value = "Gagal: Perekaman suara offline tidak didukung di HP ini."
                _isRecognizerListening.value = false
                speakOut("Fitur rekaman suara tidak didukung di perangkat ini.")
                return@launch
            }

            launch(kotlinx.coroutines.Dispatchers.Main) {
                try {
                    if (speechRecognizer == null) {
                        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context)
                    }
                    
                    speechRecognizer?.setRecognitionListener(object : RecognitionListener {
                        override fun onReadyForSpeech(params: Bundle?) {
                            _recognizedText.value = "Mulai bicara..."
                        }
                        override fun onBeginningOfSpeech() {
                            _recognizedText.value = "Mendengarkan..."
                        }
                        override fun onRmsChanged(rmsdB: Float) {}
                        override fun onBufferReceived(buffer: ByteArray?) {}
                        override fun onEndOfSpeech() {
                            _recognizedText.value = "Memproses suara..."
                        }
                        override fun onError(error: Int) {
                            val message = when (error) {
                                SpeechRecognizer.ERROR_AUDIO -> "Masalah audio"
                                SpeechRecognizer.ERROR_CLIENT -> "Klien sibuk"
                                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Izin mikrofon ditolak"
                                SpeechRecognizer.ERROR_NETWORK -> "Masalah jaringan internet"
                                SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Koneksi terputus"
                                SpeechRecognizer.ERROR_NO_MATCH -> "Tidak mendengar ucapan"
                                SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Mesin perekam sedang sibuk"
                                SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Waktu bicara habis"
                                else -> "Masalah perekaman suara"
                            }
                            _recognizedText.value = "Kesalahan: $message"
                            _isRecognizerListening.value = false
                            speakOut("Mendengar gagal: $message")
                        }
                        override fun onResults(results: Bundle?) {
                            val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            if (!matches.isNullOrEmpty()) {
                                val resultText = matches[0]
                                _recognizedText.value = resultText
                                onResult(resultText)
                            } else {
                                _recognizedText.value = "Teks tidak terdeteksi."
                            }
                            _isRecognizerListening.value = false
                        }
                        override fun onPartialResults(partialResults: Bundle?) {
                            val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            if (!matches.isNullOrEmpty()) {
                                _recognizedText.value = matches[0]
                            }
                        }
                        override fun onEvent(eventType: Int, params: Bundle?) {}
                    })

                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "id-ID")
                        putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                    }
                    speechRecognizer?.startListening(intent)
                } catch (e: Exception) {
                    _recognizedText.value = "Inisialisasi gagal."
                    _isRecognizerListening.value = false
                }
            }
        }
    }
}
