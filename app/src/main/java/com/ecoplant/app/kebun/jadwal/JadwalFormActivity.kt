package com.ecoplant.app.kebun.jadwal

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
import com.ecoplant.app.data.model.JadwalPerawatan
import com.ecoplant.app.data.model.TanamanSaya
import com.ecoplant.app.databinding.ActivityJadwalFormBinding
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

/**
 * Satu form untuk TAMBAH (POST) dan EDIT (PATCH) data jadwal_perawatan.
 * Pilihan tanaman di Spinner diambil dari tabel tanaman_saya (GET),
 * lalu id-nya disimpan ke kolom tanaman_id (foreign key).
 */
class JadwalFormActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_JADWAL = "extra_jadwal"
    }

    private lateinit var binding: ActivityJadwalFormBinding
    private var jadwalLama: JadwalPerawatan? = null

    private var daftarTanaman: List<TanamanSaya> = emptyList()
    private val daftarJenisPerawatan = listOf("Siram", "Pupuk", "Pangkas", "Ganti Pot", "Semprot Hama")
    private val daftarStatus = listOf("Belum", "Selesai")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityJadwalFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.spJenisPerawatan.adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_dropdown_item, daftarJenisPerawatan
        )
        binding.spStatus.adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_dropdown_item, daftarStatus
        )

        jadwalLama = IntentCompat.getSerializableExtra(intent, EXTRA_JADWAL, JadwalPerawatan::class.java)

        val lama = jadwalLama
        if (lama == null) {
            supportActionBar?.title = "Tambah Jadwal"
            binding.btnSimpan.text = "Simpan"
            binding.etTanggal.setText(formatTanggal(Calendar.getInstance()))
        } else {
            supportActionBar?.title = "Edit Jadwal"
            binding.btnSimpan.text = "Update"
            binding.etTanggal.setText(lama.tanggal)
            binding.etKeterangan.setText(lama.keterangan)
            val idxJenis = daftarJenisPerawatan.indexOf(lama.jenisPerawatan)
            if (idxJenis >= 0) binding.spJenisPerawatan.setSelection(idxJenis)
            val idxStatus = daftarStatus.indexOf(lama.status)
            if (idxStatus >= 0) binding.spStatus.setSelection(idxStatus)
        }

        binding.etTanggal.setOnClickListener { pilihTanggal() }
        binding.btnSimpan.setOnClickListener { simpan() }

        loadTanaman()
    }

    /** Isi Spinner tanaman dari GET /rest/v1/tanaman_saya */
    private fun loadTanaman() {
        setLoading(true)
        lifecycleScope.launch {
            try {
                daftarTanaman = RetrofitClient.apiService.getTanaman(RetrofitClient.API_KEY)

                if (daftarTanaman.isEmpty()) {
                    Toast.makeText(
                        this@JadwalFormActivity,
                        "Belum ada tanaman. Tambahkan tanaman dulu di tab Tanaman Saya.",
                        Toast.LENGTH_LONG
                    ).show()
                    binding.btnSimpan.isEnabled = false
                    binding.progressBar.visibility = View.GONE
                    return@launch
                }

                binding.spTanaman.adapter = ArrayAdapter(
                    this@JadwalFormActivity,
                    android.R.layout.simple_spinner_dropdown_item,
                    daftarTanaman.map { it.namaTanaman.orEmpty() }
                )
                // Mode edit: pilih tanaman yang sesuai dengan tanaman_id lama
                jadwalLama?.let { lama ->
                    val idx = daftarTanaman.indexOfFirst { it.id == lama.tanamanId }
                    if (idx >= 0) binding.spTanaman.setSelection(idx)
                }
                setLoading(false)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Toast.makeText(
                    this@JadwalFormActivity,
                    "Gagal memuat daftar tanaman: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
                binding.progressBar.visibility = View.GONE
                binding.btnSimpan.isEnabled = false
            }
        }
    }

    private fun pilihTanggal() {
        val cal = Calendar.getInstance()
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
        val posisiTanaman = binding.spTanaman.selectedItemPosition
        if (posisiTanaman !in daftarTanaman.indices) {
            Toast.makeText(this, "Pilih tanaman dulu", Toast.LENGTH_SHORT).show()
            return
        }
        val tanggal = binding.etTanggal.text.toString().trim()
        if (tanggal.isEmpty()) {
            Toast.makeText(this, "Pilih tanggal dulu", Toast.LENGTH_SHORT).show()
            return
        }

        // Field tanaman (hasil JOIN) dibiarkan null supaya tidak ikut terkirim
        val data = JadwalPerawatan(
            tanamanId = daftarTanaman[posisiTanaman].id,
            jenisPerawatan = binding.spJenisPerawatan.selectedItem.toString(),
            tanggal = tanggal,
            status = binding.spStatus.selectedItem.toString(),
            keterangan = binding.etKeterangan.text.toString().trim()
        )

        setLoading(true)
        lifecycleScope.launch {
            try {
                val lama = jadwalLama
                val response = if (lama == null) {
                    // POST /rest/v1/jadwal_perawatan
                    RetrofitClient.apiService.tambahJadwal(RetrofitClient.API_KEY, data)
                } else {
                    // PATCH /rest/v1/jadwal_perawatan?id=eq.{id}
                    RetrofitClient.apiService.updateJadwal(RetrofitClient.API_KEY, "eq.${lama.id}", data)
                }

                if (response.isSuccessful) {
                    val pesan = if (lama == null) "Jadwal berhasil ditambahkan" else "Jadwal berhasil diupdate"
                    Toast.makeText(this@JadwalFormActivity, pesan, Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(
                        this@JadwalFormActivity,
                        "Gagal menyimpan (${response.code()}): ${response.errorBody()?.string()}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Toast.makeText(
                    this@JadwalFormActivity,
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
