package com.example.peliculas_kotlin

object PeliculaContract {
    const val DATABASE_NAME = "peliculas.db"
    const val DATABASE_VERSION = 1
    const val TABLE_NAME = "peliculas"

    object Columns {
        const val ID = "id"
        const val TITULO = "titulo"
        const val DESCRIPCION = "descripcion"
        const val FOTO = "foto"
        const val DURACION = "duracion"
        const val ANIO = "anio"
        const val PAIS = "pais"
    }
}