package com.ecoplant.app.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.ecoplant.app.DetailTanamanActivity
import com.ecoplant.app.R
import com.ecoplant.app.databinding.ItemPlantGridBinding
import com.ecoplant.app.model.PlantModel

class PlantRecyclerAdapter(
    private val context: Context,
    private val plantList: List<PlantModel>
) : RecyclerView.Adapter<PlantRecyclerAdapter.PlantViewHolder>() {

    inner class PlantViewHolder(val binding: ItemPlantGridBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PlantViewHolder {
        val binding = ItemPlantGridBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PlantViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PlantViewHolder, position: Int) {
        val plant = plantList[position]
        val binding = holder.binding

        binding.tvPlantGridName.text = plant.name
        binding.tvPlantGridCategory.text = plant.category
        binding.tvPlantGridDesc.text = plant.description

        Glide.with(context)
            .load(plant.imageUrl)
            .placeholder(R.drawable.ic_leaf_logo)
            .error(R.drawable.ic_leaf_logo)
            .into(binding.imgPlantGrid)

        binding.root.setOnClickListener {
            // Requirement: Toast showing plant name when clicked
            Toast.makeText(context, "Tanaman dipilih: ${plant.name}", Toast.LENGTH_SHORT).show()

            // Navigate to Detail Activity
            val intent = Intent(context, DetailTanamanActivity::class.java).apply {
                putExtra("EXTRA_PLANT_NAME", plant.name)
                putExtra("EXTRA_PLANT_DESCRIPTION", plant.description)
                putExtra("EXTRA_PLANT_CATEGORY", plant.category)
                putExtra("EXTRA_PLANT_LATIN", plant.latinName)
                putExtra("EXTRA_PLANT_IMAGE_URL", plant.imageUrl)
                putExtra("EXTRA_PLANT_BENEFITS", plant.benefits)
                putExtra("EXTRA_PLANT_CARE", plant.careTips)
            }
            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = plantList.size
}
