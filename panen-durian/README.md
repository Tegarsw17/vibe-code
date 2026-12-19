# Panen Durian

Aplikasi Android sederhana untuk mendata panen durian per buah. Semua data disimpan
**lokal di perangkat** (database SQLite lewat Room), tanpa internet dan tanpa akun.

| Daftar panen | Daftar pohon | Detail pohon | Catat panen | Tambah pohon |
|---|---|---|---|---|
| ![](docs/screenshots/2-daftar-panen.png) | ![](docs/screenshots/3-daftar-pohon.png) | ![](docs/screenshots/4-detail-pohon.png) | ![](docs/screenshots/5-form-panen.png) | ![](docs/screenshots/7-form-pohon.png) |

## Fitur

1. **Pohon**: daftarkan nomor pohon (unik, mis. `A-01`) dan varietasnya, dengan pilihan cepat
   varietas umum (Musang King, Bawor, Montong, Duri Hitam, dll.). Daftar bisa dicari, dan
   diurutkan secara alami (`A-2` sebelum `A-10`).
2. **Catat panen**: satu catatan = satu buah, berisi
   - nomor pohon (dipilih dari daftar, bisa dicari),
   - berat per buah dalam kg (boleh pakai koma: `2,5`),
   - tanggal panen (default hari ini, ada pilihan cepat *Hari ini / Kemarin*),
   - cara panen: **Dipetik** atau **Jatuhan**.

   Tombol **Simpan & tambah lagi** mempertahankan pohon, tanggal, dan cara panen,
   sehingga Anda tinggal mengetik berat buah berikutnya.
3. **Ringkasan**: total buah, total berat, rata-rata berat per buah, serta perbandingan
   dipetik dan jatuhan, untuk seluruh kebun maupun per pohon. Riwayat dikelompokkan per hari.
4. **Ubah dan hapus** data panen atau pohon, dengan konfirmasi sebelum menghapus.
   Menghapus pohon ikut menghapus semua catatan panennya.

## Desain

Mengikuti panduan [UI UX Pro Max](https://uupm.cc):
- Gaya **Minimalism**: latar putih, ruang lega, garis tipis, tanpa bayangan, satu warna aksen.
- Palet **Agriculture/Farm Tech** yang dibuat lebih terang: aksen hijau muda `#BBF7D0`
  (tombol utama dan FAB), sorotan `#F0FDF4`, teks `#0F172A` / `#475569`.
- Huruf **Inter** (pasangan "Minimal Swiss").
- Aturan UX: target sentuh minimal 48dp, label selalu terlihat di atas isian, pesan galat yang jelas,
  konfirmasi sebelum menghapus, umpan balik setelah menyimpan, dan status tidak hanya
  dibedakan dengan warna (ada ikon dan teks).

Ikon berasal dari [Lucide](https://lucide.dev) (lisensi ISC). Font Inter berlisensi SIL OFL
(lihat `FONT-LICENSE-Inter.txt`).

## Teknologi

Kotlin, Jetpack Compose (Material 3), Room, Navigation Compose, dan ViewModel dengan StateFlow.
Minimal Android 8.0 (API 26).

## Build

Butuh JDK 17+ dan Android SDK (Android Studio sudah menyediakannya).

```bash
./gradlew assembleDebug        # APK debug: app/build/outputs/apk/debug/
./gradlew assembleRelease      # APK rilis (ditandatangani kunci debug): app/build/outputs/apk/release/
./gradlew testDebugUnitTest    # uji unit + uji tangkapan layar (PNG di app/build/screenshots/)
```

APK juga dibangun otomatis oleh GitHub Actions (`.github/workflows/panen-durian-apk.yml`)
setiap ada perubahan di folder ini. Unduh dari tab **Actions**, lalu artefak `panen-durian-apk`.

> **Catatan data:** karena data hanya ada di perangkat, data akan hilang bila aplikasi
> di-uninstall. Cadangan otomatis Google (Android Backup) sudah diaktifkan untuk database aplikasi.
