package com.example.numberbook

import android.Manifest
import android.content.pm.PackageManager
import android.database.Cursor
import android.os.Bundle
import android.provider.ContactsContract
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {

    private lateinit var btnLoadContacts: Button
    private lateinit var btnSyncContacts: Button
    private lateinit var btnSearch: Button
    private lateinit var etKeyword: EditText
    private lateinit var recyclerViewContacts: RecyclerView
    private lateinit var adapter: ContactAdapter
    private val contactList = mutableListOf<Contact>()
    private lateinit var contactApi: ContactApi

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        btnLoadContacts = findViewById(R.id.btnLoadContacts)
        btnSyncContacts = findViewById(R.id.btnSyncContacts)
        btnSearch = findViewById(R.id.btnSearch)
        etKeyword = findViewById(R.id.etKeyword)
        recyclerViewContacts = findViewById(R.id.recyclerViewContacts)

        recyclerViewContacts.layoutManager = LinearLayoutManager(this)
        adapter = ContactAdapter(contactList)
        recyclerViewContacts.adapter = adapter

        contactApi = RetrofitClient.client.create(ContactApi::class.java)

        btnLoadContacts.setOnClickListener { checkPermissionAndLoadContacts() }
        btnSyncContacts.setOnClickListener { syncContactsToServer() }
        btnSearch.setOnClickListener { searchContacts() }
    }

    private fun checkPermissionAndLoadContacts() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS)
            == PackageManager.PERMISSION_GRANTED
        ) {
            loadContacts()
        } else {
            requestPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
        }
    }

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                loadContacts()
            } else {
                Toast.makeText(this, "Permission refusée", Toast.LENGTH_SHORT).show()
            }
        }

    private fun loadContacts() {
        contactList.clear()

        val cursor: Cursor? = contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            null,
            null,
            null,
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"
        )

        cursor?.use {
            val nameIndex = it.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
            val numberIndex = it.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER)

            while (it.moveToNext()) {
                val name = it.getString(nameIndex)
                val phone = it.getString(numberIndex)
                contactList.add(Contact(name, phone))
            }
        }

        adapter.updateData(contactList)
        Toast.makeText(this, "Contacts chargés : ${contactList.size}", Toast.LENGTH_SHORT).show()
    }

    private fun syncContactsToServer() {
        if (contactList.isEmpty()) {
            Toast.makeText(this, "Aucun contact à synchroniser", Toast.LENGTH_SHORT).show()
            return
        }

        var successCount = 0
        var totalProcessed = 0

        for (contact in contactList) {
            contactApi.insertContact(contact).enqueue(object : Callback<ApiResponse> {
                override fun onResponse(call: Call<ApiResponse>, response: Response<ApiResponse>) {
                    totalProcessed++
                    if (response.isSuccessful && response.body()?.success == true) {
                        successCount++
                    }
                    checkSyncProgress(totalProcessed, successCount)
                }

                override fun onFailure(call: Call<ApiResponse>, t: Throwable) {
                    totalProcessed++
                    checkSyncProgress(totalProcessed, successCount)
                }
            })
        }
        Toast.makeText(this, "Synchronisation lancée...", Toast.LENGTH_SHORT).show()
    }

    private fun checkSyncProgress(totalProcessed: Int, successCount: Int) {
        if (totalProcessed == contactList.size) {
            Toast.makeText(
                this,
                "Synchronisation terminée : $successCount/${contactList.size} réussis",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun searchContacts() {
        val keyword = etKeyword.text.toString().trim()

        if (keyword.isEmpty()) {
            Toast.makeText(this, "Saisir un nom ou un numéro", Toast.LENGTH_SHORT).show()
            return
        }

        contactApi.searchContacts(keyword).enqueue(object : Callback<List<Contact>> {
            override fun onResponse(call: Call<List<Contact>>, response: Response<List<Contact>>) {
                if (response.isSuccessful && response.body() != null) {
                    adapter.updateData(response.body()!!)
                    Toast.makeText(this@MainActivity, "Résultats : ${response.body()!!.size}", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this@MainActivity, "Erreur serveur", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<List<Contact>>, t: Throwable) {
                Toast.makeText(this@MainActivity, "Erreur réseau : ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}