package com.ecoplant.app.fragment

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.ecoplant.app.R
import com.ecoplant.app.adapter.PlantRecyclerAdapter
import com.ecoplant.app.databinding.FragmentDaftarTanamanTabBinding
import com.ecoplant.app.model.PlantModel

class DaftarTanamanTabFragment : Fragment() {
    private var _binding: FragmentDaftarTanamanTabBinding? = null
    private val binding get() = _binding!!

    private lateinit var fullPlantList: List<PlantModel>
    private var selectedCategory: String = "Semua"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDaftarTanamanTabBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        fullPlantList = listOf(
            PlantModel(
                name = "Lidah Mertua (Sansevieria)",
                description = "Pembersih udara alami paling tangguh menyaring racun benzena & formaldehida.",
                imageUrl = "https://images.unsplash.com/photo-1598880940371-c756e015fea1?auto=format&fit=crop&w=600&q=80",
                latinName = "Dracaena trifasciata",
                category = "Tanaman Hias",
                benefits = "• Menyaring polutan racun udara di malam hari\n• Memproduksi oksigen murni di dalam ruangan\n• Sangat mudah dirawat dan tahan kondisi ekstrem",
                careTips = "• Cahaya sedang hingga minim (indoor)\n• Siram bila tanah benar-benar kering\n• Hindari penyiraman berlebihan"
            ),
            PlantModel(
                name = "Monstera Deliciosa",
                description = "Tanaman hias tropis ikonik bernilai estetika tinggi dengan daun berlubang unik.",
                imageUrl = "https://images.unsplash.com/photo-1614594975525-e45190c55d0b?auto=format&fit=crop&w=600&q=80",
                latinName = "Monstera deliciosa",
                category = "Tanaman Hias",
                benefits = "• Meningkatkan keindahan dekorasi interior rumah\n• Menjaga kelembapan udara ruangan\n• Menyaring partikel debu halus",
                careTips = "• Sinar matahari tidak langsung (bright indirect light)\n• Siram teratur 1 kali seminggu\n• Beri tiang penyangga tancap"
            ),
            PlantModel(
                name = "Lidah Buaya (Aloe Vera)",
                description = "Gel alami kaya vitamin untuk kulit, penyembuhan luka bakar, dan nutrisi rambut.",
                imageUrl = "https://images.unsplash.com/photo-1596547609652-9cf5d8d76921?auto=format&fit=crop&w=600&q=80",
                latinName = "Aloe barbadensis miller",
                category = "Tanaman Obat",
                benefits = "• Meredakan iritasi kulit dan luka bakar ringan\n• Menutrisi dan melembapkan rambut secara alami\n• Mengandung senyawa antioksidan tinggi",
                careTips = "• Butuh paparan sinar matahari hangat\n• Siram 1-2 minggu sekali (sangat hemat air)\n• Gunakan pot dengan drainase baik"
            ),
            PlantModel(
                name = "Sirih Gading (Epipremnum)",
                description = "Tanaman rambat hias gantung pemurni toksin karbondioksida dan racun ruangan.",
                imageUrl = "https://images.unsplash.com/photo-1620127252536-03bdfcf6d5c3?auto=format&fit=crop&w=600&q=80",
                latinName = "Epipremnum aureum",
                category = "Tanaman Hias",
                benefits = "• Menyerap polutan kimia sintetis ruangan\n• Tumbuh cepat dengan media air atau tanah\n• Hiasan gantung fleksibel indoor",
                careTips = "• Pencahayaan teduh hingga terang\n• Siram saat permukaan tanah mengering\n• Pemangkasan berkala daun tua"
            ),
            PlantModel(
                name = "Aglaonema (Sri Rezeki)",
                description = "Tanaman hias corak daun merah eksotis pembawa kesegaran ruangan.",
                imageUrl = "https://images.unsplash.com/photo-1600411833196-7c1f6b1a8b90?auto=format&fit=crop&w=600&q=80",
                latinName = "Aglaonema commutatum",
                category = "Tanaman Hias",
                benefits = "• Menyaring polutan racun udara ruangan\n• Tahan di ruangan ber-AC\n• Corak daun hias bernilai tinggi",
                careTips = "• Sinar matahari teduh berangin\n• Siram 2-3 hari sekali\n• Beri pemupukan rutin"
            ),
            PlantModel(
                name = "Kunyit (Curcuma longa)",
                description = "Tanaman rimpang obat herbal dengan senyawa kurkumin murni pembunuh antiinflamasi.",
                imageUrl = "https://images.unsplash.com/photo-1615485290382-441e4d049cb5?auto=format&fit=crop&w=600&q=80",
                latinName = "Curcuma longa",
                category = "Tanaman Obat",
                benefits = "• Antiinflamasi alami pembunuh bakteri\n• Meningkatkan imunitas tubuh\n• Bumbu dapur dan pewarna herbal alami",
                careTips = "• Tanah gembur kaya humus\n• Tempatkan di tempat teduh hangat\n• Siram berkala saat media tanam kering"
            ),
            PlantModel(
                name = "Cabai Rawit",
                description = "Tanaman pangan rumah tangga pedas kaya akan Vitamin C dan Kapsaisin.",
                imageUrl = "https://images.unsplash.com/photo-1565557623262-b51c2513a641?auto=format&fit=crop&w=600&q=80",
                latinName = "Capsicum frutescens",
                category = "Tanaman Pangan",
                benefits = "• Sumber vitamin C dan antioksidan tinggi\n• Membantu kelancaran metabolisme tubuh\n• Pangan mandiri di pekarangan rumah",
                careTips = "• Sinar matahari penuh (full sun 6-8 jam)\n• Siram 1 kali sehari di pagi/sore hari\n• Beri pupuk organik secara teratur"
            ),
            PlantModel(
                name = "Kemangi Aromatik",
                description = "Daun aromatik penghasil minyak atsiri penyegar masakan & lalapan.",
                imageUrl = "https://images.unsplash.com/photo-1618160702438-9b02ab6515c9?auto=format&fit=crop&w=600&q=80",
                latinName = "Ocimum basilicum",
                category = "Tanaman Pangan",
                benefits = "• Meredakan stres dengan aroma relaksasi\n• Mengandung senyawa antibakteri murni\n• Bahan pelengkap kuliner segar",
                careTips = "• Sinar matahari cukup\n• Jaga kelembapan tanah sedang\n• Petik pucuk daun untuk merangsang rimbun"
            ),
            PlantModel(
                name = "Kaktus Sukulen",
                description = "Tanaman gurun penyimpan air cadangan untuk dekorasi meja kerja.",
                imageUrl = "https://images.unsplash.com/photo-1459411552884-841db9b3cc2a?auto=format&fit=crop&w=600&q=80",
                latinName = "Echeveria elegans",
                category = "Tanaman Hias",
                benefits = "• Sangat hemat air dan tidak merepotkan\n• Memberi kesegaran alami di meja kerja\n• Tahan panas dan iklim kering",
                careTips = "• Tempatkan dekat jendela bersinar terang\n• Siram secukupnya 1-2 minggu sekali\n• Gunakan media tanam pasir berpori"
            ),
            PlantModel(
                name = "Anggrek Bulan",
                description = "Puspa pesona bunga hias tropis kebanggaan keanekaragaman hayati Indonesia.",
                imageUrl = "https://images.unsplash.com/photo-1525310072745-f49212b5ac6d?auto=format&fit=crop&w=600&q=80",
                latinName = "Phalaenopsis amabilis",
                category = "Tanaman Hias",
                benefits = "• Memperindah ruangan dengan bunga memikat\n• Meningkatkan suasana keasrian rumah\n• Puspa Pesona kebanggaan Indonesia",
                careTips = "• Siram semprot halus pada akar/pohon\n• Tempatkan di area teduh berangin\n• Gunakan media pakis/arang kayu"
            ),
            PlantModel(
                name = "Mangga Harum Manis",
                description = "Tanaman buah pekarangan kaya vitamin A & C dengan rasa manis khas.",
                imageUrl = "https://images.unsplash.com/photo-1553279768-865429fa0078?auto=format&fit=crop&w=600&q=80",
                latinName = "Mangifera indica",
                category = "Tanaman Buah",
                benefits = "• Kaya serat dan nutrisi vitamin A & C\n• Pohon peneduh alami di halaman rumah\n• Menghasilkan buah segar keluarga",
                careTips = "• Sinar matahari penuh (full sun)\n• Pemangkasan cabang kering secara berkala\n• Penyiraman teratur pada musim kemarau"
            )
        )

        // Setup 2 Column GridLayoutManager for RecyclerView
        binding.rvPlantGrid.layoutManager = GridLayoutManager(requireContext(), 2)
        updateRecyclerView(fullPlantList)

        // Setup Material ChipGroup Filter Listener
        binding.chipGroupCategoryTab.setOnCheckedStateChangeListener { _, checkedIds ->
            selectedCategory = if (checkedIds.contains(R.id.chipHias)) {
                "Tanaman Hias"
            } else if (checkedIds.contains(R.id.chipObat)) {
                "Tanaman Obat"
            } else if (checkedIds.contains(R.id.chipBuah)) {
                "Tanaman Buah"
            } else if (checkedIds.contains(R.id.chipPangan)) {
                "Tanaman Pangan"
            } else {
                "Semua"
            }
            filterPlantList()
        }

        // Setup Search Text Listener
        binding.edtSearchTab.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterPlantList()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun filterPlantList() {
        val query = binding.edtSearchTab.text.toString().trim().lowercase()

        val filtered = fullPlantList.filter { plant ->
            val matchesCategory = (selectedCategory == "Semua" || plant.category.equals(selectedCategory, ignoreCase = true))
            val matchesQuery = (query.isEmpty() || plant.name.lowercase().contains(query) || plant.description.lowercase().contains(query))
            matchesCategory && matchesQuery
        }

        updateRecyclerView(filtered)
    }

    private fun updateRecyclerView(list: List<PlantModel>) {
        val adapter = PlantRecyclerAdapter(requireContext(), list)
        binding.rvPlantGrid.adapter = adapter
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
