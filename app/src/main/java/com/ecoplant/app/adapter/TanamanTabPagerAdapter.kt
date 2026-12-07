package com.ecoplant.app.adapter

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.ecoplant.app.fragment.DaftarTanamanTabFragment
import com.ecoplant.app.fragment.ManfaatTanamanTabFragment

class TanamanTabPagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {

    override fun getItemCount(): Int = 2

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> DaftarTanamanTabFragment()
            1 -> ManfaatTanamanTabFragment()
            else -> DaftarTanamanTabFragment()
        }
    }
}
