package com.example.cocinafacil

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.fragment.app.Fragment
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.GoogleAuthProvider

class LoginRegisterFragment : Fragment() {

    private lateinit var layoutLogin: LinearLayout
    private lateinit var layoutRegistro: LinearLayout
    private lateinit var auth: FirebaseAuth
    private lateinit var googleSignInClient: GoogleSignInClient
    private val RC_GOOGLE_SIGN_IN = 9001
    private var modoRegistro = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_login_register, container, false)

        auth = FirebaseAuth.getInstance()

        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()

        googleSignInClient = GoogleSignIn.getClient(requireActivity(), gso)

        layoutLogin = view.findViewById(R.id.layoutLogin)
        layoutRegistro = view.findViewById(R.id.layoutRegistro)

        val btnCerrar = view.findViewById<ImageButton>(R.id.btnCerrarLogin)

        // --- LOGIN ---
        val inputEmail = view.findViewById<TextInputEditText>(R.id.inputEmail)
        val inputPassword = view.findViewById<TextInputEditText>(R.id.inputPassword)
        val btnLogin = view.findViewById<TextView>(R.id.btnLogin)
        val msgError = view.findViewById<TextView>(R.id.msgError)
        val btnFacebook = view.findViewById<TextView>(R.id.btnFacebook)
        val btnGoogle = view.findViewById<LinearLayout>(R.id.btnGoogle)
        val btnInvitado = view.findViewById<TextView>(R.id.btnInvitado)
        val btnCambiarARegistro = view.findViewById<TextView>(R.id.btnCambiarARegistro)

        btnLogin.setOnClickListener {
            val correo = inputEmail.text.toString().trim()
            val clave = inputPassword.text.toString().trim()

            if (correo.isEmpty() || clave.isEmpty()) {
                msgError.text = "Completa todos los campos"
                msgError.visibility = View.VISIBLE
            } else {
                auth.signInWithEmailAndPassword(correo, clave)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            val prefs = requireContext().getSharedPreferences("datos_usuario", Context.MODE_PRIVATE)
                            prefs.edit()
                                .putBoolean("yaInicioSesion", true)
                                .putBoolean("modoInvitado", false)
                                .putString("correo", correo)
                                .apply()
                            irAMain()
                        } else {
                            msgError.text = "Error: ${task.exception?.message}"
                            msgError.visibility = View.VISIBLE
                        }
                    }
            }
        }

        btnFacebook.setOnClickListener {
            guardarSesionSimulada("Usuario Facebook", "fb@ejemplo.com")
            irAMain()
        }

        btnGoogle.setOnClickListener {
            iniciarSesionConGoogle()
        }

        btnInvitado.setOnClickListener {
            val prefs = requireContext().getSharedPreferences("datos_usuario", Context.MODE_PRIVATE)
            prefs.edit()
                .putBoolean("yaInicioSesion", true)
                .putBoolean("modoInvitado", true)
                .apply()
            irAMain()
        }

        btnCambiarARegistro.setOnClickListener {
            mostrarRegistro()
        }

        // --- REGISTRO ---
        val inputNombre = view.findViewById<TextInputEditText>(R.id.inputNombre)
        val inputEmailReg = view.findViewById<TextInputEditText>(R.id.inputEmailRegistro)
        val inputPassReg = view.findViewById<TextInputEditText>(R.id.inputPasswordRegistro)
        val inputConfirmar = view.findViewById<TextInputEditText>(R.id.inputConfirmarPassword)
        val btnRegistro = view.findViewById<TextView>(R.id.btnRegistro)
        val btnCambiarALogin = view.findViewById<TextView>(R.id.btnCambiarALogin)
        val btnFacebookReg = view.findViewById<TextView>(R.id.btnFacebookRegistro)
        val btnGoogleReg = view.findViewById<LinearLayout>(R.id.btnGoogleRegistro)

        btnRegistro.setOnClickListener {
            val nombre = inputNombre.text.toString().trim()
            val email = inputEmailReg.text.toString().trim()
            val pass = inputPassReg.text.toString().trim()
            val confirmar = inputConfirmar.text.toString().trim()

            if (nombre.isEmpty() || email.isEmpty() || pass.isEmpty() || confirmar.isEmpty()) {
                Toast.makeText(requireContext(), "Completa todos los campos", Toast.LENGTH_SHORT).show()
            } else if (pass != confirmar) {
                Toast.makeText(requireContext(), "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show()
            } else {
                auth.createUserWithEmailAndPassword(email, pass)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            val prefs = requireContext().getSharedPreferences("datos_usuario", Context.MODE_PRIVATE)
                            prefs.edit()
                                .putBoolean("yaInicioSesion", true)
                                .putBoolean("modoInvitado", false)
                                .putString("correo", email)
                                .putString("nombre", nombre)
                                .apply()
                            Toast.makeText(requireContext(), "Registro exitoso", Toast.LENGTH_SHORT).show()
                            irAMain()
                        } else {
                            Toast.makeText(requireContext(), "Error: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                        }
                    }
            }
        }

        btnFacebookReg.setOnClickListener {
            guardarSesionSimulada("Usuario Facebook", "fb@ejemplo.com")
            Toast.makeText(requireContext(), "Registro con Facebook (simulado)", Toast.LENGTH_SHORT).show()
            irAMain()
        }

        btnGoogleReg.setOnClickListener {
            iniciarSesionConGoogle()
        }

        btnCambiarALogin.setOnClickListener {
            mostrarLogin()
        }

        btnCerrar.setOnClickListener {
            val prefs = requireContext().getSharedPreferences("datos_usuario", Context.MODE_PRIVATE)
            prefs.edit().putBoolean("yaInicioSesion", false).apply()
            requireActivity().recreate()
        }

        return view
    }

    private fun iniciarSesionConGoogle() {
        val signInIntent = googleSignInClient.signInIntent
        startActivityForResult(signInIntent, RC_GOOGLE_SIGN_IN)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == RC_GOOGLE_SIGN_IN) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            try {
                val account = task.getResult(ApiException::class.java)
                firebaseAuthConGoogle(account)
            } catch (e: ApiException) {
                Toast.makeText(context, "Error al iniciar sesión con Google", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun firebaseAuthConGoogle(account: GoogleSignInAccount) {
        val credential = GoogleAuthProvider.getCredential(account.idToken, null)
        FirebaseAuth.getInstance().signInWithCredential(credential)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val usuario = FirebaseAuth.getInstance().currentUser
                    val prefs = requireContext().getSharedPreferences("datos_usuario", Context.MODE_PRIVATE)
                    prefs.edit()
                        .putBoolean("yaInicioSesion", true)
                        .putBoolean("modoInvitado", false)
                        .putString("correo", usuario?.email)
                        .putString("nombre", usuario?.displayName)
                        .apply()
                    irAMain()
                } else {
                    Toast.makeText(context, "Error al autenticar con Firebase", Toast.LENGTH_SHORT).show()
                }
            }
    }

    private fun mostrarRegistro() {
        layoutLogin.animate().alpha(0f).setDuration(200).withEndAction {
            layoutLogin.visibility = View.GONE
            layoutRegistro.alpha = 0f
            layoutRegistro.visibility = View.VISIBLE
            layoutRegistro.animate().alpha(1f).setDuration(200).start()
        }.start()
        view?.findViewById<ImageButton>(R.id.btnCerrarLogin)?.visibility = View.GONE
        modoRegistro = true
    }

    private fun mostrarLogin() {
        layoutRegistro.animate().alpha(0f).setDuration(200).withEndAction {
            layoutRegistro.visibility = View.GONE
            layoutLogin.alpha = 0f
            layoutLogin.visibility = View.VISIBLE
            layoutLogin.animate().alpha(1f).setDuration(200).start()
        }.start()
        view?.findViewById<ImageButton>(R.id.btnCerrarLogin)?.visibility = View.VISIBLE
        modoRegistro = false
    }

    private fun guardarSesionSimulada(nombre: String, correo: String) {
        val prefs = requireContext().getSharedPreferences("datos_usuario", Context.MODE_PRIVATE)
        prefs.edit()
            .putBoolean("yaInicioSesion", true)
            .putBoolean("modoInvitado", false)
            .putString("nombre", nombre)
            .putString("correo", correo)
            .apply()
    }

    private fun irAMain() {
        startActivity(Intent(requireContext(), MainActivity::class.java))
        requireActivity().finish()
    }
}
