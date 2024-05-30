package com.example.fitness_app.utils

import android.content.Context
import com.example.fitness_app.db.Models.ExerciseModel
import com.example.fitness_app.R
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.android.scopes.ViewModelScoped
import javax.inject.Inject

@ViewModelScoped
class ExerciseHelper @Inject constructor(@ApplicationContext val context: Context) {

    fun createExercisesStack(list: List<ExerciseModel>): List<ExerciseModel> {
        val tempList = ArrayList<ExerciseModel>()
        list.forEachIndexed{ index, exercise ->
            tempList.add(
                exercise.copy(time = "10", subTitle = if (index == 0){ context.getString(R.string.prepare_text)
                    } else {
                        context.getString(R.string.relax_text)
                    }
                )
            )
            tempList.add(exercise.copy(subTitle = context.getString(R.string.start_exercises))
            )
        }
        tempList.add(
            ExerciseModel(null, "Nice training", "Exercise day finish", "", false, "congrats.gif", 0)
        )
        return tempList
    }

    fun getExercisesOfTheDay(exercisesIds: String, list: List<ExerciseModel>): List<ExerciseModel> {
        val exercisesIdsArray = exercisesIds.split(",")
        val tempList = ArrayList<ExerciseModel>()
        for (i in exercisesIdsArray.indices) {
            if (exercisesIdsArray[i].isNotEmpty()) {
                val exerciseId = exercisesIdsArray[i].toInt()
                val exercise = list.filter {
                    it.id == exerciseId
                }[0]
                tempList.add(exercise)
            }
        }
        return tempList
    }
}