package com.example.vaivoltaapp.Activity

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import com.example.vaivoltaapp.databinding.ActivityChangePasswordBinding
import com.example.vaivoltaapp.utils.MockSession
import com.google.firebase.auth.FirebaseAuth

class ChangePasswordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChangePasswordBinding

    private lateinit var firebaseAuth: FirebaseAuth


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChangePasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)
        //Autenticação de usuário do Firebase
        firebaseAuth = FirebaseAuth.getInstance()
        checkUser()

        //botão de voltar
        binding.backPasswordBtn.setOnClickListener {
            onBackPressed()
        }

        binding.saveNewPasswordBtn.setOnClickListener {
            Toast.makeText( this, "Botão em Desenvolvimento", Toast.LENGTH_SHORT).show()
        }
    }

    //Autenticação de usuário do Firebase
    private fun checkUser() {
        if (MockSession.active) return

        val firebaseUser = firebaseAuth.currentUser
        if (firebaseUser == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            Toast.makeText(this, "Usuário Não Encontrado", Toast.LENGTH_SHORT).show()
            finish()
        } else {

        }
    }
}