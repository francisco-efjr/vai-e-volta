package com.example.vaivoltaapp.model

class ModelProfile {

    //variables
    var firstName: String = ""
    var lastName: String = ""
    var email: String = ""
    var phoneNumber: String = ""
    var cpf: String = ""
    var timestamp: Long = 0
    var uid: String = ""

    //construtor
    constructor()

    //parametros do construtor
    constructor(firstName: String, lastName: String, phoneNumber: String, cpf: String, timestamp: Long, uid: String) {
        this.firstName = firstName
        this.lastName = lastName
        this.phoneNumber = phoneNumber
        this.cpf = cpf
        this.timestamp = timestamp
        this.uid = uid
    }

}