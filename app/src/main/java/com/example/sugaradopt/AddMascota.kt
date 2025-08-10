// AddMascota.kt (¡IMPORTANTE! La lista ahora es mutable)
package com.example.sugaradopt

class AddMascota {
    companion object {
        // Esta lista ahora es un MutableList para que podamos añadir/editar/eliminar mascotas.
        val mascotaList = mutableListOf(
            MascotaData(
                nombre = "Rodrigo",
                edad = "3 años",
                tipo = "minipig",
                raza = "cerdo",
                estado = "gordoo",
                descripcion = "Enojon",
                imagenBitmap = null,
                adoptado = false
            )
        )
    }
}
