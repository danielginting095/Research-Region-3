# Riset R3 — aplikasi Android Research Agronomy Region 3

Aplikasi Android offline berisi seluruh data dashboard Research Agronomy Region 3 (versi 3.7.0, data 8 Des 2026):
produksi OMP, peta blok, modul folder, 901 dokumen Memo & SOP R&D beserta teksnya, Materi BGA, pustaka,
Ide Inovasi & Riset, serta file laporan PDF/Excel/PowerPoint.

## Unduh APK
Buka tab **Releases** → rilis terbaru → **Riset-R3.apk** (buka dari HP yang sudah masuk ke akun GitHub).
Saat memasang, izinkan "Instal aplikasi tak dikenal" untuk browser/Files.

## Cara kerja
- `app/src/main/assets/www/index.html` — dashboard offline (data tertanam).
- `MainActivity.java` — WebView + jembatan `R3Android` (simpan unduhan ke Download/Riset R3, salin teks, cetak/PDF, tombol kembali).
- `.github/workflows/rakit-apk.yml` — setiap push ke `main`, GitHub merakit APK dan menerbitkan rilis.
- Tanda tangan APK memakai secret `R3_KEYSTORE_B64` dan `R3_KEYSTORE_PASS` (kunci sama agar pembaruan bisa menimpa versi lama).

## Memperbarui data
Ganti isi `app/src/main/assets/www/` dengan paket offline terbaru, lalu push ke `main`.

Memuat teks memo internal R&D — simpan repositori ini sebagai **privat**.
