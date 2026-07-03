# AccessAble - Asisten Aksesibilitas Pintar (Offline Mode)

**AccessAble** adalah aplikasi Android Studio profesional dan *production-ready* yang dirancang khusus untuk membantu aktivitas harian para lansia serta penyandang disabilitas (tunanetra, tunarungu, tunawicara, dan disabilitas motorik). Aplikasi ini beroperasi **100% Offline** demi menjaga keandalan aksesibilitas kapan saja tanpa bergantung pada jaringan internet.

Aplikasi ini dibangun menggunakan teknologi modern Android modern dengan **Jetpack Compose (Material 3)**, **Architecture Component MVVM**, **Room Database** untuk persistensi data lokal harian, dan **CameraX** untuk interaksi optik harian.

---

## 🎨 Identitas & Keunggulan Desain UI/UX
- **Bahasa Indonesia Seluruh Aplikasi**: Menjamin pemahaman yang mudah dan kenyamanan penuh bagi lansia dan disabilitas lokal.
- **Warna Cerah & Kontras Tinggi**: Skema warna modern cerah (Modern Teal & Vibrant Orange) yang ramah terhadap lansia dengan penurunan daya penglihatan (Low Vision).
- **No Dark Mode**: Dirancang khusus dalam skema warna terang konstan guna mencegah kontras warna yang salah sasaran atau membingungkan.
- **Ukuran Elemen & Tombol Ekstra Besar**: Ukuran touch-target minimal **48dp x 48dp** (Material 3 guidelines), mencegah terjadinya salah ketuk.
- **Feedback Haptic & Voice**: Getaran vibrasi (vibrate feedback) pada penekanan tombol darurat dan pembacaan teks otomatis lewat Text-to-Speech (TTS).

---

## 🚀 5 Fitur Utama (Wajib)

### 1. Pemindai Nominal Uang Rupiah (Scan Rupiah)
- **Teknologi**: Integrasi **CameraX Preview** untuk mendeteksi nominal lembaran uang kertas Rupiah secara offline.
- **Aksesibilitas**: Cukup hadapkan kamera ke uang kertas, lalu ketuk tombol "PINDAI UANG". Hasil nominal akan ditampilkan dengan ukuran teks ekstra besar serta dilengkapi tombol "BACAKAN" untuk mengonversinya menjadi ucapan suara Text-To-Speech (TTS) instan.

### 2. Pencatatan Keuangan Harian Otomatis (Keuangan)
- **Teknologi**: Penyimpanan lokal menggunakan **Room Database** untuk melacak total pengeluaran dan pemasukan harian secara instan.
- **Aksesibilitas**: Pengguna dapat mencatat transaksi secara manual atau menggunakan **Input Suara Offline (Simulasi TTS & Logika Parse)**. Cukup ucapkan nominal dan peruntukannya (contoh: *"Beli obat lima puluh ribu rupiah"*), sistem akan secara otomatis mengekstrak nominal, kategori, dan mencatatnya ke database lokal.

### 3. Smart Reminder (Pengingat Aktivitas & Obat)
- **Teknologi**: Penyimpanan berbasis **Room Database** dengan pengkategorian khusus (Obat, Aktivitas, Jadwal).
- **Aksesibilitas**: Desain antarmuka visual berkontras tinggi dengan warna penanda per kategori. Pengguna dapat dengan mudah mematikan/menghidupkan pengingat, menghapusnya, atau memasukkan pengingat baru menggunakan input ucapan suara offline.

### 4. Komunikasi Aksesibel (Voice-To-Text & Text-To-Voice)
- **Mode A (Suara ke Teks - STT)**: Membantu penyandang tunarungu dengan mengubah suara lawan bicara menjadi teks berukuran besar di layar (Offline simulasi). Dilengkapi dengan animasi visual waveform gelombang suara real-time saat mendengarkan.
- **Mode B (Teks ke Suara - TTS)**: Membantu penyandang tunawicara dengan memungkinkannya mengetik teks bebas lalu dibacakan keras oleh mesin suara. Disediakan juga panel **Saran Kalimat Cepat** (misalnya: *"Tolong ambilkan air"*, *"Bantu saya ke toilet"*) untuk pesan mendesak.

### 5. Tombol Darurat & Bantuan (Emergency SOS)
- **Teknologi**: Integrasi dengan layanan telepon (Intent DIAL) dan simulasi pelacakan koordinat GPS terkini.
- **Aksesibilitas**: Tombol merah SOS raksasa dengan animasi denyut visual dinamis. Sekali sentuh akan memicu getaran vibrator dan melafalkan suara darurat. Dilengkapi tombol pelacak lokasi cepat dengan fitur bagikan (SMS/WhatsApp) serta barisan kontak cepat (Ayah, Ibu, Kakak) sekali sentuh.

---

## 🛠️ Arsitektur & Teknologi Stack
- **Framework UI**: Jetpack Compose (Declarative UI)
- **Arsitektur**: MVVM (Model-View-ViewModel) + Clean Data Repository Layer
- **Local Persistence**: Room Database (SQLite Engine)
- **Camera Capture Engine**: Jetpack CameraX (Preview & Lifecycle binding)
- **Text-to-Speech Engine**: Android Native TextToSpeech API (OnInitListener & Locale Indonesia)
- **Haptic Engine**: Android OS Vibrator Service
- **Concurrency**: Kotlin Coroutines & Flow (StateFlow / collectAsStateWithLifecycle)

---

## 📁 Struktur Paket Projek
```text
com.example
│
├── database
│   ├── ReminderEntity.kt       # Skema tabel pengingat obat/aktivitas
│   ├── TransactionEntity.kt    # Skema tabel transaksi keuangan
│   ├── ReminderDao.kt          # Query Database lokal untuk Reminder
│   ├── TransactionDao.kt       # Query Database lokal untuk Transaksi
│   └── AppDatabase.kt          # Room Database class (Singleton)
│
├── repository
│   └── AppRepository.kt        # Abstraksi data sumber tunggal (Single Source of Truth)
│
├── viewmodel
│   └── MainViewModel.kt        # Logika bisnis, TTS, pemrosesan input suara offline, & State Management
│
├── ui
│   ├── theme
│   │   ├── Color.kt            # Palette warna ramah disabilitas (Aksesibilitas Tinggi)
│   │   ├── Theme.kt            # Setup Theme Material 3 light-only
│   │   └── Type.kt             # Desain Typografi berukuran besar & tegas untuk lansia
│   │
│   └── screens
│       └── AccessAbleApp.kt    # Wadah Navigasi, Splash, Dashboard, dan seluruh modul fitur (1-5)
│
└── MainActivity.kt             # Entry point inisialisasi ViewModel & Jetpack Compose
```

---

## ⚙️ Cara Menjalankan Projek di Android Studio
1. Pastikan Anda menggunakan versi **Android Studio Ladybug (2024.2.1) atau terbaru**.
2. Pilih menu **File > Open**, lalu arahkan ke folder root projek ini.
3. Tunggu proses **Gradle Sync** hingga selesai. Seluruh dependensi (CameraX, Room, Jetpack Compose) akan diunduh secara otomatis.
4. Sambungkan perangkat Android fisik atau jalankan emulator Android dengan **Min SDK 26 (Android 8.0)** atau yang lebih tinggi.
5. Klik tombol **Run (Shift + F10)** untuk menginstal aplikasi **AccessAble**.

---
*Created By Khaerul Fajri*  
*Senior Android Engineer + Mobile Accessibility Architect + UI/UX Designer + Software Architect*
