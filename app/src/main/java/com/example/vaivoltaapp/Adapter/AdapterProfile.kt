package com.example.vaivoltaapp.Adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.recyclerview.widget.RecyclerView
import com.example.vaivoltaapp.databinding.HeaderBinding
import com.example.vaivoltaapp.model.ModelProfile

class AdapterProfile:RecyclerView.Adapter<AdapterProfile.HolderProfile>, Filterable{
    private val context: Context
    var profile: ModelProfile

    private lateinit var binding: HeaderBinding

    //construtor
    constructor(context: Context, profile: ModelProfile) {
        this.context = context
        this.profile = profile
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HolderProfile {
        binding = HeaderBinding.inflate(LayoutInflater.from(context), parent, false)

        return HolderProfile(binding.root)
    }

    inner class HolderProfile(itemView: View): RecyclerView.ViewHolder(itemView){
        var firstNameUser: TextView = binding.firstNameUser
    }
    //Não é utilizado ArrayList
    override fun getItemCount(): Int {
        TODO("Not yet implemented")
    }
    //Não é utilizado filtragem
    override fun getFilter(): Filter {
        TODO("Not yet implemented")
    }

    override fun onBindViewHolder(holder: HolderProfile, position: Int) {
        /*----- Get dado, set dado----*/

        //get dado
        val model = profile
        val firstName = model.firstName
        val uid = model.uid
        val timestamp = model.timestamp

        //set dado
        holder.firstNameUser.text = firstName
    }

}
