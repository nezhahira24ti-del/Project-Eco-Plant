package com.ecoplant.app.kebun

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.ecoplant.app.kebun.jadwal.JadwalFragment
import com.ecoplant.app.kebun.tanaman.TanamanSayaFragment

class KebunPagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {

    override fun getItemCount(): Int = 2

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> TanamanSayaFragment()
            else -> JadwalFragment()
        }
    }
}
