package com.example.vaivoltaapp.Adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import androidx.recyclerview.widget.RecyclerView
import com.example.vaivoltaapp.Activity.ObjectDetailActivity
import com.example.vaivoltaapp.Filter.FilterObject
import com.example.vaivoltaapp.model.ModelObject
import com.example.vaivoltaapp.utils.MyApplication
import com.example.vaivoltaapp.databinding.RowObjectBinding

class AdapterObject : RecyclerView.Adapter<AdapterObject.HolderObject>, Filterable {

    //context
    private var context: Context
    //arraylist to hold pdfs
    var objectArrayList: ArrayList<ModelObject>
    private val filterList:ArrayList<ModelObject>

    //viewBinding
    private lateinit var binding:RowObjectBinding

    //filter object
    private var filter: FilterObject? = null

    //constructor
    constructor(context: Context, objectArrayList: ArrayList<ModelObject>) : super() {
        this.context = context
        this.objectArrayList = objectArrayList
        this.filterList = objectArrayList
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HolderObject {
        //bind/inflate layout row_object.xml
        binding = RowObjectBinding.inflate(LayoutInflater.from(context), parent, false)

        return HolderObject(binding.root)
    }

    override fun onBindViewHolder(holder: HolderObject, position: Int) {
        //Get data, set data, handle click etc----

        //get data
        val model = objectArrayList[position]
        val objectId = model.id
        val categoryId = model.categoryId
        val objectName = model.objectName
        val objectDescription = model.objectDescription
        val timestamp = model.timestamp
        //convert timestamp to dd/MM/yyyy format
        val formattedDate = MyApplication.formatTimeStamp(timestamp)

        //set data
        holder.objectName.text = objectName
        holder.objectDescription.text = objectDescription
        holder.dateTv.text = formattedDate

        //load category
        MyApplication.loadCategory(categoryId, holder.categoryTv)

        //handle item click, open objectDetailsActivity
        holder.moreBtn.setOnClickListener {
            val intent = Intent(context, ObjectDetailActivity::class.java)
            intent.putExtra("ObjectId", objectId) //will be used to load object details
            context.startActivity(intent)
        }
        
    }

    override fun getItemCount(): Int {
        return objectArrayList.size //items count
    }


    override fun getFilter(): Filter {
        if (filter == null){
            filter = FilterObject(filterList, this)
        }

        return filter as FilterObject
    }


    //View Holder class for row_object.xml/
    inner class HolderObject(itemView: View) : RecyclerView.ViewHolder(itemView){
        //UI Views of row_object.xml
        val progressBar = binding.progressBar
        val objectName = binding.titleTv
        val objectDescription = binding.descriptionTv
        val categoryTv = binding.categoryTv
        val dateTv = binding.dateTv
        val moreBtn = binding.moreBtn
    }
}