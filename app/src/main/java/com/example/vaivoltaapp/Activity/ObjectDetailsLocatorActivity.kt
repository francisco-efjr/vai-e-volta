package com.example.vaivoltaapp.Activity

import android.app.ProgressDialog
import android.content.Context
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.text.Editable
import android.widget.Toast
import com.example.vaivoltaapp.R
import com.example.vaivoltaapp.databinding.ActivityEditObjectLocatorBinding
import com.example.vaivoltaapp.databinding.ActivityObjectDetailBinding
import com.example.vaivoltaapp.databinding.ActivityObjectDetailsLocatorBinding
import com.example.vaivoltaapp.model.ModelCategory
import com.example.vaivoltaapp.model.ModelLoanHistory
import com.example.vaivoltaapp.utils.MaskEditUtil
import com.example.vaivoltaapp.utils.MockSession
import com.example.vaivoltaapp.utils.MyApplication
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.util.ArrayList


class ObjectDetailsLocatorActivity : AppCompatActivity() {

    //view binding
    private lateinit var binding: ActivityObjectDetailsLocatorBinding
    //Autenticação firebase
    private lateinit var firebaseAuth: FirebaseAuth
    //progress dialog
    private lateinit var progressDialog: ProgressDialog

    //object id
    private var objectId = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityObjectDetailsLocatorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        //init firebase auth
        firebaseAuth = FirebaseAuth.getInstance()
        //init progress dialog
        progressDialog = ProgressDialog(this)
        progressDialog.setTitle("Por favor, aguarde...")
        progressDialog.setCanceledOnTouchOutside(false)

        //get object id from intent
        objectId = intent.getStringExtra("ObjectId")!!

        loadObjectDetails()

        //handle back button click, go back
        binding.backBtn.setOnClickListener {
            onBackPressed()
        }

        binding.EditObjectBtn.setOnClickListener{
//            startActivity(Intent(this, EditObjectLocatorActivity::class.java) )
        }
        binding.assignedObjetBtn.setOnClickListener{
//            startActivity(Intent(this, AssignObjectActivity::class.java) )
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
                    TODO("Not yet implemented")
                }
            })
    }

    //Preenche a tela a partir de um nó "Objects/<id>" (Firebase ou mock)
    private fun bindObjectDetails(field: (String) -> Any?) {
        //get data
        val userLessee = "${field("userLessee")}"
        val categoryId = "${field("categoryId")}"
        val objectName = "${field("objectName")}"
        val description = "${field("objectDescription")}"
        val status: Long = "${field("status")}".toLong()
        val datePublication: Long = "${field("datePublication")}".toLong()
        val dateSolicitation: Long = "${field("dateSolicitation")}".toLong()
        val dateAcceptance: Long = "${field("dateAcceptance")}".toLong()
        val dateLoan: Long = "${field("dateLoan")}".toLong()
        val previsionDateDevolution: Long = "${field("previsionDateDevolution")}".toLong()
        val dateDevolution: Long = "${field("dateDevolution")}".toLong()
        val priceFineADay = "${field("priceFineADay")}"
        val pricePerDay = "${field("pricePerDay")}"
        val viewsCount = "${field("viewsCount")}"

        //format date
        val datePublicationFormat = MyApplication.formatTimeStamp(datePublication.toLong())

        //load category
        MyApplication.loadCategory(categoryId, binding.categoryTv)

        //set data
        binding.idObjectTv.text = objectId
        binding.titleTv.text = objectName
        binding.descriptionTv.text = description
        binding.datePublicationTv.text = datePublicationFormat
        binding.priceFineTv.text = priceFineADay
        binding.princePerTv.text = pricePerDay
        binding.viewsTv.text = viewsCount

        //Conditions Date
        if(datePublication != 0L){
            val datePublicationFormat = MyApplication.formatTimeStamp(datePublication)
            binding.datePublicationTv.text = datePublicationFormat
        }else{
            binding.datePublicationTv.text = "-"
        }

        if(dateSolicitation != 0L){
            val dateSolicitationFormat = MyApplication.formatTimeStamp(dateSolicitation)
            binding.dateSolicitationTv.text = dateSolicitationFormat
        }else{
            binding.dateSolicitationTv.text = "-"
        }

        if(dateAcceptance != 0L){
            val dateAcceptanceFormat = MyApplication.formatTimeStamp(dateAcceptance)
            binding.dateAcceptanceTv.text = dateAcceptanceFormat
        }else{
            binding.dateAcceptanceTv.text = "-"
        }

        if(dateLoan != 0L){
            val dateLoanFormat = MyApplication.formatTimeStamp(dateLoan)
            binding.dateLoanTv.text = dateLoanFormat
        }else{
            binding.dateLoanTv.text = "-"
        }

        if(previsionDateDevolution != 0L){
            val previsionDateDevolutionFormat = MyApplication.formatTimeStamp(previsionDateDevolution)
            binding.previsionDateDevolutionTv.text = previsionDateDevolutionFormat
        }else{
            binding.previsionDateDevolutionTv.text = "-"
        }

        if(dateDevolution != 0L){
            val dateDevolutionFormat = MyApplication.formatTimeStamp(dateDevolution)
            binding.dateDevolutionTv.text = dateDevolutionFormat
        }else{
            binding.dateDevolutionTv.text = "-"
        }


        if(status == 0L){
            binding.statusTv.text = "Publicado"
        }else if(status == 1L){
            binding.statusTv.text = "Aguardando Aprovação"
        }else if(status == 2L){
            binding.statusTv.text = "Atribuido"
        }else if(status == 3L){
            binding.statusTv.text = "Devolvido"
        }else if(status == 4L){
            binding.statusTv.text = "Cancelado"
        }else{
            binding.statusTv.text = "$status"
        }

        loadUserInfo(userLessee)
    }

    //Carrega nome/telefone do outro usuário (mock ou Firebase)
    private fun loadUserInfo(userId: String) {
        if (MockSession.active) {
            showUserInfo(userId, MockSession.userField(userId, "firstName"), MockSession.userField(userId, "phoneNumber"))
            return
        }
        val ref2 = FirebaseDatabase.getInstance().getReference("Users")
        ref2.child(userId)
            .addListenerForSingleValueEvent(object: ValueEventListener{
                override fun onDataChange(snapshot: DataSnapshot) {
                    showUserInfo(userId, snapshot.child("firstName").value, snapshot.child("phoneNumber").value)
                }
                override fun onCancelled(error: DatabaseError) {
                }
            })
    }

    private fun showUserInfo(userId: String, firstName: Any?, phoneNumber: Any?) {
        if(userId != "") {
            binding.nameTv.text = "$firstName"
            binding.phoneTv.text = "$phoneNumber"
        }else{
            binding.nameTv.text = "-"
            binding.phoneTv.text = "-"
        }
    }
}