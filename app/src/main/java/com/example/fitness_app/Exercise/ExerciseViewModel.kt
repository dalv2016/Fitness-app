package com.example.fitness_app.Exercise

import android.os.CountDownTimer
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitness_app.db.Models.DayModel
import com.example.fitness_app.db.Models.ExerciseModel
import com.db.MainDb
import com.example.fitness_app.db.Models.StatisticModel
import com.example.fitness_app.utils.ExerciseHelper
import com.utils.TimeUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ExerciseViewModel @Inject constructor(private val mainDb: MainDb, private val exerciseHelper: ExerciseHelper) : ViewModel() {
    private var timer: CountDownTimer? = null
    var updateExercise = MutableLiveData<ExerciseModel>()
    var updateTime = MutableLiveData<Long>()
    var updateToolbar = MutableLiveData<String>()
    var currentDay: DayModel? = null
    var statisticModel: StatisticModel? = null
    private var exercisesStack: List<ExerciseModel> = emptyList()
    private var exercisesOfTheDay: List<ExerciseModel> = emptyList()
    private var doneExerciseCounter = 0
    private var doneExerciseCounterToSave = 0
    private var totalExerciseNumber = 0

    private fun updateDay(dayModel: DayModel) = viewModelScope.launch {
        mainDb.daysDao.insertDay(dayModel)
    }

    private fun isDayDone() {
        if (totalExerciseNumber == doneExerciseCounterToSave - 1) {
            currentDay = currentDay?.copy(isDone = true)
            currentDay?.let {
                updateDay(it)
            }
        }
    }

    private fun getStatistic() = viewModelScope.launch {
        val currentDate = TimeUtils.getCurrentDate()
        statisticModel = mainDb.statisticDao.getStatisticByDate(currentDate)
    }

    private fun createStatistic(): StatisticModel {
        var kcal = 0
        var time = 0

        exercisesOfTheDay.subList(0, doneExerciseCounterToSave - 1).forEach { model ->
            kcal += model.kcal
            time += getTimeFromExercise(model)
        }

        return statisticModel?.copy(
            kcal = kcal,
            workoutTime = time.toString()
        ) ?: StatisticModel(
            null,
            TimeUtils.getCurrentDate(),
            kcal,
            time.toString()
        )
    }

    private fun getTimeFromExercise(exerciseModel: ExerciseModel): Int {
        return if (exerciseModel.time.startsWith("х")) {
            exerciseModel.time.replace("х", "").toInt() * 2
        } else {
            exerciseModel.time.toInt()
        }
    }

    fun getExercises(day: DayModel) = viewModelScope.launch {
        currentDay = day.id?.let {
            mainDb.daysDao.getDayById(it)
        }
        val exerciseList = mainDb.exerciseDao.getAllExercises()
        exercisesOfTheDay = exerciseHelper.getExercisesOfTheDay(day.exercises, exerciseList)

        doneExerciseCounterToSave = currentDay?.doneExerciseCounter ?: 0
        totalExerciseNumber = day.exercises.split(",").size

        exercisesStack = exerciseHelper.createExercisesStack(exercisesOfTheDay.subList( currentDay?.doneExerciseCounter ?: 0, exercisesOfTheDay.size))
        getStatistic()
        nextExercise()
    }

    fun startTimer(time: Long) {
        timer = object : CountDownTimer((time + 1) * 1000, 1000) {
            override fun onTick(restTime: Long) {
                updateTime.value = restTime
            }

            override fun onFinish() {
                nextExercise()
            }
        }.start()
    }

    private fun updateToolbar() {
        if (doneExerciseCounter % 2 == 0) {
            val text = "Виконано: ${doneExerciseCounterToSave++} / $totalExerciseNumber"
            updateToolbar.value = text
        }
    }

    fun nextExercise() {
        timer?.cancel()
        updateToolbar()
        val exercise = exercisesStack[doneExerciseCounter++]
        updateExercise.value = exercise
    }

    fun onPause() {
        timer?.cancel()

        isDayDone()
        updateDay(
            currentDay!!.copy(
                doneExerciseCounter = if (doneExerciseCounterToSave > 0) {
                    doneExerciseCounterToSave - 1
                } else {
                    0
                }
            )
        )
        viewModelScope.launch {
            mainDb.statisticDao.insertDayStatistic(createStatistic())
        }
    }
}