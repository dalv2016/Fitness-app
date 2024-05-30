package com.example.fitness_app.CustomInSettings.SetDayList

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager

import com.example.fitness_app.db.Models.DayModel
import com.example.fitness_app.R
import com.example.fitness_app.databinding.FragmentCustomDaysListBinding
import com.example.fitness_app.Training.TrainingUtils
import com.utils.DialogManager
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CustomDaysListFragment : Fragment(), CustomDaysAdapter.Listener {

    private lateinit var daysAdapter: CustomDaysAdapter
    private var _binding: FragmentCustomDaysListBinding? = null
    private val binding get() = _binding!!
    private val model: CustomDaysListViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,savedInstanceState: Bundle?): View {
        _binding = FragmentCustomDaysListBinding.inflate(inflater,container,false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (requireActivity() as AppCompatActivity)
            .supportActionBar?.title = getString(R.string.custom_day_list)
        binding.addNewDayButton.setOnClickListener {
            model.insertDay(
                DayModel(null,"", TrainingUtils.CUSTOM,0,0,false)
            )
        }
        daysListObserver()
        initRcView()
    }

    private fun initRcView() {
        binding.apply {
            rcView.layoutManager = LinearLayoutManager(requireContext())
            daysAdapter = CustomDaysAdapter(this@CustomDaysListFragment)
            rcView.adapter = daysAdapter
        }
    }

    private fun daysListObserver() {
        model.daysListData.observe(viewLifecycleOwner) { list ->
            daysAdapter.submitList(list)
            binding.tvEmpty.visibility = if (list.isEmpty()) {
                View.VISIBLE
            } else {
                View.INVISIBLE
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onClick(day: DayModel) {
        val bundle = Bundle().apply {
            putInt("day_id", day.id ?: -1)
            putInt("day_number", day.dayNumber)
        }
        findNavController().navigate(R.id.selectedExerciseListFragment, bundle)
    }

    override fun onDelete(day: DayModel) {
        DialogManager.showDialog(
            requireContext(),
            R.string.delete_day,
            object : DialogManager.Listener {
                override fun onClick() {
                    model.deleteDay(day)
                }
            }
        )
    }
}