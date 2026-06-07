package com.example.numberbook

data class Contact(
    var id: Int = 0,
    var name: String? = null,
    var phone: String? = null,
    var source: String? = "mobile",
    var created_at: String? = null
) {
    constructor(name: String, phone: String) : this(0, name, phone, "mobile", null)
}