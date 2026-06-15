# 🤖 JARVIS - Kurulum ve Derleme Rehberi

## Gereksinimler

| Araç | Sürüm |
|------|-------|
| Android Studio | Hedgehog (2023.1.1+) |
| Android SDK | API 34 (Android 14) |
| JDK | 17+ |
| Gradle | 8.6 |
| Kotlin | 1.9.23 |

## 1. Proje Kurulumu

### Adım 1 - Projeyi Android Studio'da Aç
```
File → Open → jarvis-android klasörünü seç
```

### Adım 2 - local.properties Güncelle
```properties
sdk.dir=/Users/YOUR_USER/Library/Android/sdk    # macOS
sdk.dir=C:\\Users\\YOUR_USER\\AppData\\Local\\Android\\Sdk  # Windows
sdk.dir=/home/YOUR_USER/Android/Sdk             # Linux
```

### Adım 3 - API Anahtarı
Uygulama içinde: **Ayarlar → OpenAI API Anahtarı** bölümüne girin.
Veya `NetworkModule.kt` içindeki SharedPreferences üzerinden.

## 2. Derleme (Build)

### Debug APK
```bash
./gradlew assembleDebug
# Çıktı: app/build/outputs/apk/debug/app-debug.apk
```

### Release APK
```bash
# Önce keystore oluşturun:
keytool -genkey -v -keystore jarvis.keystore \
  -alias jarvis -keyalg RSA -keysize 2048 -validity 10000

# app/build.gradle.kts içinde signingConfig ayarlayın

./gradlew assembleRelease
# Çıktı: app/build/outputs/apk/release/app-release.apk
```

### AAB (Google Play)
```bash
./gradlew bundleRelease
```

## 3. Cihaza Yükleme

### ADB ile
```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

### Doğrudan Android Studio'dan
Run → Run 'app' (▶️)

## 4. İzin Yapılandırması

Uygulama ilk açılışında şu izinleri vermeniz gerekir:

| İzin | Neden | Nasıl |
|------|-------|-------|
| Erişilebilirlik | Ekran analizi, uygulama kontrolü | Ayarlar → Erişilebilirlik → Jarvis |
| Bildirim Dinleyici | Bildirimleri okuma | Ayarlar → Özel Uygulama Erişimi |
| Mikrofon | Ses tanıma | Uygulama izinleri |
| Ekran Kaydı | Ekran analizi | Çalışma zamanında onay |
| Cihaz Yöneticisi | Gelişmiş sistem kontrolü | Ayarlar → Güvenlik |
| Kullanım İstatistikleri | Uygulama geçmişi | Ayarlar → Özel Uygulama Erişimi |

## 5. Telefon ↔ Tablet Bağlantısı

### QR Kod ile Eşleştirme
1. **Telefon**: Cihazlar → QR Tara
2. **Tablet**: Jarvis çalışıyor olmalı (sunucu modu)
3. Tablet ekranındaki QR kodu telefona okut
4. Bağlantı otomatik kurulur

### Manuel Bağlantı
1. Tabletinizin IP adresini öğrenin: `adb shell ip addr`
2. Telefon → Cihazlar → Yeni Cihaz Ekle
3. IP ve Port (8765) girin
4. "Bağlan" butonuna basın

### Aynı WiFi Ağı
Her iki cihaz da aynı WiFi ağında olmalı.

## 6. Wake Word (Uyandırma Kelimesi) Kurulumu

Varsayılan wake words:
- **"Jarvis"**
- **"Asistan"**  
- **"Hey Jarvis"**

Gerçek offline wake word için Porcupine entegre edin:
```
https://github.com/Picovoice/porcupine
```

## 7. Kablosuz ADB (Opsiyonel)

```bash
# Android 11+
adb pair <IP>:<PORT>  # Cihazda görünen portu kullanın
adb connect <IP>:5555
```

## 8. Örnek Komutlar

```
"Jarvis, YouTube aç"
"Jarvis, Spotify'da müzik başlat"
"Jarvis, ses yükselt"
"Jarvis, WiFi'yi aç"
"Jarvis, WhatsApp'ı kapat"
"Her gün saat 08:00'de hava durumunu göster"
"WhatsApp bildirimi gelince bana söyle"
```

## 9. Mimari Özeti

```
presentation/          → UI (Compose, ViewModels)
domain/                → İş mantığı (Use Cases, Model, Repo interfaces)
data/                  → Veri (Room DB, Retrofit, WebSocket)
services/              → Android servisleri
security/              → Şifreleme, doğrulama
worker/                → WorkManager görevleri
core/                  → DI, sabitler, yardımcılar
```

## 10. Sorun Giderme

| Sorun | Çözüm |
|-------|-------|
| Erişilebilirlik servisi çalışmıyor | Pil optimizasyonundan muaf tut |
| WebSocket bağlanamıyor | Güvenlik duvarını kontrol et (port 8765) |
| Ses tanıma çalışmıyor | Mikrofon izni ver, İnterneti kontrol et |
| Uygulama arka planda ölüyor | Pil optimizasyonunu kapat |

