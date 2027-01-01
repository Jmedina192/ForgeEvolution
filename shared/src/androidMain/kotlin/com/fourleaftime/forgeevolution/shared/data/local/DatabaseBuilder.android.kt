package com.fourleaftime.forgeevolution.shared.data.local

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase

fun getForgeDatabaseBuilder(context: Context): RoomDatabase.Builder<ForgeDatabase> {
    val appContext = context.applicationContext
    val dbFile = appContext.getDatabasePath(FORGE_DATABASE_NAME)
    return Room.databaseBuilder<ForgeDatabase>(
        context = appContext,
        name = dbFile.absolutePath
    )
}
