# StreamHub

Android telefon ve Android TV için çok kaynaklı medya uygulaması (ilk sürüm).

## Özellikler
- Kategoriler: Canlı TV, Film, Dizi, Çocuk, Spor, Manevi, Haber
- Kaynak türleri: **M3U/M3U8** (URL), **JSON** (URL), **Xtream Codes** (sunucu + kullanıcı + şifre)
- Kaynak başına kategori atama, kategori içinde arama
- Namaz vakitleri (Diyanet yöntemi, aladhan.com), hava durumu (Open-Meteo), RSS haber akışı
- DNS-over-HTTPS seçimi (Cloudflare, Google, Quad9 veya özel adres)
- Düşük RAM için küçük oynatıcı tamponu
- Android TV için launcher kaydı ve D-pad uyumlu odaklanma

## JSON kaynak formatı
Ya düz dizi, ya da `channels` alanı olan bir nesne:
```json
{ "channels": [ { "name": "Kanal adı", "url": "https://...", "logo": "https://..." } ] }
```
Örnek dosyalar `samples/` klasöründe.

## Derleme
- **GitHub Actions:** Repoyu GitHub'a yükleyin, Actions sekmesinden "Build APK" çalıştırın, `StreamHub-debug` artifact'ını indirin.
- **Android Studio:** Klasörü açın, Gradle Sync yapın, Run.

## Sınırlar (v1)
- Xtream dizi bölümleri (sezon/bölüm) henüz listelenmiyor; dizi kategorisinde Xtream VOD listesi gösterilir.
- Uygulama içerik sağlamaz; kaynakları kullanıcı kendisi ekler ve haklarının olduğu içerikleri kullanmalıdır.
- Sürüm 1 derlenmemiş olarak teslim edildi; ilk derlemede çıkabilecek hataları düzeltmek gerekebilir.
