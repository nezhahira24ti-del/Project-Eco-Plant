package com.ecoplant.app

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.ecoplant.app.database.EcoPlantDatabase
import com.ecoplant.app.database.PlantEntity
import com.ecoplant.app.databinding.ActivityDetailBinding
import kotlinx.coroutines.launch
import android.widget.Toast

class DetailTanamanActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Detail Tanaman"
            setDisplayHomeAsUpEnabled(true)
        }
        binding.toolbar.setNavigationOnClickListener { finish() }

        val plantName = intent.getStringExtra("EXTRA_PLANT_NAME") ?: "Lidah Mertua"
        val plantDescription = intent.getStringExtra("EXTRA_PLANT_DESCRIPTION").orEmpty()
        val plantCategory = intent.getStringExtra("EXTRA_PLANT_CATEGORY") ?: "Tanaman Hias"
        val plantLatin = intent.getStringExtra("EXTRA_PLANT_LATIN") ?: "Dracaena trifasciata"
        val plantImageUrl = intent.getStringExtra("EXTRA_PLANT_IMAGE_URL")
        val plantBenefits = intent.getStringExtra("EXTRA_PLANT_BENEFITS")
            ?: "• Menyaring dan membersihkan udara\n• Menyerap polutan dalam ruangan\n• Mudah dirawat"
        val plantCare = intent.getStringExtra("EXTRA_PLANT_CARE")
            ?: "• Cahaya tidak langsung\n• Siram 1-2 kali seminggu\n• Media tanam tidak tergenang air"

        binding.tvDetailTitle.text = plantName
        binding.tvLatinName.text = plantLatin
        binding.tvBenefitsList.text = plantBenefits
        binding.tvCareList.text = plantCare

        val plantDao = EcoPlantDatabase.getDatabase(applicationContext).plantDao()
        lifecycleScope.launch {
            if (plantDao.isFavorite(plantName)) {
                binding.btnSimpanFavorit.text = "Sudah Disimpan"
            }
        }

        binding.btnSimpanFavorit.setOnClickListener {
            binding.btnSimpanFavorit.isEnabled = false
            lifecycleScope.launch {
                if (plantDao.isFavorite(plantName)) {
                    Toast.makeText(this@DetailTanamanActivity, "Tanaman sudah ada di Favorit", Toast.LENGTH_SHORT).show()
                } else {
                    plantDao.insertFavorite(
                        PlantEntity(
                            name = plantName,
                            description = plantDescription,
                            imageUrl = plantImageUrl.orEmpty(),
                            latinName = plantLatin,
                            category = plantCategory,
                            benefits = plantBenefits,
                            careTips = plantCare
                        )
                    )
                    binding.btnSimpanFavorit.text = "Sudah Disimpan"
                    Toast.makeText(this@DetailTanamanActivity, "Tanaman disimpan ke Favorit", Toast.LENGTH_SHORT).show()
                }
                binding.btnSimpanFavorit.isEnabled = true
            }
        }

        if (!plantImageUrl.isNullOrEmpty()) {
            Glide.with(this)
                .load(plantImageUrl)
                .placeholder(R.drawable.ic_leaf_logo)
                .error(R.drawable.ic_leaf_logo)
                .into(binding.imgDetail)
        }

        binding.btnKembali.setOnClickListener {
            finish()
        }

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}
