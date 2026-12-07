package com.ecoplant.app

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.ecoplant.app.databinding.ActivityMainBinding
import com.ecoplant.app.fragment.BerandaFragment
import com.ecoplant.app.fragment.FavoritFragment
import com.ecoplant.app.fragment.ProfilFragment
import com.ecoplant.app.fragment.TanamanFragment
import com.ecoplant.app.kebun.KebunFragment

class DashboardActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "EcoPlant"

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        if (savedInstanceState == null) {
            replaceFragment(BerandaFragment())
        }

        binding.bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.home -> {
                    replaceFragment(BerandaFragment())
                    true
                }
                R.id.message -> {
                    replaceFragment(TanamanFragment())
                    true
                }
                R.id.kebun -> {
                    replaceFragment(KebunFragment())
                    true
                }
                R.id.favorit -> {
                    replaceFragment(FavoritFragment())
                    true
                }
                R.id.more -> {
                    replaceFragment(ProfilFragment())
                    true
                }
                else -> false
            }
        }
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(binding.fragmentContainer.id, fragment)
            .commit()
    }
}
