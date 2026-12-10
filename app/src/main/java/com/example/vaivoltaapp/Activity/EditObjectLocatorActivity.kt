package com.example.vaivoltaapp.Activity

import android.app.AlertDialog
import android.app.ProgressDialog
import android.content.ContentValues
import android.os.Bundle
import android.text.Editable
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.vaivoltaapp.databinding.ActivityEditObjectLocatorBinding
import com.example.vaivoltaapp.model.ModelCategory
import com.example.vaivoltaapp.utils.MaskEditUtil
import com.example.vaivoltaapp.utils.MockSession
import com.example.vaivoltaapp.utils.MyApplication
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.util.*
import kotlin.collections.HashMap
import kotlin.collections.indices
import kotlin.collections.set

class EditObjectLocatorActivity : AppCompatActivity() {

    //Pegar dados da tela EditProfile
    private lateinit var binding: ActivityEditObjectLocatorBinding

    //Autenticação firebase
    private lateinit var firebaseAuth: FirebaseAuth

    //progress dialog
    private lateinit var progressDialog: ProgressDialog

    //object id
    private var objectId = ""
    private var nameObjectEt = ""
    private var descriptionObjectEt = ""
    private var priceFineADayEt = ""
    private var pricePerDayEt = ""
    private var categoryEt = ""


    private lateinit var categoryArrayList: ArrayList<ModelCategory>


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditObjectLocatorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        //Autenticação firebase
        firebaseAuth = FirebaseAuth.getInstance()
        loadPdfCategories()

        //init progress dialog
        progressDialog = ProgressDialog(this)
        progressDialog.setTitle("Por favor, aguarde...")
        progressDialog.setCanceledOnTouchOutside(false)



        //get object id from intent
        objectId = intent.getStringExtra("ObjectId")!!

        //increment object view count, whenever this page starts
        MyApplication.incrementObjectViewCount(objectId)
        //exibir detalhes do objeto
        loadObjectDetails()

        binding.backBtn.setOnClickListener() {
            onBackPressed()
        }

        binding.saveChangesBtn.setOnClickListener() {
            validateData()
            updateUserInfo()
            Toast.makeText( this, "Dados Atualizados com sucesso!", Toast.LENGTH_SHORT).show()
        }

        binding.categoryEt.setOnClickListener {
            categoryPickDialog()
        }

        binding.pricePerDayEt.removeTextChangedListener(
            MaskEditUtil.mask(
                binding.pricePerDayEt,
                MaskEditUtil.FORMAT_PRICE
            )
        );
        binding.pricePerDayEt.addTextChangedListener(
            MaskEditUtil.mask(
                binding.pricePerDayEt,
                MaskEditUtil.FORMAT_PRICE
            )
        );
        binding.priceFineADayEt.addTextChangedListener(
            MaskEditUtil.mask(
                binding.priceFineADayEt,
                MaskEditUtil.FORMAT_PRICE
            )
        );
        binding.priceFineADayEt.removeTextChangedListener(
            MaskEditUtil.mask(
                binding.priceFineADayEt,
                MaskEditUtil.FORMAT_PRICE
            )
        );
    }

    private fun loadObjectDetails() {
        if (MockSession.active) {
            bindObjectDetails { MockSession.objectField(objectId, it) }
            return
        }
        val ref = FirebaseDatabase.getInstance().getReference("Objects")
        ref.child(objectId)
            .addListenerForSingleValueEvent(object: ValueEventListener{
                override fun onDataChange(snapshot: DataSnapshot) {
                    bindObjectDetails { snapshot.child(it).value }
                }

                override fun onCancelled(error: DatabaseError) {

                }
            })
    }

    //Preenche a tela a partir de um nó "Objects/<id>" (Firebase ou mock)
    private fun bindObjectDetails(field: (String) -> Any?) {
        //get data
        val categoryId = "${field("categoryId")}"
        val description = "${field("objectDescription")}"
        val timestamp = "${field("timestamp")}"
        val objectId = "${field("id")}"
        val objectName = "${field("objectName")}"
        val priceFineADay = "${field("priceFineADay")}"
        val pricePerDay = "${field("pricePerDay")}"
        val categoryName = "${field("categoryName")}"
        val status: Long = "${field("status")}".toLong()


        //format date
        val date = MyApplication.formatTimeStamp(timestamp.toLong())

        //set data
        binding.idObjectTv.text = objectId
        binding.categoryEt.text = categoryName
        binding.nameObjectEt.text = Editable.Factory.getInstance().newEditable(objectName)
        binding.descriptionObjectEt.text = Editable.Factory.getInstance().newEditable(description)
        binding.priceFineADayEt.text = Editable.Factory.getInstance().newEditable(priceFineADay)
        binding.pricePerDayEt.text = Editable.Factory.getInstance().newEditable(pricePerDay)

    }

    private fun validateData() {
        //Entrada dos dados
        nameObjectEt = binding.nameObjectEt.text.toString().trim()
        descriptionObjectEt = binding.descriptionObjectEt.text.toString().trim()
        priceFineADayEt = binding.priceFineADayEt.text.toString().trim()
        pricePerDayEt = binding.pricePerDayEt.text.toString().trim()
        categoryEt = binding.categoryEt.text.toString().trim()


        //Validando os dados
        if(nameObjectEt.isEmpty()){
            Toast.makeText( this, "Insira o nome do objeto...", Toast.LENGTH_SHORT).show()
        }
        else if(descriptionObjectEt.isEmpty()){
            Toast.makeText( this, "Insira a descrição do objeto...", Toast.LENGTH_SHORT).show()
        }
        else if(priceFineADayEt.isEmpty()){
            Toast.makeText( this, "Insira o preço da diaria do objeto...", Toast.LENGTH_SHORT).show()
        }
        else if(pricePerDayEt.isEmpty()){
            Toast.makeText( this, "Insira o preço da multa do objeto...", Toast.LENGTH_SHORT).show()
        }
        else if(categoryEt.isEmpty()){
            Toast.makeText( this, "Selecione uma para categoria o objeto...", Toast.LENGTH_SHORT).show()
        }
        else{
            null
        }
    }

    private fun updateUserInfo() {
        if (MockSession.active) {
            MockSession.objects[objectId]?.apply {
                this["objectName"] = nameObjectEt
                this["objectDescription"] = descriptionObjectEt
                this["categoryName"] = categoryEt
                if (selectedCategoryId.isNotEmpty()) this["categoryId"] = selectedCategoryId
                this["pricePerDay"] = pricePerDayEt
                this["priceFineADay"] = priceFineADayEt
            }
            return
        }
        val ref1 = FirebaseDatabase.getInstance().getReference("Objects")
        ref1.child(objectId)
            .addListenerForSingleValueEvent(object: ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    //get data
                    val id = "${snapshot.child("id").value}"
                    val userLocator = "${snapshot.child("userLocator").value}"
                    val userLessee = "${snapshot.child("userLessee").value}"
                    val categoryId = "${snapshot.child("categoryId").value}"
                    val status: Long = "${snapshot.child("status").value}".toLong()
                    val nameStatus = "${snapshot.child("nameStatus").value}"
                    val timestamp: Long = "${snapshot.child("timestamp").value}".toLong()
                    val viewsCount: Long = "${snapshot.child("viewsCount").value}".toLong()
                    val downloadsCount: Long = "${snapshot.child("downloadsCount").value}".toLong()

                    progressDialog.setMessage("Salvando informações do usuário...")


                    //dados add no bd
                    val hashMap: HashMap<String, Any?> = HashMap()
                    hashMap["id"] = id
                    hashMap["userLocator"] = userLocator
                    hashMap["userLessee"] = userLessee
                    hashMap["objectName"] = nameObjectEt
                    hashMap["objectDescription"] = descriptionObjectEt
                    hashMap["categoryId"] = categoryId
                    hashMap["categoryName"] = categoryEt
                    hashMap["pricePerDay"] = pricePerDayEt
                    hashMap["priceFineADay"] = priceFineADayEt
                    hashMap["status"] = status
                    hashMap["nameStatus"] = nameStatus
                    hashMap["timestamp"] = timestamp
                    hashMap["viewsCount"] = viewsCount
                    hashMap["downloadsCount"] = downloadsCount


                    val ref = FirebaseDatabase.getInstance().getReference("Objects")
                    ref.child(objectId)
                        .setValue(hashMap)
                        .addOnSuccessListener {
                            progressDialog.setMessage("Solicitação enviada com sucesso")
                        }
                        .addOnFailureListener { e->
                            progressDialog.setMessage("Erro ao enviar solicitação. ERRO: ${e.message}")
                        }
                }
                override fun onCancelled(error: DatabaseError) {
                    TODO("Not yet implemented")
                }
            })
    }

    private fun loadPdfCategories() {
        Log.d(ContentValues.TAG, "loadPdfCategories: Loading pdf categories")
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
                    Log.d(ContentValues.TAG, "onDataChange: ${model.category}")
                }
            }

            override fun onCancelled(error: DatabaseError) {

            }
        })
    }

    private var selectedCategoryId = ""
    private var selectedCategoryTitle = ""

    private fun categoryPickDialog(){
        Log.d(ContentValues.TAG, "categoryPickDialog: Showing pdf category pick dialog")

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

                Log.d(ContentValues.TAG, "categoryPickDialog: Selected Category ID: $selectedCategoryId")
                Log.d(ContentValues.TAG, "categoryPickDialog: Selected Category Title: $selectedCategoryTitle")

            }
            .show()
    }



}