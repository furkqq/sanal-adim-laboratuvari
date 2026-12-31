# Sanal Adım Laboratuvarı

Android için Türkçe, yerel sanal adım simülasyonu.

## Özellikler
- +100, +500, +1.000 ve +5.000 sanal adım ekleme
- Otomatik simülasyon ve durdurma
- Sayaç sıfırlama
- Son test işlemlerinin geçmişi
- Sayaç değerini cihazda yerel olarak saklama

## Güvenlik ve veri sınırı
Bu sürüm yalnızca kendi içindeki test sayacını değiştirir. Health Connect, Samsung Health veya Rastgele Puan uygulamasına veri yazmaz; gerçek adımları ya da puanları değiştirmez. Ekrandaki sayılar gerçek sağlık verisi değildir.

## APK derleme
`.github/workflows/android.yml` dosyası, `main` dalına gönderilen değişikliklerde Android debug APK derlemesini başlatır. GitHub deposundaki **Actions** bölümünden çalışmanın durumunu izleyebilir, başarılı olursa **Artifacts** bölümünden `sanal-adim-laboratuvari-debug-apk` dosyasını indirebilirsin.

## Uygulama bilgileri
- Paket: `com.furkqq.sanaladim`
- Sürüm: 1.0
- Minimum Android: 6.0 (API 23)
