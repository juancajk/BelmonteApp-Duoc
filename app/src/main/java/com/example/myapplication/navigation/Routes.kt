package com.example.myapplication.navigation

object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val SELECCION_ROL = "seleccion_rol"
    const val SOLICITUD = "solicitud"
    const val LOGIN_CONDUCTOR = "login_conductor"
    const val RUTAS_CONDUCTOR = "rutas_conductor"
    const val LOGIN_ADMIN = "login_admin"
    const val ADMINISTRADOR = "administrador"
    const val HOME = "home"
    const val LOGIN = "login"
    const val EDITAR_VIAJE = "editar_viaje/{id}"
    const val ESCANER_QR = "escaner_qr"
    const val MAPA_VIAJE = "mapa_viaje/{id}"

    fun editarViaje(id: String) = "editar_viaje/$id"
    fun mapaViaje(id: String) = "mapa_viaje/$id"
}