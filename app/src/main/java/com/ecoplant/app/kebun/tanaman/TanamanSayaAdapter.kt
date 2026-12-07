package com.ecoplant.app.kebun.tanaman

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ecoplant.app.data.model.TanamanSaya
import com.ecoplant.app.databinding.ItemTanamanSayaBinding

class TanamanSayaAdapter(
    private val onEdit: (TanamanSaya) -> Unit,
    private val onHapus: (TanamanSaya) -> Unit
) : RecyclerView.Adapter<TanamanSayaAdapter.ViewHolder>() {

    private val items = mutableListOf<TanamanSaya>()

    fun setData(data: List<TanamanSaya>) {
        items.clear()
        items.addAll(data)
        notifyDataSetChanged()
    }

    inner class ViewHolder(val binding: ItemTanamanSayaBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemTanamanSayaBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        with(holder.binding) {
            tvNama.text = item.namaTanaman.orEmpty()
            tvJenisLokasi.text = listOf(item.jenis, item.lokasi)
                .filter { !it.isNullOrBlank() }
                .joinToString(" • ")
            tvTanggal.text = "Ditanam: ${item.tanggalTanam ?: "-"}"

            tvCatatan.text = item.catatan.orEmpty()
            tvCatatan.visibility = if (item.catatan.isNullOrBlank()) View.GONE else View.VISIBLE

            btnEdit.setOnClickListener { onEdit(item) }
            btnHapus.setOnClickListener { onHapus(item) }
        }
    }

    override fun getItemCount(): Int = items.size
}
