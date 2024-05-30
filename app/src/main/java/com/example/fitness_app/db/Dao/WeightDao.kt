package com.example.fitness_app.db.Dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.fitness_app.db.Models.WeightModel

@Dao
interface WeightDao {
    @Query("SELECT * FROM weight_table WHERE year = :year AND month = :month")
    suspend fun getMonthWeightList(year: Int, month: Int): List<WeightModel>

    @Query("SELECT * FROM weight_table")
    suspend fun getAllWeightList(): List<WeightModel>

    @Query("SELECT * FROM weight_table WHERE year = :year AND month = :month AND day = :day")
    suspend fun getWeightToday(year: Int, month: Int, day: Int): WeightModel

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeight(weightModel: WeightModel)

}