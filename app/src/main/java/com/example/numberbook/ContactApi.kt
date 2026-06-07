package com.example.numberbook

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ContactApi {

    @POST("insertContact.php")
    fun insertContact(@Body contact: Contact): Call<ApiResponse>

    @GET("getAllContacts.php")
    fun getAllContacts(): Call<List<Contact>>

    @GET("searchContact.php")
    fun searchContacts(@Query("keyword") keyword: String): Call<List<Contact>>
}