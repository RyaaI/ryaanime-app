# GEMINI.md — Master Spesifikasi & Kontrak Data Lengkap RYAANIME

Dokumen acuan tunggal yang mengikat:
1. Nimegami (Sumber Data)
2. VPS (Backend Scraper & REST API)
3. Aplikasi Android (Fitur, Aset, Gamifikasi, & State Lokal)

---

## BAGIAN 1: HASIL BEDAH LENGKAP NIMEGAMI (https://nimegami.id/)

### 1.1 Header & Karakteristik Teknis
- Framework: Next.js App Router (_next/static & payload self.__next_f.push).
- Header Scraper VPS: User-Agent: Mozilla/5.0 (lolos HTTP/2 200 tanpa Cloudflare).
- Header Wajib Pemutaran Video: Referer: https://nimegami.id/ (wajib untuk stream-stor.berkasdrive.com).

### 1.2 Rute Valid vs Tidak Valid
- VALID (HTTP/2 200):
  - GET https://nimegami.id/
  - GET https://nimegami.id/anime/
  - GET https://nimegami.id/anime/?sort=updated (Dipakai untuk Jadwal & Rilis Terbaru)
  - GET https://nimegami.id/anime/?q=<kata_kunci> (Pencarian lengkap anime baru & lama/tamat)
  - GET https://nimegami.id/category/<genre_slug>/ (action, adventure, comedy, fantasy, romance, slice-of-life, isekai, supernatural, drama, sci-fi)
  - GET https://nimegami.id/<slug>/ (Halaman detail anime)
  - GET https://nimegami.id/<slug>/streaming/<ep>/<quality>/<uuid>/ (Embed player BerkasDrive)
- TIDAK VALID (DILARANG):
  - GET /anime/page/2/ (404 Not Found)
  - GET /anime/?s=<kata_kunci> (Mengabaikan query, wajib pakai ?q=)
  - GET /jadwal/ (HTML awal kosong client-side, gunakan /anime/?sort=updated)

### 1.3 Selector HTML & JSON Asli
- Kartu Anime (Home, Search, Genre): div.anime-grid -> article.anime-card
  - Slug: a.poster-link[href] (bersihkan slash awal/akhir)
  - Title: img.poster-image[alt]
  - Poster: img.poster-image[src] (decode parameter url= jika diawali /_next/image?url=...)
  - Latest Episode: p.card-last-episode
- Halaman Detail (/<slug>/):
  - Sinopsis: Key JSON "description"
  - Episode JSON (unescape payload __next_f.push):
    - Filter wajib 1: "episodeType":"episode" (pisahkan dari "episodeType":"batch")
    - Filter wajib 2: "provider":"BerkasDrive" dan "mode":"embed" dengan playUrl berawalan "/"
    - Key item: "episode", "quality" ("360p", "480p", "720p", "1080p"), "playUrl"
    - Dual-Server: Indeks 0 -> Server 1, Indeks 1 -> Server 2 (Tidak ada Server 3)
- Direct MP4 Stream:
  - GET https://nimegami.id<playUrl> -> Regex: https://stream-stor\.berkasdrive\.com/v/[^"'\\]+
  - Token URL dinamis per request (jangan di-cache permanen), format video/mp4 murni.

---

## BAGIAN 2: ARSITEKTUR VPS & KONTRAK REST API (~/ryaanime-api)

### 2.1 Struktur Modular Backend (File Terpisah Per Fitur)
- src/config/constants.js
- src/utils/httpClient.js
- src/parsers/cardParser.js
- src/parsers/detailParser.js
- src/services/streamResolver.js
- src/routes/animeRoutes.js
- server.js

### 2.2 Kontrak JSON Baku (Wajib Sama Persis dengan Android)
1. GET /api/home | GET /api/search?q= | GET /api/genre/:slug | GET /api/schedule
   { "status": true, "data": [ { "slug": "...", "title": "...", "poster": "...", "latest_episode": "...", "day": "..." } ] }
2. GET /api/detail/:slug
   { "status": true, "data": { "slug": "...", "title": "...", "poster": "...", "synopsis": "...", "episodes": [ { "episode": 1, "qualities": { "360p": { "server1": "...", "server2": "..." }, "480p": { "server1": "...", "server2": "..." }, "720p": { "server1": "...", "server2": "..." }, "1080p": { "server1": "...", "server2": "..." } } } ] } }
3. GET /api/stream?playUrl=<encoded_playUrl>
   { "status": true, "stream_url": "https://stream-stor.berkasdrive.com/v/...", "headers": { "Referer": "https://nimegami.id/", "User-Agent": "Mozilla/5.0" }, "type": "video/mp4" }

---

## BAGIAN 3: SPESIFIKASI FITUR APLIKASI ANDROID (ryaanime-app)

### 3.1 Identitas, Aset Lokal, & Kontak
- Nama Proyek: RYAANIME (Build via GitHub Actions dari Termux).
- Stack: Kotlin + Jetpack Compose + Retrofit/OkHttp + Coil (GIF Support) + Media3/ExoPlayer + Room/DataStore.
- Gaya Visual: Tema Tensura (That Time I Got Reincarnated as a Slime) yang dinamis dan berkarakter — DILARANG menggunakan warna polos/monoton.
- Kontak Bantuan: ryaaeulah12@gmail.com | WA Group: https://chat.whatsapp.com/Jm3MgGSBiCJFO2PgQfMjMg
- Aset yang Disediakan User (siap pasang di res/drawable):
  - Background penuh LoginScreen & Avatar default LoginScreen.
  - 5 ikon chibi Bottom Navigation Bar (Home, Favorites, Quest, History, Jadwal).
  - File PNG Border & Background Komentar untuk 2 Kode Rahasia (lontelah12 & hikachi), wajib diberi efek animasi tambahan di kode UI.

### 3.2 Daftar Fitur Inti Aplikasi (Wajib Ada & Modular)
1. Autentikasi & Kode Rahasia (LoginScreen.kt):
   - Form Masuk & Daftar Warga + input Kode Rahasia (Opsional).
   - Aturan ketat: Ikon karakter/slime di bagian atas halaman login TIDAK BOLEH membuka galeri ponsel sebelum user berhasil masuk.
2. Halaman Utama / Katalog (HomeScreen.kt):
   - Header profil mini (Avatar + Border berefek aktif, Nama Warga, Title aktif, Level & bar EXP).
   - Kolom pencarian judul anime (memanggil /api/search?q=).
   - Filter genre horizontal (Semua, Action, Fantasy, Adventure, Isekai, Comedy, Supernatural, Drama, Romance, Sci-Fi).
   - Grid katalog anime dari /api/home.
3. Halaman Detail & Sinopsis (DetailScreen.kt):
   - Aturan ketat: Menekan kartu anime DILARANG langsung pindah ke pemutar video; WAJIB membuka halaman Detail/Sinopsis terlebih dahulu (menampilkan Poster, Judul, Sinopsis lengkap dari key "description", tombol Favorit, dan daftar episode).
4. Pemutar Video & Komentar (AnimePlayerScreen.kt):
   - ExoPlayer / Media3 dengan injeksi header Referer: https://nimegami.id/ dan User-Agent: Mozilla/5.0.
   - DILARANG menampilkan teks nama sumber video di bawah judul episode.
   - Pilihan resolusi: 360p, 480p, 720p, 1080p.
   - Pilihan server: Hanya 2 server (Server 1 & Server 2, tanpa Server 3).
   - Tombol Download langsung (.mp4 via DownloadManager dengan header Referer), kontrol Lock Screen & Fullscreen, grid Pilih Episode, serta Komentar Tempest (menampilkan Avatar, Border berefek, Title, dan Background komentar user).
5. Favorites & History (LibraryScreen.kt):
   - Menyimpan daftar anime favorit dan riwayat episode yang ditonton beserta posisi durasi terakhir.
6. Quest & Kosmetik (QuestScreen.kt):
   - Sub-tab Quest (6 misi bertingkat Normal, Hard, Extreme), Border (koleksi bingkai avatar berefek), dan Background komentar dengan pratinjau langsung.
7. Jadwal Rilis (ScheduleScreen.kt):
   - Tab hari Senin – Minggu dari /api/schedule.
8. Pengaturan Profil (ProfileScreen.kt):
   - Upload foto profil & GIF animasi langsung dari penyimpanan lokal ponsel (bukan input URL).
   - Ubah nama pengguna, pilih Title aktif (dari level maupun kode rahasia), tombol Simpan Perubahan, Pusat Laporan & Bantuan (WA & Gmail), serta Logout.

### 3.3 Sistem Level, Title Tensura (English), & Border Berefek
- Level 1: "Tempest Citizen" + Border Tempest Basic Ring
- Level 5: "Jura Forest Adventurer" + Border Slime Aqua Pulse
- Level 15: "Tempest Guardian Knight" + Border Tempest Neon Aura
- Level 25: "Demon Lord Seed" + Border Crimson Seed Flame
- Level 35: "True Demon Lord" + Border Awakened Demon Halo
- Level 50: "Octagram Star" + Border Octagram Celestial Crown
- Level 70: "True Dragon" + Border True Dragon Transcendence

### 3.4 Sistem 2 Kode Rahasia (Title + Border PNG Berefek + Background Komentar)
- Kode 1: "lontelah12" -> Tema Milim (Title: "Destroyer Milim Nava" + aset PNG Border Milim berefek + aset Background Komentar Milim).
- Kode 2: "hikachi" -> Tema Rimuru (Title: "Creator Rimuru Tempest" + aset PNG Border Rimuru berefek + aset Background Komentar Rimuru).

### 3.5 Sistem 6 Quest Bertingkat (Normal, Hard, Extreme) & Syarat EXP
- Syarat Klaim EXP Episode: Tidak bertambah saat baru membuka video; hanya bertambah 1x per episode saat video selesai (>= 90% / STATE_ENDED) atau durasi tonton aktif mencapai 24 menit (1440 detik).
- Daftar 6 Quest (Hadiah EXP + Border Eksklusif Berefek + Background Komentar Eksklusif):
  1. [NORMAL] First Step in Tempest (Selesaikan 5 Episode) -> +300 EXP + Border Slime Mist Glow + BG Jura Meadow
  2. [NORMAL] Voice of Federation (Tulis 10 Komentar) -> +400 EXP + Border Tempest Sparkle + BG Tempest Town Square
  3. [HARD] Dedicated Watcher (Selesaikan 50 Episode) -> +1.500 EXP + Border Drago Nova Ring + BG Milim Sky Palace
  4. [HARD] Tempest Chronicler (Tulis 50 Komentar & 15 Favorites) -> +1.800 EXP + Border True Hero Crest + BG Raphael Cyber Core
  5. [EXTREME] Abyssal Marathoner (Selesaikan 250 Episode) -> +5.000 EXP + Border Stardust Dragon Emperor + BG Starry Dimension
  6. [EXTREME] Sovereign of Jura Tempest (Selesaikan 500 Episode & Level 50) -> +10.000 EXP + Border Godly Tempest Infinity + BG Octagram Throne Room
