package com.example.photorecovery.data.di

import com.example.photorecovery.data.repository.SettingLanguageRepository
import com.example.photorecovery.data.repository.SettingLanguageRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
//    @Binds
//    abstract fun bindAnimalRepository(
//        animalRepositoryImpl: AnimalRepositoryImpl
//    ): AnimalRepository

    @Binds
    abstract fun bindSettingLanguageRepository(
        settingLanguageRepositoryImpl: SettingLanguageRepositoryImpl
    ): SettingLanguageRepository
}
