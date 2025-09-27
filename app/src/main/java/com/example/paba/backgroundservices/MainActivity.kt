package com.example.paba.backgroundservices

import android.app.ComponentCaller
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlinx.coroutines.MainScope
import android.Manifest
import kotlin.jvm.java


class MainActivity : AppCompatActivity() {
    private lateinit var _statusTextView: TextView
    private lateinit var _btnStart: Button

    private val permissionToRequest = if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
        arrayOf(
            Manifest.permission.ACTIVITY_RECOGNITION,
            Manifest.permission.POST_NOTIFICATIONS,
            Manifest.permission.ACCESS_FINE_LOCATION

            )
    } else{
        arrayOf(
            Manifest.permission.ACTIVITY_RECOGNITION,
            Manifest.permission.ACCESS_FINE_LOCATION
        )
    }


    companion object{
        const val ACTION_SERVICE_STOPPED_JUMP = "com.example.paba.backgroundservices.ACTION_SERVICE_STOPPED_JUMP"
        const val REQUEST_CODE_PERMISSIONS = 101
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CODE_PERMISSIONS){
            var allPermissionsGranted = true
            for (result in grantResults){
                if (result != android.content.pm.PackageManager.PERMISSION_GRANTED){
                    allPermissionsGranted = false
                    break
                }
            }

            if (allPermissionsGranted){
                val serviceIntent = Intent(this, TrackerService::class.java)
                startService(serviceIntent)
                finish()
            } else{
                _statusTextView.text = "Izin diperlukan untuk menjalankan layanan."
            }
        }
    }

    private fun handleIntent(intent: Intent){
        if(intent.action == ACTION_SERVICE_STOPPED_JUMP){
            _statusTextView.text == "Background services sudah berhenti karena Anda melompat."
        }else{
        }
    }

    override fun onNewIntent(intent: Intent, caller: ComponentCaller) {
        super.onNewIntent(intent, caller)
        intent.let {
            handleIntent(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        _statusTextView = findViewById(R.id.statusTextView)
        _btnStart = findViewById(R.id.btnStart)
        _btnStart.setOnClickListener {
            ActivityCompat.requestPermissions(
                this,
                permissionToRequest,
                REQUEST_CODE_PERMISSIONS
            )
        }

        handleIntent(intent)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}