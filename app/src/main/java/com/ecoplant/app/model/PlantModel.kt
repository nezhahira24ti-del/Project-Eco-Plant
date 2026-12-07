package com.ecoplant.app.model

import java.io.Serializable
import com.ecoplant.app.R

data class PlantModel(
    val name: String,
    val description: String,
    val imageUrl: String = "",
    val imageRes: Int = R.drawable.ic_leaf_logo,
    val latinName: String = "",
    val category: String = "Tanaman Hias",
    val benefits: String = "• Menyaring polutan udara\n• Memproduksi oksigen bersih\n• Memperindah ruangan",
    val careTips: String = "• Siram 1-2 kali seminggu\n• Pencahayaan cukup (indirect sunlight)\n• Gunakan media tanam bernutrisi"
) : Serializable
