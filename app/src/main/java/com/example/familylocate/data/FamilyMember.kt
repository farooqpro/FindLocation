package com.example.familylocate.data

data class FamilyMember(
    val id: String = "",
    val name: String = "",
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    val updatedAt: Long = 0L
)
