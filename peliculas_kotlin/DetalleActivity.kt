package com.example.peliculas_kotlin

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.peliculas_kotlin.databinding.ActivityDetalleBinding

class DetalleActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetalleBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetalleBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Recibir película
        val pelicula = intent.getSerializableExtra(MainActivity.EXTRA_PELICULA) as? Pelicula

        // Mostrar datos
        pelicula?.let {
            binding.tvDetalleTitulo.text = it.titulo
            binding.ivDetalleFoto.setImageResource(it.foto)
            binding.tvDetalleDescripcion.text = it.descripcion

            // Información adicional en una línea
            val info = "Año: ${it.anio} | Duración: ${it.duracion} min | País: ${it.pais}"
            binding.tvDetalleInfo.text = info
        }
    }
}