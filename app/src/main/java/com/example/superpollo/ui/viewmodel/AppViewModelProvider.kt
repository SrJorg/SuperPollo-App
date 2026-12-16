package com.example.superpollo.ui.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.superpollo.SuperPolloApplication
import com.example.superpollo.data.repository.AlertasRemoteRepository
import com.example.superpollo.data.repository.AuthRepository
import com.example.superpollo.data.repository.ClimaRepository
import com.example.superpollo.data.repository.GalponesRemoteRepository
import com.example.superpollo.data.repository.SuperPolloRepository
import com.example.superpollo.data.repository.UsuariosRemoteRepository

private fun CreationExtras.repositorio(): SuperPolloRepository =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as SuperPolloApplication).repositorio

private fun CreationExtras.galponesRepositorio(): GalponesRemoteRepository =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as SuperPolloApplication).galponesRepositorio

private fun CreationExtras.alertasRepositorio(): AlertasRemoteRepository =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as SuperPolloApplication).alertasRepositorio

private fun CreationExtras.usuariosRepositorio(): UsuariosRemoteRepository =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as SuperPolloApplication).usuariosRepositorio

private fun CreationExtras.authRepositorio(): AuthRepository =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as SuperPolloApplication).authRepositorio

private fun CreationExtras.climaRepositorio(): ClimaRepository =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as SuperPolloApplication).climaRepositorio

/** Fábrica única: inyecta el repositorio en todos los ViewModels. */
object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer { MainViewModel(repositorio(), alertasRepositorio(), galponesRepositorio()) }
        initializer { AccionFormViewModel(repositorio()) }
        initializer { MedicionFormViewModel(repositorio()) }
        initializer { PerfilFormViewModel(repositorio(), authRepositorio()) }
        initializer { LoginViewModel(authRepositorio()) }
        initializer { ClimaViewModel(climaRepositorio()) }
        initializer { RegistroViewModel(authRepositorio()) }
        initializer { RecuperarViewModel(authRepositorio()) }
        initializer { GestionGalponesViewModel(galponesRepositorio()) }
        initializer { GalponFormViewModel(galponesRepositorio()) }
        initializer { GestionUsuariosViewModel(usuariosRepositorio()) }
        initializer { GalponesRemotosViewModel(galponesRepositorio()) }
        initializer { ContactosViewModel(usuariosRepositorio()) }
    }
}

