package com.example.blinkit.utils

import com.example.blinkit.R

object Constants {


    val MERCHANT_ID = "PGTESTPAYUAT"
    val SALT_KEY = "099eb0cd-02cf-4e2a-8aca-3e6c6aff0399"
    var apiEndPoints = "/pg/v1/pay"
    val merchantTransactionId = "txnId"


    val allProductsCategory = arrayOf(
        "Beer",
        "Wine",
        "Whisky",
        "Brandy",
        "Rum",
        "Vodka",
        "Gin",
        "Tequila",
        "RTD / Coolers",
        "Premium / Imported",
        "Miniatures",
        "Party Packs"
    )
    val allProductsCategoryIcon = arrayOf(
        R.drawable.beer,
        R.drawable.wine,
        R.drawable.whisky,
        R.drawable.brandy,
        R.drawable.beer,
        R.drawable.wine,
        R.drawable.whisky,
        R.drawable.brandy,
        R.drawable.beer,
        R.drawable.wine,
        R.drawable.whisky,
        R.drawable.brandy,
    )
}