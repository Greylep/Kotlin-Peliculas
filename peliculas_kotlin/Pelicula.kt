package com.example.peliculas_kotlin

// Importamos la interfaz Serializable
import java.io.Serializable


data class Pelicula (
    val id: Int,
    var titulo: String,
    val descripcion: String,
    val foto: Int,
    val duracion: Int,
    val anio: Int,
    val pais: String
) : Serializable // Implementar la interfaz Serializable