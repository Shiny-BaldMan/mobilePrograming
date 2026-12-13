package com.example.mp1004

/** 가계부 한 줄. category 는 "수입" 또는 "지출", date 는 yyyy-MM-dd */
data class Entry(
    val seq: Int,
    val category: String,
    val purpose: String,
    val date: String,
    val money: Int,
    val memo: String,
)
