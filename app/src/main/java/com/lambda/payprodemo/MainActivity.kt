package com.lambda.payprodemo

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Base64
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButtonToggleGroup
import mn.lambda.paypro.sdk.PayProApi
import mn.lambda.paypro.sdk.PayProResponse
import mn.lambda.paypro.sdk.payment.PaymentOptions
import mn.lambda.paypro.sdk.payment.PaymentType
import mn.lambda.paypro.sdk.printer.ReceiptType
import mn.lambda.paypro.sdk.refund.RefundOptions
import mn.lambda.paypro.sdk.settlement.SettlementOptions
import mn.lambda.paypro.sdk.transaction.list.TransactionListOptions
import java.util.UUID
import java.io.ByteArrayOutputStream

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<Button>(R.id.cardPayment).setOnClickListener {
            pay(paymentTypes.getValue(setup.paymentType).second, setup.cardReadTimeout, setup.cancelAfterSeconds)
        }
        findViewById<Button>(R.id.paymentOptions).setOnClickListener { showPaymentOptions() }
        showPaymentOptionsSummary()
        findViewById<Button>(R.id.cardRefund).setOnClickListener { refundLast() }

        findViewById<Button>(R.id.printReceipt).setOnClickListener {
            print()
        }

        findViewById<Button>(R.id.printWithUI).setOnClickListener {
            printWithUI()
        }

        findViewById<Button>(R.id.merchantList).setOnClickListener { chooseMerchant() }

        findViewById<Button>(R.id.transactionList).setOnClickListener {
            PayProApi().transactionList(this, TransactionListOptions().apply { terminalId = requestedTerminalId() }) {
                this.runOnUiThread {
                    when(it) {
                        is PayProResponse.Success -> {
                        }
                        is PayProResponse.Error -> {
                        }
                    }
                }
            }
        }

        findViewById<Button>(R.id.settlementStart).setOnClickListener {
            PayProApi().settlementStart(this, SettlementOptions().apply { terminalId = requestedTerminalId() }) { result ->
                this.runOnUiThread {
                    when (result) {
                        is PayProResponse.Success -> {
                            println(result.data.merchantId)
                            println(result.data.terminalId)
                            println(result.data.amount)
                            println(result.data.count)
                            println(result.data.settlementAmount)
                            println(result.data.date)
                            println(result.data.no)
                            Toast.makeText(
                                this@MainActivity,
                                "Өндөрлөгөө амжилттай",
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                        is PayProResponse.Error -> {
                            println("Өндөрлөгөө failed: ${result.message}, ${result.code}")
                            Toast.makeText(
                                this@MainActivity,
                                result.message,
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            }
        }

        findViewById<Button>(R.id.readCardUid).setOnClickListener {
            Toast.makeText(
                this@MainActivity,
                "Картаа уншуулна уу",
                Toast.LENGTH_SHORT
            ).show()
            PayProApi().readCardUID(this, 10) {
                this.runOnUiThread {
                    when(it) {
                        is PayProResponse.Success -> {
                            println("UID: ${it.data.uid} Full UID: ${it.data.fullUid}")
                            Toast.makeText(
                                this@MainActivity,
                                "UID: ${it.data.uid} Full UID: ${it.data.fullUid}",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                        is PayProResponse.Error -> {
                            println("read card serial failed")
                            Toast.makeText(
                                this@MainActivity,
                                it.message,
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            }
        }

        findViewById<Button>(R.id.getDeviceInfo).setOnClickListener {
            PayProApi().getDeviceInfo(this) { info ->
                this.runOnUiThread {
                    when(info) {
                        is PayProResponse.Success -> {
                            println(info.data.serialNumber)
                            Toast.makeText(
                                this@MainActivity,
                                "SN: " + info.data.serialNumber,
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                        is PayProResponse.Error -> {
                            println("get device info failed!")
                            Toast.makeText(
                                this@MainActivity,
                                info.message,
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            }
        }


        findViewById<Button>(R.id.readIDCard).setOnClickListener {
            Toast.makeText(
                this@MainActivity,
                "Иргэний үнэмлэх уншуулна уу",
                Toast.LENGTH_SHORT
            ).show()
            PayProApi().readIDCard(this, 10) {
                this.runOnUiThread {
                    when(it) {
                        is PayProResponse.Success -> {
                            println("${it.data}")
                            Toast.makeText(
                                this@MainActivity,
                                "IDCard: " + it.data,
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                        is PayProResponse.Error -> {
                            println("read id card failed")
                            Toast.makeText(
                                this@MainActivity,
                                it.message,
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            }
        }

        findViewById<Button>(R.id.readMagCard).setOnClickListener {
            Toast.makeText(
                this@MainActivity,
                "Туузан карт уншуулна уу",
                Toast.LENGTH_SHORT
            ).show()
            PayProApi().readMagCard(this, 10) {
                this.runOnUiThread {
                    when(it) {
                        is PayProResponse.Success -> {
                            println("${it.data}")
                            Toast.makeText(
                                this@MainActivity,
                                "Track1: ${it.data.track1},Track2: ${it.data.track2},Track3: ${it.data.track3}",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                        is PayProResponse.Error -> {
                            println("read id card failed")
                            Toast.makeText(
                                this@MainActivity,
                                it.message,
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            }
        }

    }
    val printer = SalePrinter()

    private val handler = Handler(Looper.getMainLooper())

    /** Reference of the last approved sale; the refund below sends the same one on purpose. */
    private var lastReferralcode: String? = null

    /** What the options dialog holds for the card payment; an option left empty is not sent. */
    private class CardPaymentSetup {
        /** The button picked in the dialog's type group: card at the start. */
        var paymentType = R.id.paymentTypeCard
        var cardReadTimeout: Int? = null
        var cancelAfterSeconds: Int? = null
        var displayTitle: String? = null
        var displayMessage: String? = null
    }

    private val setup = CardPaymentSetup()

    /** The buttons of the dialog's type group: the name each shows and the payment type it sends. */
    private val paymentTypes = mapOf(
        // No type named: PayPRO offers the merchant's own payment menu.
        R.id.paymentTypeNone to ("None" to PaymentType.NONE),
        R.id.paymentTypeCard to ("Card" to PaymentType.CARD),
        R.id.paymentTypeQr to ("QR" to PaymentType.SOCIAL),
        R.id.paymentTypeMonpay to ("Monpay" to PaymentType.MONPAY),
    )

    /** The dialog behind the options button: what it is left with goes out with the card payment. */
    private fun showPaymentOptions() {
        val view = layoutInflater.inflate(R.layout.dialog_payment_options, null)
        val paymentType = view.findViewById<MaterialButtonToggleGroup>(R.id.paymentType)
        paymentTypes.forEach { (button, type) -> view.findViewById<Button>(button).text = type.first }
        paymentType.check(setup.paymentType)
        val cardReadTimeout = view.findViewById<EditText>(R.id.etCardReadTimeout)
        val cancelAfter = view.findViewById<EditText>(R.id.etCancelAfter)
        val displayTitle = view.findViewById<EditText>(R.id.etDisplayTitle)
        val displayMessage = view.findViewById<EditText>(R.id.etDisplayMessage)
        cardReadTimeout.setText(setup.cardReadTimeout?.toString().orEmpty())
        cancelAfter.setText(setup.cancelAfterSeconds?.toString().orEmpty())
        displayTitle.setText(setup.displayTitle.orEmpty())
        displayMessage.setText(setup.displayMessage.orEmpty())
        AlertDialog.Builder(this)
            .setTitle("Payment options")
            .setView(view)
            .setPositiveButton("Save") { _, _ ->
                setup.paymentType = paymentType.checkedButtonId
                // A number outside PayPRO's range is sent as it is: the answer shows the refusal.
                setup.cardReadTimeout = cardReadTimeout.text.toString().trim().toIntOrNull()
                setup.cancelAfterSeconds = cancelAfter.text.toString().trim().toIntOrNull()
                setup.displayTitle = displayTitle.text.toString().trim().ifEmpty { null }
                setup.displayMessage = displayMessage.text.toString().trim().ifEmpty { null }
                showPaymentOptionsSummary()
            }
            .setNegativeButton("Cancel", null)
            .setNeutralButton("Clear") { _, _ ->
                setup.paymentType = R.id.paymentTypeCard
                setup.cardReadTimeout = null
                setup.cancelAfterSeconds = null
                setup.displayTitle = null
                setup.displayMessage = null
                showPaymentOptionsSummary()
            }
            .show()
            // The dialog gives way to the keyboard: its buttons stay in sight and the fields scroll.
            .window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
    }

    /** Says under the payment button which options are set, and marks the options button. */
    private fun showPaymentOptionsSummary() {
        val set = listOfNotNull(
            setup.cardReadTimeout?.let { "timeout $it s" },
            setup.cancelAfterSeconds?.let { "cancel at $it s" },
            setup.displayTitle?.let { "title" },
            setup.displayMessage?.let { "message" },
        )
        findViewById<TextView>(R.id.paymentOptionsSummary).text =
            "Payment type: ${paymentTypes.getValue(setup.paymentType).first} · options: " +
                if (set.isEmpty()) "none" else set.joinToString(" · ")
        findViewById<View>(R.id.paymentOptionsDot).visibility = if (set.isEmpty()) View.GONE else View.VISIBLE
    }

    /** Lists the merchants of the PayPRO device; the one picked goes into the Terminal ID field. */
    private fun chooseMerchant() {
        PayProApi().merchantList(this) { result ->
            this.runOnUiThread {
                when (result) {
                    is PayProResponse.Success -> {
                        val merchants = result.data
                        AlertDialog.Builder(this)
                            .setTitle("Merchants")
                            .setItems(merchants.map { "${it.terminalId}  ${it.name}" }.toTypedArray()) { _, which ->
                                findViewById<EditText>(R.id.etTerminalId).setText(merchants[which].terminalId)
                            }
                            .show()
                    }
                    is PayProResponse.Error -> {
                        println("merchant list failed: ${result.message}, ${result.code}")
                        Toast.makeText(this@MainActivity, result.message, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    /** The merchant terminal the request runs on: required on a device with several merchants. */
    private fun requestedTerminalId(): String? =
        findViewById<EditText>(R.id.etTerminalId).text.toString().trim().ifEmpty { null }

    /**
     * Voids the sale whose trace number is in the field, sending the sale's own reference
     * with it. A cashier app may do exactly that, and the terminal must still run the void.
     */
    private fun refundLast() {
        val traceno = findViewById<EditText>(R.id.etTraceno).text.toString().trim()
        if (traceno.isEmpty()) {
            Toast.makeText(this, "Enter a trace number", Toast.LENGTH_SHORT).show()
            return
        }
        val options = RefundOptions(true, lastReferralcode).apply { terminalId = requestedTerminalId() }
        PayProApi().refund(this, traceno, options) { result ->
            this.runOnUiThread {
                when (result) {
                    is PayProResponse.Success -> {
                        println("refund ok: traceno=${result.data.traceno} origTraceno=${result.data.origTraceno} amount=${result.data.amount}")
                        Toast.makeText(this@MainActivity, "Буцаалт амжилттай", Toast.LENGTH_SHORT).show()
                    }
                    is PayProResponse.Error -> {
                        println("refund failed: ${result.message}, ${result.code}")
                        Toast.makeText(this@MainActivity, result.message, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    /**
     * @param cardReadTimeout how long PayPRO waits for the card, 10 to 600 seconds; null leaves
     *   PayPRO's own 30 seconds
     * @param cancelAfterSeconds when given, the payment is cancelled that long after it was sent
     */
    private fun pay(payment: Int, cardReadTimeout: Int? = null, cancelAfterSeconds: Int? = null) {
        val amount = findViewById<EditText>(R.id.etAmount).text.toString().toDoubleOrNull()
        if (amount == null) {
            Toast.makeText(this, "Enter an amount", Toast.LENGTH_SHORT).show()
            return
        }
        // A reference of our own for this sale, the way a real cashier app sends one.
        val referralcode = UUID.randomUUID().toString()
        val options = PaymentOptions(payment, true, referralcode).apply {
            terminalId = requestedTerminalId()
            this.cardReadTimeout = cardReadTimeout
            // What the sale is for, in our own words, under the amount on PayPRO's screen.
            displayTitle = setup.displayTitle
            displayMessage = setup.displayMessage
        }
        // PayPRO covers this app while the payment runs, so a timer sends the cancel, not a button.
        val cancel = cancelAfterSeconds?.let { seconds ->
            Runnable { cancelPayment() }.also { handler.postDelayed(it, seconds * 1000L) }
        }
        println("payment sent: cardReadTimeout=$cardReadTimeout cancelAfterSeconds=$cancelAfterSeconds")
        PayProApi().payment(this, amount, options) { result ->
            this.runOnUiThread {
                // The payment has answered: a cancel still waiting would hit the next payment.
                cancel?.let { handler.removeCallbacks(it) }
                when (result) {
                    is PayProResponse.Success -> {
                        lastReferralcode = referralcode
                        findViewById<EditText>(R.id.etTraceno).setText(result.data.traceno)
                        println(result.data.merchantId)
                        println(result.data.terminalId)
                        println(result.data.payment)
                        println(result.data.paymentLabel)
                        println(result.data.amount)
                        println(result.data.maskedPAN)
                        println(result.data.traceno)
                        println(result.data.systemRef)
                        println(result.data.approveCode)
                        println(result.data.date)
                        Toast.makeText(
                            this@MainActivity,
                            "Гүйлгээ амжилттай",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    is PayProResponse.Error -> {
                        println("Payment failed: ${result.message}, ${result.code}")
                        Toast.makeText(
                            this@MainActivity,
                            result.message,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }

    /**
     * Asks PayPRO to cancel the payment that is open. The answer here only says whether PayPRO
     * took the request: the payment's own result still arrives in the payment callback.
     */
    private fun cancelPayment() {
        println("cancel sent")
        // The application context: this screen is not in front while PayPRO runs the payment.
        PayProApi().cancel(applicationContext) { result ->
            this.runOnUiThread {
                when (result) {
                    is PayProResponse.Success -> {
                        println("cancel accepted")
                        Toast.makeText(this@MainActivity, "Цуцлах хүсэлтийг хүлээн авлаа", Toast.LENGTH_SHORT).show()
                    }
                    is PayProResponse.Error -> {
                        // PayProError.NOT_CANCELLABLE: nothing is open or it is too late; the payment goes on.
                        println("cancel refused: ${result.message}, ${result.code}")
                        Toast.makeText(this@MainActivity, result.message, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    fun print(){
        printer.middleImageBase64 = imageAssetToBase64(this, "print-logo.png")

        PayProApi().print(this, printer) {
            this.runOnUiThread {
                when (it) {
                    is PayProResponse.Success -> {
                        if (printer.receiptType == ReceiptType.CUSTOMER_COPY) {
                            AlertDialog.Builder(this)
                                .setTitle(title)
                                .setMessage("Мерчантын хувь хэвлэх үү?")
                                .setPositiveButton("Тийм") { dialog, _ ->
                                    // Print merchant copy
                                    printer.receiptType = ReceiptType.MERCHANT_COPY
                                    print()
                                    dialog.dismiss()
                                }
                                .setNegativeButton("Үгүй") { dialog, _ ->
                                    dialog.dismiss()
                                }
                                .show()
                        }
                    }

                    is PayProResponse.Error -> {
                        Toast.makeText(this, "${it.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

    }

    fun printWithUI(){
        printer.middleImageBase64 = imageAssetToBase64(this, "print-logo.png")
        // Баримт хэвлэхийн өмнө getPrintLines функцыг заавал дуудах
        printer.getPrintLines(this, true)

        PayProApi().printWithUI(this, printer) {
            this.runOnUiThread {
                when (it) {
                    is PayProResponse.Success -> {
                        if (printer.receiptType == ReceiptType.CUSTOMER_COPY) {
                            AlertDialog.Builder(this)
                                .setTitle(title)
                                .setMessage("Мерчантын хувь хэвлэх үү?")
                                .setPositiveButton("Тийм") { dialog, _ ->
                                    // Print merchant copy
                                    printer.receiptType = ReceiptType.MERCHANT_COPY
                                    printWithUI()
                                    dialog.dismiss()
                                }
                                .setNegativeButton("Үгүй") { dialog, _ ->
                                    dialog.dismiss()
                                }
                                .show()
                        }
                    }

                    is PayProResponse.Error -> {
                        Toast.makeText(this, it.message, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

    }

    private companion object {
        /** How long PayPRO waits for the card in the timed payment, in seconds. */
        const val CARD_READ_TIMEOUT_SECONDS = 10

        /** When the timed payment is cancelled, in seconds after it was sent. */
        const val CANCEL_AFTER_SECONDS = 2
    }

    private fun imageAssetToBase64(context: Context, path: String): String {
        val bitmap = context.assets
            .open(path)
            .use(BitmapFactory::decodeStream)
        val baos = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, baos)
        val b = baos.toByteArray()
        val base64 =
            Base64.encodeToString(b, Base64.NO_WRAP or Base64.NO_PADDING or Base64.URL_SAFE)
        return base64
    }
}
