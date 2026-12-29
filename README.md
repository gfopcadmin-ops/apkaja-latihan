# Catatan Latihan 531 — APK Aja

Aplikasi Android offline buatan [APK Aja](https://apkaja.com/apk/catatan-latihan/). Program 5/3/1 adalah kerangka latihan umum; sesuaikan latihan dengan kondisi tubuhmu. Hubungi pelatih atau dokter sebelum memulai program beban berat. Tanpa iklan, tanpa pelacakan.

## Fitur

- **Kalkulator siklus 5/3/1**: masukkan Training Max (TM) dan pilih angkatan (Squat, Bench Press, Deadlift, Overhead Press), aplikasi menghitung 4 minggu latihan lengkap dengan persentase, target repetisi, dan beban yang dibulatkan ke 2,5 kg.
- **Hitung plat barbel**: masukkan berat total, pilih bar 20 kg atau 15 kg, aplikasi membagi plat per sisi (25, 20, 15, 10, 5, 2,5, 1,25 kg) dan menunjukkan selisih jika berat tidak bisa pas.
- **Log latihan**: catat tanggal, angkatan, berat, repetisi tiap set (mis. 5 / 5 / 8), dan catatan; daftar latihan tersimpan di HP dan bisa dihapus dengan tekan lama.
- **Perkiraan 1RM (rumus Epley)** otomatis dari set terbaik pada tiap catatan.
- **Tanpa iklan, tanpa izin, tanpa internet** — semua data tersimpan lokal.

## Patokan perhitungan

| Bagian | Patokan |
|---|---|
| Minggu 1 (5) | 65% × 5 • 75% × 5 • 85% × 5+ |
| Minggu 2 (3) | 70% × 3 • 80% × 3 • 90% × 3+ |
| Minggu 3 (5/3/1) | 75% × 5 • 85% × 3 • 95% × 1+ |
| Minggu 4 (deload) | 40% × 5 • 50% × 5 • 60% × 5 |
| Pembulatan beban | Ke kelipatan 2,5 kg terdekat |
| Plat yang tersedia | 25 • 20 • 15 • 10 • 5 • 2,5 • 1,25 kg per sisi; bar 20 kg atau 15 kg |
| Perkiraan 1RM | Epley: berat × (1 + repetisi ÷ 30) |

## Unduh

APK resmi hanya dirilis lewat **GitHub Releases** repositori ini:

- [Rilis terbaru](../../releases/latest) — `apkaja-latihan-1.0.0.apk` + `.sha256`
- Halaman informasi & tautan: https://apkaja.com/apk/catatan-latihan/

Verifikasi file setelah diunduh:

```bash
sha256sum apkaja-latihan-1.0.0.apk
```

Bandingkan dengan isi `apkaja-latihan-1.0.0.apk.sha256` di halaman rilis.

## Kompatibilitas

| | |
|---|---|
| Paket | `com.apkaja.catatanlatihan` |
| Versi | 1.0.0 (versionCode 1) |
| Android minimal | 7.0 (API 24) |
| Target SDK | 35 (Android 15) |
| Lisensi | MIT |
| Izin | tidak ada |
| Ukuran APK | lihat aset rilis |

## Privasi

Semua TM, log latihan, dan catatan hanya disimpan lokal memakai `SharedPreferences`. Aplikasi tidak punya izin apa pun dan tidak memakai internet.

## Struktur proyek

```
AndroidManifest.xml          manifest
app.json                     metadata build (versionCode/versionName/minSdk/targetSdk)
res/values/strings.xml       nama aplikasi
res/mipmap-*/ic_launcher.png ikon peluncur
src/com/apkaja/catatanlatihan/
```

Aplikasi ini ditulis dengan **Java 8 murni + Android framework** (tanpa AndroidX, tanpa Gradle) agar mudah diaudit dan APK-nya kecil. UI disusun programatik di `MainActivity.java`.

## Cara build

Prasyarat: JDK 17, Android SDK build-tools 35.0.0 + platform `android-35`. Skrip yang dipakai APK Aja ada di `tools/build_apk.py` (aapt2 → javac → d8 → zipalign → apksigner):

```bash
python build_apk.py path/ke/proyek-ini
# hasil: dist/latihan-1.0.0.apk + dist/latihan-1.0.0.apk.sha256
```

APK publik ditandatangani dengan kunci rilis APK Aja (bukan kunci debug). Jika kamu build sendiri, tanda tangan akan berbeda sehingga harus uninstall dulu sebelum memasang build lain.

## English

**Catatan Latihan 531** — offline 5/3/1 strength training log and barbell plate calculator for Android: 4-week 5/3/1 cycle from your training max, plate math per side (20/15 kg bar), workout log with sets, notes, Epley 1RM estimate. No ads, no permissions, no internet. MIT.

## Lisensi

[MIT](LICENSE) © 2026 APK Aja (apkaja.com)
