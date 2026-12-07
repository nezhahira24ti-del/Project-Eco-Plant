package com.ecoplant.app.kebun

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.ecoplant.app.databinding.FragmentKebunBinding
import com.google.android.material.tabs.TabLayoutMediator

/**
 * Menu "Kebunku" di Bottom Navigation.
 * Berisi 2 tab: Tanaman Saya & Jadwal Perawatan (dua tabel di Supabase).
 */
class KebunFragment : Fragment() {
    private var _binding: FragmentKebunBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentKebunBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.viewPagerKebun.adapter = KebunPagerAdapter(this)

        TabLayoutMediator(binding.tabLayoutKebun, binding.viewPagerKebun) { tab, position ->
            tab.text = when (position) {
                0 -> "Tanaman Saya"
                else -> "Jadwal Perawatan"
            }
        }.attach()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
