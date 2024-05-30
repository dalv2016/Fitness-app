package com.example.fitness_app.ExerciseList

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitness_app.db.Models.DayModel
import com.example.fitness_app.db.Models.ExerciseModel
import com.db.MainDb
import com.example.fitness_app.Training.TrainingTopCardModel
import com.example.fitness_app.Training.TrainingUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ExerciseListViewModel @Inject constructor(private val mainDb: MainDb): ViewModel() {
    val exerciseList = MutableLiveData<List<ExerciseModel>>()
    val topCardUpdate = MutableLiveData<TrainingTopCardModel>()

    fun getDayExerciseList(dayModel: DayModel?) = viewModelScope.launch {
        val day = dayModel?.id?.let {
            mainDb.daysDao.getDayById(it)
        }
        if (day != null) {
            getTopCardData(day)
        }
        val allExercisesList = mainDb.exerciseDao.getAllExercises()
        val tempExerciseList = ArrayList<ExerciseModel>()
        day?.let { dayModel ->
            dayModel.exercises.split(",").forEach { id ->
                if(id.isEmpty()) return@forEach
                tempExerciseList.add(allExercisesList.filter {
                        it.id == id.toInt()
                    }[0]
                )
            }
            for (i in 0 until dayModel.doneExerciseCounter){
                tempExerciseList[i] = tempExerciseList[i].copy(isDone = true)
            }
            exerciseList.value = tempExerciseList
        }
    }

    fun getTopCardData(dayModel: DayModel){
        var index = 0
        when(dayModel.difficulty){
            "middle" -> {
               index = 1
            }
            "hard" -> {
                index = 2
            }
        }
        topCardUpdate.value = TrainingUtils.topCardList[index].copy(
            progress = dayModel.doneExerciseCounter,
            maxProgress = dayModel.exercises.split(",").size
        )
    }
}