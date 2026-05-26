package com.lambda.payprodemo

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Base64
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import mn.lambda.paypro.sdk.PayProApi
import mn.lambda.paypro.sdk.PayProResponse
import mn.lambda.paypro.sdk.payment.PaymentOptions
import mn.lambda.paypro.sdk.printer.ReceiptType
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
            val amount = findViewById<EditText>(R.id.etAmount).text.toString().toDouble()
            val options = PaymentOptions(1, true)
            PayProApi().payment(this, amount, options){ result ->
                this.runOnUiThread {
                    when (result) {
                        is PayProResponse.Success -> {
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
                            println("Payment failed: ${result.message}")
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

        findViewById<Button>(R.id.printReceipt).setOnClickListener {
            print()
        }

        findViewById<Button>(R.id.printWithUI).setOnClickListener {
            printWithUI()
        }

        findViewById<Button>(R.id.transactionList).setOnClickListener {
            PayProApi().transactionList(this) {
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
            PayProApi().settlementStart(this){ result ->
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
                            println("Өндөрлөгөө failed: ${result.message}")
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
