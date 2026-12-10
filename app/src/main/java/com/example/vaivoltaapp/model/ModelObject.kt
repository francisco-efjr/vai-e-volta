package com.example.vaivoltaapp.model

class ModelObject {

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
    var timestamp: Long = 0
    var viewsCount: Long = 0
    var downloadsCount: Long = 0

    //empty constructor (required by firebase)
    constructor()

    //parameterized constructor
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
        timestamp: Long,
        viewsCount: Long,
        downloadsCount: Long,

    ) {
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
        this.timestamp = timestamp
        this.viewsCount = viewsCount
        this.downloadsCount = downloadsCount

    }
}



