package com.example.cocinafacil

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.FrameLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity() {

    private lateinit var layoutBienvenida: ScrollView
    private lateinit var fragmentContainer: FrameLayout
    private lateinit var btnEmpezar: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        layoutBienvenida = findViewById(R.id.layoutBienvenida)
        fragmentContainer = findViewById(R.id.fragmentContainer)
        btnEmpezar = findViewById(R.id.btnEmpezar)

        val userActual = FirebaseAuth.getInstance().currentUser

        if (userActual != null) {
            // si el usuario ya está autenticado lo mandamos a Main directamente
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        layoutBienvenida.visibility = View.VISIBLE
        fragmentContainer.visibility = View.GONE

        btnEmpezar.setOnClickListener {
            layoutBienvenida.animate().alpha(0f).setDuration(300).withEndAction {
                layoutBienvenida.visibility = View.GONE
                fragmentContainer.alpha = 0f
                fragmentContainer.visibility = View.VISIBLE
                fragmentContainer.animate().alpha(1f).setDuration(300).start()

                supportFragmentManager.beginTransaction()
                    .replace(R.id.fragmentContainer, LoginRegisterFragment())
                    .commit()
            }.start()
        }
    }
}
