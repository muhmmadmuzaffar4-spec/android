package com.example.projec

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.os.Bundle
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.view.animation.LinearInterpolator
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.projec.databinding.FragmentCekKartuSantriBinding
import com.example.projec.helpar.sessionmanager
import com.example.projec.model.SantriCardResponse
import com.example.projec.route.RouteConfig
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.NumberFormat
import java.util.Locale

class CekKartuSantriFragment : Fragment() {

    private var _binding: FragmentCekKartuSantriBinding? = null
    private val binding get() = _binding!!

    private var laserAnimator: ObjectAnimator? = null
    private var pulseAnimator: ObjectAnimator? = null

    // Register ZXing Scanner Launcher inside Fragment
    private val barcodeLauncher = registerForActivityResult(ScanContract()) { result ->
        if (result.contents == null) {
            Toast.makeText(requireContext(), "Scan dibatalkan", Toast.LENGTH_SHORT).show()
        } else {
            val uid = extractUid(result.contents)
            prosesCekKartu(uid)
        }
    }

    private fun extractUid(content: String): String {
        return try {
            val json = JSONObject(content)
            if (json.has("uid")) {
                json.getString("uid")
            } else {
                content.trim()
            }
        } catch (e: Exception) {
            content.trim()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCekKartuSantriBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.btnScan.setOnClickListener {
            startScan()
        }

        binding.btnRescan.setOnClickListener {
            // Animate result card out, then start scan
            val exitAnim = AnimationUtils.loadAnimation(requireContext(), R.anim.slide_up_fade_out)
            binding.cardResult.startAnimation(exitAnim)
            binding.cardResult.postDelayed({
                if (_binding != null) {
                    binding.cardResult.visibility = View.GONE
                    binding.cardScanPrompt.visibility = View.VISIBLE
                    binding.etIdKartu.text?.clear()
                    binding.tilIdKartu.error = null
                    val enterAnim = AnimationUtils.loadAnimation(requireContext(), R.anim.slide_up_fade_in)
                    binding.cardScanPrompt.startAnimation(enterAnim)
                    startScan()
                }
            }, 250)
        }

        // Tombol CEK ID KARTU (input manual)
        binding.btnCekIdKartu.setOnClickListener {
            prosesInputManual()
        }

        // Aksi keyboard "Search" / "Go" pada field ID kartu
        binding.etIdKartu.setOnEditorActionListener { _, actionId, event ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH ||
                actionId == EditorInfo.IME_ACTION_DONE ||
                (event?.action == KeyEvent.ACTION_DOWN && event.keyCode == KeyEvent.KEYCODE_ENTER)
            ) {
                prosesInputManual()
                true
            } else {
                false
            }
        }
    }

    private fun prosesInputManual() {
        val idKartu = binding.etIdKartu.text?.toString()?.trim() ?: ""
        if (idKartu.isEmpty()) {
            binding.tilIdKartu.error = "ID Kartu tidak boleh kosong"
            binding.etIdKartu.requestFocus()
            return
        }
        binding.tilIdKartu.error = null

        // Sembunyikan keyboard
        val imm = requireContext().getSystemService(InputMethodManager::class.java)
        imm?.hideSoftInputFromWindow(binding.etIdKartu.windowToken, 0)

        prosesCekKartu(idKartu)
    }

    private fun startScan() {
        val options = ScanOptions()
        options.setDesiredBarcodeFormats(ScanOptions.ALL_CODE_TYPES)
        options.setPrompt("Scan QR Kartu Santri")
        options.setCameraId(0)
        options.setBeepEnabled(true)
        options.setBarcodeImageEnabled(false)
        options.setCaptureActivity(CustomScannerActivity::class.java)
        options.setOrientationLocked(true)
        barcodeLauncher.launch(options)
    }

    private fun startScanAnimation() {
        binding.vLaserLine.visibility = View.VISIBLE
        
        // 1. Laser Beam Animation (Up & Down)
        laserAnimator = ObjectAnimator.ofFloat(
            binding.vLaserLine,
            "translationY",
            0f,
            binding.containerScanAnimation.height.toFloat() - 20f
        ).apply {
            duration = 1500
            repeatMode = ValueAnimator.REVERSE
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
            start()
        }

        // 2. Pulse Animation for the Scan Icon
        pulseAnimator = ObjectAnimator.ofFloat(
            binding.ivScanningIcon,
            "alpha",
            1f, 0.4f
        ).apply {
            duration = 800
            repeatMode = ValueAnimator.REVERSE
            repeatCount = ValueAnimator.INFINITE
            start()
        }
    }

    private fun stopScanAnimation() {
        laserAnimator?.cancel()
        pulseAnimator?.cancel()
        binding.vLaserLine.visibility = View.INVISIBLE
        binding.ivScanningIcon.alpha = 1f
    }

    private fun showSuccessAnimation(onComplete: () -> Unit) {
        binding.overlayAnimation.visibility = View.VISIBLE
        binding.animCard.translationY = 0f
        binding.animCard.rotationX = 0f
        binding.animCard.rotation = 0f
        binding.animCard.scaleX = 1f
        binding.animCard.scaleY = 1f
        binding.phoneSilhouette.translationX = 0f
        binding.phoneSilhouette.rotation = 0f
        binding.phoneSilhouette.scaleX = 1f
        binding.phoneSilhouette.scaleY = 1f
        
        binding.vPulseWave.visibility = View.INVISIBLE
        binding.vPulseWave.scaleX = 0f
        binding.vPulseWave.scaleY = 0f
        binding.vPulseWave.alpha = 1f

        binding.ivCheckSuccess.visibility = View.INVISIBLE
        binding.ivCheckSuccess.scaleX = 0f
        binding.ivCheckSuccess.scaleY = 0f
        binding.tvAnimStatus.text = "Berhasil Membaca Kartu!"

        // 1. Premium Slide & Tilt with AnticipateOvershoot
        binding.animCard.animate()
            .translationY(-180f)
            .rotationX(-25f)
            .rotation(8f)
            .scaleX(1.1f)
            .scaleY(1.1f)
            .setDuration(800)
            .setInterpolator(android.view.animation.AnticipateOvershootInterpolator())
            .withEndAction {
                // 2. IMPACT EFFECTS
                
                // Pulse Wave Radiation
                binding.vPulseWave.visibility = View.VISIBLE
                binding.vPulseWave.animate()
                    .scaleX(3.5f)
                    .scaleY(3.5f)
                    .alpha(0f)
                    .setDuration(600)
                    .setInterpolator(android.view.animation.DecelerateInterpolator())
                    .start()

                // Tap Vibration & Impact Feedback (Shake + Scale Bounce)
                binding.phoneSilhouette.animate()
                    .translationX(8f)
                    .rotation(2f)
                    .scaleX(0.95f)
                    .scaleY(1.05f)
                    .setDuration(80)
                    .withEndAction {
                        binding.phoneSilhouette.animate()
                            .translationX(-8f)
                            .rotation(-2f)
                            .scaleX(1.05f)
                            .scaleY(0.95f)
                            .setDuration(80)
                            .withEndAction {
                                binding.phoneSilhouette.animate()
                                    .translationX(0f)
                                    .rotation(0f)
                                    .scaleX(1f)
                                    .scaleY(1f)
                                    .setDuration(80)
                                    .start()
                            }
                            .start()
                    }
                    .start()

                // 3. Dramatic Checkmark Pop
                binding.ivCheckSuccess.visibility = View.VISIBLE
                binding.ivCheckSuccess.animate()
                    .scaleX(1.3f)
                    .scaleY(1.3f)
                    .rotation(360f)
                    .setDuration(400)
                    .setInterpolator(android.view.animation.OvershootInterpolator())
                    .withEndAction {
                        binding.ivCheckSuccess.animate().scaleX(1f).scaleY(1f).setDuration(150).start()
                    }
                    .start()
                
                // 4. Smooth Exit Transition
                binding.animCard.postDelayed({
                    if (_binding == null) return@postDelayed
                    binding.overlayAnimation.animate()
                        .alpha(0f)
                        .setDuration(450)
                        .withEndAction {
                            if (_binding != null) {
                                binding.overlayAnimation.visibility = View.GONE
                                binding.overlayAnimation.alpha = 1f
                                onComplete()
                            }
                        }
                        .start()
                }, 1000)
            }
            .start()
    }

    private fun prosesCekKartu(uid: String) {
        // Show professional shimmer instead of standard progress bar
        binding.shimmerViewContainer.visibility = View.VISIBLE
        binding.shimmerViewContainer.startShimmer()
        binding.progressBar.visibility = View.GONE 
        
        startScanAnimation()

        RouteConfig.create().cekKartu(uid).enqueue(object : Callback<SantriCardResponse> {
            override fun onResponse(call: Call<SantriCardResponse>, response: Response<SantriCardResponse>) {
                if (_binding == null) return
                binding.shimmerViewContainer.stopShimmer()
                binding.shimmerViewContainer.visibility = View.GONE
                stopScanAnimation()

                if (response.isSuccessful && response.body()?.status == true) {
                    val santri = response.body()?.data
                    if (santri != null) {
                        showSuccessAnimation {
                            displayData(santri)
                        }
                    } else {
                        showError("Data santri tidak ditemukan")
                    }
                } else {
                    val msg = response.body()?.message ?: "Kartu tidak terdaftar atau sistem error"
                    showError(msg)
                }
            }

            override fun onFailure(call: Call<SantriCardResponse>, t: Throwable) {
                if (_binding == null) return
                binding.shimmerViewContainer.stopShimmer()
                binding.shimmerViewContainer.visibility = View.GONE
                stopScanAnimation()
                showError("Koneksi Error: ${t.message}")
            }
        })
    }

    private fun animateDetailsStaggered() {
        // 1. Animate Avatar with Scale + Overshoot
        binding.tvInitials.scaleX = 0f
        binding.tvInitials.scaleY = 0f
        binding.tvInitials.animate()
            .scaleX(1f).scaleY(1f)
            .setDuration(500)
            .setInterpolator(android.view.animation.OvershootInterpolator())
            .start()

        // 2. Animate details grid with staggered delay
        val grid = binding.cardResult.getChildAt(0) as? ViewGroup
        if (grid != null) {
            for (i in 0 until grid.childCount) {
                val child = grid.getChildAt(i)
                child.alpha = 0f
                child.translationY = 20f
                child.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(400)
                    .setStartDelay(100L * i)
                    .start()
            }
        }
    }

    private fun displayData(data: com.example.projec.model.SantriData) {
        // Animate prompt card out
        val exitAnim = AnimationUtils.loadAnimation(requireContext(), R.anim.slide_up_fade_out)
        binding.cardScanPrompt.startAnimation(exitAnim)
        
        binding.cardScanPrompt.postDelayed({
            if (_binding == null) return@postDelayed
            binding.cardScanPrompt.visibility = View.GONE

            // Populate data
            binding.tvNamaSantri.text = data.nama_lengkap
            
            // Strict Role-based masking: Only Bendahara sees plain text
            val role = sessionmanager.init(requireContext()).loginSession?.role?.lowercase()
            if (role == "bendahara") {
                binding.tvNisn.text = "UID: ${data.nisn}"
            } else {
                binding.tvNisn.text = "UID: •••••••••"
            }

            val initials = data.nama_lengkap
                .trim()
                .split("\\s+".toRegex())
                .filter { it.isNotEmpty() }
                .take(2)
                .joinToString("") { it.first().uppercase() }
            binding.tvInitials.text = initials

            binding.tvStatusKartu.text = data.status_kartu.uppercase()
            if (data.status_kartu.equals("aktif", ignoreCase = true)) {
                binding.tvStatusKartu.setTextColor(
                    ContextCompat.getColor(requireContext(), android.R.color.holo_green_dark)
                )
                binding.tvStatusKartu.backgroundTintList = ContextCompat.getColorStateList(requireContext(), android.R.color.holo_green_light)
            } else {
                binding.tvStatusKartu.setTextColor(
                    ContextCompat.getColor(requireContext(), android.R.color.holo_red_dark)
                )
                binding.tvStatusKartu.backgroundTintList = ContextCompat.getColorStateList(requireContext(), android.R.color.holo_red_light)
            }
            binding.tvStatusKartu.setPadding(32, 8, 32, 8) // Pill padding

            val localeID = Locale("in", "ID")
            val numberFormat = NumberFormat.getCurrencyInstance(localeID)
            binding.tvSaldo.text = numberFormat.format(data.saldo.toDouble())

            binding.tvWali.text = data.wali_santri ?: "-"
            binding.tvHpWali.text = data.no_hp_wali ?: "-"
            binding.tvAlamat.text = data.alamat
            binding.tvSekolah.text = data.nama_sekolah ?: "-"

            // Show card
            binding.cardResult.visibility = View.VISIBLE
            animateDetailsStaggered()
            
            val anim = AnimationUtils.loadAnimation(requireContext(), R.anim.slide_up_fade_in)
            binding.cardResult.startAnimation(anim)
        }, 200)
    }

    private fun showError(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()

        // 1. Hide results if any
        binding.cardResult.visibility = View.GONE
        
        // 2. Show and Shake the prompt card
        binding.cardScanPrompt.visibility = View.VISIBLE
        binding.cardScanPrompt.animate()
            .translationX(10f)
            .setDuration(50)
            .withEndAction {
                binding.cardScanPrompt.animate()
                    .translationX(-10f)
                    .setDuration(50)
                    .withEndAction {
                        binding.cardScanPrompt.animate().translationX(0f).setDuration(50).start()
                    }
                    .start()
            }
            .start()

        val anim = AnimationUtils.loadAnimation(requireContext(), R.anim.slide_up_fade_in)
        binding.cardScanPrompt.startAnimation(anim)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        stopScanAnimation()
        _binding = null
    }
}
