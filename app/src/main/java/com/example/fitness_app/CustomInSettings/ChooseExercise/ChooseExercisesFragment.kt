package com.example.fitness_app.CustomInSettings.ChooseExercise

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.example.fitness_app.db.Models.ExerciseModel
import com.example.fitness_app.R
import com.example.fitness_app.databinding.FragmentChooseExercisesBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ChooseExercisesFragment : Fragment(), ChooseExercisesAdapter.Listener {
    private var newExercises = ""
    private lateinit var adapter: ChooseExercisesAdapter
    private var binding: FragmentChooseExercisesBinding? = null
    private val _binding get() = binding!!
    private val model: ChooseExerciseViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,savedInstanceState: Bundle?): View {
        binding = FragmentChooseExercisesBinding.inflate(inflater,container,false)
        return _binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (requireActivity() as AppCompatActivity)
            .supportActionBar?.title = getString(R.string.all_exercises)
        _binding.doneButton.setOnClickListener {
            model.updateDay(newExercises)
            findNavController().popBackStack()
        }
        getArgs()
        initRcView()
        exerciseListObserver()
        model.getAllExercises()
    }

    private fun getArgs(){
        arguments.apply {
            val dayId = this?.getInt("day_id") ?: -1
            if (dayId != -1){
                model.getDayById(dayId)
            }
        }
    }

    private fun initRcView() = with(_binding){
        rcView.layoutManager = LinearLayoutManager(requireContext())
        adapter = ChooseExercisesAdapter(this@ChooseExercisesFragment)
        rcView.adapter = adapter
    }

    private fun exerciseListObserver(){
        model.exerciseListData.observe(viewLifecycleOwner){ list ->
            adapter.submitList(list)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }

    override fun onClick(exercise: ExerciseModel) {
        if (exercise.id != - 1){
            newExercises += ",${exercise.id}"
        }
        val count = newExercises.split(",").size - 1
        val countText = "${getString(R.string.selected_exercise_count)} $count"
        _binding.tvCounter.text = countText
        Snackbar.make(_binding.rcView,
            "${getString(R.string.exercise_e)} ${exercise.name} ${getString(R.string.added)}",
            Snackbar.LENGTH_SHORT).show()
    }
}