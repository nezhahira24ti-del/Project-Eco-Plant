# EcoPlant – Kebunku: REST API Supabase + Retrofit (Pertemuan 13)

Fitur baru **Kebunku** dipakai buat mencatat tanaman yang kita rawat dan jadwal perawatannya. Datanya nggak disimpan di HP (Room), tapi **online di Supabase** dan diakses lewat **REST API**.

---

## 1. Struktur Database (schema `mobile`)

### Tabel `tanaman_saya` (tabel induk)

| Kolom | Tipe PostgreSQL | Keterangan |
|---|---|---|
| id | `bigint` generated always as identity, **PK** | Nomor unik, diisi otomatis |
| nama_tanaman | `text` not null | Nama tanaman, misal "Lidah Mertua" |
| jenis | `text` not null | Tanaman Hias / Sayur / Buah / Tanaman Obat / Lainnya |
| lokasi | `text` | Tempat tanaman diletakkan (Teras, Kamar, dll.) |
| tanggal_tanam | `date` | Tanggal mulai ditanam |
| catatan | `text` | Catatan bebas |
| created_at | `timestamptz` default `now()` | Waktu data dibuat, otomatis |

### Tabel `jadwal_perawatan` (tabel anak)

| Kolom | Tipe PostgreSQL | Keterangan |
|---|---|---|
| id | `bigint` generated always as identity, **PK** | Nomor unik, diisi otomatis |
| tanaman_id | `bigint` not null, **FK → tanaman_saya(id)** ON DELETE CASCADE | Jadwal ini untuk tanaman yang mana |
| jenis_perawatan | `text` not null | Siram / Pupuk / Pangkas / Ganti Pot / Semprot Hama |
| tanggal | `date` not null | Tanggal jadwal perawatan |
| status | `text` default `'Belum'` | Belum / Selesai |
| keterangan | `text` | Detail tambahan |
| created_at | `timestamptz` default `now()` | Waktu data dibuat, otomatis |

### Relasi

```
tanaman_saya (1) ──────< (banyak) jadwal_perawatan
      id  ◄──────────────────────  tanaman_id
```

- Satu tanaman bisa punya **banyak** jadwal perawatan.
- `ON DELETE CASCADE` artinya kalau sebuah tanaman dihapus, semua jadwalnya **ikut terhapus otomatis**. Ini sengaja, supaya nggak ada jadwal "yatim" yang nunjuk ke tanaman yang sudah hilang.
- Waktu GET jadwal, kita pakai `select=*,tanaman_saya(nama_tanaman)`. Supabase otomatis melakukan JOIN lewat foreign key, jadi di aplikasi yang muncul nama tanamannya, bukan cuma angka id.

---

## 2. Alur REST API

```
[Android App]
   │  (Fragment / FormActivity memanggil fungsi suspend di lifecycleScope)
   ▼
[Retrofit + Gson]
   │  - mengubah data class Kotlin → JSON (POST/PATCH)
   │  - menyusun URL + query (select, order, id=eq.X)
   │  - menambahkan header apikey, Accept-Profile / Content-Profile
   ▼
[Supabase REST API]  https://<project-ref>.supabase.co/rest/v1/<nama_tabel>
   │  (PostgREST menerjemahkan HTTP → SQL)
   ▼
[PostgreSQL]  schema mobile → tabel tanaman_saya / jadwal_perawatan
   │
   └── hasilnya balik lagi sebagai JSON → Gson → List<data class> → RecyclerView
```

Padanan HTTP method dengan SQL:

| Aksi di aplikasi | HTTP | SQL di balik layar |
|---|---|---|
| Tampilkan list | `GET` | `SELECT * FROM ... ORDER BY id DESC` |
| Tambah data | `POST` | `INSERT INTO ...` |
| Edit data | `PATCH ?id=eq.5` | `UPDATE ... WHERE id = 5` |
| Hapus data | `DELETE ?id=eq.5` | `DELETE FROM ... WHERE id = 5` |

Header penting:
- `apikey`: publishable key (`sb_publishable_...`). Ini "kartu akses" ke project Supabase. Kita **nggak** pakai `Authorization: Bearer` dan **nggak** pakai secret/service_role key di aplikasi.
- `Accept-Profile: mobile`: untuk GET, bilang ke Supabase "ambil dari schema `mobile`".
- `Content-Profile: mobile`: untuk POST/PATCH/DELETE, bilang "tulis ke schema `mobile`".

---

## 3. Penjelasan File

| File | Fungsinya |
|---|---|
| `supabase/setup.sql` | Script SQL untuk bikin schema `mobile`, 2 tabel + relasi, mematikan RLS (khusus praktikum), memberi GRANT ke `anon`/`authenticated`, dan mengisi data dummy. |
| `data/model/TanamanSaya.kt` | Data class untuk 1 baris tabel `tanaman_saya`. `@SerializedName("nama_tanaman")` menghubungkan nama kolom snake_case di database dengan properti camelCase di Kotlin. |
| `data/model/JadwalPerawatan.kt` | Data class untuk tabel `jadwal_perawatan`, plus `TanamanRingkas` untuk menampung hasil JOIN (`nama_tanaman`). |
| `data/api/ApiService.kt` | Interface Retrofit berisi semua endpoint: GET/POST/PATCH/DELETE untuk kedua tabel, lengkap dengan header dan query-nya. |
| `data/api/RetrofitClient.kt` | Object (singleton) yang membuat instance Retrofit: `BASE_URL` (diakhiri `/rest/v1/`), `API_KEY`, dan Gson converter. |
| `kebun/KebunFragment.kt` + `KebunPagerAdapter.kt` | Halaman menu **Kebunku** di Bottom Navigation, berisi 2 tab (TabLayout + ViewPager2). |
| `kebun/tanaman/TanamanSayaFragment.kt` | Tab "Tanaman Saya": RecyclerView + FAB + teks kosong. Melakukan GET saat tampil, dan DELETE (dengan dialog konfirmasi). |
| `kebun/tanaman/TanamanSayaAdapter.kt` | Adapter RecyclerView, menampilkan data tiap tanaman + tombol ikon Edit & Hapus. |
| `kebun/tanaman/TanamanSayaFormActivity.kt` | Satu form untuk tambah (POST, tombol "Simpan") dan edit (PATCH, tombol "Update"). |
| `kebun/jadwal/JadwalFragment.kt` | Tab "Jadwal Perawatan": GET jadwal + nama tanaman (JOIN), dan DELETE dengan konfirmasi. |
| `kebun/jadwal/JadwalAdapter.kt` | Adapter jadwal: menampilkan jenis perawatan, nama tanaman, tanggal, badge status, tombol Edit & Hapus. |
| `kebun/jadwal/JadwalFormActivity.kt` | Form tambah/edit jadwal. Spinner tanaman diisi dari GET `tanaman_saya`, lalu id tanaman yang dipilih disimpan ke `tanaman_id` (foreign key). |

Cara refresh list: setelah form ditutup (`finish()`), Fragment kembali ke `onResume()` lalu memanggil `loadData()` lagi. Setelah hapus, `loadData()` dipanggil langsung.

---

## 4. Contoh Request di HTTPie

Ganti `REF` dengan project ref kamu dan `KEY` dengan publishable key.

**GET: ambil semua tanaman**
```
GET https://REF.supabase.co/rest/v1/tanaman_saya?select=*&order=id.desc
apikey: KEY
Accept-Profile: mobile
```

**GET: ambil jadwal sekaligus nama tanamannya (relasi)**
```
GET https://REF.supabase.co/rest/v1/jadwal_perawatan?select=*,tanaman_saya(nama_tanaman)&order=id.desc
apikey: KEY
Accept-Profile: mobile
```

**POST: tambah tanaman**
```
POST https://REF.supabase.co/rest/v1/tanaman_saya
apikey: KEY
Content-Profile: mobile
Content-Type: application/json
Prefer: return=representation      (opsional, supaya data yang baru masuk ditampilkan)

{
  "nama_tanaman": "Monstera",
  "jenis": "Tanaman Hias",
  "lokasi": "Ruang Tamu",
  "tanggal_tanam": "2026-12-01",
  "catatan": "Siram seminggu sekali"
}
```

**POST: tambah jadwal** (tanaman_id harus id yang benar-benar ada)
```
POST https://REF.supabase.co/rest/v1/jadwal_perawatan
apikey: KEY
Content-Profile: mobile
Content-Type: application/json

{
  "tanaman_id": 1,
  "jenis_perawatan": "Siram",
  "tanggal": "2026-12-03",
  "status": "Belum",
  "keterangan": "Pagi hari"
}
```

**PATCH: edit tanaman id 1**
```
PATCH https://REF.supabase.co/rest/v1/tanaman_saya?id=eq.1
apikey: KEY
Content-Profile: mobile
Content-Type: application/json

{ "lokasi": "Balkon" }
```

**DELETE: hapus jadwal id 2**
```
DELETE https://REF.supabase.co/rest/v1/jadwal_perawatan?id=eq.2
apikey: KEY
Content-Profile: mobile
```

Versi command line HTTPie (kalau pakai `http` di terminal):
```
http GET "https://REF.supabase.co/rest/v1/tanaman_saya?select=*&order=id.desc" apikey:KEY Accept-Profile:mobile
http POST "https://REF.supabase.co/rest/v1/tanaman_saya" apikey:KEY Content-Profile:mobile nama_tanaman="Monstera" jenis="Tanaman Hias" lokasi="Ruang Tamu" tanggal_tanam=2026-12-01 catatan="Siram seminggu sekali"
http PATCH "https://REF.supabase.co/rest/v1/tanaman_saya?id=eq.1" apikey:KEY Content-Profile:mobile lokasi="Balkon"
http DELETE "https://REF.supabase.co/rest/v1/tanaman_saya?id=eq.1" apikey:KEY Content-Profile:mobile
```
(Untuk angka seperti `tanaman_id`, di HTTPie CLI pakai `:=` → `tanaman_id:=1`.)

Kalau berhasil: GET → `200`, POST → `201`, PATCH/DELETE → `204` (tanpa isi).

---

## 5. Urutan Demo untuk Video

1. **Buka Supabase Dashboard** → Table Editor → pilih schema `mobile`. Tunjukkan 2 tabel `tanaman_saya` & `jadwal_perawatan`, kolom-kolomnya, dan data dummy-nya.
2. **Tunjukkan relasinya**: klik kolom `tanaman_id` di `jadwal_perawatan` (ada ikon link ke `tanaman_saya`), atau buka Database → Schema Visualizer.
3. **Tunjukkan setting**: Integrations → Data API → Settings → Exposed schemas, di situ `mobile` sudah dicentang.
4. **(Opsional) Tes di HTTPie**: jalankan 1 request GET dan tunjukkan JSON-nya.
5. **Tunjukkan kode singkat**: `RetrofitClient.kt` (BASE_URL & apikey) → `ApiService.kt` (GET/POST/PATCH/DELETE + header) → model dengan `@SerializedName`.
6. **Jalankan aplikasi** → login → tekan menu **Kebunku** di Bottom Navigation. Data dummy dari Supabase muncul (**GET**).
7. **Tambah**: di tab Tanaman Saya tekan **+**, isi form, lalu **Simpan** (**POST**). Data baru muncul di paling atas.
8. **Edit**: tekan ikon pensil, ubah lokasi/catatan, lalu **Update** (**PATCH**).
9. **Tab Jadwal Perawatan**: tambah jadwal untuk tanaman yang barusan dibuat (pilih dari Spinner), lalu edit statusnya jadi "Selesai".
10. **Hapus**: tekan ikon tempat sampah → muncul dialog konfirmasi → **Hapus** (**DELETE**).
11. **Balik ke Supabase**, refresh Table Editor. Tunjukkan data yang ditambah, diedit, dan dihapus ikut berubah di database.
12. **Bonus relasi**: hapus satu tanaman yang punya jadwal, lalu tunjukkan jadwalnya ikut hilang (ON DELETE CASCADE).
