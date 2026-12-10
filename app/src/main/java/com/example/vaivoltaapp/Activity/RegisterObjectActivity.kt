package com.example.vaivoltaapp.Activity

import android.app.AlertDialog
import android.app.ProgressDialog
import android.content.ContentValues.TAG
import android.content.Intent
import android.net.Uri
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import com.example.vaivoltaapp.databinding.ActivityRegisterObjectBinding
import com.example.vaivoltaapp.model.ModelCategory
import com.example.vaivoltaapp.utils.MaskEditUtil
import com.example.vaivoltaapp.utils.MockSession
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.storage.FirebaseStorage
import java.text.SimpleDateFormat
import java.util.*
import kotlin.collections.HashMap


class RegisterObjectActivity : AppCompatActivity() {

    //view binding
    private lateinit var binding:ActivityRegisterObjectBinding

    //firebase auth
    private lateinit var firebaseAuth: FirebaseAuth

    //progress dialog
    private lateinit var progressDialog: ProgressDialog

    private lateinit var ImageUri: Uri

    private lateinit var categoryArrayList: ArrayList<ModelCategory>


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterObjectBinding.inflate(layoutInflater)
        setContentView(binding.root)

        //init firebase auth
        firebaseAuth = FirebaseAuth.getInstance()
        loadPdfCategories()

        //init progress dialog
        progressDialog = ProgressDialog(this)
        progressDialog.setTitle("Por favor, aguarde...")
        progressDialog.setCanceledOnTouchOutside(false)
        progressDialog.dismiss()

        //botão de voltar
        binding.backBtn.setOnClickListener{
            onBackPressed()
        }

//        binding.imageViewEt.setOnClickListener{
//            selectImage()
//        }

        //begin register
        binding.createObjectBtn.setOnClickListener{
            validateData()
        }

        //handle click, show category pick dialog
        binding.categoryEt.setOnClickListener {
            categoryPickDialog()
        }
        //Mask
        binding.pricePerDayEt.removeTextChangedListener(MaskEditUtil.mask(binding.pricePerDayEt, MaskEditUtil.FORMAT_PRICE));
        binding.pricePerDayEt.addTextChangedListener(MaskEditUtil.mask(binding.pricePerDayEt, MaskEditUtil.FORMAT_PRICE));
        binding.priceFineADayEt.addTextChangedListener(MaskEditUtil.mask(binding.priceFineADayEt, MaskEditUtil.FORMAT_PRICE));
        binding.priceFineADayEt.removeTextChangedListener(MaskEditUtil.mask(binding.priceFineADayEt, MaskEditUtil.FORMAT_PRICE));
    }

    private var objectName = ""
    private var objectDescription = ""
    private var pricePerDay = ""
    private var priceFineADay = ""
    private var category = ""


    //Upload de imagem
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

                    binding.imageViewEt.setImageURI(null)
                    Toast.makeText(
                        this@RegisterObjectActivity,
                        "Upload Realizado com Sucesso!",
                        Toast.LENGTH_SHORT
                    ).show()
                    if (progressDialog.isShowing) progressDialog.dismiss()


                }.addOnFailureListener{

                    if(progressDialog.isShowing) progressDialog.dismiss()
            Toast.makeText(this@RegisterObjectActivity, "Falha", Toast.LENGTH_SHORT).show()

            }
    }
    //Selecionando imagem na galeria
    private fun selectImage(){

        val intent = Intent()
        intent.type = "image/*"
        intent.action = Intent.ACTION_GET_CONTENT

        startActivityForResult(intent, 100)
    }
    //Exibir imagem na tela
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if(requestCode == 100 && resultCode == RESULT_OK){
            ImageUri = data?.data!!
            binding.imageViewEt.setImageURI(ImageUri)

        }

    }
    //Pegando os dados da tela
    private fun validateData() {
        Log.d(TAG, " validateData: validating data")

        //Entrada dos dados
        objectName = binding.nameObjectEt.text.toString().trim()
        objectDescription = binding.descriptionObjectEt.text.toString().trim()
        pricePerDay = binding.pricePerDayEt.text.toString().trim()
        priceFineADay = binding.priceFineADayEt.text.toString().trim()
        category = binding.categoryEt.text.toString().trim()

        //Validando os dados
        if(objectName.isEmpty()){
            Toast.makeText( this, "Insira o nome do objeto...", Toast.LENGTH_SHORT).show()
        }
        else if(objectDescription.isEmpty()){
            Toast.makeText( this, "Insira a descrição do objeto...", Toast.LENGTH_SHORT).show()
        }
        else if(pricePerDay.isEmpty()){
            Toast.makeText( this, "Insira o preço da diária do objeto...", Toast.LENGTH_SHORT).show()
        }
        else if(priceFineADay.isEmpty()){
            Toast.makeText( this, "Insira o preço da multa do objeto...", Toast.LENGTH_SHORT).show()
        }
        else if(category.isEmpty()){
            Toast.makeText( this, "Selecione uma categoria...", Toast.LENGTH_SHORT).show()
        }
        else{
            publishObject()
        }
    }

    private fun publishObject() {
        Log.d(TAG, "uploadPdfToStorage: uploading to storage...")

        progressDialog.setMessage("Publicando Objeto...")
        progressDialog.show()

        //timestamp
        val timestamp = System.currentTimeMillis()
        //Status inicial da publicação
        val objectStatus = 0
        val nameObjectStatus = "Publicado"

        if (MockSession.active) {
            MockSession.addObject(
                "$timestamp", MockSession.USER_ID, "", objectName, objectDescription,
                selectedCategoryId, pricePerDay, priceFineADay, 0L, timestamp
            )
            progressDialog.dismiss()
            Toast.makeText( this, "Publicação realizada com Sucesso...", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this@RegisterObjectActivity, DashboardUserActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
            finish()
            return
        }


        //dados add no bd
        val hashMap: HashMap<String, Any?> = HashMap()
        hashMap["id"] = "$timestamp"
        hashMap["userLocator"] = "${firebaseAuth.uid}"
        hashMap["userLessee"] = ""
        hashMap["objectName"] = objectName
        hashMap["objectDescription"] = objectDescription
        hashMap["categoryId"] = selectedCategoryId
        hashMap["categoryName"] = selectedCategoryTitle
        hashMap["pricePerDay"] = pricePerDay
        hashMap["priceFineADay"] = priceFineADay
        hashMap["status"] = objectStatus
        hashMap["nameStatus"] = nameObjectStatus
        hashMap["datePublication"] = timestamp
        hashMap["dateSolicitation"] = 0
        hashMap["dateAcceptance"] = 0
        hashMap["dateLoan"] = 0
        hashMap["previsionDateDevolution"] = 0
        hashMap["dateDevolution"] = 0
        hashMap["viewsCount"] = 0
        hashMap["downloadsCount"] = 0


        //inserir no banco de dados
        val ref = FirebaseDatabase.getInstance().getReference("Objects")
        ref.child("$timestamp")
            .setValue(hashMap)
            .addOnSuccessListener {
                progressDialog.dismiss()
                Toast.makeText( this, "Publicação realizada com Sucesso...", Toast.LENGTH_SHORT).show()
                //uploadImage()
                startActivity(Intent(this@RegisterObjectActivity, DashboardUserActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
                finish()
            }
            .addOnFailureListener { e->
                progressDialog.dismiss()
                Toast.makeText( this, "Erro na publicação, por ${e.message}", Toast.LENGTH_SHORT).show()

            }
    }

    private fun loadPdfCategories() {
        Log.d(TAG, "loadPdfCategories: Loading pdf categories")
        //init arraylist
        categoryArrayList = ArrayList()

        if (MockSession.active) {
            categoryArrayList.addAll(MockSession.categories)
            return
        }

        //db reference to load categories DF > Categories
        val ref = FirebaseDatabase.getInstance().getReference("Categories")
        ref.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                //clear list before adding data
                categoryArrayList.clear()
                for (ds in snapshot.children){
                    //get data
                    val model = ds.getValue(ModelCategory::class.java)
                    //add arraylist
                    categoryArrayList.add(model!!)
                    Log.d(TAG, "onDataChange: ${model.category}")
                }
            }

            override fun onCancelled(error: DatabaseError) {

            }
        })
    }

    private var selectedCategoryId = ""
    private var selectedCategoryTitle = ""

    private fun categoryPickDialog(){
        Log.d(TAG, "categoryPickDialog: Showing pdf category pick dialog")

        //get string array of categories from arraylist
        val categoriesArray = arrayOfNulls<String>(categoryArrayList.size)
        for (i in categoryArrayList.indices){
            categoriesArray[i] = categoryArrayList[i].category
        }

        //alert dialog
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Escolha a categoria")
            .setItems(categoriesArray){dialog, which ->
                //handle item click
                //get clicked item
                selectedCategoryTitle = categoryArrayList[which].category
                selectedCategoryId = categoryArrayList[which].id
                //set category to textview
                binding.categoryEt.text = selectedCategoryTitle

                Log.d(TAG, "categoryPickDialog: Selected Category ID: $selectedCategoryId")
                Log.d(TAG, "categoryPickDialog: Selected Category Title: $selectedCategoryTitle")

            }
            .show()
    }

}