package com.ecoplant.app.kebun.tanaman

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.IntentCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.ecoplant.app.data.api.RetrofitClient
import com.ecoplant.app.data.model.TanamanSaya
import com.ecoplant.app.databinding.ActivityTanamanSayaFormBinding
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

/**
 * Satu form untuk TAMBAH (POST) dan EDIT (PATCH) data tanaman_saya.
 * - Dibuka tanpa extra  -> mode tambah, tombol "Simpan"
 * - Dibuka dengan extra -> mode edit,   tombol "Update"
 */
class TanamanSayaFormActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_TANAMAN = "extra_tanaman"
    }

    private lateinit var binding: ActivityTanamanSayaFormBinding
    private var tanamanLama: TanamanSaya? = null

    private val daftarJenis = listOf("Tanaman Hias", "Sayur", "Buah", "Tanaman Obat", "Lainnya")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityTanamanSayaFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.spJenis.adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_dropdown_item, daftarJenis
        )

        tanamanLama = IntentCompat.getSerializableExtra(intent, EXTRA_TANAMAN, TanamanSaya::class.java)

        val lama = tanamanLama
        if (lama == null) {
            supportActionBar?.title = "Tambah Tanaman"
            binding.btnSimpan.text = "Simpan"
            binding.etTanggal.setText(formatTanggal(Calendar.getInstance()))
        } else {
            supportActionBar?.title = "Edit Tanaman"
            binding.btnSimpan.text = "Update"
            binding.etNama.setText(lama.namaTanaman)
            binding.etLokasi.setText(lama.lokasi)
            binding.etTanggal.setText(lama.tanggalTanam)
            binding.etCatatan.setText(lama.catatan)
            val index = daftarJenis.indexOf(lama.jenis)
            binding.spJenis.setSelection(if (index >= 0) index else daftarJenis.lastIndex)
        }

        binding.etTanggal.setOnClickListener { pilihTanggal() }
        binding.btnSimpan.setOnClickListener { simpan() }
    }

    private fun pilihTanggal() {
        val cal = Calendar.getInstance()
        // Kalau sudah ada tanggal (format yyyy-MM-dd), jadikan posisi awal kalender
        binding.etTanggal.text?.toString()?.split("-")?.takeIf { it.size == 3 }?.let {
            cal.set(it[0].toInt(), it[1].toInt() - 1, it[2].toInt())
        }
        DatePickerDialog(
            this,
            { _, year, month, day ->
                val dipilih = Calendar.getInstance().apply { set(year, month, day) }
                binding.etTanggal.setText(formatTanggal(dipilih))
            },
            cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    /** Format tanggal yang dimengerti PostgreSQL (tipe date): yyyy-MM-dd */
    private fun formatTanggal(cal: Calendar): String = String.format(
        Locale.US, "%04d-%02d-%02d",
        cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH)
    )

    private fun simpan() {
        val nama = binding.etNama.text.toString().trim()
        val tanggal = binding.etTanggal.text.toString().trim()

        if (nama.isEmpty()) {
            binding.etNama.error = "Nama tanaman wajib diisi"
            return
        }
        if (tanggal.isEmpty()) {
            Toast.makeText(this, "Pilih tanggal tanam dulu", Toast.LENGTH_SHORT).show()
            return
        }

        // id & created_at sengaja null -> tidak ikut dikirim, diisi otomatis oleh database
        val data = TanamanSaya(
            namaTanaman = nama,
            jenis = binding.spJenis.selectedItem.toString(),
            lokasi = binding.etLokasi.text.toString().trim(),
            tanggalTanam = tanggal,
            catatan = binding.etCatatan.text.toString().trim()
        )

        setLoading(true)
        lifecycleScope.launch {
            try {
                val lama = tanamanLama
                val response = if (lama == null) {
                    // POST /rest/v1/tanaman_saya
                    RetrofitClient.apiService.tambahTanaman(RetrofitClient.API_KEY, data)
                } else {
                    // PATCH /rest/v1/tanaman_saya?id=eq.{id}
                    RetrofitClient.apiService.updateTanaman(RetrofitClient.API_KEY, "eq.${lama.id}", data)
                }

                if (response.isSuccessful) {
                    val pesan = if (lama == null) "Tanaman berhasil ditambahkan" else "Tanaman berhasil diupdate"
                    Toast.makeText(this@TanamanSayaFormActivity, pesan, Toast.LENGTH_SHORT).show()
                    finish() // kembali ke list -> onResume() list akan memuat ulang data
                } else {
                    Toast.makeText(
                        this@TanamanSayaFormActivity,
                        "Gagal menyimpan (${response.code()}): ${response.errorBody()?.string()}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Toast.makeText(
                    this@TanamanSayaFormActivity,
                    "Gagal terhubung ke server: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                setLoading(false)
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        binding.btnSimpan.isEnabled = !loading
    }
}
