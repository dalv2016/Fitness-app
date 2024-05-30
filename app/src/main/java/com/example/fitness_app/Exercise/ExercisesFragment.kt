package com.example.fitness_app.Exercise

import android.animation.ObjectAnimator
import android.content.res.ColorStateList
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.ActionBar
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.fitness_app.db.Models.ExerciseModel
import com.example.fitness_app.db.Models.DayModel
import com.example.fitness_app.R
import com.example.fitness_app.databinding.ExerciseBinding
import com.utils.TimeUtils
import com.utils.getDayFromArguments
import dagger.hilt.android.AndroidEntryPoint
import pl.droidsonroids.gif.GifDrawable

@AndroidEntryPoint
class ExercisesFragment : Fragment() {
    private lateinit var binding: ExerciseBinding
    private var ab: ActionBar? = null
    private var currentDay: DayModel? = null
    private val model: ExerciseViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = ExerciseBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        currentDay = getDayFromArguments()
        updateExercise()
        updateTime()
        updateToolbar()
        currentDay?.let {
            model.getExercises(it)
        }
        ab = (activity as AppCompatActivity).supportActionBar
        binding.bNext.setOnClickListener {
            if (binding.bNext.text.toString() == getString(R.string.done)) {
                findNavController()
                    .popBackStack(
                        R.id.trainingFragment,
                        inclusive = false
                    )
            } else {
                model.nextExercise()
            }
        }
    }

    private fun updateToolbar() {
        model.updateToolbar.observe(viewLifecycleOwner) { text ->
            ab?.title = text
        }
    }

    private fun updateExercise() = with(binding) {
        model.updateExercise.observe(viewLifecycleOwner) { exercise ->
            imMain.setImageDrawable(GifDrawable(root.context.assets, exercise.image))
            tvName.text = exercise.name
            subTitle.text = exercise.subTitle
            setMainColors(
                !subTitle.text.toString().startsWith("Relax")
                        && !subTitle.text.toString().startsWith("Prepare"))
            changeButtonText(exercise.name)
            showTime(exercise)
        }
    }

    private fun changeButtonText(title: String) {
        if (title == "Nice training") {
            binding.bNext.text = getString(R.string.done)
        }
    }

    private fun updateTime() = with(binding) {
        model.updateTime.observe(viewLifecycleOwner) { time ->
            tvTime.text = TimeUtils.getTime(time)
            animProgressBar(time)
        }
    }


    private fun showTime(exercise: ExerciseModel) {
        if (exercise.time.startsWith("х") || exercise.time.isEmpty()) {
            binding.tvTime.text = exercise.time
            binding.progressBar.max = 1
            binding.progressBar.progress = 1
        } else {
            binding.progressBar.max = exercise.time.toInt() * 1000
            model.startTimer(exercise.time.toLong())
        }
    }

    private fun setMainColors(isExercise: Boolean) = with(binding) {
        val white = ContextCompat.getColor(requireContext(), R.color.white)
        val blue = ContextCompat.getColor(requireContext(), R.color.blue)
        val black = ContextCompat.getColor(requireContext(), R.color.black)
        val blueDark = ContextCompat.getColor(requireContext(), R.color.blue_dark)

        if (isExercise) {

            bg.setBackgroundColor(white)
            tvName.setTextColor(black)
            subTitle.setTextColor(blueDark)
            tvTime.setTextColor(black)

            progressBar.progressTintList = ColorStateList.valueOf(blueDark)
            progressBar.backgroundTintList = ColorStateList.valueOf(white)
            bNext.backgroundTintList = ColorStateList.valueOf(blue)
            bNext.setTextColor(white)

        } else {

            bg.setBackgroundColor(blue)
            tvName.setTextColor(white)
            subTitle.setTextColor(white)
            tvTime.setTextColor(white)

            progressBar.progressTintList = ColorStateList.valueOf(white)
            progressBar.backgroundTintList = ColorStateList.valueOf(white)
            bNext.backgroundTintList = ColorStateList.valueOf(white)
            bNext.setTextColor(black)

        }
    }

    private fun animProgressBar(restTime: Long) {
        val progressTo = if (restTime > 1000) {
            restTime - 1000
        } else {
            0
        }
        val anim = ObjectAnimator.ofInt(
            binding.progressBar,
            "progress",
            binding.progressBar.progress,
            progressTo.toInt()
        )
        anim.duration = 700
        anim.start()
    }

    override fun onPause() {
        super.onPause()
        model.onPause()
    }
}