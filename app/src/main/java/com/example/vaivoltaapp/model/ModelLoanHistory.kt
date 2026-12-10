package com.example.vaivoltaapp.model

class ModelLoanHistory {

    //variables
    var id: String = ""
    var userLocator: String = ""
    var userLessee: String = ""
    var userRequestingObject: String = ""
    var objectName: String = ""
    var objectDescription: String = ""
    var categoryId: String = ""
    var categoryName: String = ""
    var pricePerDay: String = ""
    var priceFineADay: String = ""
    var status: Long = 0
    var datePublication: Long = 0
    var dateSolicitation: Long = 0
    var dateAcceptance: Long = 0
    var dateLoan: Long = 0
    var previsionDateDevolution: Long = 0
    var dateDevolution: Long = 0
    var viewsCount: Long = 0
    var downloadsCount: Long = 0


    //construtor
    constructor()

    //parametros do construtor
    constructor(
                id: String,
                userLocator: String,
                userLessee: String,
                userRequestingObject: String,
                objectName: String,
                objectDescription: String,
                categoryId: String,
                categoryName: String,
                pricePerDay: String,
                priceFineADay: String,
                status: Long,
                datePublication: Long,
                dateSolicitation: Long,
                dateAcceptance: Long,
                dateLoan: Long,
                previsionDateDevolution: Long,
                dateDevolution: Long,
                viewsCount: Long,
                downloadsCount: Long
                )
    {
        this.id = id
        this.userLocator = userLocator
        this.userLessee = userLessee
        this.userRequestingObject = userRequestingObject
        this.objectName = objectName
        this.objectDescription = objectDescription
        this.categoryId = categoryId
        this.categoryName = categoryName
        this.pricePerDay = pricePerDay
        this.priceFineADay = priceFineADay
        this.status = status
        this.datePublication = datePublication
        this.dateSolicitation = dateSolicitation
        this.dateAcceptance = dateAcceptance
        this.dateLoan = dateLoan
        this.previsionDateDevolution = previsionDateDevolution
        this.dateDevolution = dateDevolution
        this.viewsCount = viewsCount
        this.downloadsCount = downloadsCount
    }

}