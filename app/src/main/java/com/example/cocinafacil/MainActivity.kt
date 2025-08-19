package com.example.cocinafacil

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.fragment.app.Fragment
import com.example.cocinafacil.databinding.ActivityMainBinding
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.navigation.NavigationView
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener {

    private lateinit var binding: ActivityMainBinding
    private lateinit var fabAgregar: FloatingActionButton
    private lateinit var btnPerfil: ImageButton
    private lateinit var bottomNav: BottomNavigationView
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navView: NavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        fabAgregar = binding.fabAgregar
        btnPerfil = binding.btnPerfil
        bottomNav = binding.bottomNavigationView
        drawerLayout = findViewById(R.id.drawerLayout)
        navView = findViewById(R.id.navView)

        configurarMenuLateral()

        navView.setNavigationItemSelectedListener(this)

        actualizarHeaderUsuario()
        cambiarFragmento(ParaTiFragment())

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_para_ti -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragmentContainer, ParaTiFragment())
                        .commit()
                    true
                }

                R.id.nav_navegar -> {
                    cambiarFragmento(NavegarFragment())
                    true
                }
                else -> false
            }
        }

        fabAgregar.setOnClickListener {
            val prefs = getSharedPreferences("datos_usuario", MODE_PRIVATE)
            val esInvitado = prefs.getBoolean("modoInvitado", false)

            if (esInvitado) {
                Toast.makeText(this, "Debes iniciar sesión para agregar recetas", Toast.LENGTH_SHORT).show()
            } else {
                val intent = Intent(this, AgregarRecetaActivity::class.java)
                startActivity(intent)
                overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
            }
        }

        btnPerfil.setOnClickListener {
            drawerLayout.openDrawer(GravityCompat.END)
        }

        lifecycleScope.launch(Dispatchers.IO) {
            val db = RecetaDatabase.getDatabase(this@MainActivity)
            val recetasLocales = db.recetaDao().obtenerTodasLasRecetasSinLive().map { it.nombre }.toSet()

            val prefs = getSharedPreferences("descargas", MODE_PRIVATE)
            val descargadas = prefs.getStringSet("recetas_descargadas", emptySet()) ?: emptySet()

            // Filtrar solo las que siguen existiendo
            val recetasValidas = descargadas.intersect(recetasLocales)

            prefs.edit().putStringSet("recetas_descargadas", recetasValidas).apply()
        }

    }

    override fun onResume() {
        super.onResume()
        actualizarHeaderUsuario()

        val fragmentActual = supportFragmentManager.findFragmentById(R.id.fragmentContainer)
        if (fragmentActual is ParaTiFragment) {
            fragmentActual.onResume() // Fuerza la recarga
        }
    }


    private fun cambiarFragmento(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .setCustomAnimations(android.R.animator.fade_in, android.R.animator.fade_out)
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }

    private fun cargarRecetas() {
        val firestore = com.google.firebase.firestore.FirebaseFirestore.getInstance()

        firestore.collection("recetas")
            .get()
            .addOnSuccessListener { result ->
                val recetas = mutableListOf<Receta>()
                for (document in result) {
                    val receta = document.toObject(Receta::class.java)
                    recetas.add(receta)
                }
            }
    }


    private fun mostrarDialogoIniciarSesion() {
        AlertDialog.Builder(this)
            .setTitle("Iniciar sesión")
            .setMessage("Debes iniciar sesión para acceder a tu perfil.")
            .setPositiveButton("Iniciar sesión") { _, _ ->
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun actualizarHeaderUsuario() {
        val prefs = getSharedPreferences("datos_usuario", MODE_PRIVATE)
        val esInvitado = prefs.getBoolean("modoInvitado", false)
        val header = navView.getHeaderView(0)

        val txtUsuario = header.findViewById<TextView>(R.id.txtHeaderUsuario)
        val txtMensaje = header.findViewById<TextView>(R.id.txtHeaderMensaje)

        if (esInvitado) {
            txtUsuario.text = "Sesión no iniciada"
            txtMensaje.text = "Inicia sesión para acceder a tus recetas"
        } else {
            val usuario = FirebaseAuth.getInstance().currentUser
            if (usuario != null) {
                val correo = usuario.email ?: ""
                val nombre = usuario.displayName ?: "Usuario"

                txtUsuario.text = nombre
                txtMensaje.text = correo
            } else {
                txtUsuario.text = "Sesión no iniciada"
                txtMensaje.text = "Inicia sesión para acceder a tus recetas"
            }
        }
    }

    private fun configurarMenuLateral() {
        val prefs = getSharedPreferences("datos_usuario", MODE_PRIVATE)
        val esInvitado = prefs.getBoolean("modoInvitado", false)

        navView.menu.clear()
        if (esInvitado) {
            navView.inflateMenu(R.menu.menu_lateral_invitado)
        } else {
            navView.inflateMenu(R.menu.menu_lateral_usuario)
        }
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        drawerLayout.closeDrawer(GravityCompat.END)
        when (item.itemId) {
            R.id.menuPerfil -> {
                val intent = Intent(this, PerfilActivity::class.java)
                startActivity(intent)
            }
            R.id.menuMisRecetas -> {
                val intent = Intent(this, MisRecetasActivity::class.java)
                startActivity(intent)
            }
            R.id.menuFavoritos -> {
                val intent = Intent(this, FavoritosActivity::class.java)
                startActivity(intent)
            }
            R.id.menuDescargadas -> {
                val intent = Intent(this, DescargadasActivity::class.java)
                startActivity(intent)
            }
            R.id.menuCerrarSesion -> {
                FirebaseAuth.getInstance().signOut()

                val prefs = getSharedPreferences("datos_usuario", MODE_PRIVATE)
                prefs.edit().clear().apply()

                startActivity(Intent(this, LoginActivity::class.java))
                finish()
            }
            R.id.menuIniciarSesion -> {
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
            }
            R.id.item_ir_login -> {
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
            }
        }
        return true
    }

}
