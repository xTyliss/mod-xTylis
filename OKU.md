# Nova Client (Minecraft 1.21.11, Fabric)

## .jar dosyasını almak (GitHub ile, bilgisayara bir şey kurmadan)
1. github.com'da yeni bir depo (repository) aç.
2. Bu klasörün İÇİNDEKİ her şeyi depoya yükle ("Add file" > "Upload files").
3. `.github` klasörü gizli olduğu için yüklenmeyebilir. O zaman "Add file" > "Create new file" de,
   ada `.github/workflows/build.yml` yaz ve dosyanın içeriğini yapıştır.
4. "Actions" sekmesinde `build` işinin bitmesini bekle.
5. Biten işe tıkla, en altta `novaclient-jar` dosyasını indir ve zip'i aç.

Kırmızı hata çıkarsa hata satırlarını kopyalayıp gönder.

## Alternatif: kendi bilgisayarında
Java 21 ve Gradle 9.2.1 kur, bu klasörde `gradle build` çalıştır. Jar `build/libs` içinde olur.

## Kurulum
1. fabricmc.net'ten Fabric Loader'ı 1.21.11 için kur.
2. Fabric API (1.21.11 sürümü) ve `novaclient` jar dosyasını `.minecraft/mods` klasörüne koy.
3. Oyunda Sağ Shift ile menüyü aç. Zoom: C.

## Not
Bazı sunucular zoom, fullbright veya otomatik koşmayı yasaklayabilir. Girdiğin sunucunun kurallarına bak.
