# Riset R3 — aplikasi Android Research Agronomy Region 3

Aplikasi Android offline berisi seluruh data dashboard Research Agronomy Region 3 (versi 3.7.0, data 8 Des 2026):
produksi OMP, peta blok, modul folder, 901 dokumen Memo & SOP R&D beserta teksnya, Materi BGA, pustaka,
Ide Inovasi & Riset, serta file laporan PDF/Excel/PowerPoint.

## Unduh
- Android: https://github.com/danielginting095/Research-Region-3/releases/latest/download/Riset-R3.apk
- Windows: https://github.com/danielginting095/Research-Region-3/releases/latest/download/Research-Agronomy-Region-3-Windows.zip

## Pembaruan otomatis
Aplikasi membaca `versi.json` di cabang `rilis` (diterbitkan workflow setelah rilis jadi) saat dibuka,
saat internet tersambung kembali dan tiap 6 jam. Bila data/versi lebih baru, muncul bilah "Versi baru tersedia".

## Cara kerja
- `app/src/main/assets/www/index.html` — dashboard offline (data tertanam).
- `MainActivity.java` — WebView + jembatan `R3Android` (simpan unduhan ke Download/Riset R3, salin teks, cetak/PDF, tombol kembali).
- `.github/workflows/rakit-apk.yml` — setiap push ke `main`, GitHub merakit APK dan menerbitkan rilis.
- Tanda tangan APK memakai secret `R3_KEYSTORE_B64` dan `R3_KEYSTORE_PASS` (kunci sama agar pembaruan bisa menimpa versi lama).

## Memperbarui data
Ganti isi `app/src/main/assets/www/` dan `versi.json` (dibuat oleh build_release.py), lalu push ke `main`.
Workflow merakit APK + ZIP Windows, menerbitkan rilis, lalu memperbarui `versi.json` di cabang `rilis`.
`windows/` berisi skrip pasang/buka/hapus dan ikon untuk paket Windows.

Memuat teks memo internal R&D — simpan repositori ini sebagai **privat**.
