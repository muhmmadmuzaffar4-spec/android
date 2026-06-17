package com.example.projec

import android.animation.ObjectAnimator
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.projec.adapter.CartAdapter
import com.example.projec.databinding.FragmentCartBinding
import com.example.projec.model.CartManager
import com.example.projec.model.ItemTransaksi
import com.example.projec.model.SantriCardResponse
import com.example.projec.model.TransaksiRequest
import com.example.projec.model.loginmodel
import com.example.projec.route.RouteConfig
import com.example.projec.util.NotificationUtils
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.NumberFormat
import java.util.Locale

class CartFragment : Fragment() {

    private var _binding: FragmentCartBinding? = null
    private val binding get() = _binding!!
    private lateinit var cartAdapter: CartAdapter
    private var laserAnimator: ObjectAnimator? = null
    private var isPaymentInProgress = false

    // Register ZXing Scanner Launcher inside Fragment
    private val barcodeLauncher = registerForActivityResult(ScanContract()) { result ->
        if (result.contents == null) {
            Toast.makeText(requireContext(), "Scan dibatalkan", Toast.LENGTH_LONG).show()
        } else {
            val uid = extractUid(result.contents)
            binding.etUidKartu.setText(uid)
            prosesBayar(uid)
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
        _binding = FragmentCartBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        setupRecyclerView()
        updateUI()

        binding.btnScanKartu.setOnClickListener {
            if (CartManager.getTotalItems() == 0) {
                Toast.makeText(requireContext(), "Keranjang kosong!", Toast.LENGTH_SHORT).show()
            } else {
                startScan()
            }
        }

        binding.btnCheckout.setOnClickListener {
            if (CartManager.getTotalItems() == 0) {
                Toast.makeText(requireContext(), "Keranjang kosong!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            val uid = binding.etUidKartu.text?.toString()?.trim().orEmpty()
            if (uid.isEmpty()) {
                binding.etUidKartu.error = "ID Santri wajib diisi"
                Toast.makeText(requireContext(), "Silakan isi ID Santri atau tap tombol Scan", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            binding.etUidKartu.error = null
            prosesBayar(uid)
        }

        binding.btnClearCart.setOnClickListener {
            if (CartManager.getTotalItems() > 0) {
                androidx.appcompat.app.AlertDialog.Builder(requireContext())
                    .setTitle("Kosongkan Keranjang")
                    .setMessage("Apakah Anda yakin ingin menghapus semua item dari keranjang?")
                    .setPositiveButton("Ya") { _, _ ->
                        CartManager.clearCart()
                        updateUI()
                        Toast.makeText(requireContext(), "Keranjang dikosongkan", Toast.LENGTH_SHORT).show()
                    }
                    .setNegativeButton("Tidak", null)
                    .show()
            }
        }
    }

    private fun setupRecyclerView() {
        cartAdapter = CartAdapter(
            CartManager.getItems().toMutableList(),
            onQtyChangeListener = { item ->
                CartManager.updateQty(item.produk.id, item.qty)
                updateUI()
            },
            onDeleteListener = { item ->
                CartManager.removeItem(item.produk.id)
                cartAdapter.updateData(CartManager.getItems())
                updateUI()
            }
        )
        binding.rvCartItems.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCartItems.adapter = cartAdapter
    }

    private fun updateUI() {
        val totalItems = CartManager.getTotalItems()
        val totalPrice = CartManager.getTotalPrice()

        if (totalItems == 0) {
            binding.emptyStateView.visibility = View.VISIBLE
            binding.rvCartItems.visibility = View.GONE
            binding.bottomActionArea.visibility = View.GONE
        } else {
            binding.emptyStateView.visibility = View.GONE
            binding.rvCartItems.visibility = View.VISIBLE
            binding.bottomActionArea.visibility = View.VISIBLE

            val localeID = Locale("in", "ID")
            val numberFormat = NumberFormat.getCurrencyInstance(localeID)
            numberFormat.maximumFractionDigits = 0
            binding.tvGrandTotal.text = numberFormat.format(totalPrice.toDouble())
            binding.tvTotalItems.text = totalItems.toString()
            
            cartAdapter.updateData(CartManager.getItems())
        }
    }

    private fun startScan() {
        val options = ScanOptions()
        options.setDesiredBarcodeFormats(ScanOptions.ALL_CODE_TYPES)
        options.setPrompt("Tap/Scan Kartu Santri")
        options.setCameraId(0)
        options.setBeepEnabled(true)
        options.setBarcodeImageEnabled(false)
        options.setCaptureActivity(CustomScannerActivity::class.java)
        options.setOrientationLocked(true)
        barcodeLauncher.launch(options)
    }

    private fun startScanAnimation() {
        binding.vLaserLine.visibility = View.VISIBLE
        laserAnimator = ObjectAnimator.ofFloat(
            binding.vLaserLine,
            "translationY",
            0f,
            180f
        ).apply {
            duration = 1500
            repeatMode = android.animation.ValueAnimator.REVERSE
            repeatCount = android.animation.ValueAnimator.INFINITE
            interpolator = android.view.animation.LinearInterpolator()
            start()
        }
    }

    private fun stopScanAnimation() {
        laserAnimator?.cancel()
        binding.vLaserLine.visibility = View.INVISIBLE
    }

    private fun showSuccessAnimation(onComplete: () -> Unit) {
        binding.overlayAnimation.visibility = View.VISIBLE
        binding.containerAnimHP.visibility = View.VISIBLE
        binding.cardConfirmation.visibility = View.GONE
        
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

        binding.animCard.animate()
            .translationY(-180f)
            .rotationX(-25f)
            .rotation(8f)
            .scaleX(1.1f)
            .scaleY(1.1f)
            .setDuration(800)
            .setInterpolator(android.view.animation.AnticipateOvershootInterpolator())
            .withEndAction {
                binding.vPulseWave.visibility = View.VISIBLE
                binding.vPulseWave.animate()
                    .scaleX(3.5f)
                    .scaleY(3.5f)
                    .alpha(0f)
                    .setDuration(600)
                    .setInterpolator(android.view.animation.DecelerateInterpolator())
                    .start()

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
                
                binding.animCard.postDelayed({
                    if (_binding == null) return@postDelayed
                    onComplete()
                }, 1000)
            }
            .start()
    }

    private fun prosesBayar(uid: String) {
        showSuccessAnimation {
            binding.tvAnimStatus.text = "Memverifikasi Santri..."
            startScanAnimation()
            
            RouteConfig.create().cekKartu(uid).enqueue(object : Callback<SantriCardResponse> {
                override fun onResponse(call: Call<SantriCardResponse>, response: Response<SantriCardResponse>) {
                    if (_binding == null) return
                    stopScanAnimation()
                    
                    if (response.isSuccessful && response.body()?.status == true) {
                        val name = response.body()?.data?.nama_lengkap ?: "Santri"
                        val balance = response.body()?.data?.saldo ?: 0L
                        showConfirmationForm(uid, name, balance)
                    } else {
                        val msg = response.body()?.message ?: "Kartu tidak terdaftar"
                        Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
                        binding.overlayAnimation.visibility = View.GONE
                    }
                }

                override fun onFailure(call: Call<SantriCardResponse>, t: Throwable) {
                    if (_binding == null) return
                    stopScanAnimation()
                    Toast.makeText(
                        requireContext(),
                        getString(R.string.error_connection_format, t.message ?: "-"),
                        Toast.LENGTH_SHORT
                    ).show()
                    binding.overlayAnimation.visibility = View.GONE
                }
            })
        }
    }

    private var buyerName: String = ""
    private var buyerBalance: Long = 0L

    private fun showConfirmationForm(uid: String, studentName: String, balance: Long) {
        binding.containerAnimHP.visibility = View.GONE
        binding.cardConfirmation.visibility = View.VISIBLE
        
        buyerName = studentName
        buyerBalance = balance
        
        binding.tvConfirmBuyer.text = "Pembeli: $studentName"
        val localeID = Locale("in", "ID")
        val numberFormat = NumberFormat.getCurrencyInstance(localeID)
        binding.tvConfirmBalance.text = "Saldo Santri: ${numberFormat.format(balance.toDouble())}"
        
        val totalItems = CartManager.getTotalItems()
        val totalPrice = CartManager.getTotalPrice()
        
        // Show combined details
        if (CartManager.getItems().size == 1) {
            val singleItem = CartManager.getItems().first()
            binding.tvConfirmProduct.text = singleItem.produk.nama
        } else {
            binding.tvConfirmProduct.text = "Pembelian Multi-Item (${CartManager.getItems().size} Macam)"
        }
        
        binding.tvConfirmDetails.text = "Total Qty: $totalItems | Bayar: ${numberFormat.format(totalPrice.toDouble())}"

        // Animate
        val views = listOf(
            binding.tvConfirmBuyer,
            binding.tvConfirmBalance,
            binding.tvConfirmProduct,
            binding.tvConfirmDetails,
            binding.btnConfirmBuy,
            binding.btnCancelBuy
        )
        views.forEachIndexed { index, view ->
            view.alpha = 0f
            view.translationY = 50f
            view.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(400)
                .setStartDelay(100L * index)
                .setInterpolator(android.view.animation.OvershootInterpolator())
                .start()
        }

        binding.btnConfirmBuy.setOnClickListener {
            showPasswordVerificationDialog(uid)
        }

        binding.btnCancelBuy.setOnClickListener {
            binding.overlayAnimation.visibility = View.GONE
        }
    }

    private fun showPasswordVerificationDialog(uid: String) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_password_verification, null)
        val tilCardPassword = dialogView.findViewById<TextInputLayout>(R.id.tilCardPassword)
        val etCardPassword = dialogView.findViewById<TextInputEditText>(R.id.etCardPassword)

        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .setCancelable(false)
            .setNegativeButton("BATAL", null)
            .setPositiveButton("KONFIRMASI", null)
            .create()

        dialog.setOnShowListener {
            etCardPassword.requestFocus()
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val pin = etCardPassword.text?.toString()?.trim().orEmpty()
                if (pin.isEmpty()) {
                    tilCardPassword.error = "Password kartu tidak boleh kosong."
                    return@setOnClickListener
                }

                tilCardPassword.error = null
                dialog.dismiss()
                executePayment(uid, pin)
            }
        }

        dialog.show()
    }

    private fun executePayment(uid: String, cardPassword: String) {
        if (isPaymentInProgress) return
        isPaymentInProgress = true
        binding.btnConfirmBuy.isEnabled = false
        binding.btnConfirmBuy.text = getString(R.string.processing)

        val cartItems = CartManager.getItems()
        val totalBayar = CartManager.getTotalPrice()
        
        // Map CartItems to ItemTransaksi
        val itemTransaksiList = cartItems.map { cartItem ->
            ItemTransaksi(
                id = cartItem.produk.id,
                kategori = cartItem.produk.kategori,
                qty = cartItem.qty
            )
        }
        
        val req = TransaksiRequest(uid, cardPassword, itemTransaksiList)

        RouteConfig.create().transaksiKantin(req).enqueue(object : Callback<loginmodel> {
            override fun onResponse(call: Call<loginmodel>, response: Response<loginmodel>) {
                if (_binding == null) return
                isPaymentInProgress = false
                binding.btnConfirmBuy.isEnabled = true
                binding.btnConfirmBuy.text = getString(R.string.pay_now)
                
                if (response.isSuccessful && response.body()?.response_code == 200) {
                    // Transaction Success - Navigate to Struk Digital or Home
                    Toast.makeText(requireContext(), "Transaksi Berhasil!", Toast.LENGTH_SHORT).show()
                    
                    val bundle = Bundle().apply {
                        if (cartItems.size == 1) {
                            putString("nama_produk", cartItems.first().produk.nama)
                            putInt("harga_satuan", cartItems.first().produk.harga)
                        } else {
                            putString("nama_produk", "Pembelian Multi-Item")
                            putInt("harga_satuan", 0) // No single price for multi-item receipt
                        }
                        putString("nama_pembeli", buyerName)
                        putInt("qty", CartManager.getTotalItems())
                        putInt("total_bayar", totalBayar)
                        putLong("sisa_saldo", buyerBalance - totalBayar.toLong())
                    }

                    val localeID = Locale("in", "ID")
                    val numberFormat = NumberFormat.getCurrencyInstance(localeID)
                    NotificationUtils.showTransactionSuccess(
                        requireContext(),
                        bundle.getString("nama_produk").orEmpty(),
                        numberFormat.format(totalBayar.toDouble())
                    )
                    
                    CartManager.clearCart() // Empty cart

                    // Set flag for HomePegawaiFragment to refresh
                    findNavController().previousBackStackEntry?.savedStateHandle?.set("TRANSACTION_SUCCESS", true)
                    
                    findNavController().navigate(
                        R.id.action_cartFragment_to_strukDigitalFragment,
                        bundle
                    )

                } else {
                    val message = response.body()?.message ?: "Transaksi gagal diproses"
                    Toast.makeText(requireContext(), "Gagal: $message", Toast.LENGTH_LONG).show()
                    if (!message.contains("Password kartu", ignoreCase = true)) {
                        binding.overlayAnimation.visibility = View.GONE
                    }
                }
            }

            override fun onFailure(call: Call<loginmodel>, t: Throwable) {
                if (_binding == null) return
                isPaymentInProgress = false
                binding.btnConfirmBuy.isEnabled = true
                binding.btnConfirmBuy.text = getString(R.string.pay_now)
                AlertDialog.Builder(requireContext())
                    .setTitle(R.string.state_error_title)
                    .setMessage(getString(R.string.error_connection_format, t.message ?: "-"))
                    .setNegativeButton(android.R.string.cancel) { _, _ ->
                        binding.overlayAnimation.visibility = View.GONE
                    }
                    .setPositiveButton(R.string.retry) { _, _ ->
                        executePayment(uid, cardPassword)
                    }
                    .show()
            }
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
        laserAnimator?.cancel()
    }
}
