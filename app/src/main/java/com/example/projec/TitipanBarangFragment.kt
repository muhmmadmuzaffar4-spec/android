package com.example.projec

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.net.Uri
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import com.example.projec.databinding.FragmentTitipanBarangBinding
import com.example.projec.model.TitipanResponse
import com.example.projec.route.RouteConfig
import com.example.projec.helpar.sessionmanager
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.io.FileOutputStream

class TitipanBarangFragment : Fragment() {
    private var _binding: FragmentTitipanBarangBinding? = null
    private val binding get() = _binding!!
    private var selectedImageUri: Uri? = null
    private val api by lazy { RouteConfig.create() }
    private lateinit var session: sessionmanager

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            selectedImageUri = uri
            binding.ivGambar.setImageURI(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTitipanBarangBinding.inflate(inflater, container, false)
        session = sessionmanager.init(requireContext())

        // Role guard: hanya Guru yang boleh mengakses
        val role = session.loginSession?.role
        if (role != "Guru") {
            Toast.makeText(requireContext(), "Akses ditolak", Toast.LENGTH_SHORT).show()
            requireActivity().onBackPressedDispatcher.onBackPressed()
            return binding.root
        }

        binding.btnPilihGambar.setOnClickListener {
            pickImage.launch("image/*")
        }

        binding.btnBatal.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        binding.btnSimpan.setOnClickListener {
            val nama = binding.edNamaBarang.text.toString().trim()
            val hargaStr = binding.edHarga.text.toString().trim()
            val jumlahStr = binding.edJumlah.text.toString().trim()
            val ket = binding.edKeterangan.text.toString().trim()

            var valid = true
            if (nama.isEmpty()) {
                binding.edNamaBarang.error = "Nama barang wajib diisi"
                valid = false
            }
            val harga = hargaStr.toDoubleOrNull()
            if (hargaStr.isEmpty() || harga == null || harga <= 0.0) {
                binding.edHarga.error = "Harga tidak valid"
                valid = false
            }
            val jumlah = jumlahStr.toIntOrNull()
            if (jumlahStr.isEmpty() || jumlah == null || jumlah <= 0) {
                binding.edJumlah.error = "Jumlah tidak valid"
                valid = false
            }

            if (!valid) return@setOnClickListener

            // Siapkan RequestBody teks
            val rbNama: RequestBody = nama.toRequestBody("text/plain".toMediaTypeOrNull())
            val rbHarga: RequestBody = hargaStr.toRequestBody("text/plain".toMediaTypeOrNull())
            val rbJumlah: RequestBody = jumlahStr.toRequestBody("text/plain".toMediaTypeOrNull())
            val rbKet: RequestBody = ket.toRequestBody("text/plain".toMediaTypeOrNull())

            // Siapkan Multipart gambar (opsional)
            val partGambar: MultipartBody.Part? = selectedImageUri?.let { uri ->
                val file = copyUriToCache(uri)
                val mime = requireContext().contentResolver.getType(uri) ?: "image/*"
                val req = file.asRequestBody(mime.toMediaTypeOrNull())
                MultipartBody.Part.createFormData("gambar", file.name, req)
            }

            // Panggil API
            api.createTitipan(rbNama, rbHarga, rbJumlah, rbKet, partGambar)
                .enqueue(object : Callback<TitipanResponse> {
                    override fun onResponse(
                        call: Call<TitipanResponse>,
                        response: Response<TitipanResponse>
                    ) {
                        if (response.isSuccessful) {
                            Toast.makeText(requireContext(), "Titipan tersimpan", Toast.LENGTH_SHORT).show()
                            requireActivity().onBackPressedDispatcher.onBackPressed()
                        } else {
                            Toast.makeText(requireContext(), "Gagal simpan (${response.code()})", Toast.LENGTH_SHORT).show()
                        }
                    }

                    override fun onFailure(call: Call<TitipanResponse>, t: Throwable) {
                        Toast.makeText(requireContext(), "Error: ${t.message}", Toast.LENGTH_SHORT).show()
                    }
                })
        }

        return binding.root
    }

    private fun copyUriToCache(uri: Uri): File {
        val input = requireContext().contentResolver.openInputStream(uri)!!
        val file = File(requireContext().cacheDir, "upload_${System.currentTimeMillis()}.tmp")
        FileOutputStream(file).use { out ->
            input.copyTo(out)
        }
        input.close()
        return file
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
