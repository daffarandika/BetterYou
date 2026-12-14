# PRD — BetterYou

Status: Draft v0.5 · 12 Des 2026

---

## 1. Ringkasan

BetterYou adalah aplikasi Android untuk kebiasaan harian yang dibuat seperti permainan. Pengguna menyelesaikan kebiasaan dan tugas untuk mendapat **coin**, lalu menukar coin itu dengan **reward** yang mereka buat sendiri. Semua data disimpan di perangkat, jadi aplikasi ini tidak butuh backend maupun login.

## 2. Masalah & Tujuan

**Masalah:** kebiasaan kecil seperti solat, minum air, atau olahraga sulit dijaga konsisten kalau tidak ada umpan balik langsung.

**Tujuan:**
1. Mencatat kebiasaan harian cukup dengan sekali centang.
2. Setiap kebiasaan dan to-do yang selesai (dengan reward) langsung memberi coin.
3. Coin bisa ditukar dengan reward pribadi sebagai motivasi jangka pendek.

**Non-goal:** sinkronisasi cloud, akun, fitur sosial atau leaderboard, monetisasi, dan Habit rutin yang otomatis membuat Task setiap hari. Task selalu ditambahkan manual oleh pengguna.

## 3. Pengguna

Satu pengguna per perangkat, yaitu orang yang ingin membangun rutinitas harian. Pengguna hanya diidentifikasi lewat nama panggilan yang diisi saat onboarding.

## 4. Konsep Inti: Habit vs Task

### 4.1 Glosarium

- **Habit** (istilah di UI) adalah entity `Task`: template yang berisi nama, deskripsi, dan jumlah coin reward.
- **Task** (istilah di UI) adalah entity `ActiveTask`: satu kemunculan sebuah Habit untuk satu tanggal.
- **To Do item** adalah entity `ToDo`: daftar tugas tanpa tanggal yang bisa memberi coin.

| | **Habit** (entity `Task`) | **Task** (entity `ActiveTask`) |
|---|---|---|
| Peran | Template yang bisa dipakai berulang kali | Satu kemunculan Habit yang sedang aktif untuk satu tanggal |
| Isi | nama, deskripsi, jumlah coin reward | Habit asalnya, tanggal, status selesai |
| Dibuat dari | tombol FAB di tab Habits | tombol Add di tab Task (memilih Habit) |
| Memberi coin? | Tidak | **Ya**, saat ditandai selesai |

**Aturan:**
- Pengguna mendapat coin lewat dua jalur: **Habit → Task → selesai**, dan **To Do item (yang punya reward) → selesai**.
- Satu Habit boleh dijadikan Task **berkali-kali**, termasuk beberapa kali di hari yang sama. Contoh: Habit "Solat" bernilai 5 coin dijadikan 5 Task dalam sehari, lalu pengguna tinggal mencentangnya satu per satu.
- Saat sebuah Task selesai, pengguna mendapat coin sesuai reward Habit-nya dan transaksinya dicatat.
- Kalau reward sebuah Habit diubah, coin yang sudah diterima sebelumnya tidak ikut berubah.

```
[Habit: Solat, 5 coin] ──add──► [Task #1] ──centang──► +5 coin
                       ├─add──► [Task #2] ──centang──► +5 coin
                       └─ ... (N kali / hari)
```

## 5. Fitur

### 5.1 Onboarding & Splash
- Saat dibuka, aplikasi menampilkan splash. Kalau nama pengguna sudah tersimpan, pengguna langsung masuk Home (tab Task). Kalau belum, pengguna diarahkan ke Setup.
- Di Setup, pengguna mengisi nama (wajib, tidak boleh kosong atau hanya spasi), lalu masuk Home.

### 5.2 Navigasi
- Bottom navigation dengan 4 tab: **Habits**, **Task**, **Reward**, **To Do List**. Tidak ada tombol + di tengah bottom bar.
- Tab awal adalah **Task**.
- Setiap tab punya FAB dengan aksinya sendiri. FAB hanya tampil di tab yang membutuhkannya, dan aksinya bergantung pada tab yang sedang aktif.
- Top bar menampilkan saldo coin di semua tab.

### 5.3 Tab Habits
- Berisi daftar Habit. Setiap item menampilkan nama dan jumlah coin reward.
- FAB membuka form **New habit**:
  - Name (wajib)
  - Description (wajib)
  - Coin (bilangan bulat 1 sampai 1.000.000)
- Kalau isian tidak valid, form tetap terbuka dan menampilkan pesan error per field.
- Pengguna bisa mengedit nama dan reward sebuah Habit, lalu menghapusnya (lihat 5.8). Habit yang dihapus hilang dari daftar dan pilihan Habit, tetapi Task yang sudah dibuat darinya tetap ada.
- Kalau belum ada Habit, tampilkan pesan kosong.

### 5.4 Tab Task
- Menampilkan semua Task untuk tanggal hari ini, termasuk beberapa Task dari Habit yang sama.
- FAB membuka pilihan Habit (sheet daftar Habit).
- Tombol **Add** pada sebuah Habit membuat satu Task untuk hari ini. Sheet tetap terbuka, sehingga Add bisa ditekan berkali-kali dan menghasilkan N kartu.
- Setiap kartu menampilkan nama Habit, jumlah coin `(+N)`, dan tombol centang dengan animasi dan haptic.
- Task boleh dihapus (lihat 5.8).
- Task dari hari sebelumnya tidak tampil di tab ini. Task yang belum selesai sampai hari berganti tetap tersimpan dengan status belum selesai. Task itu tidak dipindah ke hari ini dan tidak dihapus.
- Kalau belum ada Task hari ini, tampilkan pesan kosong. Kalau belum ada Habit, sheet pilihan menampilkan pesan kosong yang mengarahkan ke tab Habits.

### 5.5 Tab Reward
- Rewards berfungsi seperti toko yang selalu buka. Setiap reward bisa di-redeem berkali-kali, tanpa batas stok atau jumlah pembelian.
- FAB membuka form reward baru: name (wajib), description (opsional), dan price (1 sampai 1.000.000).
- Pengguna bisa mengedit dan menghapus reward.
- **Redeem:** kalau saldo cukup, saldo dikurangi sebesar harga dan transaksi "Redeemed: <nama>" dicatat. Kalau saldo kurang, tampilkan pesan error.
- Kalau belum ada reward, tampilkan pesan kosong.

### 5.6 Tab To Do List
- Daftar yang tidak terikat tanggal. Item tetap ada di daftar sampai dihapus (lihat 5.8).
- FAB membuka form item baru: title (wajib) dan coin reward (opsional, bilangan bulat; kosong dihitung 0).
- Centang item dengan reward lebih dari 0 memberi coin sesuai reward, mengikuti aturan di 5.7. Item tanpa reward hanya berubah status dan tidak membuat transaksi.
- Item yang sudah selesai pindah ke bagian bawah daftar.
- Kalau belum ada item, tampilkan pesan kosong.

### 5.7 Centang & batal centang (Task dan To Do item)
- **Centang:** item ditandai selesai, saldo bertambah sebesar reward, dan transaksi "Completed: <nama>" dicatat. Untuk Task, `<nama>` adalah nama Habit. Untuk To Do item, `<nama>` adalah judul item.
- **Batal centang (undo):** hanya bisa dilakukan selama **5 detik** setelah dicentang. Selama 5 detik itu, tombol centang masih bisa ditekan untuk membatalkan. Kalau dibatalkan, tanda selesai dihapus, saldo berkurang, dan transaksi "Unchecked: <nama>" dicatat.
- Setelah 5 detik lewat, centang terkunci permanen dan tidak bisa dibatalkan lagi.
- Kalau saldo tidak cukup saat batal centang (coin-nya sudah sempat dipakai), batal centang ditolak. Saldo tidak pernah boleh negatif.

### 5.8 Hapus dengan tekan lama
- Menekan lama (hold) sebuah Habit, pilihan Habit di sheet tab Task, Task, Reward, atau To Do item menampilkan tombol X di samping item. Tekan X untuk menghapus. Tombol X hilang lagi setelah 5 detik atau saat item ditekan lama sekali lagi.
- Menghapus item yang sudah selesai tidak mengurangi saldo. Coin yang sudah didapat tetap milik pengguna.

## 6. Alur Pengguna Utama

1. Pengguna membuka aplikasi pertama kali, mengisi nama, lalu masuk ke Home (tab Task) yang masih kosong.
2. Pengguna membuka tab Habits, menekan FAB, lalu mengisi nama "Solat", deskripsi, dan 5 coin.
3. Pengguna kembali ke tab Task, menekan FAB, memilih "Solat", dan menekan "Add" 5 kali, sehingga muncul 5 kartu Solat.
4. Setiap kali selesai solat, pengguna mencentang satu kartu dan saldonya bertambah 5.
5. Pengguna membuka tab To Do List, menambah "Beli sabun" dengan reward 2 coin, lalu mencentangnya. Saldonya bertambah 2.
6. Setelah coin cukup, pengguna membuka tab Reward dan me-redeem "Nonton 1 episode".

## 7. Kebutuhan Teknis

### 7.1 Model data
- **Task** (UI: Habit): id, name, description, coinReward, archived.
- **ActiveTask** (UI: Task): id, taskId (FK ke Task), date, done.
- **CoinTransaction:** id, amount (±), title, timestamp, sourceTaskId?, sourceRewardId?.
- **Reward:** id, name, description, coinPrice.
- **ToDo:** id, title, coinReward (default 0), done.
- Satu Task punya banyak ActiveTask (relasi one-to-many).

### 7.2 Saldo coin
- Tabel transaksi menjadi satu-satunya sumber kebenaran, dan saldo dihitung dari `SUM(amount)`. Tabel transaksi tidak memiliki tampilan di UI.
- Setiap perubahan coin harus terjadi dalam satu transaksi database bersama pencatatannya: centang dan batal centang Task, centang dan batal centang To Do item, serta redeem. Dengan begitu perubahan selalu berhasil atau gagal bersama.

### 7.3 Stack
Kotlin, Jetpack Compose + Material3, Koin, Navigation Compose (type-safe routes), Room, dan DataStore Preferences. minSdk 28, targetSdk 36.

## 8. Kebutuhan Non-Fungsional
- Setelah tugas dicentang, umpan balik visual muncul dalam ≤100 ms.
- Aplikasi berjalan penuh tanpa internet.
- Saldo tidak pernah negatif dan selalu sama dengan total transaksi.
- Aksesibilitas: tombol punya `contentDescription` dan target sentuh minimal 48dp.

## 9. Metrik Sukses
- Rata-rata Task yang diselesaikan per hari aktif.
- Retensi D7: pengguna yang masih mencentang minimal 1 tugas di hari ke-7.
- Rasio redeem: persentase pengguna yang pernah me-redeem reward.
