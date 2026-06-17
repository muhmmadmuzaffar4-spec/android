package com.example.projec

import android.app.DatePickerDialog
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.projec.databinding.FragmentTambahTitipanBarangBinding
import com.example.projec.helpar.FileUtils
import com.example.projec.helpar.sessionmanager
import com.example.projec.model.TitipanResponse
import com.example.projec.route.RetrofitClient
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Call
import java.util.Calendar

class TambahTitipanBarangFragment : Fragment() {

    private var _binding: FragmentTambahTitipanBarangBinding? = null
    private val binding get() = _binding!!
    private var imageUri: Uri? = null
    private val imagePickerLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            imageUri = uri
            binding.imgPreview.setImageURI(imageUri)
            binding.imgPreview.visibility = View.VISIBLE
            binding.layoutFotoPlaceholder.visibility = View.GONE
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTambahTitipanBarangBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Setup kategori spinner
        val kategoriList = arrayOf("Pilih Kategori Produk", "Makanan", "Minuman", "Snack", "Lainnya")
        val spinnerAdapter = android.widget.ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, kategoriList)
        binding.spinnerKategori.adapter = spinnerAdapter

        // Photo area click
        binding.layoutFoto.setOnClickListener {
            imagePickerLauncher.launch("image/*")
        }

        // Auto set today's date (hidden)
        val calendar = Calendar.getInstance()
        val day = String.format("%02d", calendar.get(Calendar.DAY_OF_MONTH))
        val mon = String.format("%02d", calendar.get(Calendar.MONTH) + 1)
        val year = calendar.get(Calendar.YEAR)
        binding.etTanggal.setText("$year-$mon-$day")

        binding.btnSimpan.setOnClickListener { simpanBarang() }
        binding.btnBacktambahbarang.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                val day = String.format("%02d", dayOfMonth)
                val mon = String.format("%02d", month + 1)
                binding.etTanggal.setText("$year-$mon-$day")
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun simpanBarang() {
        val nama = binding.etNama.text.toString()
        val kategoriPos = binding.spinnerKategori.selectedItemPosition
        val kategori = if (kategoriPos > 0) binding.spinnerKategori.selectedItem.toString() else ""
        val komposisi = binding.etKomposisi.text.toString()
        val hargaStr = binding.etHarga.text.toString()
        val stokStr = binding.etStok.text.toString()
        val tanggal = binding.etTanggal.text.toString()

        if (nama.isEmpty() || kategori.isEmpty() || komposisi.isEmpty() || hargaStr.isEmpty() || stokStr.isEmpty() || tanggal.isEmpty() || imageUri == null) {
            Toast.makeText(requireContext(), "Harap lengkapi data dan pilih gambar", Toast.LENGTH_SHORT).show()
            return
        }

        val session = sessionmanager.init(requireContext())
        val idGuru = session.loginSession?.id_user ?: 0

        // Prepare RequestBody
        val namaR = nama.toRequestBody("text/plain".toMediaTypeOrNull())
        val kategoriR = kategori.toRequestBody("text/plain".toMediaTypeOrNull())
        val komposisiR = komposisi.toRequestBody("text/plain".toMediaTypeOrNull())
        val hargaR = hargaStr.toRequestBody("text/plain".toMediaTypeOrNull())
        val stokR = stokStr.toRequestBody("text/plain".toMediaTypeOrNull())
        val tanggalR = tanggal.toRequestBody("text/plain".toMediaTypeOrNull())
        val idGuruR = idGuru.toString().toRequestBody("text/plain".toMediaTypeOrNull())
 
        // Prepare Image
        val path = FileUtils.getPath(requireContext(), imageUri!!)
        val file = java.io.File(path)
        val reqFile = file.asRequestBody("image/*".toMediaTypeOrNull())
        val body = MultipartBody.Part.createFormData("gambar_barang", file.name, reqFile)

        binding.btnSimpan.isEnabled = false
        RetrofitClient.instance.tambahBarang(namaR, kategoriR, komposisiR, hargaR, stokR, tanggalR, idGuruR, body)
            .enqueue(object : retrofit2.Callback<TitipanResponse> {
                override fun onResponse(call: Call<TitipanResponse>, response: retrofit2.Response<TitipanResponse>) {
                    binding.btnSimpan.isEnabled = true
                    val bodyResp = response.body()
                    if (response.isSuccessful && bodyResp != null) {
                        Toast.makeText(requireContext(), bodyResp.message ?: "Berhasil", Toast.LENGTH_SHORT).show()
                        findNavController().popBackStack()
                    } else {
                        Toast.makeText(requireContext(), "Gagal: ${response.message()}", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<TitipanResponse>, t: Throwable) {
                    binding.btnSimpan.isEnabled = true
                    Toast.makeText(requireContext(), "Error: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
