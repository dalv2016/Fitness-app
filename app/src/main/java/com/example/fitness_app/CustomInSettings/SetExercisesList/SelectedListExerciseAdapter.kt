package com.example.fitness_app.CustomInSettings.SetExercisesList

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.fitness_app.db.Models.ExerciseModel
import com.example.fitness_app.R
import com.example.fitness_app.databinding.SelectedExerciseListItemBinding
import com.utils.TimeUtils
import pl.droidsonroids.gif.GifDrawable

class SelectedListExerciseAdapter(private val listener: Listener) :
    ListAdapter<ExerciseModel, SelectedListExerciseAdapter.ExerciseHolder>(MyComparator()) {

    class ExerciseHolder(view: View, val listener: Listener) : RecyclerView.ViewHolder(view) {
        private val binding = SelectedExerciseListItemBinding.bind(view)

        fun setData(exercise: ExerciseModel) = with(binding) {
            tvName.text = exercise.name
            tvCount.text = getTime(exercise.time)
            imEx.setImageDrawable(GifDrawable(root.context.assets, exercise.image))
            deleteItem.setOnClickListener {
                listener.onDelete(adapterPosition)
            }
        }

        private fun getTime(time: String): String {
            return if (time.startsWith("х")) {
                time
            } else {
                TimeUtils.getTime(time.toLong() * 1000)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExerciseHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.selected_exercise_list_item, parent, false)
        return ExerciseHolder(view, listener)
    }

    override fun onBindViewHolder(holder: ExerciseHolder, position: Int) {
        holder.setData(getItem(position))
    }

    class MyComparator : DiffUtil.ItemCallback<ExerciseModel>() {
        override fun areItemsTheSame(oldItem: ExerciseModel, newItem: ExerciseModel): Boolean {
            return oldItem == newItem
        }

        override fun areContentsTheSame(oldItem: ExerciseModel, newItem: ExerciseModel): Boolean {
            return oldItem == newItem
        }
    }

    interface Listener{
        fun onDelete(pos: Int)
    }
}