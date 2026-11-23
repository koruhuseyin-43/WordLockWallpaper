# 📱 WordLock - Kilit Ekranı İngilizce Kelime & Görsel Asistanı

**WordLock**, telefonunun **yalnızca kilit ekranını** kişisel bir İngilizce öğrenme paneline dönüştüren modern bir Android uygulamasıdır. Ana ekran duvar kağıdına dokunmaz!

---

## ✨ Temel Özellikler

1. **Kelimeye Özel Otomatik Görsel (Görsel Hafıza / Visual Mnemonics):**
   * Her kelime için (örneğin *abandon*, *curious*, *resilience*) internetten (Wikipedia & Unsplash & Picsum) yüksek çözünürlüklü ve tematik bir fotoğraf çeker.
   * Görselin üzerine saat ve kilit ekranı simgelerinin okunabilmesi için estetik bir karanlık gradyan perde (vignette) ekler.

2. **Bilimsel Aralıklı Tekrar (Ebbinghaus Eğrisi & Sayaç):**
   * Telefonunun kilidini her açtığında kelimenin görülme sayacı (`exposureCount`) 1 artar.
   * Beynin kelimeyi uzun süreli hafızaya kaydetmesi için gereken bilimsel eşiğe (varsayılan: 10 kilit açma) ulaşıldığında kelime otomatik olarak **"Öğrenilenler"** listesine aktarılır ve sıradaki yeni kelime kilit ekranına yerleşir.

3. **Oxford Seviyeli Kelime Havuzu:**
   * A1, A2, B1, B2 ve C1 seviyelerinde Oxford kelimeleri, fonetik telaffuzları (IPA), kelime türleri (noun, verb...), Türkçe anlamları ve hem İngilizce hem Türkçe örnek cümleleri içerir.

4. **Kullanıcı Arayüzü (Jetpack Compose & Material 3):**
   * Canlı kilit ekranı önizlemesi.
   * "Kilit Ekranına Şimdi Uygula" butonu.
   * "Sonraki Kelime" ve "Ezberledim" kısayolları.
   * Öğrenilen tüm kelimeleri listeleme ve tekrar etme ekranı.

---

## 🛠 Proje Dosya Yapısı

```
WordLockWallpaper/
├── .github/workflows/build-apk.yml   # Otomatik bulutta APK derleyici (GitHub Actions)
├── app/
│   ├── src/main/
│   │   ├── AndroidManifest.xml       # Kilit ekranı & arka plan izinleri
│   │   ├── assets/
│   │   │   └── oxford_words.json     # Oxford kelime havuzu ve Türkçe karşılıkları
│   │   └── java/com/huseyinkoru/wordlock/
│   │       ├── WordLockApp.kt         # Uygulama başlangıcı & arka plan servisi
│   │       ├── data/                  # Room veritabanı, modeller & ImageService
│   │       ├── engine/                # Duvar kağıdı render & kilit açma sayacı
│   │       └── ui/                    # Jetpack Compose ekranları & ViewModel
```

---

## 🚀 APK'ya Dönüştürme (2 Kolay Yol)

### 🌟 1. Yol: GitHub ile Otomatik APK Alma (En Pratiği - Kurulum Gerektirmez)
Bilgisayarında Android Studio veya Java yüklü değilse, bu klasörde senin için hazır bir **GitHub Actions** iş akışı (`build-apk.yml`) bulunmaktadır:

1. [GitHub](https://github.com)'da ücretsiz yeni bir repo oluştur (istersen gizli/private yapabilirsin).
2. Bu klasördeki (`WordLockWallpaper`) dosyaları o depoya yükle.
3. GitHub otomatik olarak depodaki kodu birkaç dakika içinde derler.
4. **Actions** sekmesine tıkla -> En son çalışan işe gir -> **Artifacts** kısmından `WordLock-Debug-APK` dosyasını indirip doğrudan telefonuna kur!

---

### 💻 2. Yol: Android Studio ile APK Alma
Eğer bilgisayarında Android Studio yüklüyse veya yüklemek istersen:

1. Android Studio'yu aç ve **Open** diyerek `WordLockWallpaper` klasörünü seç.
2. Gradle senkronizasyonunun bitmesini bekle (1-2 dakika sürer).
3. Üst menüden **Build** -> **Build Bundle(s) / APK(s)** -> **Build APK(s)** seçeneğine tıkla.
4. Sağ altta çıkan bildirime (`locate`) basarak oluşturulan `app-debug.apk` dosyasını telefonuna aktar ve kur.

---

## 📝 Kendi Kelimelerini Eklemek
İleride kendi özel kelimelerini eklemek istersen:
`app/src/main/assets/oxford_words.json` dosyasını açıp dilediğin kelimeyi şu formatta eklemen yeterlidir:

```json
{
  "english": "epiphany",
  "turkish": "ani aydınlanma, idrak anı",
  "phonetic": "/ɪˈpɪf.ən.i/",
  "partOfSpeech": "noun",
  "exampleEn": "He had an epiphany while walking in the rain.",
  "exampleTr": "Yağmurda yürürken ani bir aydınlanma yaşadı.",
  "level": "C1",
  "imageKeyword": "lightbulb idea inspiration rain"
}
```
