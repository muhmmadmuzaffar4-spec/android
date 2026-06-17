package com.example.projec

import android.net.Uri
import android.os.Bundle
import android.os.PersistableBundle
import android.view.KeyEvent
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.zxing.BinaryBitmap
import com.google.zxing.MultiFormatReader
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.journeyapps.barcodescanner.CaptureManager
import com.journeyapps.barcodescanner.DecoratedBarcodeView
import com.journeyapps.barcodescanner.DefaultDecoderFactory
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.google.zxing.BarcodeFormat
import com.google.zxing.DecodeHintType

/**
 * Custom CaptureActivity to lock orientation to portrait and fix distortion.
 */
class CustomScannerActivity : AppCompatActivity() {

    private lateinit var capture: CaptureManager
    private lateinit var barcodeScannerView: DecoratedBarcodeView
    private lateinit var btnPickGallery: FloatingActionButton
    private lateinit var btnSwitchCamera: FloatingActionButton

    private val selectImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            decodeImageFromUri(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_custom_scanner)

        barcodeScannerView = findViewById(R.id.zxing_barcode_scanner)
        btnPickGallery = findViewById(R.id.btn_pick_gallery)

        capture = CaptureManager(this, barcodeScannerView)
        capture.initializeFromIntent(intent, savedInstanceState)
        
        // --- 🎥 ENHANCED CAMERA SETTINGS FOR SMALL BARCODES ---
        val cameraSettings = com.journeyapps.barcodescanner.camera.CameraSettings()
        cameraSettings.isAutoFocusEnabled = true // Ensure Continuous Auto-Focus
        cameraSettings.isContinuousFocusEnabled = true // Hard-force continuous focus
        
        // Let the library use the ID provided in the intent (usually 0 for back camera)
        // This is safer for emulator webcam mapping
        barcodeScannerView.cameraSettings = cameraSettings
        // -----------------------------------------------------

        btnSwitchCamera = findViewById(R.id.btn_switch_camera)
        btnSwitchCamera.setOnClickListener {
            val settings = barcodeScannerView.cameraSettings
            // Toggle: if current is 1 (front), switch to 0 (back); else switch to 1
            val currentId = settings.requestedCameraId
            val nextId = if (currentId == 1) 0 else 1
            
            settings.requestedCameraId = nextId
            barcodeScannerView.cameraSettings = settings
            
            // Restart preview to apply new camera setting
            barcodeScannerView.pause()
            barcodeScannerView.resume()
            
            val msg = if (nextId == 1) "Ganti ke Kamera Depan" else "Ganti ke Kamera Belakang"
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }

        // --- 🎯 ENHANCED DECODING FOR SMALL/DISTANT QR CODES ---
        val formats = listOf(BarcodeFormat.QR_CODE) // Only look for QR Codes (faster & more accurate)
        val hints = mutableMapOf<DecodeHintType, Any>()
        hints[DecodeHintType.TRY_HARDER] = true // Spend more CPU cycles to find difficult/small codes
        
        barcodeScannerView.barcodeView.decoderFactory = DefaultDecoderFactory(formats, hints, null, 2)
        // -----------------------------------------------------

        capture.decode()

        btnPickGallery.setOnClickListener {
            // Open gallery to pick an image
            selectImageLauncher.launch("image/*")
        }
    }

    private fun decodeImageFromUri(uri: Uri) {
        try {
            val bitmap = contentResolver.openInputStream(uri)?.use { inputStream ->
                BitmapFactory.decodeStream(inputStream)
            }
            if (bitmap == null) {
                Toast.makeText(this, "Gagal membaca gambar", Toast.LENGTH_SHORT).show()
                return
            }
            val decodedResult = scanQRImage(bitmap)
            
            if (decodedResult != null) {
                // If QR code found, return the result back to calling Activity/Fragment
                val resultIntent = android.content.Intent()
                resultIntent.putExtra("SCAN_RESULT", decodedResult)
                setResult(android.app.Activity.RESULT_OK, resultIntent)
                finish()
            } else {
                Toast.makeText(this, "QR Code tidak ditemukan pada gambar", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Gagal memproses gambar", Toast.LENGTH_SHORT).show()
        }
    }

    private fun scanQRImage(bMap: Bitmap): String? {
        val intArray = IntArray(bMap.width * bMap.height)
        bMap.getPixels(intArray, 0, bMap.width, 0, 0, bMap.width, bMap.height)
        val source = RGBLuminanceSource(bMap.width, bMap.height, intArray)
        val bitmap = BinaryBitmap(HybridBinarizer(source))
        val reader = MultiFormatReader()
        
        // Add TRY_HARDER hint here too for gallery images
        val hints = mutableMapOf<DecodeHintType, Any>()
        hints[DecodeHintType.TRY_HARDER] = true
        hints[DecodeHintType.POSSIBLE_FORMATS] = listOf(BarcodeFormat.QR_CODE)
        
        return try {
            val result = reader.decode(bitmap, hints)
            result.text
        } catch (e: Exception) {
            null
        }
    }

    override fun onResume() {
        super.onResume()
        capture.onResume()
    }

    override fun onPause() {
        super.onPause()
        capture.onPause()
    }

    override fun onDestroy() {
        super.onDestroy()
        capture.onDestroy()
    }

    override fun onSaveInstanceState(outState: Bundle, outPersistentState: PersistableBundle) {
        super.onSaveInstanceState(outState, outPersistentState)
        capture.onSaveInstanceState(outState)
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        return barcodeScannerView.onKeyDown(keyCode, event) || super.onKeyDown(keyCode, event)
    }
}
