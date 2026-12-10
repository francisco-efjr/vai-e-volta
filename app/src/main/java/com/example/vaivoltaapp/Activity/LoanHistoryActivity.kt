package com.example.vaivoltaapp.Activity

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.vaivoltaapp.Adapter.AdapterLoanHistory
import com.example.vaivoltaapp.utils.ApplicationVaieVolta
import com.example.vaivoltaapp.utils.MockSession
import com.example.vaivoltaapp.databinding.ActivityLoanHistoryBinding
import com.example.vaivoltaapp.model.ModelLoanHistory
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class LoanHistoryActivity : AppCompatActivity() {

    //Pegar dados da tela loanHistory
    private lateinit var binding: ActivityLoanHistoryBinding
    //Autenticação do firebase
    private lateinit var firebaseAuth: FirebaseAuth
    //arraylist to hold history
    private lateinit var loanHistoryArrayList: ArrayList<ModelLoanHistory>
    //adapter
    private lateinit var adapterLoanHistory: AdapterLoanHistory

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoanHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        //search
        binding.searchEt.addTextChangedListener(object: TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, p1: Int, p2: Int, p3: Int) {
            }
            override fun onTextChanged(s: CharSequence?, p1: Int, p2: Int, p3: Int) {
                try{
                    adapterLoanHistory.filter.filter(s)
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
        loadLoanHistory()

        //botão de voltar
        binding.backBtn.setOnClickListener {
            onBackPressed()
        }
    }

    private fun loadLoanHistory() {
        //init arraylist
        loanHistoryArrayList = ArrayList()

        if (MockSession.active) {
            loanHistoryArrayList.addAll(MockSession.loanHistoryModels().filter {
                it.userLocator == MockSession.USER_ID || it.userLessee == MockSession.USER_ID
            })
            adapterLoanHistory = AdapterLoanHistory(this, loanHistoryArrayList)
            binding.loanHistoryRv.adapter = adapterLoanHistory
            return
        }

        val ref = FirebaseDatabase.getInstance().getReference("Objects")
            ref.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    //clear list before starting adding data into it
                    loanHistoryArrayList.clear()

                    for (ds in snapshot.children){
                        //get data as model
                        val model = ds.getValue(ModelLoanHistory::class.java)
                        if (model!!.userLocator == ApplicationVaieVolta.preference.getIdUser() || model!!.userLessee == ApplicationVaieVolta.preference.getIdUser()){
                            //add to arraylist
                            loanHistoryArrayList.add(model!!)
                        }
                    }
                    //setup adapter
                    adapterLoanHistory = AdapterLoanHistory(this@LoanHistoryActivity, loanHistoryArrayList)
                    //setup adapter
                    binding.loanHistoryRv.adapter = adapterLoanHistory
                }

                override fun onCancelled(error: DatabaseError) {
                    TODO("Not yet implemented")
                }
            })
    }


    private fun checkUser() {
        if (MockSession.active) return
        val firebaseUser = firebaseAuth.currentUser
        if(firebaseUser == null){
            startActivity(Intent(this, LoginActivity::class.java))
            Toast.makeText( this, "Usuário não foi encontrado.", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

}

