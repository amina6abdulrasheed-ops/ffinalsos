package com.example.simplesosapp

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.os.Bundle
import android.telephony.SmsManager
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import android.media.MediaPlayer



class MainActivity : AppCompatActivity() {
    private var sirenPlayer: MediaPlayer? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // SOS button
        findViewById<Button>(R.id.btnSOS).setOnClickListener {
            checkPermissions()
        }

        // Add contact button
        findViewById<Button>(R.id.btnAddContact).setOnClickListener {
            startActivity(Intent(this, AddContactActivity::class.java))
        }
    }

    private fun checkPermissions() {
        val permissions = arrayOf(
            Manifest.permission.SEND_SMS,
            Manifest.permission.CALL_PHONE,
            Manifest.permission.ACCESS_FINE_LOCATION
        )

        val denied = permissions.any {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (denied) {
            ActivityCompat.requestPermissions(this, permissions, 101)
        } else {
            sendSOS()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == 101 && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
            sendSOS()
        } else {
            Toast.makeText(this, "Permissions required", Toast.LENGTH_SHORT).show()
        }
    }

    @SuppressLint("MissingPermission")
    private fun sendSOS() {
        startSiren()


        val prefs = getSharedPreferences("EmergencyContacts", Context.MODE_PRIVATE)
        val json = prefs.getString("contacts", null)

        if (json == null) {
            Toast.makeText(this, "No emergency contacts added", Toast.LENGTH_SHORT).show()
            return
        }

        val gson = Gson()
        val type = object : TypeToken<List<EmergencyContact>>() {}.type
        val contacts: List<EmergencyContact> = gson.fromJson(json, type)

        if (contacts.isEmpty()) {
            Toast.makeText(this, "No emergency contacts added", Toast.LENGTH_SHORT).show()
            return
        }

        val locationManager =
            getSystemService(Context.LOCATION_SERVICE) as LocationManager

        val location =
            locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                ?: locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)

        if (location == null) {
            Toast.makeText(this, "Location not available", Toast.LENGTH_SHORT).show()
            return
        }

        val message =
            "  EMERGENCY ALERT " + "I am in danger. Please respond immediately.\\n\" +.\nLocation: https://maps.google.com/?q=${location.latitude},${location.longitude}"

        // 📩 Send SMS to ALL contacts
        for (contact in contacts) {
            SmsManager.getDefault().sendTextMessage(
                contact.phone,
                null,
                message,
                null,
                null
            )
        }

        // 📞 Call FIRST contact only
        val callIntent = Intent(Intent.ACTION_CALL)
        callIntent.data = Uri.parse("tel:${contacts[0].phone}")
        startActivity(callIntent)

        Toast.makeText(this, "SOS sent to all emergency contacts", Toast.LENGTH_LONG).show()
    }
    private fun startSiren() {
        if (sirenPlayer == null) {
            sirenPlayer = MediaPlayer.create(this, R.raw.siren)
            sirenPlayer?.isLooping = true
            sirenPlayer?.start()
        }
    }

    private fun stopSiren() {
        sirenPlayer?.stop()
        sirenPlayer?.release()
        sirenPlayer = null
    }

    override fun onDestroy() {
        super.onDestroy()
        stopSiren()
    }

}
