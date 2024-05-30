package com.example.fitness_app.CustomInSettings.SetExercisesList

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitness_app.db.Models.DayModel
import com.example.fitness_app.db.Models.ExerciseModel
import com.db.MainDb
import com.example.fitness_app.utils.ExerciseHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SelectedExercisesListViewModel @Inject constructor( private val mainDb: MainDb, private val exerciseHelper: ExerciseHelper) : ViewModel() {
    private var dayModel: DayModel? = null
    val listExercisesData = MutableLiveData<List<ExerciseModel>>()

    fun getExercises(id: Int) = viewModelScope.launch {
        dayModel = mainDb.daysDao.getDayById(id)
        val exerciseList = mainDb.exerciseDao.getAllExercises()
        listExercisesData.value = exerciseHelper.getExercisesOfTheDay(dayModel?.exercises!!,exerciseList)
    }

    fun updateDay(exercises: String) = viewModelScope.launch {
        val tempExercises = exercises.replaceFirst(",", "")
        mainDb.daysDao.insertDay(dayModel?.copy(doneExerciseCounter = 0, isDone = false, exercises = tempExercises)!!)
    }
}