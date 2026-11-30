package com.example.photorecovery.data.di

//@Module
//@InstallIn(SingletonComponent::class)
//object DatabaseModule {
//    @Provides
//    @Singleton
//    fun provideAnimalDatabase(@ApplicationContext context: Context): AppDatabase {
//        return Room.databaseBuilder(
//            context,
//            AppDatabase::class.java,
//            "db"
//        ).fallbackToDestructiveMigration()
//            .build()
//    }
//
//    @Provides
//    @Singleton
//    fun provideAnimalDao(appDatabase: AppDatabase): AnimalDao {
//        return appDatabase.animalDao()
//    }
//}