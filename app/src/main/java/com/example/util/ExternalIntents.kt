package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.R

object ExternalIntents {
    private const val SUPPORT_PHONE = "919848012345"
    private const val BUSINESS_UPI_ID = "pmscarwashvja@upi"
    private const val BUSINESS_NAME = "PMS Car Wash Vijayawada"

    fun openWhatsAppSupport(context: Context, prefillMessage: String = "Hello PMS Car Wash Vijayawada, I need help with a doorstep wash booking.") {
        val encoded = Uri.encode(prefillMessage)
        val uri = Uri.parse("https://wa.me/$SUPPORT_PHONE?text=$encoded")
        launchIntent(context, Intent(Intent.ACTION_VIEW, uri), "Unable to open WhatsApp")
    }

    fun dialPhone(context: Context, phone: String) {
        val clean = phone.filter { it.isDigit() || it == '+' }
        val uri = Uri.parse("tel:$clean")
        launchIntent(context, Intent(Intent.ACTION_DIAL, uri), "No dialer app available")
    }

    fun openGoogleMapsLocation(context: Context, areaName: String, doorstepAddress: String = "") {
        val query = buildString {
            if (doorstepAddress.isNotBlank()) append("$doorstepAddress, ")
            append("$areaName, Vijayawada, Andhra Pradesh")
        }
        val uri = Uri.parse("geo:0,0?q=${Uri.encode(query)}")
        val intent = Intent(Intent.ACTION_VIEW, uri)
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            val webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=${Uri.encode(query)}")
            launchIntent(context, Intent(Intent.ACTION_VIEW, webUri), "Unable to open Maps")
        }
    }

    fun launchUpiPaymentApp(
        context: Context,
        amountInr: Int,
        bookingCode: String,
        preferredAppName: String
    ): Boolean {
        val uri = Uri.Builder()
            .scheme("upi")
            .authority("pay")
            .appendQueryParameter("pa", BUSINESS_UPI_ID)
            .appendQueryParameter("pn", BUSINESS_NAME)
            .appendQueryParameter("tn", "PMS Wash $bookingCode")
            .appendQueryParameter("am", amountInr.toString())
            .appendQueryParameter("cu", "INR")
            .build()

        val intent = Intent(Intent.ACTION_VIEW, uri)
        return try {
            context.startActivity(Intent.createChooser(intent, "Pay ₹$amountInr via $preferredAppName"))
            true
        } catch (_: Exception) {
            Toast.makeText(
                context,
                "No UPI app installed on this device. Payment remains pending until verified.",
                Toast.LENGTH_LONG
            ).show()
            false
        }
    }

    private fun launchIntent(context: Context, intent: Intent, errorMessage: String) {
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
        }
    }

    fun serviceImageRes(imageKey: String): Int = when (imageKey) {
        "exterior" -> R.drawable.img_exterior_wash_1797056527329
        "interior" -> R.drawable.img_interior_clean_1797056533937
        "bike" -> R.drawable.img_bike_wash_1797056527699
        "detailing" -> R.drawable.img_exterior_wash_1797056527329
        else -> R.drawable.img_hero_carwash_1797056525024
    }
}
