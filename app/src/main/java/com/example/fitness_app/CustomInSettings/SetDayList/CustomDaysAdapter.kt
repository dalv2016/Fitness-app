package com.example.fitness_app.CustomInSettings.SetDayList

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.fitness_app.db.Models.DayModel
import com.example.fitness_app.R
import com.example.fitness_app.databinding.CustomDaysListItemBinding

class CustomDaysAdapter(var listener: Listener) : ListAdapter<DayModel, CustomDaysAdapter.DayHolder>(MyComparator()) {
    class DayHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val binding = CustomDaysListItemBinding.bind(view)

        fun setData(day: DayModel, listener: Listener) = with(binding) {
            val name = root.context.getString(R.string.day) + " ${adapterPosition + 1}"
            tvName.text = name
            val exCounter = getExerciseProgress(day, root.context)
            tvExCounter.setTextColor(getExerciseCounterTextColor(day, root.context))
            tvExCounter.text = exCounter
            itemView.setOnClickListener {
                listener.onClick(day.copy(dayNumber = adapterPosition + 1))
            }
            delete.setOnClickListener {
                listener.onDelete(day)
            }
        }

        private fun getExerciseCounterTextColor(day: DayModel, context: Context): Int{
            return if(day.isDone){
                ContextCompat.getColor(context, R.color.green)
            } else {
                ContextCompat.getColor(context, R.color.blue_dark)
            }
        }

        private fun getExerciseProgress(day: DayModel, context: Context): String {
            if (day.exercises.isEmpty()) return "0 ${context.getString(R.string.exercise)}"
            val totalExercises = day.exercises.split(",").size
            return if (day.isDone) {
                context.getString(R.string.done)
            } else {
                "$totalExercises " +
                        context.getString(R.string.exercise) +
                        " | Progress: " +
                        ((day.doneExerciseCounter * 100) / totalExercises) +
                        "%"
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DayHolder {
        val view =
            LayoutInflater.from(parent.context).inflate(R.layout.custom_days_list_item, parent, false)
        return DayHolder(view)
    }

    override fun onBindViewHolder(holder: DayHolder, position: Int) {
        holder.setData(getItem(position), listener)
    }

    class MyComparator : DiffUtil.ItemCallback<DayModel>() {
        override fun areItemsTheSame(oldItem: DayModel, newItem: DayModel): Boolean {
            return oldItem == newItem
        }

        override fun areContentsTheSame(oldItem: DayModel, newItem: DayModel): Boolean {
            return oldItem == newItem
        }
    }

    interface Listener {
        fun onClick(day: DayModel)
        fun onDelete(day: DayModel)
    }
}