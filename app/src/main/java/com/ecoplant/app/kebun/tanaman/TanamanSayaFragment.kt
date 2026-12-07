package com.ecoplant.app.kebun.tanaman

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
import com.ecoplant.app.data.model.TanamanSaya
import com.ecoplant.app.databinding.FragmentTanamanSayaBinding
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/** Tab "Tanaman Saya": menampilkan isi tabel mobile.tanaman_saya (GET) + hapus (DELETE). */
class TanamanSayaFragment : Fragment() {
    private var _binding: FragmentTanamanSayaBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: TanamanSayaAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTanamanSayaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = TanamanSayaAdapter(
            onEdit = { tanaman ->
                // Buka form dalam mode EDIT (bawa data lama)
                val intent = Intent(requireContext(), TanamanSayaFormActivity::class.java)
                intent.putExtra(TanamanSayaFormActivity.EXTRA_TANAMAN, tanaman)
                startActivity(intent)
            },
            onHapus = { tanaman -> konfirmasiHapus(tanaman) }
        )
        binding.rvTanamanSaya.layoutManager = LinearLayoutManager(requireContext())
        binding.rvTanamanSaya.adapter = adapter

        binding.fabTambah.setOnClickListener {
            // Buka form dalam mode TAMBAH (tanpa data)
            startActivity(Intent(requireContext(), TanamanSayaFormActivity::class.java))
        }
    }

    // Dipanggil saat tab tampil & saat kembali dari form -> list otomatis ter-refresh
    override fun onResume() {
        super.onResume()
        loadData()
    }

    /** GET /rest/v1/tanaman_saya?select=*&order=id.desc */
    private fun loadData() {
        binding.progressBar.visibility = View.VISIBLE
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val data = RetrofitClient.apiService.getTanaman(RetrofitClient.API_KEY)
                adapter.setData(data)
                binding.tvKosong.visibility = if (data.isEmpty()) View.VISIBLE else View.GONE
            } catch (e: CancellationException) {
                throw e // fragment ditutup saat loading, bukan error
            } catch (e: Exception) {
                binding.tvKosong.visibility = View.VISIBLE
                Toast.makeText(requireContext(), "Gagal memuat data: ${e.message}", Toast.LENGTH_LONG).show()
            } finally {
                _binding?.progressBar?.visibility = View.GONE
            }
        }
    }

    private fun konfirmasiHapus(tanaman: TanamanSaya) {
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus Tanaman")
            .setMessage(
                "Yakin mau menghapus \"${tanaman.namaTanaman}\"?\n" +
                        "Semua jadwal perawatan tanaman ini juga ikut terhapus."
            )
            .setPositiveButton("Hapus") { _, _ -> hapusData(tanaman) }
            .setNegativeButton("Batal", null)
            .show()
    }

    /** DELETE /rest/v1/tanaman_saya?id=eq.{id} */
    private fun hapusData(tanaman: TanamanSaya) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.hapusTanaman(
                    RetrofitClient.API_KEY,
                    "eq.${tanaman.id}"
                )
                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "Tanaman dihapus", Toast.LENGTH_SHORT).show()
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
