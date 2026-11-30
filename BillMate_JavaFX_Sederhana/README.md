# BillMate - Versi JavaFX Sederhana

Project ini mempertahankan tampilan JavaFX dan fitur utama BillMate, tetapi beberapa logika Java dibuat lebih langsung agar mudah dipelajari.

## Fitur yang tetap tersedia
- Dashboard dan grafik pengeluaran
- Tambah, ubah, hapus, cari, dan filter tagihan
- Pembayaran tagihan
- Pengingat tagihan mendekati jatuh tempo dan terlambat
- Riwayat pembayaran
- Laporan pengeluaran

## Materi OOP dan Java dasar
- Encapsulation: atribut model menggunakan `private` dan diakses lewat getter/setter.
- Inheritance: semua halaman mewarisi class abstrak `Halaman` dengan `extends`.
- Abstraction: `Halaman` adalah abstract class dan memiliki method abstract.
- Polymorphism: objek halaman berbeda disimpan sebagai tipe `Halaman` dan menjalankan `refresh()` masing-masing.
- Class, object, constructor, method.
- Variabel dan tipe data: `String`, `int`, `long`, `boolean`, `LocalDate`, dan lainnya.
- Array: menu navigasi menggunakan array dua dimensi `String[][]`.
- Pengkondisian: `if`, `else if`, `else`.
- Perulangan: `for`, `while` (di bagian pengelolaan data menggunakan `for`).

## Yang disederhanakan
- `Comparator` diganti pengurutan sederhana dengan perulangan.
- `Optional` diganti nilai `null` dengan pengecekan `if`.
- `Stream API` seperti `stream()`, `filter()`, `map()`, `toList()` diganti perulangan.
- Interface `Halaman` diganti abstract class supaya konsep abstraction dan inheritance lebih terlihat.
- `record` diganti class biasa.

## Menjalankan aplikasi
Butuh JDK 21 dan Maven. Buka folder project di IntelliJ IDEA, lalu jalankan:
```bash
mvn javafx:run
```

Data contoh dimuat otomatis ketika aplikasi dibuka. Data aplikasi masih disimpan di memori, jadi perubahan akan hilang saat program ditutup.
