package com.example.vaivoltaapp.Adapter

import android.content.Context
import android.content.Intent
import android.os.Build
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.annotation.RequiresApi
import androidx.recyclerview.widget.RecyclerView
import com.example.vaivoltaapp.Activity.EditObjectLocatorActivity
import com.example.vaivoltaapp.Activity.ObjectDetailsLesseeActivity
import com.example.vaivoltaapp.Activity.ObjectDetailsLocatorActivity
import com.example.vaivoltaapp.Filter.FilterLoanHistory
import com.example.vaivoltaapp.databinding.RowHistoryBinding
import com.example.vaivoltaapp.model.ModelLoanHistory
import com.example.vaivoltaapp.utils.MockSession
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import kotlin.collections.ArrayList

class AdapterLoanHistory :RecyclerView.Adapter<AdapterLoanHistory.HolderLoanHistory>, Filterable{

    private val context: Context
    var loanHistoryArrayList: ArrayList<ModelLoanHistory>
    private var filterList: ArrayList<ModelLoanHistory>

    private var filter: FilterLoanHistory? = null

    private lateinit var binding: RowHistoryBinding

    private lateinit var firebaseAuth: FirebaseAuth




    //construtor
    constructor(context: Context, loanHistoryArrayList: ArrayList<ModelLoanHistory>) {
        this.context = context
        this.loanHistoryArrayList = loanHistoryArrayList
        this.filterList = loanHistoryArrayList
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HolderLoanHistory {
        binding = RowHistoryBinding.inflate(LayoutInflater.from(context), parent, false)

        return HolderLoanHistory(binding.root)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onBindViewHolder(holder: HolderLoanHistory, position: Int) {
        firebaseAuth = FirebaseAuth.getInstance()


        /*----- Get dado, set dado----*/

        //get dado
        val model = loanHistoryArrayList[position]
        val categoryId = model.categoryId
        val categoryName = model.categoryName
        val pricePerDay = model.pricePerDay
        val priceFineADay = model.priceFineADay
        val objectId = model.id
        val objectName = model.objectName
        val status = model.status
        val userLocator = model.userLocator
        val userLessee = model.userLessee
        val datePublication = model.datePublication
        val viewsTv = model.viewsCount


        //formatando a data/hora
        val sdf = SimpleDateFormat("dd/MM/yy hh:mm a")
        val date =sdf.format(datePublication)

        //validando status e transcrevendo ele
        var statusName = ""
        if(status == 0L){
            statusName = "Publicado"
        }else if(status == 1L) {
            statusName = "Aguardando Aprovação"
        }else if(status == 2L){
            statusName = "Atribuido"
        }else if (status == 3L){
            statusName = "Devolvido"
        }else if (status == 4L){
            statusName = "Cancelado"
        }else{
            statusName = "$status"
        }

        //set dado
        holder.objectName.text = objectName
        holder.status.text = statusName
        holder.date.text = date
        holder.category.text = categoryName
        holder.id.text = objectId


        holder.moreBtn.setOnClickListener {
            val uid = MockSession.uid(firebaseAuth)
            if(userLocator == uid) {
                val intent = Intent(context, ObjectDetailsLocatorActivity::class.java)
                intent.putExtra("ObjectId", objectId) //will be used to load object details
                context.startActivity(intent)
            }else if(userLessee == uid){
                val intent = Intent(context, ObjectDetailsLesseeActivity::class.java)
                intent.putExtra("ObjectId", objectId) //will be used to load object details
                context.startActivity(intent)
            }else{
                null
            }
        }

    }


    override fun getItemCount(): Int {
        return loanHistoryArrayList.size //numero de itens na lista
    }

    inner class HolderLoanHistory(itemView: View): RecyclerView.ViewHolder(itemView){

        var objectName: TextView = binding.titleTv
        var date: TextView = binding.dateTv
        var status: TextView = binding.statusTv
        var category: TextView = binding.categoryTv
        var id: TextView = binding.idTv
        val moreBtn = binding.moreBtn

    }

    override fun getFilter(): Filter {
        if(filter == null){
            filter = FilterLoanHistory(filterList, this)
        }
        return filter as FilterLoanHistory
    }


}