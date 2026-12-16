package com.example.superpollo.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.superpollo.data.model.PerfilUsuario
import com.example.superpollo.data.model.Rol
import com.example.superpollo.data.model.SesionUsuario
import com.example.superpollo.data.model.UsuarioRemoto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "superpollo")

/**
 * Preferencias simples del usuario: sesión iniciada, perfil y notificaciones.
 * Mediciones, acciones, alertas atendidas y fotos viven en Room (SuperPolloDatabase).
 */
class LocalStore(context: Context) {

    private val ds = context.applicationContext.dataStore

    private object Keys {
        val NOMBRE = stringPreferencesKey("perfil_nombre")
        val CORREO = stringPreferencesKey("perfil_correo")
        val TELEFONO = stringPreferencesKey("perfil_telefono")
        val TURNO = stringPreferencesKey("perfil_turno")
        val NOTIFICACIONES = booleanPreferencesKey("notificaciones_activas")
        val ID_USUARIO = intPreferencesKey("sesion_id_usuario")
        val ROL = stringPreferencesKey("sesion_rol")
    }

    private val datos: Flow<Preferences> = ds.data.catch { e ->
        if (e is IOException) emit(emptyPreferences()) else throw e
    }

    /** null si no hay sesión iniciada. */
    val sesion: Flow<SesionUsuario?> = datos.map { prefs ->
        val id = prefs[Keys.ID_USUARIO]
        val rol = prefs[Keys.ROL]?.let { r -> Rol.entries.firstOrNull { it.name == r } }
        if (id != null && rol != null) SesionUsuario(id, rol) else null
    }

    val notificacionesActivas: Flow<Boolean> = datos.map { it[Keys.NOTIFICACIONES] ?: false }
    val perfil: Flow<PerfilUsuario> = datos.map {
        PerfilUsuario(
            nombre = it[Keys.NOMBRE].orEmpty(),
            correo = it[Keys.CORREO].orEmpty(),
            telefono = it[Keys.TELEFONO].orEmpty(),
            turno = it[Keys.TURNO].orEmpty()
        )
    }

    suspend fun guardarPerfil(perfil: PerfilUsuario) {
        ds.edit {
            it[Keys.NOMBRE] = perfil.nombre
            it[Keys.CORREO] = perfil.correo
            it[Keys.TELEFONO] = perfil.telefono
            it[Keys.TURNO] = perfil.turno
        }
    }

    /** Guarda la sesión y el perfil que devolvió el servidor al iniciar sesión o registrarse. */
    suspend fun guardarSesion(usuario: UsuarioRemoto) {
        ds.edit {
            it[Keys.ID_USUARIO] = usuario.idUsuario
            it[Keys.ROL] = usuario.rol.name
            it[Keys.NOMBRE] = usuario.nombre
            it[Keys.CORREO] = usuario.correo
            it[Keys.TELEFONO] = usuario.telefono
            it[Keys.TURNO] = usuario.turno
        }
    }

    suspend fun cerrarSesion() {
        ds.edit {
            it.remove(Keys.ID_USUARIO)
            it.remove(Keys.ROL)
            it.remove(Keys.NOMBRE)
            it.remove(Keys.CORREO)
            it.remove(Keys.TELEFONO)
            it.remove(Keys.TURNO)
        }
    }

    suspend fun guardarNotificaciones(activas: Boolean) {
        ds.edit { it[Keys.NOTIFICACIONES] = activas }
    }
}
