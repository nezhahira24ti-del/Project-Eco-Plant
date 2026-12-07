package com.ecoplant.app.education

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.viewpager2.widget.ViewPager2
import com.ecoplant.app.LoginEcoPlantActivity
import com.ecoplant.app.databinding.ActivityTutorialBinding

class TutorialActivity : AppCompatActivity() {
    private lateinit var binding: ActivityTutorialBinding
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityTutorialBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sharedPreferences = getSharedPreferences("EcoPlantPrefs", MODE_PRIVATE)

        val adapter = TutorialPagerAdapter(this)
        binding.viewPagerTutorial.adapter = adapter
        binding.dotIndicator.attachTo(binding.viewPagerTutorial)

        binding.viewPagerTutorial.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                if (position == adapter.itemCount - 1) {
                    binding.btnNext.text = "Mulai"
                } else {
                    binding.btnNext.text = "Next"
                }
            }
        })

        binding.btnNext.setOnClickListener {
            val currentItem = binding.viewPagerTutorial.currentItem
            if (currentItem < adapter.itemCount - 1) {
                binding.viewPagerTutorial.currentItem = currentItem + 1
            } else {
                finishTutorialAndNavigate()
            }
        }

        binding.btnSkip.setOnClickListener {
            finishTutorialAndNavigate()
        }

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun finishTutorialAndNavigate() {
        val editor = sharedPreferences.edit()
        editor.putBoolean("isTutorialDone", true)
        editor.apply()

        val intent = Intent(this, LoginEcoPlantActivity::class.java)
        startActivity(intent)
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        finish()
    }
}
