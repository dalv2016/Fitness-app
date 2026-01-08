package com.example.fitness_app.Training

import android.animation.ObjectAnimator
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AlphaAnimation
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.activityViewModels
import androidx.viewpager2.widget.ViewPager2
import com.example.fitness_app.R
import com.example.fitness_app.databinding.FragmentTrainingBinding
import com.google.android.material.tabs.TabLayoutMediator
import com.example.fitness_app.Days.DaysViewModel

class TrainingFragment : Fragment() {
    private lateinit var binding: FragmentTrainingBinding
    private val model: DaysViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentTrainingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (activity as AppCompatActivity).supportActionBar?.title = "Тренування"
        topCardObserver()
        isCustomTrainingEmpty()
        model.getCustomDaysList()

    }

    private fun isCustomTrainingEmpty() {
        model.isCustomListEmpty.observe(viewLifecycleOwner) {
            val index = if (it) {
                1
            } else {
                0
            }
            initVpAdapter(index)
        }
    }

    private fun initVpAdapter(index: Int) {
        val vpAdapter = VpAdapter(this, index)
        binding.vp.adapter = vpAdapter
        TabLayoutMediator(binding.tabLayout, binding.vp) { tab, pos ->
            tab.text = getString(TrainingUtils.tabTitles[pos])
        }.attach()
        binding.vp.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                model.getExerciseDaysByDifficulty(TrainingUtils.topCardList[position])
            }
        })
    }

    private fun topCardObserver() = with(binding) {
        model.topCardUpdate.observe(viewLifecycleOwner) { card ->
            val alphaAnimation = AlphaAnimation(0.2f, 1.0f)
            alphaAnimation.duration = 700
            im.setImageResource(card.imageId)
            im.startAnimation(alphaAnimation)
            difficultyTitle.setText(card.difficultyTitle)
            pB.max = card.maxProgress * 100
            animProgressBar(card.progress)
            val daysRestText = getString(R.string.rest) + " " + (card.maxProgress - card.progress)
            tvRestDays.text = daysRestText
        }
    }

    private fun animProgressBar(progress: Int) {
        val anim = ObjectAnimator.ofInt(
            binding.pB,
            "progress",
            binding.pB.progress,
            progress * 100
        )
        anim.duration = 700
        anim.start()
    }

}