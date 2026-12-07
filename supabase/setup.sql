-- =====================================================================
-- EcoPlant - Kebunku (Praktikum Pertemuan 13: REST API Supabase)
-- Jalankan seluruh file ini di Supabase Dashboard -> SQL Editor -> Run
-- =====================================================================

-- 1. Schema khusus untuk aplikasi mobile
CREATE SCHEMA IF NOT EXISTS mobile;

-- 2. Tabel induk: tanaman yang dirawat user
CREATE TABLE IF NOT EXISTS mobile.tanaman_saya (
    id            bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nama_tanaman  text NOT NULL,
    jenis         text NOT NULL,
    lokasi        text,
    tanggal_tanam date,
    catatan       text,
    created_at    timestamptz NOT NULL DEFAULT now()
);

-- 3. Tabel anak: jadwal perawatan untuk tiap tanaman
--    Relasi: 1 tanaman_saya -> banyak jadwal_perawatan
--    ON DELETE CASCADE = kalau tanamannya dihapus, jadwalnya ikut terhapus
CREATE TABLE IF NOT EXISTS mobile.jadwal_perawatan (
    id              bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    tanaman_id      bigint NOT NULL REFERENCES mobile.tanaman_saya(id) ON DELETE CASCADE,
    jenis_perawatan text NOT NULL,
    tanggal         date NOT NULL,
    status          text NOT NULL DEFAULT 'Belum',
    keterangan      text,
    created_at      timestamptz NOT NULL DEFAULT now()
);

-- 4. Matikan Row Level Security (HANYA untuk praktikum, jangan di produksi!)
ALTER TABLE mobile.tanaman_saya     DISABLE ROW LEVEL SECURITY;
ALTER TABLE mobile.jadwal_perawatan DISABLE ROW LEVEL SECURITY;

-- 5. Beri akses ke role yang dipakai publishable key (anon) & user login (authenticated)
GRANT USAGE ON SCHEMA mobile TO anon, authenticated;
GRANT SELECT, INSERT, UPDATE, DELETE ON mobile.tanaman_saya     TO anon, authenticated;
GRANT SELECT, INSERT, UPDATE, DELETE ON mobile.jadwal_perawatan TO anon, authenticated;

-- 6. Data dummy untuk tes
INSERT INTO mobile.tanaman_saya (nama_tanaman, jenis, lokasi, tanggal_tanam, catatan) VALUES
    ('Lidah Mertua', 'Tanaman Hias', 'Kamar Tidur', '2026-09-10', 'Penyerap polutan, jangan terlalu sering disiram'),
    ('Cabai Rawit',  'Sayur',        'Halaman Belakang', '2026-10-01', 'Butuh sinar matahari penuh'),
    ('Lidah Buaya',  'Tanaman Obat', 'Teras',       '2026-08-20', 'Bisa dipakai untuk perawatan kulit');

INSERT INTO mobile.jadwal_perawatan (tanaman_id, jenis_perawatan, tanggal, status, keterangan)
SELECT id, 'Siram', DATE '2026-12-02', 'Belum', 'Siram sedikit saja, cukup 1 gelas'
FROM mobile.tanaman_saya WHERE nama_tanaman = 'Lidah Mertua';

INSERT INTO mobile.jadwal_perawatan (tanaman_id, jenis_perawatan, tanggal, status, keterangan)
SELECT id, 'Pupuk', DATE '2026-12-05', 'Belum', 'Pakai pupuk organik cair'
FROM mobile.tanaman_saya WHERE nama_tanaman = 'Cabai Rawit';

INSERT INTO mobile.jadwal_perawatan (tanaman_id, jenis_perawatan, tanggal, status, keterangan)
SELECT id, 'Pangkas', DATE '2026-11-28', 'Selesai', 'Buang daun yang menguning'
FROM mobile.tanaman_saya WHERE nama_tanaman = 'Lidah Buaya';

-- 7. Minta PostgREST memuat ulang struktur schema (biar tabel & relasi langsung terbaca)
NOTIFY pgrst, 'reload schema';

-- =====================================================================
-- JANGAN LUPA: Integrations -> Data API -> Settings -> Exposed schemas
--              centang "mobile", lalu Save.
-- =====================================================================
