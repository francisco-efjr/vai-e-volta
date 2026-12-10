package com.example.vaivoltaapp.Activity

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.vaivoltaapp.Adapter.AdapterObject
import com.example.vaivoltaapp.databinding.ActivityObjectListBinding
import com.example.vaivoltaapp.model.ModelObject
import com.example.vaivoltaapp.utils.ApplicationVaieVolta
import com.example.vaivoltaapp.utils.MockSession
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class ObjectListActivity: AppCompatActivity() {

        //view binding
        private lateinit var binding: ActivityObjectListBinding

        private companion object{
            const val TAG = "OBJECT_LIST_TAG"
        }

        //category id, title
        private var categoryId = ""
        private var category = ""

        //arraylist to hold objects
        private lateinit var objectArrayList: ArrayList<ModelObject>
        //adapter
        private lateinit var adapterObject: AdapterObject

        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
            binding = ActivityObjectListBinding.inflate(layoutInflater)
            setContentView(binding.root)

            //get from intent, that we passed from adapter
            val intent = intent
            categoryId = intent.getStringExtra("idCategory")!!
            category = intent.getStringExtra("nameCategory")!!

            //set category
            binding.titleTv.text = category

            //load object
            loadObjectList()

            binding.backBtn.setOnClickListener(){
                onBackPressed()
            }


            //search
            binding.searchEt.addTextChangedListener(object: TextWatcher {
                override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

                }

                override fun onTextChanged(s: CharSequence?, p1: Int, p2: Int, p3: Int) {
                    //filter data
                    try {
                        adapterObject.filter.filter(s)
                    }
                    catch (e: Exception){
                        Log.d(TAG, "onTextChanged: ${e.message}")
                    }
                }

                override fun afterTextChanged(p0: Editable?) {

                }
            })

        }

        private fun loadObjectList() {
            //init arraylist
            objectArrayList = ArrayList()

            if (MockSession.active) {
                objectArrayList.addAll(MockSession.objectModels().filter {
                    it.categoryId == categoryId && it.userLessee == ""
                })
                adapterObject = AdapterObject(this, objectArrayList)
                binding.objectsRv.adapter = adapterObject
                return
            }

            val ref = FirebaseDatabase.getInstance().getReference("Objects")
                    ref.addValueEventListener(object: ValueEventListener {
                        override fun onDataChange(snapshot: DataSnapshot) {
                        //clear list before start adding data into it
                        objectArrayList.clear()

                        for (ds in snapshot.children){
                            //get data
                            val model = ds.getValue(ModelObject::class.java)
                            //add to list
                            if (model!!.categoryId == categoryId){
                                if(model!!.userLessee == ""){
                                objectArrayList.add(model!!)
                                Log.d(TAG, "onDataChange: ${model.objectName} ${model.categoryId}")
                                }else{
                                    null
                                }
                            }

                        }
                        //setup adapter
                        adapterObject = AdapterObject(this@ObjectListActivity, objectArrayList)
                        binding.objectsRv.adapter = adapterObject
                    }

                    override fun onCancelled(error: DatabaseError) {
                        TODO("Not yet implemented")
                    }
                })
        }

    }