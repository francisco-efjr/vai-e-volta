package com.example.vaivoltaapp.Filter

import android.widget.Filter
import com.example.vaivoltaapp.Adapter.AdapterCategory
import com.example.vaivoltaapp.model.ModelCategory

class FilterCategory: Filter {

    //arraylist para pesquisa
    private var filterList: ArrayList<ModelCategory>

    //implementar filtragem
    private var adapterCategory: AdapterCategory

    //construtor
    constructor(filterList: ArrayList<ModelCategory>, adapterCategory: AdapterCategory) : super() {
        this.filterList = filterList
        this.adapterCategory = adapterCategory
    }

    override fun performFiltering(constraint: CharSequence?): FilterResults {
        var constraint = constraint
        val results = FilterResults()

        //sem valor nulo ou vazio
        if(constraint != null && constraint.isNotEmpty()){
            //pesquisar se o valor é nulo ou vazio

            //trocar de minusculo pra maiusculo (case sensitive)
            constraint = constraint.toString().uppercase()
            val filteredModels:ArrayList<ModelCategory> = ArrayList()
            for (i in 0 until filterList.size){
                //validate
                if(filterList[i].category.uppercase().contains(constraint)){
                    //add p/ lista de filtros
                    filteredModels.add(filterList[i])
                }
                results.count = filteredModels.size
                results.values = filteredModels

            }

        }
        else{
            results.count = filterList.size
            results.values = filterList
        }
        return results
    }

    override fun publishResults(constraint: CharSequence?, results: FilterResults) {
        //aplicar mudanças no filtro
        adapterCategory.categoryArrayList = results.values as ArrayList<ModelCategory>

        //notificar alterações
        adapterCategory.notifyDataSetChanged()
    }
}