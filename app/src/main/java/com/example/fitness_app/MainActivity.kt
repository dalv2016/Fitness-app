package com.example.fitness_app

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.View
import androidx.navigation.findNavController
import androidx.navigation.ui.NavigationUI.setupWithNavController
import com.example.fitness_app.databinding.ActivityMainBinding

import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        val controller =  findNavController(R.id.fragmentContainerView)
        setupWithNavController(binding.bNav, controller)
        controller.addOnDestinationChangedListener { _, destination, _ ->
            when(destination.id){
                R.id.customDaysListFragment -> {
                    binding.bNav.visibility = View.GONE
                }
                R.id.selectedExerciseListFragment -> {
                    binding.bNav.visibility = View.GONE
                }
                R.id.chooseExercisesFragment -> {
                    binding.bNav.visibility = View.GONE
                }
                R.id.exercisesListFragment -> {
                    binding.bNav.visibility = View.GONE
                }
                R.id.exercisesFragment -> {
                    binding.bNav.visibility = View.GONE
                }
                else -> {
                    binding.bNav.visibility = View.VISIBLE
                }
            }
        }
    }

}