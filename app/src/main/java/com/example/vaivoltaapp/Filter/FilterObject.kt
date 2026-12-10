package com.example.vaivoltaapp.Filter

import android.widget.Filter
import com.example.vaivoltaapp.Adapter.AdapterObject
import com.example.vaivoltaapp.model.ModelObject

class FilterObject : Filter {
    //arraylist in wich we want to search
    var filterList: ArrayList<ModelObject>
    //adapter in wich filter need to be implemented
    var adapterObject: AdapterObject

    //constructor
    constructor(filterList: ArrayList<ModelObject>, adapterObject: AdapterObject) : super() {
        this.filterList = filterList
        this.adapterObject = adapterObject
    }

    override fun performFiltering(constraint: CharSequence?): FilterResults {
        var constraint = constraint
        val results = FilterResults()

        //sem valor nulo ou vazio
        if(constraint != null && constraint.isNotEmpty()){
            //change to upper case, or lowercase to aviod case sensitivity
            constraint = constraint.toString().uppercase()
            var filteredModels:ArrayList<ModelObject> = ArrayList()
            for (i in 0 until filterList.size){
                //validate if match
                if(filterList[i].objectName.uppercase().contains(constraint)){
                    //searched value is similar to value in list, add to filtered list
                    filteredModels.add(filterList[i])
                }
            }
            results.count = filteredModels.size
            results.values = filteredModels
        }
        else{
            //searched value is either null or empty, return all data
            results.count = filterList.size
            results.values = filterList
        }

        return results //don't miss
    }

    override fun publishResults(constraint: CharSequence, results: FilterResults) {
        //adapter filter changes
        adapterObject.objectArrayList = results.values as ArrayList<ModelObject>

        //notify changes
        adapterObject.notifyDataSetChanged()
    }


}