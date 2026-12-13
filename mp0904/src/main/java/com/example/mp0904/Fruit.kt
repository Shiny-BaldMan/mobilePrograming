package com.example.mp0904

import androidx.annotation.DrawableRes

class Fruit(val name: String, @DrawableRes val image: Int, val price: Int, var quantity: Int = 0) {
    val subtotal get() = price * quantity
}
