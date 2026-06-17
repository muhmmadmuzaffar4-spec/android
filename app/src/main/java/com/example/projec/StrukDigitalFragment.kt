package com.example.projec

import android.content.ContentValues
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.projec.databinding.FragmentStrukDigitalBinding
import com.example.projec.helpar.sessionmanager
import com.example.projec.route.RouteConfig
import com.example.projec.model.loginmodel
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class StrukDigitalFragment : Fragment() {

    private var _binding: FragmentStrukDigitalBinding? = null
    private val binding get() = _binding!!

    private var namaProduk: String = ""
    private var namaPembeli: String = ""
    private var qty: Int = 1
    private var hargaSatuan: Int = 0
    private var totalBayar: Int = 0
    private var sisaSaldo: Long = 0L

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStrukDigitalBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        arguments?.let {
            namaProduk = it.getString("nama_produk", "-")
            namaPembeli = it.getString("nama_pembeli", "-")
            qty = it.getInt("qty", 1)
            hargaSatuan = it.getInt("harga_satuan", 0)
            totalBayar = it.getInt("total_bayar", 0)
            sisaSaldo = it.getLong("sisa_saldo", 0L)
        }

        setupReceipt()

        binding.btnShareWhatsApp.setOnClickListener { shareViaWhatsApp() }
        binding.btnKirimWeb.setOnClickListener { kirimKeWeb() }
        binding.btnCetakStruk.setOnClickListener { cetakStruk() }
        binding.btnKembali.setOnClickListener {
            findNavController().popBackStack(R.id.homePegawaiFragment, false)
        }
    }

    private fun setupReceipt() {
        val localeID = Locale("in", "ID")
        val numberFormat = NumberFormat.getCurrencyInstance(localeID)
        numberFormat.maximumFractionDigits = 0
        numberFormat.minimumFractionDigits = 0
        val transaksiDate = Date()
        val dateFormat = SimpleDateFormat("dd MMM yyyy HH:mm", localeID)
        val checkNo = SimpleDateFormat("yyyyMMddHHmmss", localeID).format(transaksiDate)
        val trxId = "TRX-" + SimpleDateFormat("yyyyMMdd-HHmmss", localeID).format(transaksiDate)
        val kasir = sessionmanager.init(requireContext()).getNama()?.ifBlank { "-" } ?: "-"
        val itemTotal = if (hargaSatuan > 0) hargaSatuan * qty else totalBayar

        binding.tvStatus.text = "TRANSAKSI BERHASIL"
        binding.tvNoTransaksi.text = trxId
        binding.tvCheckNo.text = checkNo
        binding.tvTanggal.text = dateFormat.format(transaksiDate)
        binding.tvKasir.text = kasir
        binding.tvPembeli.text = namaPembeli
        binding.tvNamaProduk.text = namaProduk
        binding.tvQtyHarga.text = qty.toString()
        binding.tvHargaSatuan.text = "x$qty"
        binding.tvItemTotal.text = numberFormat.format(itemTotal.toDouble())
        binding.tvSubtotal.text = numberFormat.format(totalBayar.toDouble())
        binding.tvDiskon.text = numberFormat.format(0.0)
        binding.tvPayment.text = numberFormat.format(totalBayar.toDouble())
        binding.tvTotalBayar.text = numberFormat.format(totalBayar.toDouble())
        binding.tvSisaSaldo.text = numberFormat.format(sisaSaldo.toDouble())
    }

    private fun kirimKeWeb() {
        val trxId = binding.tvNoTransaksi.text.toString()

        binding.btnKirimWeb.isEnabled = false
        binding.btnKirimWeb.text = "Mengirim..."

        RouteConfig.create().storeStrukDigital(
            noTransaksi = trxId,
            namaPembeli = namaPembeli,
            namaProduk = namaProduk,
            qty = qty,
            hargaSatuan = hargaSatuan,
            totalBayar = totalBayar,
            sisaSaldo = sisaSaldo
        ).enqueue(object : Callback<loginmodel> {
            override fun onResponse(call: Call<loginmodel>, response: Response<loginmodel>) {
                if (_binding == null) return
                binding.btnKirimWeb.isEnabled = true
                binding.btnKirimWeb.text = "Kirim Web"

                if (response.isSuccessful && response.body()?.response_code == 200) {
                    Toast.makeText(requireContext(), response.body()?.message ?: "Berhasil dikirim", Toast.LENGTH_SHORT).show()
                } else {
                    val errMsg = try {
                        val errObj = org.json.JSONObject(response.errorBody()?.string() ?: "")
                        errObj.optString("message", "Gagal mengirim data")
                    } catch (e: Exception) {
                        response.body()?.message ?: "Unknown Error"
                    }
                    Toast.makeText(requireContext(), "Gagal: $errMsg", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<loginmodel>, t: Throwable) {
                if (_binding == null) return
                binding.btnKirimWeb.isEnabled = true
                binding.btnKirimWeb.text = "Kirim Web"
                Toast.makeText(requireContext(), "Koneksi Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun cetakStruk() {
        try {
            // Capture the receipt card as a bitmap
            val cardView = binding.cardStruk
            val bitmap = Bitmap.createBitmap(cardView.width, cardView.height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            cardView.draw(canvas)

            // Save bitmap to file
            val uri = saveBitmapToGallery(bitmap)

            if (uri != null) {
                Toast.makeText(requireContext(), "Struk disimpan ke Galeri!", Toast.LENGTH_SHORT).show()

                // Open share/print dialog with the image
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "image/png"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                startActivity(Intent.createChooser(shareIntent, "Cetak atau Bagikan Struk"))
            } else {
                Toast.makeText(requireContext(), "Gagal menyimpan struk", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun saveBitmapToGallery(bitmap: Bitmap): Uri? {
        val filename = "Struk_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale("id")).format(Date())}.png"

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Android 10+ use MediaStore
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
                put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/StrukKantin")
            }
            val resolver = requireContext().contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
            uri?.let {
                val outputStream: OutputStream? = resolver.openOutputStream(it)
                outputStream?.use { stream ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
                }
            }
            uri
        } else {
            // Older Android: save to cache and use FileProvider
            val cacheDir = File(requireContext().cacheDir, "struk")
            cacheDir.mkdirs()
            val file = File(cacheDir, filename)
            FileOutputStream(file).use { stream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            }
            FileProvider.getUriForFile(
                requireContext(),
                "${requireContext().packageName}.provider",
                file
            )
        }
    }

    private fun shareViaWhatsApp() {
        val localeID = Locale("in", "ID")
        val numberFormat = NumberFormat.getCurrencyInstance(localeID)
        numberFormat.maximumFractionDigits = 0
        numberFormat.minimumFractionDigits = 0

        val message = buildString {
            appendLine("🧾 *STRUK DIGITAL - KANTIN PONPES*")
            appendLine("━━━━━━━━━━━━━━━━━━")
            appendLine("✅ *Transaksi Berhasil*")
            appendLine()
            appendLine("📋 *Detail Transaksi:*")
            appendLine("No: ${binding.tvNoTransaksi.text}")
            appendLine("Check No: ${binding.tvCheckNo.text}")
            appendLine("Tanggal: ${binding.tvTanggal.text}")
            appendLine("Kasir: ${binding.tvKasir.text}")
            appendLine("Pembeli: $namaPembeli")
            appendLine()
            appendLine("🛒 *Pembelian:*")
            appendLine("$namaProduk  $qty")
            appendLine("Harga satuan: ${numberFormat.format(hargaSatuan.toDouble())}")
            appendLine("━━━━━━━━━━━━━━━━━━")
            appendLine("*TOTAL: ${numberFormat.format(totalBayar.toDouble())}*")
            appendLine("Sisa Saldo: ${numberFormat.format(sisaSaldo.toDouble())}")
            appendLine("━━━━━━━━━━━━━━━━━━")
            appendLine()
            appendLine("Terima kasih 🙏")
        }

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            setPackage("com.whatsapp")
            putExtra(Intent.EXTRA_TEXT, message)
        }

        try {
            startActivity(intent)
        } catch (e: Exception) {
            val genericIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
            }
            startActivity(Intent.createChooser(genericIntent, "Bagikan Struk via"))
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
