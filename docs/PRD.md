# PRD — BetterYou

Status: Draft v0.3 · 9 Des 2026

---

## 1. Ringkasan

BetterYou adalah aplikasi Android untuk kebiasaan harian yang dibuat seperti permainan. Pengguna menyelesaikan tugas untuk mendapat **coin**, lalu menukar coin itu dengan **reward** yang mereka buat sendiri. Semua data disimpan di perangkat, jadi aplikasi ini tidak butuh backend maupun login.

## 2. Masalah & Tujuan

**Masalah:** kebiasaan kecil seperti solat, minum air, atau olahraga sulit dijaga konsisten kalau tidak ada umpan balik langsung.

**Tujuan:**
1. Mencatat tugas harian cukup dengan sekali centang.
2. Setiap tugas yang selesai langsung memberi coin.
3. Coin bisa ditukar dengan reward pribadi sebagai motivasi jangka pendek.

**Non-goal:** sinkronisasi cloud, akun, fitur sosial atau leaderboard, monetisasi, dan "Task rutin" yang otomatis membuat ActiveTask setiap hari. ActiveTask selalu ditambahkan manual oleh pengguna.

## 3. Pengguna

Satu pengguna per perangkat, yaitu orang yang ingin membangun rutinitas harian. Pengguna hanya diidentifikasi lewat nama panggilan yang diisi saat onboarding.

## 4. Konsep Inti: Task vs ActiveTask

| | **Task** | **ActiveTask** |
|---|---|---|
| Peran | Template yang bisa dipakai berulang kali | Satu kemunculan tugas yang sedang aktif |
| Isi | nama, jumlah coin reward, deskripsi (opsional) | Task asalnya, tanggal, status selesai |
| Dibuat dari | tombol + di bottom bar | tombol Add di tab Habits |
| Memberi coin? | Tidak | **Ya**, saat ditandai selesai |

**Aturan:**
- Pengguna **hanya** bisa mendapat coin lewat alur **Task → ActiveTask → selesai**.
- Satu Task boleh dijadikan ActiveTask **berkali-kali**, termasuk beberapa kali di hari yang sama. Contoh: Task "Solat" bernilai 5 coin dijadikan 5 ActiveTask dalam sehari, lalu pengguna tinggal mencentangnya satu per satu.
- Saat sebuah ActiveTask selesai, pengguna mendapat coin sesuai reward Task-nya dan transaksinya dicatat.
- Kalau reward sebuah Task diubah, coin yang sudah diterima sebelumnya tidak ikut berubah.

```
[Task: Solat, 5 coin] ──add──► [ActiveTask #1] ──centang──► +5 coin
                       ├─add──► [ActiveTask #2] ──centang──► +5 coin
                       └─ ... (N kali / hari)
```

## 5. Fitur

### 5.1 Onboarding & Splash
- Saat dibuka, aplikasi menampilkan splash. Kalau nama pengguna sudah tersimpan, pengguna langsung masuk Home. Kalau belum, pengguna diarahkan ke Setup.
- Di Setup, pengguna mengisi nama (wajib, tidak boleh kosong atau hanya spasi), lalu masuk Home.

### 5.2 Daily: tugas aktif
- Top bar menampilkan saldo coin.
- Tab Daily menampilkan semua ActiveTask untuk tanggal hari ini, termasuk beberapa ActiveTask yang berasal dari Task yang sama.
- Setiap kartu menampilkan nama tugas, jumlah coin `(+N)`, dan tombol centang dengan animasi dan haptic.
- Kalau belum ada tugas, tampilkan pesan kosong.

### 5.3 Tambah ActiveTask
- Tab Habits berisi daftar Task. Setiap Task punya tombol "Add" yang membuat satu ActiveTask untuk hari ini.
- Tombol "Add" boleh ditekan berkali-kali. Rencana berikutnya: stepper jumlah (contoh: "Solat ×5") untuk menambah beberapa sekaligus.

### 5.4 Buat & kelola Task
- Tombol + di tengah bottom bar membuka form Task berisi Title (wajib) dan Coin Amount (bilangan bulat 1 sampai 1.000.000).
- Task baru hanya muncul di tab Habits.
- Kalau isian tidak valid, form tetap terbuka dan menampilkan pesan error per field.
- Pengguna bisa mengedit nama dan reward sebuah Task.
- Pengguna bisa menghapus Task. ActiveTask yang sudah selesai tetap tersimpan sebagai histori.

### 5.5 Selesaikan / batalkan ActiveTask
- **Centang:** tugas ditandai selesai, saldo bertambah sebesar reward, dan transaksi "Completed: <nama>" dicatat.
- **Batal centang (undo):** hanya bisa dilakukan selama **5 detik** setelah tugas dicentang. Selama 5 detik itu, tombol centang masih bisa ditekan untuk membatalkan. Kalau dibatalkan, tanda selesai dihapus, saldo berkurang, dan transaksi "Unchecked: <nama>" dicatat.
- Setelah 5 detik lewat, centang terkunci permanen dan tugas tidak bisa dibatalkan lagi.
- Kalau saldo tidak cukup saat batal centang (coin-nya sudah sempat dipakai), batal centang ditolak. Saldo tidak pernah boleh negatif.
- ActiveTask yang belum selesai boleh dihapus.

### 5.6 Reward & Redeem
- Pengguna bisa membuat, mengedit, dan menghapus reward. Setiap reward punya nama, deskripsi, dan harga dalam coin.
- Rewards berfungsi seperti toko yang selalu buka. Setiap reward bisa di-redeem berkali-kali, tanpa batas stok atau jumlah pembelian.
- **Redeem:** kalau saldo cukup, saldo dikurangi sebesar harga dan transaksi "Redeemed: <nama>" dicatat. Kalau saldo kurang, tampilkan pesan error.

### 5.7 Riwayat coin
- Halaman ini menampilkan semua transaksi, yang terbaru di atas. Setiap baris berisi judul, jumlah (+/−), dan waktu.

### 5.8 Navigasi
- Bottom navigation: **Habits**, **Daily**, **[+]**, **Reward**, **History**. [+] adalah tombol buat Task, bukan tab.
- Tab awal adalah Daily.
- Reward dan History sementara masih layar kosong.

### 5.9 Hari & histori
- Setiap ActiveTask terikat ke satu tanggal.
- Tab Daily hanya menampilkan ActiveTask untuk hari ini. ActiveTask dari hari-hari sebelumnya tetap tersimpan sebagai histori.
- ActiveTask yang belum selesai sampai hari berganti tetap tersimpan sebagai histori dengan status belum selesai. ActiveTask itu tidak dipindah ke hari ini dan tidak dihapus.

## 6. Alur Pengguna Utama

1. Pengguna membuka aplikasi pertama kali, mengisi nama, lalu masuk ke Home (tab Daily) yang masih kosong.
2. Pengguna menekan tombol +, lalu mengisi judul "Solat" dan 5 coin.
3. Pengguna membuka tab Habits dan menekan "Add" pada Solat sebanyak 5 kali, sehingga muncul 5 kartu Solat di tab Daily.
4. Setiap kali selesai solat, pengguna mencentang satu kartu dan saldonya bertambah 5.
5. Setelah coin cukup, pengguna membuka tab Reward dan me-redeem "Nonton 1 episode".
6. Tab History menampilkan semua coin yang masuk dan keluar.

## 7. Kebutuhan Teknis

### 7.1 Model data
- **Task:** id, name, description (opsional, default kosong), coinReward.
- **ActiveTask:** id, taskId (FK ke Task), date, done, completedAt.
- **CoinTransaction:** id, amount (±), title, timestamp, sourceTaskId?, sourceRewardId?.
- **Reward:** id, name, description, coinPrice.
- Satu Task punya banyak ActiveTask (relasi one-to-many).

### 7.2 Saldo coin
- Tabel transaksi menjadi satu-satunya sumber kebenaran, dan saldo dihitung dari `SUM(amount)`.
- Mengubah status ActiveTask dan mencatat transaksinya harus terjadi dalam satu transaksi database, supaya selalu berhasil atau gagal bersama.

### 7.3 Stack
Kotlin, Jetpack Compose + Material3, Koin, Navigation Compose (type-safe routes), Room, dan DataStore Preferences. minSdk 28, targetSdk 36.

## 8. Kebutuhan Non-Fungsional
- Setelah tugas dicentang, umpan balik visual muncul dalam ≤100 ms.
- Aplikasi berjalan penuh tanpa internet.
- Saldo tidak pernah negatif dan selalu sama dengan total transaksi.
- Aksesibilitas: tombol punya `contentDescription` dan target sentuh minimal 48dp.

## 9. Metrik Sukses
- Rata-rata ActiveTask yang diselesaikan per hari aktif.
- Retensi D7: pengguna yang masih mencentang minimal 1 tugas di hari ke-7.
- Rasio redeem: persentase pengguna yang pernah me-redeem reward.

