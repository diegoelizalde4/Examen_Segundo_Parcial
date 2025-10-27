package com.example.examen_segundo_parcial

import android.net.Uri

data class Bicicleta(
    val id: String,
    val marca: String,
    val modelo: String,
    val fotoUri: Uri?
)