# Antrenman ve Set Sayacı

Mobil Programlama dersi için Kotlin, Jetpack Compose, Material 3 ve Room veritabanı ile geliştirilmiş sade ve hızlı bir antrenman takip Android uygulamasıdır.

## Özellikler

- **Günlük Özet Kartı:** Bugün tamamlanan toplam set, tekrar ve tahmini yakılan kaloriyi anlık gösterir.
- **60 Saniye Dinlenme Sayacı:** Her set kaydından sonra otomatik başlar; Başlat/Durdur ve Sıfırla kontrolleri içerir.
- **Plank Set Sayacı:** Plank seçildiğinde `Seti Başlat` butonuyla canlı geri sayım başlar; Duraklat/Devam Et, Bitir ve Kaydet ve İptal kontrolleri sunar, süre dolunca otomatik kaydedip dinlenme sayacını başlatır.
- **Hızlı Egzersiz Seçimi:** Şınav, Mekik, Barfiks, Squat, Plank ve `+ Özel` hareket ekleme desteği sunar.
- **Kolay Set/Tekrar Kontrolü:** `-` ve `+` butonlarıyla hızlıca artırılıp azaltılabilen sayaçlar içerir (varsayılan 3 set, 20 tekrar; Plank için 5 sn adımlarla süre).
- **Bugünün Setleri:** Gün içinde eklenen kayıtları saat ve kalori bilgisiyle listeler; tek dokunuşla silinebilir.
- **Kişisel Rekorlar (PR):** Veritabanındaki kayıtlardan her hareket için en yüksek tek seferlik tekrar/süre sayısını otomatik bulur ve 2 sütunlu altın kupa kartlarıyla gösterir.
- **Geçmiş Kalori Listesi:** Günlere göre toplam set ve yakılan kaloriyi en yeniden eskiye listeler.
- **Geçmiş Antrenmanlar:** Tüm kayıtları en yeniden eskiye tarih, saat, toplam tekrar/süre ve kalori bilgileriyle listeler.

## Kalori Katsayıları

| Hareket | Katsayı (kcal / tekrar) |
| --- | --- |
| Şınav | 0.35 |
| Mekik | 0.25 |
| Barfiks | 0.80 |
| Squat | 0.32 |
| Plank | 0.06 |
| Özel Hareket | 0.30 |

Formül: `setSayisi * tekrarSayisi * katsayi`

## Kullanılan Teknolojiler

- Kotlin (AGP 9.4.1 yerleşik Kotlin desteği)
- Jetpack Compose & Material 3 (Material Icons Extended dahil)
- Room Database (KSP ile yerel SQLite kalıcılığı)
- Lifecycle ViewModel Compose & Kotlin Coroutines / StateFlow

## Proje Yapısı (5 Kotlin Dosyası)

```text
app/src/main/java/com/example/antrenmansayaci/
├── data/
│   └── AntrenmanDb.kt
├── utils/
│   └── KaloriHesaplayici.kt
├── ui/
│   ├── AntrenmanViewModel.kt
│   └── Ekranlar.kt
└── MainActivity.kt
```

## 3 Commit Planı

1. **Aşama 1:** Gradle bağımlılıkları, Room veritabanı (`AntrenmanDb.kt`) ve `KaloriHesaplayici.kt`.
2. **Aşama 2:** `AntrenmanViewModel.kt` (CRUD, günlük özet, PR bulma ve 60 sn dinlenme sayacı).
3. **Aşama 3:** `Ekranlar.kt`, `MainActivity.kt`, `.gitignore` ve `README.md`.

## Kurulum ve Derleme

1. Projeyi Android Studio ile açın (Gradle 9.6.0 / JDK 17+).
2. Emülatör veya fiziksel cihaz seçip **Run** butonuna basın.
3. Komut satırından APK derlemek için:

```powershell
.\gradlew.bat :app:assembleDebug
```
