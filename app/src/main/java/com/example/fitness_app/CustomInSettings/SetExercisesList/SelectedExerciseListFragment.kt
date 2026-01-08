package com.example.fitness_app.CustomInSettings.SetExercisesList

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.fitness_app.db.Models.ExerciseModel
import com.example.fitness_app.R
import com.example.fitness_app.databinding.FragmentSelectedExerciseListBinding
import dagger.hilt.android.AndroidEntryPoint
import java.util.Collections

@AndroidEntryPoint
class SelectedExerciseListFragment : Fragment(), SelectedListExerciseAdapter.Listener {
    private var dayId = -1
    private lateinit var adapter: SelectedListExerciseAdapter
    private var binding: FragmentSelectedExerciseListBinding? = null
    private val _binding get() = binding!!
    private val model: SelectedExercisesListViewModel by viewModels()


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,savedInstanceState: Bundle?): View {
        binding = FragmentSelectedExerciseListBinding.inflate(inflater, container, false)
        return _binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initRcView()
        dayObserver()
        getArgs()
        _binding.addExercises.setOnClickListener {
            val bundle = Bundle().apply {
                putInt("day_id", dayId)
            }
            findNavController().navigate(R.id.chooseExercisesFragment, bundle)
        }
    }

    private fun dayObserver(){
        model.listExercisesData.observe(viewLifecycleOwner){ list ->
           _binding.textEmpty.visibility = if (list.isEmpty()){
               View.VISIBLE
           } else {
               View.GONE
           }

            val count = "${getString(R.string.exercise_count)} ${list.size}"
            _binding.tvCounter.text = count
            adapter.submitList(list)
        }
    }

    private fun getArgs(){
        arguments.apply {
            dayId = this?.getInt("day_id") ?: -1
            val dayNumber = this?.getInt("day_number") ?: -1
            (requireActivity() as AppCompatActivity)
                .supportActionBar?.title = "День тренування $dayNumber"
            if (dayId != -1){
                model.getExercises(dayId)
            }
        }
    }

    private fun initRcView() {
        _binding.apply {
            rcView.layoutManager = LinearLayoutManager(requireContext())
            adapter = SelectedListExerciseAdapter(this@SelectedExerciseListFragment)
            rcView.adapter = adapter
            createItemTouchHelper().attachToRecyclerView(rcView)
        }
    }

    private fun createItemTouchHelper(): ItemTouchHelper {
        return ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(ItemTouchHelper.UP or ItemTouchHelper.DOWN, 0) {
            override fun onMove(recyclerView: RecyclerView,startItem: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder): Boolean {
                val tempList = ArrayList<ExerciseModel>(adapter.currentList)
                Collections.swap(tempList, startItem.adapterPosition, target.adapterPosition)
                adapter.submitList(tempList)
                return true
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {

            }
        }
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
        updateDay()
    }

    private fun updateDay(){
        var exercises = ""
        adapter.currentList.forEach {
            exercises += ",${it.id}"
        }
        model.updateDay(exercises)
    }

    override fun onDelete(pos: Int) {
        val tempList = ArrayList<ExerciseModel>(adapter.currentList)
        tempList.removeAt(pos)
        adapter.submitList(tempList)
        if (tempList.isEmpty()){
            _binding.textEmpty.visibility = View.VISIBLE
        }
    }
}