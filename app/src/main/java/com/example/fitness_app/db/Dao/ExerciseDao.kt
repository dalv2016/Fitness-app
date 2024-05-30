package com.example.fitness_app.db.Dao

import androidx.room.Dao
import androidx.room.Query
import com.example.fitness_app.db.Models.ExerciseModel

@Dao
interface ExerciseDao {
    @Query("SELECT * FROM exercise_table")
    suspend fun getAllExercises(): List<ExerciseModel>
}