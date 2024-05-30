package com.di

import android.app.Application
import android.speech.tts.TextToSpeech
import androidx.room.Room
import com.db.MainDb
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.util.Locale
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object MainModule {

    @Provides
    @Singleton
    fun provideMainDb(app: Application): MainDb {
        return Room.databaseBuilder(
            app,
            MainDb::class.java,
            "fitness.db"
        ).createFromAsset("db/fitness.db").build()
    }


}