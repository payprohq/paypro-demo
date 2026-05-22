package com.lambda.payprodemo

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.util.Base64
import mn.lambda.paypro.sdk.printer.PrintImageItem
import mn.lambda.paypro.sdk.printer.PrintItemAlign
import mn.lambda.paypro.sdk.printer.PrintPaperSkipItem
import mn.lambda.paypro.sdk.printer.PrintTextItem
import mn.lambda.paypro.sdk.printer.QRCodeUtils
import mn.lambda.paypro.sdk.printer.Receipt
import mn.lambda.paypro.sdk.printer.ReceiptType
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class SalePrinter(): Receipt() {
    var middleImageBase64: String? = null

    override fun getSubTitle(): String {
        return if (receiptType === ReceiptType.MERCHANT_COPY) "БАЙГУУЛЛАГЫН ХУВЬ" else "ХЭРЭГЛЭГЧИЙН ХУВЬ"
    }

    override val SPLITTER: String
        get() = "-----------------------------------------------------"

    override fun printContent() {
        val labelWidth = 40
        val valueWidth = 60
        val textSize = 19f
        val labelAlign = PrintItemAlign.LEFT
        val valueAlign = PrintItemAlign.RIGHT

        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

        printPair("НЭР", "Lorem Ipsum")
        printPair("ТТД", "1234567")
        printPair("ОГНОО", sdf.format(Date()))
        printPair("ДУГААР", "ABC-1234")

        middleImageBase64?.let { base64 ->
            addLine(PrintPaperSkipItem(10f))
            addLine(PrintImageItem(base64, 100, PrintItemAlign.CENTER))
            addLine(PrintPaperSkipItem(10f))
        }

        val productTextSize = 18f
        addLine(
            PrintTextItem("БАРАА", productTextSize, false, 25, labelAlign),
            PrintTextItem("ТОО", productTextSize, false, 15, labelAlign),
            PrintTextItem("ҮНЭ", productTextSize, false, 25, valueAlign),
            PrintTextItem("ДҮН", productTextSize, false, 35, valueAlign))
        printSplitter()

        addLine(
            PrintTextItem("Бараа 1", productTextSize, false, 25, labelAlign),
            PrintTextItem("2ш", productTextSize, false, 15, labelAlign),
            PrintTextItem("1,500", productTextSize, false, 25, valueAlign),
            PrintTextItem("3,000", productTextSize, false, 35, valueAlign))

        addLine(PrintPaperSkipItem(10f))
        addLine(PrintTextItem("ТӨЛБӨРИЙН ХЭЛБЭР", textSize, true, 100, labelAlign))
        printSplitter()
        addLine(
            PrintTextItem("Карт", textSize, false, valueWidth, labelAlign),
            PrintTextItem("3000", textSize, false,  labelWidth, valueAlign))


        addLine(
            PrintImageItem(
                buildQrWithInfoBase64(
                    qrText = "lorem ipsum paypro sdk",
                    lines = listOf(
                        "Эхний үлдэгдэл" to "8,328.00",
                        "Цуглуулсан" to "100.00",
                        "Зарцуулсан" to "0.00",
                        "Эцсийн үлдэгдэл" to "8,428.00"
                    )
                ),
                100,
                PrintItemAlign.CENTER
            )
        )
        addLine(PrintTextItem("БАЯРЛАЛАА.", 18f, false, 100, PrintItemAlign.CENTER))
        addLine(PrintPaperSkipItem(10f))
    }

    private fun buildQrWithInfoBase64(
        qrText: String,
        lines: List<Pair<String, String>>
    ): String {
        val width = 374
        val qrSize = 140
        val height = 170
        val qrTop = 15f
        val textStartX = 150f
        val valueX = width - 2f

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)

        val qrBitmap = QRCodeUtils.create2dCodeSized(qrText, qrSize)
        canvas.drawBitmap(qrBitmap, 0f, qrTop, null)

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            textAlign = Paint.Align.LEFT
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            textAlign = Paint.Align.RIGHT
        }

        var y = 42f
        lines.forEach { (label, value) ->
            canvas.drawText(label, textStartX, y, labelPaint)
            canvas.drawText(value, valueX, y, valuePaint)
            y += 34f
        }

        val baos = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, baos)
        return Base64.encodeToString(
            baos.toByteArray(),
            Base64.NO_WRAP or Base64.NO_PADDING or Base64.URL_SAFE
        )
    }
}
