package com.example.vaivoltaapp.model

class ModelCategory {

    //variables
    var id: String = ""
    var category: String = ""
    var timestamp: Long = 0
    var uid: String = ""

    //construtor
    constructor()

    //parametros do construtor
    constructor(id: String, category: String, timestamp: Long, uid: String) {
        this.id = id
        this.category = category
        this.timestamp = timestamp
        this.uid = uid
    }

}