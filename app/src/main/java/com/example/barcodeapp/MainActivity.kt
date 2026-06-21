package com.example.barcodeapp

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.boklogov.barvision.ScannerActivity

class MainActivity : AppCompatActivity() {
    private val CAMERA_PERMISSION_REQUEST = 100
    private lateinit var resultTextView: TextView

    // создаем лончер для получения результата из scannerActivity
    private val scanLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val data = result.data
            val barcodeText = data?.getStringExtra(ScannerActivity.EXTRA_BARCODE_TEXT) ?: ""
            val barcodeFormat = data?.getStringExtra(ScannerActivity.EXTRA_BARCODE_FORMAT) ?: ""

            resultTextView.text = "Штрихкод: $barcodeText\nФормат: $barcodeFormat"
            Toast.makeText(this, "Отсканировано: $barcodeText", Toast.LENGTH_LONG).show()
        } else if (result.resultCode == RESULT_CANCELED) {
            Toast.makeText(this, "Сканирование отменено", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // инициализируем resultTextView
        resultTextView = findViewById(R.id.tv_result)

        val scanButton = findViewById<Button>(R.id.btn_scan)
        scanButton.setOnClickListener {
            // Проверяем разрешение на камеру (для Android 6+)
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.CAMERA),
                    CAMERA_PERMISSION_REQUEST
                )
            } else {
                // запускаем сканнер через лончер
                scanLauncher.launch(Intent(this, ScannerActivity::class.java))
            }
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == CAMERA_PERMISSION_REQUEST) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                scanLauncher.launch(Intent(this, ScannerActivity::class.java))
            } else {
                Toast.makeText(this, "Для сканирования нужно разрешение на камеру", Toast.LENGTH_LONG).show()
            }
        }
    }
}