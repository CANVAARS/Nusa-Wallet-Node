# Nusa Wallet Node (Android arm64, Android 7+)

Node penuh Nusacoin beserta dompet, di-build dan dirilis lewat GitHub Actions.

## Persiapan (sekali saja)

1. Buat repo **Public** di GitHub. Cek update di aplikasi tidak bisa membaca repo privat.
2. Unggah seluruh isi folder ini ke akar repo.
3. Pastikan `.github/workflows/build.yml` ikut terunggah. Folder berawalan titik sering terlewat.
   Bila tidak ada: **Add file > Create new file**, ketik nama `.github/workflows/build.yml`, lalu tempel isinya.
4. Buka **Settings > Secrets and variables > Actions > New repository secret**, buat dua secret:
   - `KEYSTORE_BASE64`: seluruh isi berkas keystore base64 Anda
   - `KEYSTORE_PASSWORD`: kata sandi keystore

**Jangan pernah mengunggah keystore, berkas base64, atau kata sandinya ke repo.** Simpan cadangannya.
Jika kunci hilang, aplikasi lama tidak bisa diperbarui.

## Membuat rilis

**Actions > Rilis Nusacoin Node > Run workflow**, isi versi (mulai dari `1.2`).
APK muncul di halaman **Releases**. Versi berikutnya harus lebih tinggi.

Rilis pertama dipasang manual menimpa v11. **Jangan uninstall** aplikasi lama,
karena data dan wallet di dalamnya akan terhapus. Cadangkan wallet dulu.
Setelah itu aplikasi mengecek update sendiri.

## Isi

- `src`, `assets`, `res`, `AndroidManifest.xml`: kode aplikasi
- `lib/arm64-v8a`: `nusacoind` dan `nusacoin-cli` hasil kompilasi dan tambalan (tidak dikompilasi ulang oleh workflow)
- `native`: `sigsys.c`, `patch.py`, lisensi
- `build.sh`: skrip build yang dipakai workflow

Sumber inti: https://github.com/TaobotX11/nusacoin (v0.26.90)
