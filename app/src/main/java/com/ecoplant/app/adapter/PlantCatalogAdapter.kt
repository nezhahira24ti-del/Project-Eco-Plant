package com.ecoplant.app.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.ecoplant.app.DetailTanamanActivity
import com.ecoplant.app.R
import com.ecoplant.app.database.PlantEntity
import com.ecoplant.app.databinding.ItemFavoritePlantBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class PlantCatalogAdapter(
    private val context: Context,
    private val plants: MutableList<PlantEntity>,
    private val onDelete: (PlantEntity) -> Unit
) : RecyclerView.Adapter<PlantCatalogAdapter.PlantViewHolder>() {

    class PlantViewHolder(val binding: ItemFavoritePlantBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PlantViewHolder {
        val binding = ItemFavoritePlantBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PlantViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PlantViewHolder, position: Int) {
        val data = plants[position]
        val binding = holder.binding
        Glide.with(context)
            .load(data.imageUrl)
            .placeholder(R.drawable.ic_leaf_logo)
            .error(R.drawable.ic_leaf_logo)
            .into(binding.avatarImg)

        binding.textSender.text = data.name
        binding.textMessage.text = data.description

        binding.root.setOnClickListener {
            val intent = Intent(context, DetailTanamanActivity::class.java).apply {
                putExtra("EXTRA_PLANT_NAME", data.name)
                putExtra("EXTRA_PLANT_DESCRIPTION", data.description)
                putExtra("EXTRA_PLANT_CATEGORY", data.category)
                putExtra("EXTRA_PLANT_LATIN", data.latinName)
                putExtra("EXTRA_PLANT_IMAGE_URL", data.imageUrl)
                putExtra("EXTRA_PLANT_BENEFITS", data.benefits)
                putExtra("EXTRA_PLANT_CARE", data.careTips)
            }
            context.startActivity(intent)
        }

        binding.btnDelete.setOnClickListener {
            MaterialAlertDialogBuilder(context)
                .setTitle("Hapus Tanaman")
                .setMessage("Apakah Anda yakin ingin menghapus ${data.name} dari Tanaman Favorit?")
                .setPositiveButton("Ya") { _, _ -> onDelete(data) }
                .setNegativeButton("Batal", null)
                .show()
        }
    }

    override fun getItemCount(): Int = plants.size
}
