package com.example.fitness_app.Days

import android.os.Bundle
import android.view.*
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.fitness_app.db.Models.DayModel
import com.example.fitness_app.R
import com.example.fitness_app.databinding.FragmentDaysBinding
import com.utils.DialogManager

class DaysFragment : Fragment(), DaysAdapter.Listener {
    private lateinit var adapter: DaysAdapter
    private lateinit var binding: FragmentDaysBinding
    private val model: DaysViewModel by activityViewModels()


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentDaysBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initRcView()
    }


    private fun initRcView() = with(binding){
        adapter = DaysAdapter(this@DaysFragment)
        rcViewDays.layoutManager = LinearLayoutManager(activity as AppCompatActivity)
        rcViewDays.itemAnimator = null
        rcViewDays.adapter = adapter

    }

    private fun updateAdapter(){
        model.daysList.observe(viewLifecycleOwner){ list ->
            adapter.submitList(list)
        }
    }

    override fun onResume() {
        super.onResume()
        updateAdapter()
    }

    companion object {
        @JvmStatic
        fun newInstance() = DaysFragment()
    }

    override fun onClick(day: DayModel) {
        if(day.isDone){
            DialogManager.showDialog(
                activity as AppCompatActivity,
                R.string.reset_day_message,
                object : DialogManager.Listener{
                    override fun onClick() {
                        model.resetSelectedDay(day)
                        openExerciseListFragment(day)
                    }
                }
            )
        } else if(day.exercises.isEmpty()) {
            Toast.makeText(requireContext(),
                "This day have not exercises!", Toast.LENGTH_SHORT)
                .show()
        } else {
            openExerciseListFragment(day)
        }
    }

    private fun openExerciseListFragment(day: DayModel){
        val bundle = Bundle().apply {
            putSerializable("day", day)
        }
        findNavController().navigate(
            R.id.action_trainingFragment_to_exercisesListFragment,
            bundle
        )
    }
}