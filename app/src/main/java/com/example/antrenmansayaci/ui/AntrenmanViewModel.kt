package com.example.antrenmansayaci.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.antrenmansayaci.data.AntrenmanDatabase
import com.example.antrenmansayaci.data.AntrenmanKaydi
import com.example.antrenmansayaci.utils.KaloriHesaplayici
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

data class GunlukOzet(
    val toplamSet: Int = 0,
    val toplamTekrar: Int = 0,
    val toplamKalori: Double = 0.0
)

data class KisiselRekor(
    val hareketAdi: String,
    val enYuksekTekrar: Int,
    val sonGuncelleme: String
)

data class GunlukKaloriOzeti(
    val tarih: String,
    val toplamSet: Int,
    val toplamKalori: Double
)

class AntrenmanViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AntrenmanDatabase.getDatabase(application).antrenmanDao()
    private val trLocale = Locale.forLanguageTag("tr-TR")
    private val tarihFormati = DateTimeFormatter.ofPattern("d MMMM", trLocale)
    private val saatFormati = DateTimeFormatter.ofPattern("HH:mm", trLocale)

    private var sayacJob: Job? = null
    private var plankJob: Job? = null
    private var plankSetSayisi = 1

    val tumKayitlar: StateFlow<List<AntrenmanKaydi>> = dao.tumKayitlariGetir()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bugununKayitlari: StateFlow<List<AntrenmanKaydi>> = tumKayitlar
        .map { liste ->
            val baslangic = bugunBaslangic()
            liste.filter { it.timestamp >= baslangic }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val gunlukOzet: StateFlow<GunlukOzet> = bugununKayitlari
        .map { liste ->
            GunlukOzet(
                toplamSet = liste.sumOf { it.setSayisi },
                toplamTekrar = liste.sumOf { it.setSayisi * it.tekrarSayisi },
                toplamKalori = liste.sumOf { it.yakilanKalori }
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GunlukOzet())

    val kisiselRekorlar: StateFlow<List<KisiselRekor>> = tumKayitlar
        .map { liste ->
            liste.groupBy { it.hareketAdi.trim() }
                .values
                .mapNotNull { kayitlar ->
                    kayitlar.maxWithOrNull(
                        compareBy<AntrenmanKaydi> { it.tekrarSayisi }.thenBy { it.timestamp }
                    )?.let { enIyi ->
                        KisiselRekor(
                            hareketAdi = enIyi.hareketAdi,
                            enYuksekTekrar = enIyi.tekrarSayisi,
                            sonGuncelleme = enIyi.tarih
                        )
                    }
                }
                .sortedByDescending { it.enYuksekTekrar }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val gecmisKaloriler: StateFlow<List<GunlukKaloriOzeti>> = tumKayitlar
        .map { liste ->
            liste.groupBy {
                Instant.ofEpochMilli(it.timestamp).atZone(ZoneId.systemDefault()).toLocalDate()
            }.entries.sortedByDescending { it.key }.map { (_, gunKayitlari) ->
                GunlukKaloriOzeti(
                    tarih = gunKayitlari.first().tarih,
                    toplamSet = gunKayitlari.sumOf { it.setSayisi },
                    toplamKalori = gunKayitlari.sumOf { it.yakilanKalori }
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _kalanSaniye = MutableStateFlow(60)
    val kalanSaniye: StateFlow<Int> = _kalanSaniye.asStateFlow()

    private val _sayacCalisiyor = MutableStateFlow(false)
    val sayacCalisiyor: StateFlow<Boolean> = _sayacCalisiyor.asStateFlow()

    private val _plankAktif = MutableStateFlow(false)
    val plankAktif: StateFlow<Boolean> = _plankAktif.asStateFlow()

    private val _plankCalisiyor = MutableStateFlow(false)
    val plankCalisiyor: StateFlow<Boolean> = _plankCalisiyor.asStateFlow()

    private val _plankHedefSaniye = MutableStateFlow(60)
    val plankHedefSaniye: StateFlow<Int> = _plankHedefSaniye.asStateFlow()

    private val _plankKalanSaniye = MutableStateFlow(60)
    val plankKalanSaniye: StateFlow<Int> = _plankKalanSaniye.asStateFlow()

    private val _bildirimMesaji = MutableStateFlow<String?>(null)
    val bildirimMesaji: StateFlow<String?> = _bildirimMesaji.asStateFlow()

    fun setKaydet(hareketAdi: String, setSayisi: Int, tekrarSayisi: Int) {
        val temizAd = hareketAdi.trim()
        if (temizAd.isEmpty() || setSayisi <= 0 || tekrarSayisi <= 0) return

        val simdi = Instant.now()
        val yerelZaman = simdi.atZone(ZoneId.systemDefault())
        val kayit = AntrenmanKaydi(
            hareketAdi = temizAd,
            setSayisi = setSayisi,
            tekrarSayisi = tekrarSayisi,
            yakilanKalori = KaloriHesaplayici.hesapla(temizAd, setSayisi, tekrarSayisi),
            tarih = yerelZaman.format(tarihFormati),
            saat = yerelZaman.format(saatFormati),
            timestamp = simdi.toEpochMilli()
        )

        viewModelScope.launch {
            dao.ekle(kayit)
        }
        sayaciBaslat(sifirdan = true)
    }

    fun kayitSil(kayit: AntrenmanKaydi) {
        viewModelScope.launch {
            dao.sil(kayit)
        }
    }

    fun sayaciBaslat(sifirdan: Boolean = false) {
        sayacJob?.cancel()
        if (sifirdan || _kalanSaniye.value <= 0) {
            _kalanSaniye.value = 60
        }
        _sayacCalisiyor.value = true
        sayacJob = viewModelScope.launch {
            while (_kalanSaniye.value > 0) {
                delay(1000L)
                _kalanSaniye.value -= 1
            }
            _sayacCalisiyor.value = false
        }
    }

    fun sayaciDurdur() {
        sayacJob?.cancel()
        _sayacCalisiyor.value = false
    }

    fun sayaciDegistir() {
        if (_sayacCalisiyor.value) sayaciDurdur() else sayaciBaslat()
    }

    fun sayaciSifirla() {
        sayacJob?.cancel()
        _sayacCalisiyor.value = false
        _kalanSaniye.value = 60
    }

    fun plankBaslat(setSayisi: Int, sureSaniye: Int) {
        if (setSayisi <= 0 || sureSaniye <= 0) return
        plankJob?.cancel()
        plankSetSayisi = setSayisi
        _plankHedefSaniye.value = sureSaniye
        _plankKalanSaniye.value = sureSaniye
        _plankAktif.value = true
        _plankCalisiyor.value = true
        plankAkisiniCalistir()
    }

    fun plankDuraklatDevam() {
        if (!_plankAktif.value) return
        if (_plankCalisiyor.value) {
            plankJob?.cancel()
            _plankCalisiyor.value = false
        } else {
            _plankCalisiyor.value = true
            plankAkisiniCalistir()
        }
    }

    fun plankBitirVeKaydet() {
        if (!_plankAktif.value) return
        plankJob?.cancel()
        val yapilan = (_plankHedefSaniye.value - _plankKalanSaniye.value).coerceAtLeast(1)
        _plankAktif.value = false
        _plankCalisiyor.value = false
        setKaydet("Plank", plankSetSayisi, yapilan)
        _bildirimMesaji.value = "Plank ($yapilan sn) kaydedildi! 60 sn dinlenme başladı."
    }

    fun plankIptal() {
        plankJob?.cancel()
        _plankAktif.value = false
        _plankCalisiyor.value = false
    }

    fun bildirimTemizle() {
        _bildirimMesaji.value = null
    }

    private fun plankAkisiniCalistir() {
        plankJob = viewModelScope.launch {
            while (_plankKalanSaniye.value > 0) {
                delay(1000L)
                _plankKalanSaniye.value -= 1
            }
            _plankAktif.value = false
            _plankCalisiyor.value = false
            setKaydet("Plank", plankSetSayisi, _plankHedefSaniye.value)
            _bildirimMesaji.value = "Plank tamamlandı ve kaydedildi! 60 sn dinlenme başladı."
        }
    }

    private fun bugunBaslangic(): Long {
        return LocalDate.now()
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
    }
}
