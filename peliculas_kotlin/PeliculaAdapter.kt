package com.example.peliculas_kotlin

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.peliculas_kotlin.databinding.ItemPeliculaBinding

class PeliculaAdapter(
    private var listaPeliculas: MutableList<Pelicula>,
    private val onClickListener: (Pelicula) -> Unit,
    private val onLongClickListener: (Pelicula, Int) -> Boolean
) : RecyclerView.Adapter<PeliculaAdapter.PeliculaViewHolder>() {

    inner class PeliculaViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val binding = ItemPeliculaBinding.bind(view)

        fun bind(pelicula: Pelicula) {
            binding.tvTitulo.text = pelicula.titulo

            Glide.with(binding.ivFoto.context)
                .load(pelicula.foto)
                .into(binding.ivFoto)

            itemView.setOnClickListener {
                onClickListener(pelicula)
            }

            itemView.setOnLongClickListener {
                onLongClickListener(pelicula, adapterPosition)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PeliculaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_pelicula, parent, false)
        return PeliculaViewHolder(view)
    }

    override fun getItemCount() = listaPeliculas.size

    override fun onBindViewHolder(holder: PeliculaViewHolder, position: Int) {
        holder.bind(listaPeliculas[position])
    }

    fun eliminarPelicula(position: Int) {
        if (position in listaPeliculas.indices) {
            listaPeliculas.removeAt(position)
            notifyItemRemoved(position)
        }
    }

    fun limpiarLista() {
        val itemCount = listaPeliculas.size
        listaPeliculas.clear()
        notifyItemRangeRemoved(0, itemCount)
    }

    fun recargarLista(nuevasPeliculas: List<Pelicula>) {
        listaPeliculas.clear()
        listaPeliculas.addAll(nuevasPeliculas)
        notifyDataSetChanged()
    }

    // Método para filtrar la lista
    fun setFilteredList(peliculasFiltradas: List<Pelicula>) {
        listaPeliculas.clear()
        listaPeliculas.addAll(peliculasFiltradas)
        notifyDataSetChanged()
    }
}