package com.example.vaivoltaapp.Activity

import android.app.ProgressDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.vaivoltaapp.databinding.ActivityRegisterBinding
import com.example.vaivoltaapp.utils.MaskEditUtil
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.storage.FirebaseStorage
import java.text.SimpleDateFormat
import java.util.*
import kotlin.collections.HashMap


class RegisterActivity : AppCompatActivity() {

    //view binding
    private lateinit var binding:ActivityRegisterBinding

    //firebase auth
    private lateinit var firebaseAuth: FirebaseAuth

    //progress dialog
    private lateinit var progressDialog: ProgressDialog

    private lateinit var ImageUri: Uri


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        //init firebase auth
        firebaseAuth = FirebaseAuth.getInstance()

        //init progress dialog
        progressDialog = ProgressDialog(this)
        progressDialog.setTitle("Por favor, aguarde...")
        progressDialog.setCanceledOnTouchOutside(false)

        //botão de voltar
        binding.backBtn.setOnClickListener{
            onBackPressed()
        }

        //binding.imageProfineIv.setOnClickListener{
        //    selectImage()
        //}

        //begin register
        binding.registerBtn.setOnClickListener{
            validateData()
        }
        //Mask
        binding.cpfEt.addTextChangedListener(MaskEditUtil.mask(binding.cpfEt, MaskEditUtil.FORMAT_CPF));
        binding.phoneEt.addTextChangedListener(MaskEditUtil.mask(binding.phoneEt, MaskEditUtil.FORMAT_PHONE));
    }


    private fun uploadImage() {
        progressDialog.setMessage("Subindo arquivo...")
        progressDialog.setCancelable(false)
        progressDialog.show()

        val formatter = SimpleDateFormat("yyyy_MM_dd_HH_mm_ss", Locale.getDefault())
        val now = Date()
        val fileName = formatter.format(now)
        val storageReference = FirebaseStorage.getInstance().getReference("image/$fileName")

        storageReference.putFile(ImageUri).
        addOnSuccessListener {

            binding.imageProfineIv.setImageURI(null)
            Toast.makeText(
                this@RegisterActivity,
                "Upload Realizado com Sucesso!",
                Toast.LENGTH_SHORT
            ).show()
            if (progressDialog.isShowing) progressDialog.dismiss()


        }.addOnFailureListener{

            if(progressDialog.isShowing) progressDialog.dismiss()
            Toast.makeText(this@RegisterActivity, "Falha", Toast.LENGTH_SHORT).show()

        }
    }

    private fun selectImage(){

        val intent = Intent()
        intent.type = "image/*"
        intent.action = Intent.ACTION_GET_CONTENT

        startActivityForResult(intent, 100)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if(requestCode == 100 && resultCode == RESULT_OK){
            ImageUri = data?.data!!
            binding.imageProfineIv.setImageURI(ImageUri)
        }

    }

    private var firstName = ""
    private var lastName = ""
    private var phoneNumber = ""
    private var email = ""
    private var cpf = ""
    private var password = ""
    //private var imageProfile = ""



    private fun validateData() {
        //Entrada dos dados
        firstName = binding.firstNameEt.text.toString().trim()
        lastName = binding.lastNameEt.text.toString().trim()
        email = binding.emailEt.text.toString().trim()
        phoneNumber = binding.phoneEt.text.toString().trim()
        cpf = binding.cpfEt.text.toString().trim()
        password = binding.passwordEt.text.toString().trim()
        val cPassword = binding.cPasswordEt.text.toString().trim()
        //imageProfile = binding.imageProfineIv.imageAlpha.toString().trim()


        //Validando os dados
        if(firstName.isEmpty()){
            Toast.makeText( this, "Insira seu primeiro nome...", Toast.LENGTH_SHORT).show()
        }
        else if(lastName.isEmpty()){
            Toast.makeText( this, "Insira seu segundo nome...", Toast.LENGTH_SHORT).show()
        }
        else if(!Patterns.EMAIL_ADDRESS.matcher(email).matches()){
            Toast.makeText( this, "Padrão de email inválido...", Toast.LENGTH_SHORT).show()
        }
        else if(phoneNumber.isEmpty()){
            Toast.makeText( this, "Insira seu telefone...", Toast.LENGTH_SHORT).show()
        }
        else if(cpf.isEmpty()){
            Toast.makeText( this, "Insira seu CPF...", Toast.LENGTH_SHORT).show()
        }
        else if(password.isEmpty()){
            Toast.makeText( this, "Insira a senha...", Toast.LENGTH_SHORT).show()
        }
        else if(cPassword.isEmpty()){
            Toast.makeText( this, "Confirme a senha...", Toast.LENGTH_SHORT).show()
        }
        else if(password != cPassword){
                Toast.makeText( this, "Senhas diferentes...", Toast.LENGTH_SHORT).show()
        }
        //else if(imageProfile.isEmpty()){
        //    Toast.makeText( this, "Confirme a senha...", Toast.LENGTH_SHORT).show()
        //}
        else{
            createUserAccount()
        }

    }
    //Criando conta
    private fun createUserAccount() {
        progressDialog.setMessage("Criando a conta...")
        progressDialog.show()

        firebaseAuth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener {
            updateUserInfo()
            }
            .addOnFailureListener{ e->
                progressDialog.dismiss()
                Toast.makeText( this, "Erro na criação de conta por ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun updateUserInfo() {
        progressDialog.setMessage("Salvando informações do usuário...")

        val timestamp = System.currentTimeMillis()

        val uid = firebaseAuth.uid

        //removendo a mascara dos campos
        cpf = cpf.replace(("[^\\w\\d ]").toRegex(), "")
        phoneNumber = phoneNumber.replace(("[^\\w\\d ]").toRegex(), "")

        //dados add no bd
        val hashMap: HashMap<String, Any?> = HashMap()
        hashMap["uid"] = uid
        hashMap["email"] = email
        hashMap["firstName"] = firstName
        hashMap["lastName"] = lastName
        hashMap["phoneNumber"] = phoneNumber
        hashMap["cpf"] = cpf
        hashMap["userType"] = "user"
        hashMap["timestamp"] = timestamp

        //inserir no banco de dados
        val ref = FirebaseDatabase.getInstance().getReference("Users")
        ref.child(uid!!)
            .setValue(hashMap)
            .addOnSuccessListener {
                progressDialog.dismiss()
                //uploadImage()
                Toast.makeText( this, "Conta criada...", Toast.LENGTH_SHORT).show()
                firebaseAuth.signOut()
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
            }
            .addOnFailureListener { e->
                progressDialog.dismiss()
                Toast.makeText( this, "Erro ao salvar info do usuário por ${e.message}", Toast.LENGTH_SHORT).show()

            }
    }
}

