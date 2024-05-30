package com.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.fitness_app.db.Models.DayModel
import com.example.fitness_app.db.Dao.DaysDao
import com.example.fitness_app.db.Dao.ExerciseDao
import com.example.fitness_app.db.Models.ExerciseModel
import com.example.fitness_app.db.Dao.StatisticDao
import com.example.fitness_app.db.Models.StatisticModel
import com.example.fitness_app.db.Dao.WeightDao
import com.example.fitness_app.db.Models.WeightModel

@Database(
    entities = [
        DayModel::class,
        ExerciseModel::class,
        WeightModel::class,
        StatisticModel::class
    ],
    version = 1
)
abstract class MainDb : RoomDatabase() {
    abstract val daysDao: DaysDao
    abstract val exerciseDao: ExerciseDao
    abstract val weightDao: WeightDao
    abstract val statisticDao: StatisticDao
}