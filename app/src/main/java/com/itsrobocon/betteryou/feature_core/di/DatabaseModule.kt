package com.itsrobocon.betteryou.feature_core.di

import androidx.room.Room
import com.itsrobocon.betteryou.feature_core.db.AppDatabase
import com.itsrobocon.betteryou.feature_core.db.MIGRATION_1_2
import com.itsrobocon.betteryou.feature_core.db.MIGRATION_2_3
import com.itsrobocon.betteryou.feature_core.db.MIGRATION_3_4
import org.koin.dsl.module

val databaseModule = module {
    single {
        Room.databaseBuilder(
            context = get(),
            klass = AppDatabase::class.java,
            name = "better_you_db"
        ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4).build()
    }

    single { get<AppDatabase>().taskDao() }
    single { get<AppDatabase>().rewardDao() }
    single { get<AppDatabase>().activeTaskDao() }
    single { get<AppDatabase>().coinTransactionDao() }
    single { get<AppDatabase>().toDoDao() }
}
