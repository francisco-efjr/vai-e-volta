package com.example.vaivoltaapp.Activity

import android.app.ProgressDialog
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import com.example.vaivoltaapp.utils.ApplicationVaieVolta
import com.example.vaivoltaapp.utils.MockSession
import com.example.vaivoltaapp.databinding.ActivityLoginBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class LoginActivity : AppCompatActivity() {

    private lateinit var binding:ActivityLoginBinding

    //firebase auth
    private lateinit var firebaseAuth: FirebaseAuth

    //progress dialog
    private lateinit var progressDialog: ProgressDialog

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        //init firebase auth
        firebaseAuth = FirebaseAuth.getInstance()

        //init progress dialog
        progressDialog = ProgressDialog(this)
        progressDialog.setTitle("Por favor, aguarde...")
        progressDialog.setCanceledOnTouchOutside(false)

        binding.noAccountTv.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
        binding.forgotTv.setOnClickListener {
            Toast.makeText( this, "Funcionalidade não está disponível, aguarde por uma nova versão.", Toast.LENGTH_SHORT).show()
        }

        binding.loginBtn.setOnClickListener {
            if (MockSession.LOGIN_BYPASS) {
                mockLogin()
            } else {
                validateData()
            }
        }
    }

    //Bypass de login (somente debug): entra com o usuário mock, sem Firebase
    private fun mockLogin() {
        MockSession.active = true
        ApplicationVaieVolta.preference.saveIdUser(MockSession.USER_ID)
        Toast.makeText(this, "Login mock: ${MockSession.currentUser["email"]}", Toast.LENGTH_SHORT).show()
        startActivity(Intent(this, DashboardUserActivity::class.java))
        finish()
    }

    private var email = ""
    private var password = ""

    private fun validateData() {
        //entrada de dados
        email = binding.emailEt.text.toString().trim()
        password = binding.passwordEt.text.toString().trim()


        //validando os dados
        if(!Patterns.EMAIL_ADDRESS.matcher(email).matches()){
            Toast.makeText( this, "Formato de email inválido...", Toast.LENGTH_SHORT).show()
        }
        else if(password.isEmpty()){
            Toast.makeText( this, "Insira sua senha...", Toast.LENGTH_SHORT).show()
        }
        else{
            loginUser()
        }
    }

    private fun loginUser() {
        //login - firebase auth
        progressDialog.setMessage("Acessando...")
        progressDialog.show()

        firebaseAuth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                checkUser()
            }
            .addOnFailureListener { e->
                //login falha
                progressDialog.dismiss()
                Toast.makeText( this, "Login falhou por ${e.message}", Toast.LENGTH_SHORT).show()

            }
    }
    //Aunteticando usuário
    private fun checkUser() {
        progressDialog.setMessage("Verificando usuário...")

        val firebaseUser = firebaseAuth.currentUser!!
        ApplicationVaieVolta.preference.saveIdUser(firebaseUser.uid)

        val ref = FirebaseDatabase.getInstance().getReference("Users")
        ref.child(firebaseUser.uid)
            .addListenerForSingleValueEvent(object : ValueEventListener{

                override fun onDataChange(snapshot: DataSnapshot) {
                    progressDialog.dismiss()

                    //tipo de usuario user/admin
                    val userType = snapshot.child("userType").value
                    if(userType == "user"){
                        startActivity(Intent(this@LoginActivity, DashboardUserActivity::class.java))
                        finish()
                    }
                    else if(userType == "admin"){
                        startActivity(Intent(this@LoginActivity, DashboardAdminActivity::class.java))
                        finish()

                    }
                }

                override fun onCancelled(error: DatabaseError) {

                }
            })
    }
}