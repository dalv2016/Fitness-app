package com.example.fitness_app.Training

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.fitness_app.Days.DaysFragment

class VpAdapter(fragment: Fragment, private val custom: Int) : FragmentStateAdapter(fragment) {
    override fun getItemCount(): Int {
        return TrainingUtils.difListType.size - custom
    }

    override fun createFragment(position: Int): Fragment {
        return DaysFragment.newInstance()
    }
}