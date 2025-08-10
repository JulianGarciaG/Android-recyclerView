package com.example.sugaradopt

import android.graphics.Bitmap
import android.os.Parcelable
import kotlinx.parcelize.Parcelize


@Parcelize
class MascotaData (
    val nombre: String,
    val edad: String,
    val tipo: String,
    val raza: String, // Añadido para que coincida con item_mascota.xml y AddMascota.kt
    val estado: String,
    val descripcion: String,
    val imagenBitmap: Bitmap?, // URL para cargar la imagen con Glide
    val adoptado: Boolean
    ) :Parcelable