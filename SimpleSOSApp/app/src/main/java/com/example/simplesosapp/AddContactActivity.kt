package com.example.simplesosapp

import android.content.Context
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class AddContactActivity : AppCompatActivity() {

    private lateinit var contacts: MutableList<EmergencyContact>
    private lateinit var adapter: ArrayAdapter<EmergencyContact>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_contact)

        val etName = findViewById<EditText>(R.id.etName)
        val etPhone = findViewById<EditText>(R.id.etPhone)
        val btnSave = findViewById<Button>(R.id.btnSave)
        val listView = findViewById<ListView>(R.id.listViewContacts)

        contacts = loadContacts()

        adapter = object : ArrayAdapter<EmergencyContact>(
            this,
            android.R.layout.simple_list_item_1,
            contacts
        ) {
            override fun getView(position: Int, convertView: android.view.View?, parent: android.view.ViewGroup): android.view.View {
                val view = super.getView(position, convertView, parent)
                val contact = contacts[position]
                (view as TextView).text = "${contact.name} - ${contact.phone}"
                return view
            }
        }

        listView.adapter = adapter

        // Long press to delete
        listView.setOnItemLongClickListener { _, _, position, _ ->
            contacts.removeAt(position)
            saveContacts()
            adapter.notifyDataSetChanged()
            Toast.makeText(this, "Contact deleted", Toast.LENGTH_SHORT).show()
            true
        }

        btnSave.setOnClickListener {
            val name = etName.text.toString().trim()
            val phone = etPhone.text.toString().trim()

            if (name.isEmpty() || phone.isEmpty()) {
                Toast.makeText(this, "Enter all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            contacts.add(EmergencyContact(name, phone))
            saveContacts()
            adapter.notifyDataSetChanged()

            etName.text.clear()
            etPhone.text.clear()

            Toast.makeText(this, "Contact added", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadContacts(): MutableList<EmergencyContact> {
        val prefs = getSharedPreferences("EmergencyContacts", Context.MODE_PRIVATE)
        val json = prefs.getString("contacts", null) ?: return mutableListOf()
        val type = object : TypeToken<MutableList<EmergencyContact>>() {}.type
        return Gson().fromJson(json, type)
    }

    private fun saveContacts() {
        val prefs = getSharedPreferences("EmergencyContacts", Context.MODE_PRIVATE)
        prefs.edit()
            .putString("contacts", Gson().toJson(contacts))
            .apply()
    }
}
