package com.example.util

import com.example.data.AppLanguage

object AppStrings {
    fun welcomeTitle(lang: AppLanguage, name: String): String {
        val display = name.ifBlank { if (lang == AppLanguage.TELUGU) "విజయవాడ" else "Vijayawada" }
        return if (lang == AppLanguage.TELUGU) "నమస్కారం, $display!" else "Welcome, $display!"
    }

    fun welcomeSubtitle(lang: AppLanguage): String =
        if (lang == AppLanguage.TELUGU) {
            "మీ ఇంటి వద్దకే ప్రీమియం కార్ & బైక్ వాష్ సేవలు"
        } else {
            "Premium doorstep car & bike wash across Vijayawada"
        }

    fun searchHint(lang: AppLanguage): String =
        if (lang == AppLanguage.TELUGU) "కార్ వాష్, డీటైలింగ్, బైక్ వాష్ వెతకండి..." else "Search car wash, detailing, bike wash..."

    fun popularServices(lang: AppLanguage): String =
        if (lang == AppLanguage.TELUGU) "ప్రసిద్ధ సేవలు" else "Our Wash Services"

    fun upcomingBookings(lang: AppLanguage): String =
        if (lang == AppLanguage.TELUGU) "రాబోయే బుకింగ్‌లు" else "Upcoming Bookings"

    fun bookNow(lang: AppLanguage): String =
        if (lang == AppLanguage.TELUGU) "ఇప్పుడు బుక్ చేయండి" else "Book Now"

    fun startingAt(lang: AppLanguage): String =
        if (lang == AppLanguage.TELUGU) "ప్రారంభ ధర" else "Starting at"

    fun navHome(lang: AppLanguage): String =
        if (lang == AppLanguage.TELUGU) "హోమ్" else "Home"

    fun navBook(lang: AppLanguage): String =
        if (lang == AppLanguage.TELUGU) "బుకింగ్" else "Book"

    fun navBookings(lang: AppLanguage): String =
        if (lang == AppLanguage.TELUGU) "ట్రాక్" else "Bookings"

    fun navProfile(lang: AppLanguage): String =
        if (lang == AppLanguage.TELUGU) "ప్రొఫైల్" else "Profile"

    fun vijayawadaOnlyBadge(lang: AppLanguage): String =
        if (lang == AppLanguage.TELUGU) "విజయవాడ నగర ప్రాంతాలకు మాత్రమే" else "Serving Vijayawada City Areas Only"

    fun confirmBooking(lang: AppLanguage): String =
        if (lang == AppLanguage.TELUGU) "బుకింగ్ నిర్ధారించండి" else "Confirm Booking"

    fun whatsappSupport(lang: AppLanguage): String =
        if (lang == AppLanguage.TELUGU) "వాట్సాప్ సపోర్ట్" else "WhatsApp Support"

    fun offersTitle(lang: AppLanguage): String =
        if (lang == AppLanguage.TELUGU) "ప్రత్యేక ఆఫర్లు" else "Offers & Promotions"
}
