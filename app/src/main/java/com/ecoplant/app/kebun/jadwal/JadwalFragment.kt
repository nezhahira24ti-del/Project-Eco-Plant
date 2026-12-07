package com.ecoplant.app.kebun.jadwal

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.ecoplant.app.data.api.RetrofitClient
import com.ecoplant.app.data.model.JadwalPerawatan
import com.ecoplant.app.databinding.FragmentJadwalBinding
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/** Tab "Jadwal Perawatan": menampilkan isi tabel mobile.jadwal_perawatan (GET) + hapus (DELETE). */
class JadwalFragment : Fragment() {
    private var _binding: FragmentJadwalBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: JadwalAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentJadwalBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = JadwalAdapter(
            onEdit = { jadwal ->
                val intent = Intent(requireContext(), JadwalFormActivity::class.java)
                intent.putExtra(JadwalFormActivity.EXTRA_JADWAL, jadwal)
                startActivity(intent)
            },
            onHapus = { jadwal -> konfirmasiHapus(jadwal) }
        )
        binding.rvJadwal.layoutManager = LinearLayoutManager(requireContext())
        binding.rvJadwal.adapter = adapter

        binding.fabTambah.setOnClickListener {
            startActivity(Intent(requireContext(), JadwalFormActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }

    /** GET /rest/v1/jadwal_perawatan?select=*,tanaman_saya(nama_tanaman)&order=id.desc */
    private fun loadData() {
        binding.progressBar.visibility = View.VISIBLE
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val data = RetrofitClient.apiService.getJadwal(RetrofitClient.API_KEY)
                adapter.setData(data)
                binding.tvKosong.visibility = if (data.isEmpty()) View.VISIBLE else View.GONE
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                binding.tvKosong.visibility = View.VISIBLE
                Toast.makeText(requireContext(), "Gagal memuat data: ${e.message}", Toast.LENGTH_LONG).show()
            } finally {
                _binding?.progressBar?.visibility = View.GONE
            }
        }
    }

    private fun konfirmasiHapus(jadwal: JadwalPerawatan) {
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus Jadwal")
            .setMessage(
                "Yakin mau menghapus jadwal \"${jadwal.jenisPerawatan}\" " +
                        "untuk ${jadwal.tanaman?.namaTanaman ?: "tanaman ini"}?"
            )
            .setPositiveButton("Hapus") { _, _ -> hapusData(jadwal) }
            .setNegativeButton("Batal", null)
            .show()
    }

    /** DELETE /rest/v1/jadwal_perawatan?id=eq.{id} */
    private fun hapusData(jadwal: JadwalPerawatan) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.hapusJadwal(
                    RetrofitClient.API_KEY,
                    "eq.${jadwal.id}"
                )
                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "Jadwal dihapus", Toast.LENGTH_SHORT).show()
                    loadData()
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Gagal menghapus (${response.code()}): ${response.errorBody()?.string()}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Gagal menghapus: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
