package com.example.vaivoltaapp.Activity

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.MenuItem
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.drawerlayout.widget.DrawerLayout
import com.bumptech.glide.Glide
import com.example.vaivoltaapp.*
import com.example.vaivoltaapp.Adapter.AdapterCategory
import com.example.vaivoltaapp.databinding.ActivityDashboardUserBinding
import com.example.vaivoltaapp.model.ModelCategory
import com.example.vaivoltaapp.model.ModelProfile
import com.example.vaivoltaapp.utils.ApplicationVaieVolta
import com.example.vaivoltaapp.utils.MockSession
import com.google.android.material.navigation.NavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.lang.Exception

class DashboardUserActivity : AppCompatActivity() {
    //Pegar dados da tela DashboardUser
    private lateinit var binding: ActivityDashboardUserBinding
    //Autenticação do firebase
    private lateinit var firebaseAuth: FirebaseAuth
    //Menu lateral
    private lateinit var toggle : ActionBarDrawerToggle
    //Cabeçalho do menu lateral
    private lateinit var header : View
    //variavel Email
    private lateinit var textViewEmail : TextView
    //variavel FirstNameUser
    private lateinit var textViewFirstNameUser : TextView
    //arraylist to hold categories
    private lateinit var categoryArrayList: ArrayList<ModelCategory>
    //adapter
    private lateinit var adapterCategory: AdapterCategory


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardUserBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val drawerLayout : DrawerLayout = findViewById(R.id.drawerLayout)
        val navView : NavigationView = findViewById(R.id.nav_view)

        header = navView.getHeaderView(0)
        textViewEmail =  header.findViewById(R.id.emailUser)
        textViewFirstNameUser =  header.findViewById(R.id.firstNameUser)
        toggle = ActionBarDrawerToggle(this, drawerLayout, R.string.open, R.string.close)
        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        navView.setNavigationItemSelectedListener {

            when(it.itemId){
                R.id.nav_home -> binding.drawerLayout.closeDrawers()
                R.id.nav_booking -> startActivity(Intent(this, LoanHistoryActivity::class.java))
                R.id.nav_logout -> logout()
            }
            //fecha o menu para ele não continuar aberto ao voltar para a Home
            binding.drawerLayout.closeDrawers()
            true
        }

        //search
        binding.searchEt.addTextChangedListener(object: TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, p1: Int, p2: Int, p3: Int) {

            }

            override fun onTextChanged(s: CharSequence?, p1: Int, p2: Int, p3: Int) {
                try{
                    adapterCategory.filter.filter(s)
                }
                catch (e: Exception){
                }
            }

            override fun afterTextChanged(p0: Editable?) {

            }
        })

        //Autenticação de usuário
        firebaseAuth = FirebaseAuth.getInstance()
        checkUser()
        loadCategories()
        //Adicionar Objeto
        binding.addObjectBtn.setOnClickListener {
            startActivity(Intent(this, RegisterObjectActivity::class.java))
        }
        //Editar Perfil
        header.setOnClickListener {
            binding.drawerLayout.closeDrawers()
            startActivity(Intent(this, EditProfileActivity::class.java))
        }
        //Abrir menu lateral
        binding.menuBtn.setOnClickListener{
            openMenu()
        }
    }
    //Carregar todas as categorias
    private fun loadCategories() {
        //init arraylist
        categoryArrayList = ArrayList()

        if (MockSession.active) {
            categoryArrayList.addAll(MockSession.categories)
            adapterCategory = AdapterCategory(this, categoryArrayList)
            binding.categoriesRv.adapter = adapterCategory
            return
        }

        val ref = FirebaseDatabase.getInstance().getReference("Categories")
        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                //clear list before starting adding data into it
                categoryArrayList.clear()
                for (ds in snapshot.children){
                    //get data as model
                    val model = ds.getValue(ModelCategory::class.java)

                    //add to arraylist
                    categoryArrayList.add(model!!)
                }
                //setup adapter
                adapterCategory = AdapterCategory(this@DashboardUserActivity, categoryArrayList)
                //setup adapter
                binding.categoriesRv.adapter = adapterCategory
            }

            override fun onCancelled(error: DatabaseError) {
                TODO("Not yet implemented")
            }
        })
    }

    //Selecionar opções do menu lateral
    override fun onOptionsItemSelected(item: MenuItem): Boolean {

        if (toggle.onOptionsItemSelected(item)){
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    //Validar usuário e exibir suas informações
    private fun checkUser() {
        if (MockSession.active) {
            showMockUser()
            return
        }
        val firebaseUser = firebaseAuth.currentUser
        if(firebaseUser == null){
            startActivity(Intent(this, LoginActivity::class.java))
            Toast.makeText( this, "Usuário não foi encontrado.", Toast.LENGTH_SHORT).show()
            finish()
        }
        else{
            //Carregando E-mail do usuário
            val email = firebaseUser.email
            textViewEmail.text = email

            //Carregando nome do usuário
            val profile = ModelProfile()

            val ref = FirebaseDatabase.getInstance().getReference("Users").child(
                ApplicationVaieVolta.preference.getIdUser()!!)
            ref.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    //clear list before starting adding data into it
                    val model = snapshot.getValue(ModelProfile::class.java)

                    val profileImage = "${snapshot.child("profileImage").value}"

                    //setup adapter
                    textViewFirstNameUser.text = model!!.firstName
                    //set image
                    //try {
                        //Glide.with(this@DashboardUserActivity)
                            //.load(profileImage)
                            //.placeholder(R.drawable.profile_gray)
                            //.into(binding.profileIv)
                    //}
                    //catch (e: Exception){

                    //}
                }
                override fun onCancelled(error: DatabaseError) {
                    TODO("Not yet implemented")
                }
            })
        }
    }
    //Mock: atualiza o cabeçalho ao voltar (ex.: depois de editar o perfil)
    override fun onResume() {
        super.onResume()
        if (MockSession.active) showMockUser()
    }

    private fun showMockUser() {
        textViewEmail.text = "${MockSession.currentUser["email"]}"
        textViewFirstNameUser.text = "${MockSession.currentUser["firstName"]}"
    }

    //Abrir menu lateral
    @SuppressLint("WrongConstant")
    private fun openMenu(){
        binding.drawerLayout.openDrawer(Gravity.START)
    }
    //Deslogar do sistema
    private fun logout(){
        MockSession.active = false
        firebaseAuth.signOut()
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }



}