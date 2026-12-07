package com.ecoplant.app.data.model

import com.google.gson.annotations.SerializedName
import java.io.Serializable

/**
 * Representasi 1 baris dari tabel mobile.jadwal_perawatan di Supabase.
 * Kolom tanaman_id adalah foreign key ke tabel tanaman_saya.
 */
data class JadwalPerawatan(
    @SerializedName("id")
    val id: Long? = null,

    @SerializedName("tanaman_id")
    val tanamanId: Long? = null,

    @SerializedName("jenis_perawatan")
    val jenisPerawatan: String? = null,

    @SerializedName("tanggal")
    val tanggal: String? = null,

    @SerializedName("status")
    val status: String? = null,

    @SerializedName("keterangan")
    val keterangan: String? = null,

    @SerializedName("created_at")
    val createdAt: String? = null,

    /**
     * Data tanaman hasil JOIN lewat foreign key.
     * Hanya terisi saat GET dengan select=*,tanaman_saya(nama_tanaman).
     * Saat POST/PATCH biarkan null supaya tidak ikut terkirim
     * (karena tanaman_saya bukan kolom di tabel jadwal_perawatan).
     */
    @SerializedName("tanaman_saya")
    val tanaman: TanamanRingkas? = null
) : Serializable

/** Potongan data tanaman yang ikut terbawa saat GET jadwal (hasil relasi). */
data class TanamanRingkas(
    @SerializedName("nama_tanaman")
    val namaTanaman: String? = null
) : Serializable
