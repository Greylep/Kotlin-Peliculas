package com.example.peliculas_kotlin

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DBOpenHelper(context: Context) : SQLiteOpenHelper(
    context,
    PeliculaContract.DATABASE_NAME,
    null,
    PeliculaContract.DATABASE_VERSION
) {

    override fun onCreate(db: SQLiteDatabase?) {
        val createTable = """
            CREATE TABLE ${PeliculaContract.TABLE_NAME} (
                ${PeliculaContract.Columns.ID} INTEGER PRIMARY KEY,
                ${PeliculaContract.Columns.TITULO} TEXT NOT NULL,
                ${PeliculaContract.Columns.DESCRIPCION} TEXT,
                ${PeliculaContract.Columns.FOTO} INTEGER,
                ${PeliculaContract.Columns.DURACION} INTEGER,
                ${PeliculaContract.Columns.ANIO} INTEGER,
                ${PeliculaContract.Columns.PAIS} TEXT
            )
        """.trimIndent()

        db?.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS ${PeliculaContract.TABLE_NAME}")
        onCreate(db)
    }

    // Insertar película
    fun insertarPelicula(pelicula: Pelicula): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(PeliculaContract.Columns.ID, pelicula.id)
            put(PeliculaContract.Columns.TITULO, pelicula.titulo)
            put(PeliculaContract.Columns.DESCRIPCION, pelicula.descripcion)
            put(PeliculaContract.Columns.FOTO, pelicula.foto)
            put(PeliculaContract.Columns.DURACION, pelicula.duracion)
            put(PeliculaContract.Columns.ANIO, pelicula.anio)
            put(PeliculaContract.Columns.PAIS, pelicula.pais)
        }
        return db.insert(PeliculaContract.TABLE_NAME, null, values)
    }

    // Obtener todas las películas
    fun obtenerTodasPeliculas(): MutableList<Pelicula> {
        val lista = mutableListOf<Pelicula>()
        val db = readableDatabase
        val cursor: Cursor = db.rawQuery(
            "SELECT * FROM ${PeliculaContract.TABLE_NAME}",
            null
        )

        if (cursor.moveToFirst()) {
            do {
                val pelicula = Pelicula(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(PeliculaContract.Columns.ID)),
                    titulo = cursor.getString(cursor.getColumnIndexOrThrow(PeliculaContract.Columns.TITULO)),
                    descripcion = cursor.getString(cursor.getColumnIndexOrThrow(PeliculaContract.Columns.DESCRIPCION)),
                    foto = cursor.getInt(cursor.getColumnIndexOrThrow(PeliculaContract.Columns.FOTO)),
                    duracion = cursor.getInt(cursor.getColumnIndexOrThrow(PeliculaContract.Columns.DURACION)),
                    anio = cursor.getInt(cursor.getColumnIndexOrThrow(PeliculaContract.Columns.ANIO)),
                    pais = cursor.getString(cursor.getColumnIndexOrThrow(PeliculaContract.Columns.PAIS))
                )
                lista.add(pelicula)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return lista
    }

    // Actualizar película
    fun actualizarPelicula(pelicula: Pelicula): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(PeliculaContract.Columns.TITULO, pelicula.titulo)
            put(PeliculaContract.Columns.DESCRIPCION, pelicula.descripcion)
            put(PeliculaContract.Columns.FOTO, pelicula.foto)
            put(PeliculaContract.Columns.DURACION, pelicula.duracion)
            put(PeliculaContract.Columns.ANIO, pelicula.anio)
            put(PeliculaContract.Columns.PAIS, pelicula.pais)
        }
        return db.update(
            PeliculaContract.TABLE_NAME,
            values,
            "${PeliculaContract.Columns.ID} = ?",
            arrayOf(pelicula.id.toString())
        )
    }

    // Eliminar película
    fun eliminarPelicula(id: Int): Int {
        val db = writableDatabase
        return db.delete(
            PeliculaContract.TABLE_NAME,
            "${PeliculaContract.Columns.ID} = ?",
            arrayOf(id.toString())
        )
    }

    // Eliminar todas las películas
    fun eliminarTodasPeliculas(): Int {
        val db = writableDatabase
        return db.delete(PeliculaContract.TABLE_NAME, null, null)
    }

    // Buscar películas por título
    fun buscarPeliculas(query: String): MutableList<Pelicula> {
        val lista = mutableListOf<Pelicula>()
        val db = readableDatabase
        val cursor: Cursor = db.rawQuery(
            "SELECT * FROM ${PeliculaContract.TABLE_NAME} WHERE ${PeliculaContract.Columns.TITULO} LIKE ?",
            arrayOf("%$query%")
        )

        if (cursor.moveToFirst()) {
            do {
                val pelicula = Pelicula(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(PeliculaContract.Columns.ID)),
                    titulo = cursor.getString(cursor.getColumnIndexOrThrow(PeliculaContract.Columns.TITULO)),
                    descripcion = cursor.getString(cursor.getColumnIndexOrThrow(PeliculaContract.Columns.DESCRIPCION)),
                    foto = cursor.getInt(cursor.getColumnIndexOrThrow(PeliculaContract.Columns.FOTO)),
                    duracion = cursor.getInt(cursor.getColumnIndexOrThrow(PeliculaContract.Columns.DURACION)),
                    anio = cursor.getInt(cursor.getColumnIndexOrThrow(PeliculaContract.Columns.ANIO)),
                    pais = cursor.getString(cursor.getColumnIndexOrThrow(PeliculaContract.Columns.PAIS))
                )
                lista.add(pelicula)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return lista
    }

    // Verificar si la base de datos está vacía
    fun estaVacia(): Boolean {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT COUNT(*) FROM ${PeliculaContract.TABLE_NAME}", null)
        cursor.moveToFirst()
        val count = cursor.getInt(0)
        cursor.close()
        return count == 0
    }
}