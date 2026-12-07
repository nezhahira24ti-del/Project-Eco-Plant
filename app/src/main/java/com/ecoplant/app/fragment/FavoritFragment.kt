package com.ecoplant.app.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.ecoplant.app.adapter.PlantCatalogAdapter
import com.ecoplant.app.database.EcoPlantDatabase
import com.ecoplant.app.database.PlantEntity
import com.ecoplant.app.databinding.FragmentFavoriteBinding
import kotlinx.coroutines.launch

class FavoritFragment : Fragment() {
    private var _binding: FragmentFavoriteBinding? = null
    private val binding get() = _binding!!
    private val favoritePlants = mutableListOf<PlantEntity>()
    private lateinit var favoriteAdapter: PlantCatalogAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFavoriteBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rvFavorites.layoutManager = LinearLayoutManager(requireContext())
        favoriteAdapter = PlantCatalogAdapter(requireContext(), favoritePlants) { plant ->
            deleteFavorite(plant)
        }
        binding.rvFavorites.adapter = favoriteAdapter
    }

    override fun onResume() {
        super.onResume()
        loadFavorites()
    }

    private fun loadFavorites() {
        viewLifecycleOwner.lifecycleScope.launch {
            val plants = EcoPlantDatabase.getDatabase(requireContext())
                .plantDao()
                .getAllFavorites()
            favoritePlants.clear()
            favoritePlants.addAll(plants)
            favoriteAdapter.notifyDataSetChanged()
        }
    }

    private fun deleteFavorite(plant: PlantEntity) {
        viewLifecycleOwner.lifecycleScope.launch {
            EcoPlantDatabase.getDatabase(requireContext())
                .plantDao()
                .deleteFavorite(plant)
            loadFavorites()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
