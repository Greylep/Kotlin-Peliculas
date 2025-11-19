package com.example.peliculas_kotlin

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class EditarActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_PELICULA_EDITADA = "pelicula_editada"
        private const val TAG = "EditarActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_editar)

        // LOG: Ver qué hay en el Intent
        Log.d(TAG, "Intent extras: ${intent.extras}")

        // Recibir película
        val pelicula = intent.getSerializableExtra(MainActivity.EXTRA_PELICULA) as? Pelicula

        // LOG: Ver si se recibió la película
        Log.d(TAG, "Película recibida: ${pelicula?.titulo ?: "NULL"}")

        // Verificar si la película es null ANTES de obtener las vistas
        if (pelicula == null) {
            Toast.makeText(this, "Error: No se recibió la película", Toast.LENGTH_LONG).show()
            Log.e(TAG, "ERROR: pelicula es null")
            finish()
            return
        }

        // Obtener referencias a las vistas DESPUÉS de verificar que pelicula no es null
        val etTitulo = findViewById<EditText>(R.id.etNuevoTitulo)
        val btnGuardar = findViewById<Button>(R.id.btnGuardar)
        val btnCancelar = findViewById<Button>(R.id.btnCancelar)

        // Mostrar título
        etTitulo.setText(pelicula.titulo)
        Log.d(TAG, "Título establecido en EditText: ${pelicula.titulo}")

        // Guardar
        btnGuardar.setOnClickListener {
            val nuevoTitulo = etTitulo.text.toString().trim()

            Log.d(TAG, "Intentando guardar: '$nuevoTitulo'")

            if (nuevoTitulo.isEmpty()) {
                Toast.makeText(this, "El título no puede estar vacío", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val peliculaEditada = pelicula.copy(titulo = nuevoTitulo)

            Log.d(TAG, "Película editada: ${peliculaEditada.titulo}")

            val resultado = Intent().apply {
                putExtra(EXTRA_PELICULA_EDITADA, peliculaEditada)
            }
            setResult(Activity.RESULT_OK, resultado)
            Toast.makeText(this, "Guardado: $nuevoTitulo", Toast.LENGTH_SHORT).show()
            finish()
        }

        // Cancelar
        btnCancelar.setOnClickListener {
            Log.d(TAG, "Cancelado por el usuario")
            finish()
        }
    }
}