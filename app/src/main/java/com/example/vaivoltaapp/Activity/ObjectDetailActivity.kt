package com.example.vaivoltaapp.Activity

import android.app.ProgressDialog
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import com.example.vaivoltaapp.databinding.ActivityObjectDetailBinding
import com.example.vaivoltaapp.utils.MockSession
import com.example.vaivoltaapp.utils.MyApplication
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class ObjectDetailActivity : AppCompatActivity() {

    //view binding
    private lateinit var binding:ActivityObjectDetailBinding
    //Autenticação firebase
    private lateinit var firebaseAuth: FirebaseAuth
    //progress dialog
    private lateinit var progressDialog: ProgressDialog

    //object id
    private var userLessee = ""
    private var objectId = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityObjectDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        //init firebase auth
        firebaseAuth = FirebaseAuth.getInstance()
        //init progress dialog
        progressDialog = ProgressDialog(this)
        progressDialog.setTitle("Por favor, aguarde...")
        progressDialog.setCanceledOnTouchOutside(false)

        //get object id from intent
        objectId = intent.getStringExtra("ObjectId")!!

        //increment object view count, whenever this page starts
        MyApplication.incrementObjectViewCount(objectId)

        loadObjectDetails()

        //handle back button click, go back
        binding.backBtn.setOnClickListener {
            onBackPressed()
        }

        binding.requestObjectBtn.setOnClickListener{
            requestObject()
            //volta para a Home já aberta, fechando as telas acima dela
            startActivity(Intent(this, DashboardUserActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
            finish()
        }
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
        val datePublication = "${field("datePublication")}"
        val objectName = "${field("objectName")}"
        val priceFineADay = "${field("priceFineADay")}"
        val pricePerDay = "${field("pricePerDay")}"

        //format date
        val datePublicationFormat = MyApplication.formatTimeStamp(datePublication.toLong())

        //load category
        MyApplication.loadCategory(categoryId, binding.categoryTv)

        //set data
        binding.titleTv.text = objectName
        binding.descriptionTv.text = description
        binding.priceFineTv.text = priceFineADay
        binding.princePerTv.text = pricePerDay
        binding.dateTv.text = datePublicationFormat
    }

    private fun requestObject() {
        if (MockSession.active) {
            MockSession.objects[objectId]?.apply {
                this["userLessee"] = MockSession.USER_ID
                this["status"] = 1L
                this["nameStatus"] = MockSession.statusName(1L)
                this["dateSolicitation"] = System.currentTimeMillis()
            }
            Toast.makeText(this, "Solicitação enviada com sucesso", Toast.LENGTH_SHORT).show()
            return
        }
        val ref1 = FirebaseDatabase.getInstance().getReference("Objects")
        ref1.child(objectId)
            .addListenerForSingleValueEvent(object: ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    //get data
                    val id = "${snapshot.child("id").value}"
                    val userLocator = "${snapshot.child("userLocator").value}"
                    val objectName = "${snapshot.child("objectName").value}"
                    val objectDescription = "${snapshot.child("objectDescription").value}"
                    val categoryId = "${snapshot.child("categoryId").value}"
                    val categoryName = "${snapshot.child("categoryName").value}"
                    val pricePerDay = "${snapshot.child("pricePerDay").value}"
                    val priceFineADay = "${snapshot.child("priceFineADay").value}"
                    val nameStatus = "${snapshot.child("nameStatus").value}"
                    val datePublication: Long = "${snapshot.child("datePublication").value}".toLong()
                    val dateAcceptance: Long = "${snapshot.child("dateAcceptance").value}".toLong()
                    val dateLoan: Long = "${snapshot.child("dateLoan").value}".toLong()
                    val previsionDateDevolution: Long = "${snapshot.child("previsionDateDevolution").value}".toLong()
                    val dateDevolution: Long = "${snapshot.child("dateDevolution").value}".toLong()
                    val viewsCount: Long = "${snapshot.child("viewsCount").value}".toLong()
                    val downloadsCount: Long = "${snapshot.child("downloadsCount").value}".toLong()

                    progressDialog.setMessage("Salvando informações do usuário...")

                    val timestamp = System.currentTimeMillis()


                    //dados add no bd
                    val hashMap: HashMap<String, Any?> = HashMap()
                    hashMap["id"] = id
                    hashMap["userLocator"] = userLocator
                    hashMap["userLessee"] = "${firebaseAuth.uid}"
                    hashMap["objectName"] = objectName
                    hashMap["objectDescription"] = objectDescription
                    hashMap["categoryId"] = categoryId
                    hashMap["categoryName"] = categoryName
                    hashMap["pricePerDay"] = pricePerDay
                    hashMap["priceFineADay"] = priceFineADay
                    hashMap["status"] = 1
                    hashMap["nameStatus"] = nameStatus
                    hashMap["datePublication"] = datePublication
                    hashMap["dateSolicitation"] = timestamp
                    hashMap["dateAcceptance"] = dateAcceptance
                    hashMap["dateLoan"] = dateLoan
                    hashMap["previsionDateDevolution"] = previsionDateDevolution
                    hashMap["dateDevolution"] = dateDevolution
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
}
