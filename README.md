# 📱 WordLock — Bilimsel Aralıklı Tekrarlı Kilit Ekranı Kelime Asistanı

**WordLock**, telefonunun **yalnızca kilit ekranını** bilimsel bir İngilizce öğrenme paneline dönüştüren modern bir Android uygulamasıdır. Ana ekran duvar kâğıdına dokunmaz.

## 📥 Android APK İndir (Son Sürüm — v2.0.0)

👉 **[WordLock-v2.0.0.apk İndir (Tek Tıkla Doğrudan İndir)](https://github.com/koruhuseyin-43/WordLockWallpaper/releases/latest/download/WordLock-v2.0.0.apk)**  
*(Alternatif olarak sağ taraftaki **[Releases](https://github.com/koruhuseyin-43/WordLockWallpaper/releases)** bölümünden indirebilirsiniz. İndirdikten sonra Android telefonunuzda "Bilinmeyen kaynaklardan yüklemeye izin ver" onayını vererek kurabilirsiniz.)*

---

## ✨ Temel Özellikler (v2.0)

1. **Bilimsel Aralıklı Tekrar Motoru (SM-2 & Ebbinghaus Eğrisi):**
   * Rastgele kelimeler arasında atlamak yerine her kelime için bilimsel tekrar takvimi uygular:
     * **Aşama 0:** İlk kez hemen gösterim
     * **Aşama 1:** Aynı gün **+4 saat** sonra
     * **Aşama 2:** Aynı gün **+10 saat** sonra
     * **Aşama 3:** **1 gün** sonra
     * **Aşama 4:** **3 gün** sonra
     * **Aşama 5:** **7 gün** sonra
     * **Aşama 6:** **14 gün** sonra
     * **Aşama 7:** **30 gün** sonra ➔ **Kalıcı Hafıza ✅**
   * Her tekrar turunda kelimenin gözden kaçmaması için kilit ekranında **2 kilit açma** boyunca kalır.

2. **Haftalık 7 Yeni Kelime & Çevrimdışı Çalışma:**
   * Her hafta otomatik olarak **7 yeni Oxford kelimesi** aktif öğrenme havuzuna eklenir.
   * İnternet bağlantısı olmasa bile cihaz hafızasındaki kelimeler ve önbelleğe alınmış görsellerle kilit ekranı kesintisiz tekrar etmeye devam eder.

3. **İnternetten Otomatik Kelime & Fotoğraf Keşfi:**
   * **Kelimeye Özel Fotoğraf (`ImageService`):** Wikimedia Commons, Wikipedia ve Picsum üzerinden her kelimeye uygun yüksek çözünürlüklü arka plan indirir.
   * **Otomatik Kelime Çekme (`WordApiService`):** Havuz azaldığında veya güncelleme istendiğinde GitHub üzerinden ve açık sözlük/çeviri API'lerinden (*Datamuse + Free Dictionary API + MyMemory*) yeni kelimeler, okunuşlar, örnek cümleler ve Türkçe anlamlar indirir.

4. **Haftalık Mini Sınav (`QuizScreen` & `WeeklyQuizWorker`):**
   * Her **Cumartesi saat 09:00**'da bildirim gönderir.
   * Bildirime dokunarak 5 soruluk İngilizce ➔ Türkçe çoktan seçmeli sınava girebilirsin.
   * **Akıllı Ceza Sistemi:** Sınavda yanlış cevaplanan kelimelerin tekrar aralığı otomatik olarak kısaltılır ve daha sık gösterilir.

5. **Gramer Testi & Modern Açılış Ekranı (`GrammarQuizScreen` & `SplashScreen`):**
   * Kelime ezberinin yanında İngilizce gramer pratiği yapabileceğin yerleşik gramer soru havuzu ve yenilenmiş arayüz.

---

## 🚀 APK'ya Dönüştürme

### 💻 Android Studio ile Derleme
1. Projeyi Android Studio'da aç.
2. Üst menüden **Build** (veya `Alt` tuşu ➔ `Build`) ➔ **Generate App Bundles or APKs** ➔ **Build APK(s)** tıkla.
3. Sağ alttaki bildirimde **`locate`** bağlantısına basıp `app-debug.apk` dosyasını telefonuna yükle.

### ☁️ GitHub Actions ile Buluttan Derleme
Projeyi GitHub'a pushladığında `.github/workflows/build-apk.yml` otomatik olarak `WordLock-Debug-APK` çıktısını oluşturur.
