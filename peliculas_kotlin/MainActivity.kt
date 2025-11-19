package com.example.peliculas_kotlin

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.ContextMenu
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.peliculas_kotlin.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity(), SwipeRefreshLayout.OnRefreshListener {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: PeliculaAdapter
    private var listaDePeliculas: MutableList<Pelicula> = mutableListOf()
    private var peliculaSeleccionada: Pelicula? = null
    private var posicionSeleccionada: Int = -1
    private lateinit var dbHelper: DBOpenHelper
    private var listaVacia = false

    companion object {
        private const val MENU_ELIMINAR = 1
        private const val MENU_EDITAR = 2
        const val EXTRA_PELICULA = "pelicula_seleccionada"
    }

    private val editarLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val peliculaEditada = result.data?.getSerializableExtra(EditarActivity.EXTRA_PELICULA_EDITADA) as? Pelicula

            peliculaEditada?.let {
                if (posicionSeleccionada != -1 && posicionSeleccionada < listaDePeliculas.size) {
                    // Actualizar en la base de datos
                    dbHelper.actualizarPelicula(it)

                    // Actualizar en la lista
                    listaDePeliculas[posicionSeleccionada] = it
                    adapter.notifyItemChanged(posicionSeleccionada)
                    Toast.makeText(this, "Película actualizada", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Inicializar base de datos
        dbHelper = DBOpenHelper(this)

        // Cargar películas desde la base de datos o inicializarla
        if (dbHelper.estaVacia()) {
            cargarPeliculasIniciales()
        }
        listaDePeliculas = dbHelper.obtenerTodasPeliculas()
        listaVacia = listaDePeliculas.isEmpty()

        // Configurar RecyclerView
        adapter = PeliculaAdapter(
            listaDePeliculas,
            onClickListener = { pelicula -> abrirDetalle(pelicula) },
            onLongClickListener = { pelicula, position ->
                mostrarMenuContextual(pelicula, position)
            }
        )

        binding.rvPeliculas.layoutManager = LinearLayoutManager(this)
        binding.rvPeliculas.adapter = adapter

        // SwipeRefresh
        binding.swipeRefresh.setOnRefreshListener(this)
    }

    private fun cargarPeliculasIniciales() {
        val peliculasIniciales = PeliculaProvider.cargarLista()
        peliculasIniciales.forEach { pelicula ->
            dbHelper.insertarPelicula(pelicula)
        }
    }

    private fun abrirDetalle(pelicula: Pelicula) {
        val intent = Intent(this, DetalleActivity::class.java).apply {
            putExtra(EXTRA_PELICULA, pelicula)
        }
        startActivity(intent)
    }

    private fun mostrarMenuContextual(pelicula: Pelicula, position: Int): Boolean {
        peliculaSeleccionada = pelicula
        posicionSeleccionada = position
        registerForContextMenu(binding.rvPeliculas)
        openContextMenu(binding.rvPeliculas)
        return true
    }

    override fun onCreateContextMenu(menu: ContextMenu?, v: View?, menuInfo: ContextMenu.ContextMenuInfo?) {
        super.onCreateContextMenu(menu, v, menuInfo)
        menu?.setHeaderTitle("Opciones")
        menu?.add(Menu.NONE, MENU_ELIMINAR, 1, "Eliminar")
        menu?.add(Menu.NONE, MENU_EDITAR, 2, "Editar")
    }

    override fun onContextItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            MENU_ELIMINAR -> {
                confirmarEliminar()
                true
            }
            MENU_EDITAR -> {
                abrirEditar()
                true
            }
            else -> super.onContextItemSelected(item)
        }
    }

    private fun confirmarEliminar() {
        peliculaSeleccionada?.let { pelicula ->
            AlertDialog.Builder(this)
                .setTitle("Eliminar película")
                .setMessage("¿Seguro que quieres eliminar '${pelicula.titulo}'?")
                .setPositiveButton("Aceptar") { _, _ ->
                    // Eliminar de la base de datos
                    dbHelper.eliminarPelicula(pelicula.id)

                    // Eliminar del adapter
                    adapter.eliminarPelicula(posicionSeleccionada)
                    listaVacia = listaDePeliculas.isEmpty()
                    Toast.makeText(this, "Película eliminada", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Cerrar", null)
                .show()
        }
    }

    private fun abrirEditar() {
        peliculaSeleccionada?.let { pelicula ->
            val intent = Intent(this, EditarActivity::class.java).apply {
                putExtra(EXTRA_PELICULA, pelicula)
            }
            editarLauncher.launch(intent)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)

        // Configurar SearchView
        val searchItem = menu?.findItem(R.id.action_search)
        val searchView = searchItem?.actionView as? SearchView

        searchView?.queryHint = "Buscar película..."
        searchView?.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                filterList(newText ?: "")
                return true
            }
        })

        return true
    }

    private fun filterList(query: String) {
        if (listaVacia && query.isEmpty()) {
            // Si la lista estaba vacía y se borra el texto, mantener vacía
            return
        }

        val peliculasFiltradas = if (query.isEmpty()) {
            dbHelper.obtenerTodasPeliculas()
        } else {
            dbHelper.buscarPeliculas(query)
        }

        adapter.setFilteredList(peliculasFiltradas)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_eliminar_todo -> {
                confirmarEliminarTodo()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun confirmarEliminarTodo() {
        if (listaDePeliculas.isEmpty()) {
            Toast.makeText(this, "La lista ya está vacía", Toast.LENGTH_SHORT).show()
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Eliminar todas las películas")
            .setMessage("¿Estás seguro de que quieres eliminar la lista completa?")
            .setPositiveButton("Aceptar") { _, _ ->
                // Eliminar de la base de datos
                dbHelper.eliminarTodasPeliculas()

                // Limpiar adapter
                adapter.limpiarLista()
                listaVacia = true
                Toast.makeText(this, "Lista eliminada", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cerrar", null)
            .show()
    }

    override fun onRefresh() {
        if (!listaVacia) {
            // Recargar desde la base de datos
            adapter.recargarLista(dbHelper.obtenerTodasPeliculas())
        } else {
            // Si estaba vacía, recargar las películas iniciales
            cargarPeliculasIniciales()
            adapter.recargarLista(dbHelper.obtenerTodasPeliculas())
            listaVacia = false
        }
        binding.swipeRefresh.isRefreshing = false
        Toast.makeText(this, "Lista recargada", Toast.LENGTH_SHORT).show()
    }
}