package com.ecoplant.app.fragment

import android.content.Context.MODE_PRIVATE
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.ecoplant.app.DetailTanamanActivity
import com.ecoplant.app.LoginEcoPlantActivity
import com.ecoplant.app.R
import com.ecoplant.app.databinding.FragmentHomeBinding
import com.ecoplant.app.education.EdukasiLingkunganActivity
import com.ecoplant.app.tips.PerawatanTanamanActivity
import com.google.android.material.snackbar.Snackbar

class BerandaFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val sharedPref = requireContext().getSharedPreferences("EcoPlantPrefs", MODE_PRIVATE)

        val monsteraUrl = "https://images.unsplash.com/photo-1614594975525-e45190c55d0b?auto=format&fit=crop&w=600&q=80"

        Glide.with(this)
            .load(monsteraUrl)
            .placeholder(R.drawable.ic_leaf_logo)
            .error(R.drawable.ic_leaf_logo)
            .into(binding.imgPopularPlant)

        // Grid Items Click Listeners
        binding.cardGridHias.setOnClickListener {
            Snackbar.make(view, "Kategori Grid: Tanaman Hias", Snackbar.LENGTH_SHORT).show()
        }
        binding.cardGridObat.setOnClickListener {
            Snackbar.make(view, "Kategori Grid: Tanaman Obat", Snackbar.LENGTH_SHORT).show()
        }
        binding.cardGridBuah.setOnClickListener {
            Snackbar.make(view, "Kategori Grid: Tanaman Buah", Snackbar.LENGTH_SHORT).show()
        }
        binding.cardGridPangan.setOnClickListener {
            Snackbar.make(view, "Kategori Grid: Tanaman Pangan", Snackbar.LENGTH_SHORT).show()
        }

        binding.btnDetailHome.setOnClickListener {
            val intent = Intent(requireContext(), DetailTanamanActivity::class.java).apply {
                putExtra("EXTRA_PLANT_NAME", "Monstera Deliciosa")
                putExtra("EXTRA_PLANT_DESCRIPTION", "Tanaman hias tropis ikonik bernilai estetika tinggi dengan daun berlubang unik.")
                putExtra("EXTRA_PLANT_CATEGORY", "Tanaman Hias")
                putExtra("EXTRA_PLANT_LATIN", "Monstera deliciosa")
                putExtra("EXTRA_PLANT_IMAGE_URL", monsteraUrl)
                putExtra("EXTRA_PLANT_BENEFITS", "• Meningkatkan keindahan dekorasi interior rumah\n• Menjaga kelembapan udara ruangan\n• Menyaring partikel debu halus")
                putExtra("EXTRA_PLANT_CARE", "• Sinar matahari tidak langsung (bright indirect light)\n• Siram teratur 1 kali seminggu\n• Beri tiang penyangga tancap")
            }
            startActivity(intent)
        }

        binding.tvLihatSemua.setOnClickListener {
            Snackbar.make(view, "Menampilkan semua daftar tanaman EcoPlant", Snackbar.LENGTH_SHORT).show()
        }

        binding.btnLogout.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Logout")
                .setMessage("Apakah Anda yakin ingin keluar dari EcoPlant?")
                .setPositiveButton("Ya") { dialog, _ ->
                    val editor = sharedPref.edit()
                    editor.putBoolean("isLogin", false)
                    editor.putBoolean("isTutorialDone", false)
                    editor.apply()
                    dialog.dismiss()
                    startActivity(Intent(requireContext(), LoginEcoPlantActivity::class.java))
                    requireActivity().finish()
                }
                .setNegativeButton("Batal") { dialog, _ -> dialog.dismiss() }
                .show()
        }

        binding.button.setOnClickListener {
            Snackbar.make(view, "Membuka Edukasi Lingkungan EcoPlant", Snackbar.LENGTH_SHORT).show()
            startActivity(Intent(requireContext(), EdukasiLingkunganActivity::class.java))
        }

        binding.btnPert6.setOnClickListener {
            Snackbar.make(view, "Membuka Tips & Perawatan Tanaman EcoPlant", Snackbar.LENGTH_SHORT).show()
            startActivity(Intent(requireContext(), PerawatanTanamanActivity::class.java))
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
