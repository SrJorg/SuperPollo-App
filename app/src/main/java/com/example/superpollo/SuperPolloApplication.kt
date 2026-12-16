package com.example.superpollo

import android.app.Application
import androidx.room.Room
import com.example.superpollo.data.local.LocalStore
import com.example.superpollo.data.local.MIGRACION_1_2
import com.example.superpollo.data.local.MIGRACION_2_3
import com.example.superpollo.data.local.SuperPolloDatabase
import com.example.superpollo.data.remote.RetrofitClient
import com.example.superpollo.data.repository.AlertasRemoteRepository
import com.example.superpollo.data.repository.AuthRepository
import com.example.superpollo.data.repository.ClimaRepository
import com.example.superpollo.data.repository.GalponesRemoteRepository
import com.example.superpollo.data.repository.SuperPolloRepository
import com.example.superpollo.data.repository.TransaccionRoom
import com.example.superpollo.data.repository.UsuariosRemoteRepository

class SuperPolloApplication : Application() {

    private val baseDatos: SuperPolloDatabase by lazy {
        Room.databaseBuilder(this, SuperPolloDatabase::class.java, "superpollo_db")
            .addMigrations(MIGRACION_1_2, MIGRACION_2_3)
            .build()
    }

    // Una sola instancia: DataStore no permite dos objetos sobre el mismo archivo.
    private val store: LocalStore by lazy { LocalStore(this) }

    val repositorio: SuperPolloRepository by lazy {
        SuperPolloRepository(
            store,
            TransaccionRoom(baseDatos),
            baseDatos.medicionDao(),
            baseDatos.accionDao(),
            baseDatos.alertaAtendidaDao(),
            baseDatos.fotoGalponDao(),
            baseDatos.galponDao()
        )
    }

    val galponesRepositorio: GalponesRemoteRepository by lazy {
        GalponesRemoteRepository(baseDatos.galponDao())
    }

    val alertasRepositorio: AlertasRemoteRepository by lazy { AlertasRemoteRepository() }

    val usuariosRepositorio: UsuariosRemoteRepository by lazy { UsuariosRemoteRepository() }

    val authRepositorio: AuthRepository by lazy {
        AuthRepository(RetrofitClient.authApi, RetrofitClient.usuariosApi, store)
    }

    val climaRepositorio: ClimaRepository by lazy { ClimaRepository(RetrofitClient.climaApi) }
}
