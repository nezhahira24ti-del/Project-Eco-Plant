package com.ecoplant.app.data.model

import com.google.gson.annotations.SerializedName
import java.io.Serializable

/**
 * Representasi 1 baris dari tabel mobile.tanaman_saya di Supabase.
 * @SerializedName = nama kolom asli di database (snake_case).
 *
 * id & createdAt dibuat nullable: saat POST nilainya null sehingga
 * tidak ikut dikirim (Gson melewati field null) dan diisi otomatis oleh database.
 */
data class TanamanSaya(
    @SerializedName("id")
    val id: Long? = null,

    @SerializedName("nama_tanaman")
    val namaTanaman: String? = null,

    @SerializedName("jenis")
    val jenis: String? = null,

    @SerializedName("lokasi")
    val lokasi: String? = null,

    @SerializedName("tanggal_tanam")
    val tanggalTanam: String? = null,

    @SerializedName("catatan")
    val catatan: String? = null,

    @SerializedName("created_at")
    val createdAt: String? = null
) : Serializable
