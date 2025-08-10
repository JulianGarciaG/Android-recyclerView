package com.example.sugaradopt

import com.orm.dsl.Table

@Table
class Mascota {
    var nombre: String? = null
    var edad: String? = null
    var tipo: String? = null
    var raza: String? = null
    var estado: String? = null
    var descripcion: String? = null
    var imagenUrl: String? = null
    var adoptado: Boolean = false

    constructor()


    constructor(
        nombre: String?,
        edad: String?,
        tipo: String?,
        raza: String?,
        estado: String?,
        descripcion: String?,
        imagenUrl: String?,
        adoptado: Boolean = false
    ) {
        this.nombre = nombre
        this.edad = edad
        this.tipo = tipo
        this.raza = raza
        this.estado = estado
        this.descripcion = descripcion
        this.imagenUrl = imagenUrl
        this.adoptado = adoptado
    }
}