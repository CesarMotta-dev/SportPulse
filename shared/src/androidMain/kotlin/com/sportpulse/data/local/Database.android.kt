package com.sportpulse.data.local

import androidx.room.Room
import androidx.room.RoomDatabase

actual fun databaseBuilder(): RoomDatabase.Builder<SportPulseDatabase> {
    val context = AndroidContext.app
    return Room.databaseBuilder<SportPulseDatabase>(
        context = context,
        name = context.getDatabasePath("sportpulse.db").absolutePath,
    )
}
