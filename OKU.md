# Alan Genişletme (Fabric 1.21.11)

## jar dosyasını derleme (bilgisayara program kurmadan)
1. github.com'da hesap açıp yeni bir depo (New repository) oluştur.
2. Bu zip'i çıkar, `alanmodu` klasörünün **içindekileri** depoya yükle (Add file > Upload files).
3. `.github/workflows/build.yml` yüklenmediyse: Add file > Create new file, adına bu yolu yaz, içeriği yapıştır.
4. Actions sekmesinde işlem bitince en alttaki `alanmodu-jar` dosyasını indir.

## Kurulum
Fabric Loader (1.21.11) kur; Fabric API ile zip içindeki jar'ı `mods` klasörüne at.

## Kullanım
- **V**: efekti aç/kapat (Kontroller menüsünden değiştirilebilir).
- Sözler: `.minecraft/config/alanmodu_sozler.txt` (ilk kullanımda oluşur). `.lrc` satırlarını yapıştırabilirsin.
- Müzik: `muzik.ogg` dosyasını `src/main/resources/assets/alanmodu/sounds/` içine koyup yeniden derle.
