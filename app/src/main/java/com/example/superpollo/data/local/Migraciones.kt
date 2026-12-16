package com.example.superpollo.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRACION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `galpones` (" +
                    "`idGalpon` INTEGER NOT NULL, " +
                    "`nomGalpon` TEXT NOT NULL, " +
                    "`idSector` TEXT NOT NULL, " +
                    "`edadAve` INTEGER NOT NULL, " +
                    "PRIMARY KEY(`idGalpon`))"
        )
    }
}

/** Versión 3: las acciones guardan su id en alertas-service para poder editarlas o eliminarlas allá. */
val MIGRACION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `acciones` ADD COLUMN `idRemoto` INTEGER")
    }
}
