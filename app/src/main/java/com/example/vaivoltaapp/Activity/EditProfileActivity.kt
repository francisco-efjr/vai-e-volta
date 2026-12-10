package com.example.vaivoltaapp.Activity


import android.app.Activity
import android.app.ProgressDialog
import android.content.ContentValues
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.text.Editable
import android.view.Menu
import android.widget.PopupMenu
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.vaivoltaapp.R
import com.example.vaivoltaapp.utils.ApplicationVaieVolta
import com.example.vaivoltaapp.databinding.ActivityEditProfileBinding
import com.example.vaivoltaapp.model.ModelProfile
import com.example.vaivoltaapp.utils.MaskEditUtil
import com.example.vaivoltaapp.utils.MockSession
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.storage.FirebaseStorage

class EditProfileActivity : AppCompatActivity() {
    //Pegar dados da tela EditProfile
    private lateinit var binding: ActivityEditProfileBinding
    //Autenticação firebase
    private lateinit var firebaseAuth: FirebaseAuth
    //progress dialog
    private lateinit var progressDialog: ProgressDialog

    private var firstName = ""
    private var lastName = ""
    private var phoneNumber = ""
    private var emailUser = ""
    private var cpf = ""

    //image uri (which we will pick)
    private var imageUri: Uri?= null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)
        //Autenticação firebase
        firebaseAuth = FirebaseAuth.getInstance()
        checkUser()
        //botão de voltar
        binding.backBtn.setOnClickListener {
            onBackPressed()
        }
        //abrir tela para alterar a senha do usuário
        binding.changePasswordBtn.setOnClickListener {
            startActivity(Intent(this, ChangePasswordActivity::class.java))
        }
        //salvar edição de dados
        binding.saveEditBtn.setOnClickListener {
            validateData()
        }
        //clicar e pegar uma image da galeria
        binding.profileIv.setOnClickListener{
            showImageAttachMenu()
        }
        //Mask
        binding.cpfEt.addTextChangedListener(MaskEditUtil.mask(binding.cpfEt, MaskEditUtil.FORMAT_CPF))
        binding.phoneEt.addTextChangedListener(MaskEditUtil.mask(binding.phoneEt, MaskEditUtil.FORMAT_PHONE))
    }

    //Autenticação de usuário
    private fun checkUser() {
        if (MockSession.active) {
            val user = MockSession.currentUser
            binding.emailEt.hint = "${user["email"]}"
            binding.firstNameEt.text = Editable.Factory.getInstance().newEditable("${user["firstName"]}")
            binding.lastNameEt.text = Editable.Factory.getInstance().newEditable("${user["lastName"]}")
            binding.phoneEt.text = Editable.Factory.getInstance().newEditable("${user["phoneNumber"]}")
            binding.cpfEt.hint = "${user["cpf"]}"
            cpf = "${user["cpf"]}"
            emailUser = "${user["email"]}"
            return
        }

        val firebaseUser = firebaseAuth.currentUser
        if (firebaseUser == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            Toast.makeText( this, "Usuário não foi encontrado.", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            //Inserindo informações do usuário
            val email = firebaseUser.email
            binding.emailEt.hint = email

            //Carregando nome do usuário
            val profile = ModelProfile()

            val ref = FirebaseDatabase.getInstance().getReference("Users").child(ApplicationVaieVolta.preference.getIdUser()!!)
            ref.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    //clear list before starting adding data into it
                    val model = snapshot.getValue(ModelProfile::class.java)

                    //setup adapter
                    binding.firstNameEt.text = Editable.Factory.getInstance().newEditable(model!!.firstName)
                    binding.lastNameEt.text = Editable.Factory.getInstance().newEditable(model!!.lastName)
                    binding.phoneEt.text =Editable.Factory.getInstance().newEditable(model!!.phoneNumber)
                    val profileImage = "${snapshot.child("profileImage").value}"
                    binding.cpfEt.hint = model.cpf
                    cpf = model.cpf
                    emailUser = model.email

                    //set image
                    try {
                        Glide.with(this@EditProfileActivity)
                            .load(profileImage)
                            .placeholder(R.drawable.profile_gray)
                            .into(binding.profileIv)
                    }
                    catch (e: Exception){

                    }

                }
                override fun onCancelled(error: DatabaseError) {

                }
            })
        }


    }
    private fun showImageAttachMenu(){
        //setup popup menu
        val popupMenu = PopupMenu(this, binding.profileIv)
        popupMenu.menu.add(Menu.NONE, 0, 1, "Camera")
        popupMenu.menu.add(Menu.NONE, 1, 1, "Gallery")
        popupMenu.show()

        //handle popup menu item click

        popupMenu.setOnMenuItemClickListener {item->
            //get id of clicked item
            val id = item.itemId
            if(id == 0){
                //camera clicked
                pickImageCamera()
            }
            else if (id==1){
                //Galery clicked
                pickImageGallery()
            }
            true
        }
    }

    private fun pickImageCamera() {
        //intent to pick image from camera
        val values = ContentValues()
        values.put(MediaStore.Images.Media.TITLE, "Temp_Title")
        values.put(MediaStore.Images.Media.DESCRIPTION, "Temp_Description")

        imageUri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)

        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        intent.putExtra(MediaStore.EXTRA_OUTPUT, imageUri)
        cameraActivityResultLauncher.launch(intent)
    }

    private fun pickImageGallery() {
        //intent to pick image from gallery
        val intent = Intent(Intent.ACTION_PICK)
        intent.type = "image/*"
        galleryActivityResultLauncher.launch(intent)
    }

    private val cameraActivityResultLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
        ActivityResultCallback<ActivityResult> {result ->
            //get uri of image
            if(result.resultCode == Activity.RESULT_OK){
                val data = result.data
                //imageUri = data!!.data

                //set to imageView
                binding.profileIv.setImageURI(imageUri)
            }
            else{
                //cancelled
                Toast.makeText(this, "Cancelled", Toast.LENGTH_SHORT).show()
            }
        }
    )

    private val galleryActivityResultLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
        ActivityResultCallback<ActivityResult> { result ->
            //get uri of image
            if(result.resultCode == RESULT_OK){
                val data = result.data
                imageUri = data!!.data

                //set to imageView
                binding.profileIv.setImageURI(imageUri)
            }
            else{
                //cancelled
                Toast.makeText(this, "Cancelled", Toast.LENGTH_SHORT).show()
            }
        }
    )

    private fun validateData() {
        //Entrada dos dados
        firstName = binding.firstNameEt.text.toString().trim()
        lastName = binding.lastNameEt.text.toString().trim()
        phoneNumber = binding.phoneEt.text.toString().trim()


        //Validando os dados
        if(firstName.isEmpty()){
            Toast.makeText( this, "Insira seu primeiro nome...", Toast.LENGTH_SHORT).show()
        }
        else if(lastName.isEmpty()){
            Toast.makeText( this, "Insira seu segundo nome...", Toast.LENGTH_SHORT).show()
        }
        else if(phoneNumber.isEmpty()){
            Toast.makeText( this, "Insira seu telefone...", Toast.LENGTH_SHORT).show()
        }
        else if (MockSession.active) {
            //Mock: salva só na memória (sem upload de imagem)
            MockSession.currentUser["firstName"] = firstName
            MockSession.currentUser["lastName"] = lastName
            MockSession.currentUser["phoneNumber"] = phoneNumber
            Toast.makeText( this, "Dados Atualizados com sucesso!", Toast.LENGTH_SHORT).show()
        }
        else{
            if(imageUri == null){
                //need to update without image
                updateUserInfo("")
            }
            else{
                //need to upload with image
                uploadImage()
            }
        }
    }

    private fun uploadImage() {
        progressDialog.setMessage("Uploading profile image")
        progressDialog.show()

        //image path and name, use uid to replace previous
        val filePathAndName = "ProfileImages/"+firebaseAuth.uid

        //storage references
        val reference = FirebaseStorage.getInstance().getReference(filePathAndName)
        reference.putFile(imageUri!!)
            .addOnSuccessListener { taskSnapshot->
                //image uploaded, get url of uploaded image

                val uriTask: Task<Uri> = taskSnapshot.storage.downloadUrl
                while (!uriTask.isSuccessful);
                val uploadedImageUrl = "${uriTask.result}"

                updateUserInfo(uploadedImageUrl)
            }
            .addOnFailureListener{e->
                //failed to upload image
                progressDialog.dismiss()
                Toast.makeText(this, "Falha ao fazer upload da image por ${e.message}", Toast.LENGTH_SHORT).show()
            }

    }

    private fun updateUserInfo(uploadedImageUrl: String) {
        Toast.makeText( this, "Dados Atualizados com sucesso!", Toast.LENGTH_SHORT).show()

        val timestamp = System.currentTimeMillis()

        val uid = firebaseAuth.uid

        //removendo a mascara dos campos
        phoneNumber = phoneNumber.replace(("[^\\w\\d ]").toRegex(), "")

        //dados add no bd
        val hashMap: HashMap<String, Any?> = HashMap()
        hashMap["uid"] = uid
        hashMap["email"] = emailUser
        hashMap["firstName"] = firstName
        hashMap["lastName"] = lastName
        hashMap["phoneNumber"] = phoneNumber
        hashMap["cpf"] = cpf
        hashMap["userType"] = "user"
        hashMap["timestamp"] = timestamp
        if (imageUri != null){
            hashMap["profileImage"] = uploadedImageUrl
        }

        //inserir no banco de dados
        val ref = FirebaseDatabase.getInstance().getReference("Users")
        ref.child(uid!!)
            .setValue(hashMap)
            .addOnSuccessListener {
                Toast.makeText( this, "Dados Atualizados com sucesso!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e->
                Toast.makeText( this, "Erro ao salvar info do usuário por ${e.message}", Toast.LENGTH_SHORT).show()

            }
    }

}






