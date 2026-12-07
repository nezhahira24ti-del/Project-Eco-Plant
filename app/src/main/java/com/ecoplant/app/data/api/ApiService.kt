package com.ecoplant.app.data.api

import com.ecoplant.app.data.model.JadwalPerawatan
import com.ecoplant.app.data.model.TanamanSaya
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query
interface ApiService {

    // ===================== TABEL tanaman_saya =====================

    @Headers("Accept-Profile: mobile")
    @GET("tanaman_saya")
    suspend fun getTanaman(
        @Header("apikey") apiKey: String,
        @Query("select") select: String = "*",
        @Query("order") order: String = "id.desc"
    ): List<TanamanSaya>

    @Headers("Content-Profile: mobile")
    @POST("tanaman_saya")
    suspend fun tambahTanaman(
        @Header("apikey") apiKey: String,
        @Body tanaman: TanamanSaya
    ): Response<Unit>

    @Headers("Content-Profile: mobile")
    @PATCH("tanaman_saya")
    suspend fun updateTanaman(
        @Header("apikey") apiKey: String,
        @Query("id") id: String, // isi: "eq.{id}"
        @Body tanaman: TanamanSaya
    ): Response<Unit>

    @Headers("Content-Profile: mobile")
    @DELETE("tanaman_saya")
    suspend fun hapusTanaman(
        @Header("apikey") apiKey: String,
        @Query("id") id: String // isi: "eq.{id}"
    ): Response<Unit>

    // ===================== TABEL jadwal_perawatan =====================

    /** select ikut mengambil nama_tanaman dari tabel induk lewat foreign key tanaman_id. */
    @Headers("Accept-Profile: mobile")
    @GET("jadwal_perawatan")
    suspend fun getJadwal(
        @Header("apikey") apiKey: String,
        @Query("select") select: String = "*,tanaman_saya(nama_tanaman)",
        @Query("order") order: String = "id.desc"
    ): List<JadwalPerawatan>

    @Headers("Content-Profile: mobile")
    @POST("jadwal_perawatan")
    suspend fun tambahJadwal(
        @Header("apikey") apiKey: String,
        @Body jadwal: JadwalPerawatan
    ): Response<Unit>

    @Headers("Content-Profile: mobile")
    @PATCH("jadwal_perawatan")
    suspend fun updateJadwal(
        @Header("apikey") apiKey: String,
        @Query("id") id: String, // isi: "eq.{id}"
        @Body jadwal: JadwalPerawatan
    ): Response<Unit>

    @Headers("Content-Profile: mobile")
    @DELETE("jadwal_perawatan")
    suspend fun hapusJadwal(
        @Header("apikey") apiKey: String,
        @Query("id") id: String // isi: "eq.{id}"
    ): Response<Unit>
}
