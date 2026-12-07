package com.ecoplant.app.kebun.jadwal

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ecoplant.app.data.model.JadwalPerawatan
import com.ecoplant.app.databinding.ItemJadwalBinding

class JadwalAdapter(
    private val onEdit: (JadwalPerawatan) -> Unit,
    private val onHapus: (JadwalPerawatan) -> Unit
) : RecyclerView.Adapter<JadwalAdapter.ViewHolder>() {

    private val items = mutableListOf<JadwalPerawatan>()

    fun setData(data: List<JadwalPerawatan>) {
        items.clear()
        items.addAll(data)
        notifyDataSetChanged()
    }

    inner class ViewHolder(val binding: ItemJadwalBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemJadwalBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        with(holder.binding) {
            tvJenisPerawatan.text = item.jenisPerawatan.orEmpty()
            // Nama tanaman didapat dari relasi (JOIN) lewat foreign key tanaman_id
            tvNamaTanaman.text = "Tanaman: ${item.tanaman?.namaTanaman ?: "(id ${item.tanamanId})"}"
            tvTanggal.text = "Tanggal: ${item.tanggal ?: "-"}"

            tvKeterangan.text = item.keterangan.orEmpty()
            tvKeterangan.visibility = if (item.keterangan.isNullOrBlank()) View.GONE else View.VISIBLE

            val selesai = item.status.equals("Selesai", ignoreCase = true)
            tvStatus.text = item.status ?: "Belum"
            tvStatus.background = GradientDrawable().apply {
                cornerRadius = 40f
                setColor(Color.parseColor(if (selesai) "#4CAF50" else "#F57C00"))
            }

            btnEdit.setOnClickListener { onEdit(item) }
            btnHapus.setOnClickListener { onHapus(item) }
        }
    }

    override fun getItemCount(): Int = items.size
}
