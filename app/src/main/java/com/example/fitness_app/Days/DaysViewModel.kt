package com.example.fitness_app.Days

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitness_app.db.Models.DayModel
import com.db.MainDb
import com.example.fitness_app.Training.TrainingTopCardModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DaysViewModel @Inject constructor(private val mainDb: MainDb): ViewModel() {
    val daysList = MutableLiveData<List<DayModel>>()
    val topCardUpdate = MutableLiveData<TrainingTopCardModel>()
    val isCustomListEmpty = MutableLiveData<Boolean>()

    fun getExerciseDaysByDifficulty(trainingTopCardModel: TrainingTopCardModel){
        viewModelScope.launch {
            mainDb.daysDao.getAllDaysByDifficulty(trainingTopCardModel.difficulty)
                .collect{ list ->
                daysList.value = list
                topCardUpdate.value = trainingTopCardModel.copy(maxProgress = list.size, progress = getProgress(list))
            }
        }
    }

    fun getCustomDaysList() = viewModelScope.launch {
        mainDb.daysDao.getAllDaysByDifficulty("custom").collect{
            isCustomListEmpty.value = it.isEmpty()
        }
    }

    private fun getProgress(list: List<DayModel>): Int{
        var counter = 0
        list.forEach { day ->
            if(day.isDone){
                counter++
            }
        }
        return counter
    }

    fun resetSelectedDay(day: DayModel) = viewModelScope.launch{
        mainDb.daysDao.insertDay(
            day.copy(doneExerciseCounter = 0, isDone = false)
        )
    }
}