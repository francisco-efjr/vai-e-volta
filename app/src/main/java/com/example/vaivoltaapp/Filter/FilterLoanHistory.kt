package com.example.vaivoltaapp.Filter

import android.widget.Filter
import com.example.vaivoltaapp.Adapter.AdapterLoanHistory
import com.example.vaivoltaapp.model.ModelLoanHistory

class FilterLoanHistory: Filter {

    //implementar filtragem
    private var adapterLoanHistory: AdapterLoanHistory

    //arraylist para pesquisa
    private var filterList: ArrayList<ModelLoanHistory>

    //construtor
    constructor(filterList: ArrayList<ModelLoanHistory>, adapterLoanHistory: AdapterLoanHistory) : super() {
        this.filterList = filterList
        this.adapterLoanHistory = adapterLoanHistory
    }

    override fun performFiltering(constraint: CharSequence?): FilterResults {
        var constraint = constraint
        val results = FilterResults()

        //sem valor nulo ou vazio
        if(constraint != null && constraint.isNotEmpty()){
            //pesquisar se o valor é nulo ou vazio

            //trocar de minusculo pra maiusculo (case sensitive)
            constraint = constraint.toString().uppercase()
            val filteredModels:ArrayList<ModelLoanHistory> = ArrayList()
            for (i in 0 until filterList.size){
                //validate
                if(filterList[i].objectName.uppercase().contains(constraint)){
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
        adapterLoanHistory.loanHistoryArrayList = results.values as ArrayList<ModelLoanHistory>

        //notificar alterações
        adapterLoanHistory.notifyDataSetChanged()
    }
}