package com.example.antrenmansayaci.utils

import java.util.Locale

object KaloriHesaplayici {
    private val trLocale = Locale.forLanguageTag("tr-TR")

    private val katsayilar = mapOf(
        "şınav" to 0.35,
        "mekik" to 0.25,
        "barfiks" to 0.80,
        "squat" to 0.32,
        "plank" to 0.06
    )

    fun hesapla(hareketAdi: String, setSayisi: Int, tekrarSayisi: Int): Double {
        val anahtar = hareketAdi.trim().lowercase(trLocale)
        val katsayi = katsayilar[anahtar] ?: 0.30
        return setSayisi * tekrarSayisi * katsayi
    }
}
