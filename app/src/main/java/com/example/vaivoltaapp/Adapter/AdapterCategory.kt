package com.example.vaivoltaapp.Adapter

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.recyclerview.widget.RecyclerView
import com.example.vaivoltaapp.Activity.EditProfileActivity
import com.example.vaivoltaapp.Activity.LoanHistoryActivity
import com.example.vaivoltaapp.Activity.MainActivity
import com.example.vaivoltaapp.Filter.FilterCategory
import com.example.vaivoltaapp.Activity.ObjectListActivity
import com.example.vaivoltaapp.databinding.RowCategoryBinding
import com.example.vaivoltaapp.model.ModelCategory
import com.example.vaivoltaapp.utils.ApplicationVaieVolta
import com.google.firebase.database.FirebaseDatabase

class AdapterCategory :RecyclerView.Adapter<AdapterCategory.HolderCategory>, Filterable{

    private val context: Context
    var categoryArrayList: ArrayList<ModelCategory>
    private var filterList: ArrayList<ModelCategory>

    private var filter: FilterCategory? = null

    private lateinit var binding: RowCategoryBinding

    //construtor
    constructor(context: Context, categoryArrayList: ArrayList<ModelCategory>) {
        this.context = context
        this.categoryArrayList = categoryArrayList
        this.filterList = categoryArrayList
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HolderCategory {
        binding = RowCategoryBinding.inflate(LayoutInflater.from(context), parent, false)

        return HolderCategory(binding.root)
    }

    override fun onBindViewHolder(holder: HolderCategory, position: Int) {
        /*----- Get dado, set dado----*/

        //get dado
        val model = categoryArrayList[position]
        val id = model.id
        val category = model.category
        val uid = model.uid
        val timestamp = model.timestamp

        //set dado
        holder.categoryTv.text = category

        //open objects list
        holder.openObjectListBtn.setOnClickListener {
            val intent = Intent(context, ObjectListActivity::class.java)
            intent.putExtra("idCategory", id)
            intent.putExtra("nameCategory", category)
            context.startActivity(intent)
        }

    }

    override fun getItemCount(): Int {
        return categoryArrayList.size //numero de itens na lista
    }

    inner class HolderCategory(itemView: View): RecyclerView.ViewHolder(itemView){

        var categoryTv: TextView = binding.categoryTv
        var openObjectListBtn: ImageButton = binding.openObjectListBtn
    }

    override fun getFilter(): Filter {
        if(filter == null){
            filter = FilterCategory(filterList, this)
        }
        return filter as FilterCategory
    }


}