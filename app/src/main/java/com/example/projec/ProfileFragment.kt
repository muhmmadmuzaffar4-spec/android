package com.example.projec

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.projec.R
import com.example.projec.databinding.FragmentProfileBinding
import com.example.projec.helpar.sessionmanager
import com.example.projec.model.profilemodel
import com.example.projec.model.updateprofilemodel
import com.example.projec.route.RouteConfig
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private lateinit var session: sessionmanager
    private lateinit var api: RouteConfig

    // =============================
    // IMAGE PICKER
    // =============================
    private val imagePicker =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                // preview langsung
                Glide.with(requireContext())
                    .load(uri)
                    .placeholder(R.drawable.ilmi)
                    .into(binding.imgProfile)

                uploadPhoto(uri)
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)

        session = sessionmanager.init(requireContext())
        api = RouteConfig.create()

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Load awal dari cache/session
        loadProfileFromSession()

        // Ambil data terbaru dari server
        fetchProfileFromServer()

        // klik foto
        binding.imgProfile.setOnClickListener {
            imagePicker.launch("image/*")
        }

        // klik tombol update foto
        binding.btnUpdatePhoto.setOnClickListener {
            imagePicker.launch("image/*")
        }
        binding.btnBackProfile.setOnClickListener {
            // Using popBackStack is safer as it returns to wherever the user came from
            findNavController().popBackStack()
        }

        // ===============================
        // LOGOUT
        // ===============================
        binding.btnLogoutProfile.setOnClickListener {
            session.logout()
            startActivity(
                Intent(requireContext(), MainActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                }
            )
            requireActivity().finish()
        }
    }

    // =============================
    // LOAD PROFILE (DARI SESSION)
    // =============================
    private fun loadProfileFromSession() {
        val user = session.loginSession

        if (user != null) {
            // FOTO
            if (!user.photo.isNullOrEmpty()) {
                Glide.with(requireContext())
                    .load(user.photo)
                    .placeholder(R.drawable.ilmi)
                    .error(R.drawable.ilmi)
                    .into(binding.imgProfile)
            } else {
                binding.imgProfile.setImageResource(R.drawable.ilmi)
            }

            // HEADER
            binding.tvNamaProfile.text = user.nama
            binding.tvRoleProfile.text = user.role

            // DETAIL
            binding.tvIdUser.text = user.id_user.toString()
            binding.tvNama.text = user.nama
            binding.tvRole.text = user.role
            binding.tvMessage.text = user.message
        } else {
            // fallback
            binding.imgProfile.setImageResource(R.drawable.ilmi)
            binding.tvNamaProfile.text = "User"
            binding.tvRoleProfile.text = "-"
            binding.tvIdUser.text = "-"
            binding.tvNama.text = "-"
            binding.tvRole.text = "-"
            binding.tvMessage.text = "-"
        }
    }

    // =============================
    // SYNC DATA DARI SERVER
    // =============================
    private fun fetchProfileFromServer() {
        val idUser = session.getUserId()
        if (idUser == 0) return

        api.getProfile(idUser).enqueue(object : Callback<profilemodel> {
            override fun onResponse(call: Call<profilemodel>, response: Response<profilemodel>) {
                if (response.isSuccessful && response.body() != null) {
                    val data = response.body()!!.data
                    
                    // Update Session kita dengan data baru
                    val currentSession = session.loginSession
                    if (currentSession != null) {
                        val newSession = currentSession.copy(
                            nama = data.nama,
                            role = data.role,
                            photo = data.photo // URL foto dari server
                        )
                        session.loginSession = newSession
                        
                        // Perbarui UI
                        loadProfileFromSession()
                    }
                } else {
                    Log.e("ProfileFragment", "Gagal fetch profile: ${response.code()}")
                }
            }

            override fun onFailure(call: Call<profilemodel>, t: Throwable) {
                Log.e("ProfileFragment", "Error fetch profile: ${t.message}")
            }
        })
    }

    // =============================
    // UPLOAD FOTO KE SERVER
    // =============================
    private fun uploadPhoto(uri: Uri) {
        val idUser = session.getUserId()

        val file = File(requireContext().cacheDir, "profile.jpg")
        val inputStream = requireContext().contentResolver.openInputStream(uri)
        
        if (inputStream == null) {
            Toast.makeText(requireContext(), "Gagal membuka gambar", Toast.LENGTH_SHORT).show()
            return
        }

        inputStream.use { input ->
            file.outputStream().use { output ->
                input.copyTo(output)
            }
        }

        val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
        val photoPart = MultipartBody.Part.createFormData("photo", file.name, requestFile)

        api.updatePhotoProfile(idUser, photoPart)
            .enqueue(object : Callback<updateprofilemodel> {

                override fun onResponse(
                    call: Call<updateprofilemodel>,
                    response: Response<updateprofilemodel>
                ) {
                    if (response.isSuccessful && response.body() != null) {

                        // 🔥 FIX: Menggunakan 'photo' bukan 'photo_url'
                        val newPhotoUrl = response.body()!!.photo

                        // 🔥 UPDATE SESSION
                        session.updatePhoto(newPhotoUrl)

                        // 🔥 REFRESH UI
                        loadProfileFromSession()

                        Toast.makeText(
                            requireContext(),
                            "Foto profil berhasil diperbarui",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        Toast.makeText(
                            requireContext(),
                            "Upload gagal: ${response.message()}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(call: Call<updateprofilemodel>, t: Throwable) {
                    Toast.makeText(
                        requireContext(),
                        "Koneksi error: ${t.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    override fun onResume() {
        super.onResume()
        // Kita panggil fetch lagi saat resume untuk memastikan data fresh
        // misal kalau user balik dari halaman lain
        fetchProfileFromServer()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
