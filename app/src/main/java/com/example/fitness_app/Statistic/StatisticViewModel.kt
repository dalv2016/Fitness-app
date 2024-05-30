package com.example.fitness_app.Statistic

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.applandeo.materialcalendarview.EventDay
import com.db.MainDb
import com.example.fitness_app.db.Models.StatisticModel
import com.example.fitness_app.db.Models.WeightModel
import com.example.fitness_app.R
import com.utils.TimeUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class StatisticViewModel @Inject constructor(private val mainDb: MainDb) : ViewModel() {
    var year = -1
    var month = Calendar.getInstance().get(Calendar.MONTH)

    val eventListData = MutableLiveData<List<EventDay>>()
    val statisticData = MutableLiveData<StatisticModel>()
    val yearListData = MutableLiveData<List<DateSelectorModel>>()

    val weightListData = MutableLiveData<List<WeightModel>>()

    fun getStatisticEvents() = viewModelScope.launch {
        val eventList = ArrayList<EventDay>()
        val statisticList = mainDb.statisticDao.getStatistic()

        statisticList.forEach { statisticModel ->
            eventList.add(
                EventDay(
                    TimeUtils.getCalendarFromDate(statisticModel.date),
                    R.drawable.star
                )
            )
        }
        eventListData.value = eventList
    }

    fun getStatisticByDate(date: String) = viewModelScope.launch {
        statisticData.value = mainDb.statisticDao
            .getStatisticByDate(date) ?: StatisticModel(null, date, 0, "0")
    }

    fun getYearList() = viewModelScope.launch {
        val tempYearList = ArrayList<DateSelectorModel>()
        val weightList = mainDb.weightDao.getAllWeightList()

        weightList.forEach{ weightModel ->

            if (!tempYearList.any { it.text == weightModel.year.toString() }){
                tempYearList.add( DateSelectorModel(weightModel.year.toString()))
            }
        }

        yearListData.value = tempYearList
    }

    fun getWeightByYearAndMonth() = viewModelScope.launch {
        weightListData.value = mainDb.weightDao.getMonthWeightList(year, month)
    }

    fun saveWeight(weight: Int) = viewModelScope.launch {
        val cv = Calendar.getInstance()
        mainDb.weightDao.insertWeight( WeightModel(null,weight, cv.get(Calendar.DAY_OF_MONTH), cv.get(Calendar.MONTH), cv.get(Calendar.YEAR))
        )
        getWeightByYearAndMonth()
    }


    fun updateWeight(weightModel: WeightModel) = viewModelScope.launch {
        mainDb.weightDao.insertWeight(weightModel)
        getWeightByYearAndMonth()
    }
}