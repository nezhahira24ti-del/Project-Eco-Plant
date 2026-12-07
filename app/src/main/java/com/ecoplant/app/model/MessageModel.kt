package com.ecoplant.app.model

import java.io.Serializable

data class MessageModel(
    val senderName: String,
    val messageText: String,
    val avatarUrl: String,
    val latinName: String = "",
    val category: String = "Tanaman Hias",
    val benefits: String = "• Menyaring polutan udara\n• Memproduksi oksigen bersih\n• Memperindah ruangan",
    val careTips: String = "• Siram 1-2 kali seminggu\n• Pencahayaan cukup (indirect sunlight)\n• Gunakan media tanam bernutrisi"
) : Serializable
