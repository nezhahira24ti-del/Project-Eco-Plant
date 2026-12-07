package com.ecoplant.app.fragment

import android.content.Context.MODE_PRIVATE
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SimpleAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.ecoplant.app.databinding.FragmentMoreBinding
import com.ecoplant.app.education.TutorialActivity

class ProfilFragment : Fragment() {
    private var _binding: FragmentMoreBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMoreBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val sharedPref = requireContext().getSharedPreferences("EcoPlantPrefs", MODE_PRIVATE)
        val username = sharedPref.getString("username", "Pengguna EcoPlant")
        binding.tvUsernameProfile.text = username ?: "Pengguna EcoPlant"

        val dataList = ArrayList<HashMap<String, String>>()
        val titles = arrayOf("Panduan Tutorial EcoPlant (3 Fragment)", "Pentingnya Tanaman", "Manfaat Oksigen", "Penghijauan Perkotaan", "Daur Ulang Sampah", "Konservasi Air", "Edukasi Lingkungan EcoPlant")
        val descs = arrayOf(
            "Buka kembali 3 layar tutorial onboarding ViewPager2 aplikasi EcoPlant.",
            "Tanaman menjaga keseimbangan ekosistem dan iklim bumi.",
            "Setiap pohon menghasilkan pasokan oksigen bersih bagi kehidupan.",
            "Penghijauan efektif mereduksi polusi udara daerah perkotaan.",
            "Daur ulang mengurangi sampah plastik dan menjaga tanah.",
            "Konservasi air memastikan keberlanjutan sumber daya alam.",
            "Edukasi sejak dini menumbuhkan kepedulian terhadap kelestarian alam."
        )

        for (i in titles.indices) {
            val map = HashMap<String, String>()
            map["line1"] = titles[i]
            map["line2"] = descs[i]
            dataList.add(map)
        }

        val simpleAdapter = SimpleAdapter(
            requireContext(),
            dataList,
            android.R.layout.simple_list_item_2,
            arrayOf("line1", "line2"),
            intArrayOf(android.R.id.text1, android.R.id.text2)
        )

        binding.listViewMore.adapter = simpleAdapter
        binding.listViewMore.setOnItemClickListener { _, _, position, _ ->
            if (position == 0) {
                val intent = Intent(requireContext(), TutorialActivity::class.java)
                startActivity(intent)
            } else {
                Toast.makeText(requireContext(), titles[position], Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
