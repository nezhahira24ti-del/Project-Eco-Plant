package com.ecoplant.app.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.ecoplant.app.adapter.TanamanTabPagerAdapter
import com.ecoplant.app.databinding.FragmentMessageBinding
import com.google.android.material.tabs.TabLayoutMediator

class TanamanFragment : Fragment() {
    private var _binding: FragmentMessageBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMessageBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val pagerAdapter = TanamanTabPagerAdapter(this)
        binding.viewPagerTanaman.adapter = pagerAdapter

        TabLayoutMediator(binding.tabLayoutTanaman, binding.viewPagerTanaman) { tab, position ->
            when (position) {
                0 -> tab.text = "Daftar Tanaman"
                1 -> tab.text = "Manfaat Tanaman"
            }
        }.attach()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
