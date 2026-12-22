package com.example.antrenmansayaci.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.antrenmansayaci.data.AntrenmanKaydi
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.roundToInt

private val ArkaPlan = Color(0xFFF8F9FC)
private val Indigo = Color(0xFF283593)
private val IndigoAcik = Color(0xFFE8EAF6)
private val Altin = Color(0xFFF5A623)
private val AltinAcik = Color(0xFFFFF8E1)
private val Kenarlik = Color(0xFFE6E9F2)
private val IkincilYazi = Color(0xFF5F6B82)
private val Hareketler = listOf("Şınav", "Mekik", "Barfiks", "Squat", "Plank", "+ Özel")

private fun birimMetni(hareketAdi: String) = if (hareketAdi.equals("Plank", ignoreCase = true)) "sn" else "Tekrar"

private fun sureMetni(saniye: Int) = String.format(Locale.US, "%02d:%02d", saniye / 60, saniye % 60)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AntrenmanUygulamasi(viewModel: AntrenmanViewModel) {
    var seciliSekme by remember { mutableIntStateOf(0) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val tumKayitlar by viewModel.tumKayitlar.collectAsStateWithLifecycle()
    val bugununKayitlari by viewModel.bugununKayitlari.collectAsStateWithLifecycle()
    val ozet by viewModel.gunlukOzet.collectAsStateWithLifecycle()
    val rekorlar by viewModel.kisiselRekorlar.collectAsStateWithLifecycle()
    val gecmisKaloriler by viewModel.gecmisKaloriler.collectAsStateWithLifecycle()
    val kalanSaniye by viewModel.kalanSaniye.collectAsStateWithLifecycle()
    val sayacCalisiyor by viewModel.sayacCalisiyor.collectAsStateWithLifecycle()
    val plankAktif by viewModel.plankAktif.collectAsStateWithLifecycle()
    val plankCalisiyor by viewModel.plankCalisiyor.collectAsStateWithLifecycle()
    val plankHedefSaniye by viewModel.plankHedefSaniye.collectAsStateWithLifecycle()
    val plankKalanSaniye by viewModel.plankKalanSaniye.collectAsStateWithLifecycle()
    val bildirimMesaji by viewModel.bildirimMesaji.collectAsStateWithLifecycle()

    LaunchedEffect(bildirimMesaji) {
        bildirimMesaji?.let {
            snackbar.showSnackbar(it)
            viewModel.bildirimTemizle()
        }
    }

    Scaffold(
        containerColor = ArkaPlan,
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = { Text(if (seciliSekme == 0) "Antrenman Sayacı" else "Rekorlarım", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ArkaPlan)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(seciliSekme == 0, { seciliSekme = 0 }, { Icon(Icons.Rounded.FitnessCenter, "Antrenman") }, label = { Text("Antrenman") })
                NavigationBarItem(seciliSekme == 1, { seciliSekme = 1 }, { Icon(Icons.Rounded.EmojiEvents, "Rekorlarım") }, label = { Text("Rekorlarım") })
            }
        }
    ) { icBosluk ->
        val modifier = Modifier.padding(icBosluk)
        if (seciliSekme == 0) {
            AntrenmanEkrani(
                modifier = modifier, ozet = ozet, kalanSaniye = kalanSaniye,
                sayacCalisiyor = sayacCalisiyor, bugununKayitlari = bugununKayitlari,
                plankAktif = plankAktif, plankCalisiyor = plankCalisiyor,
                plankHedefSaniye = plankHedefSaniye, plankKalanSaniye = plankKalanSaniye,
                onSayacDegistir = viewModel::sayaciDegistir, onSayacSifirla = viewModel::sayaciSifirla,
                onPlankBaslat = viewModel::plankBaslat, onPlankDuraklatDevam = viewModel::plankDuraklatDevam,
                onPlankBitir = viewModel::plankBitirVeKaydet, onPlankIptal = viewModel::plankIptal,
                onKaydet = { ad, set, tekrar ->
                    viewModel.setKaydet(ad, set, tekrar)
                    scope.launch { snackbar.showSnackbar("$ad kaydedildi! 60 sn dinlenme başladı.") }
                },
                onUyari = { mesaj -> scope.launch { snackbar.showSnackbar(mesaj) } },
                onSil = { kayit ->
                    viewModel.kayitSil(kayit)
                    scope.launch { snackbar.showSnackbar("Kayıt silindi.") }
                }
            )
        } else {
            RekorlarEkrani(modifier, rekorlar, gecmisKaloriler, tumKayitlar)
        }
    }
}

@Composable
private fun AntrenmanEkrani(
    modifier: Modifier,
    ozet: GunlukOzet,
    kalanSaniye: Int,
    sayacCalisiyor: Boolean,
    bugununKayitlari: List<AntrenmanKaydi>,
    plankAktif: Boolean,
    plankCalisiyor: Boolean,
    plankHedefSaniye: Int,
    plankKalanSaniye: Int,
    onSayacDegistir: () -> Unit,
    onSayacSifirla: () -> Unit,
    onPlankBaslat: (Int, Int) -> Unit,
    onPlankDuraklatDevam: () -> Unit,
    onPlankBitir: () -> Unit,
    onPlankIptal: () -> Unit,
    onKaydet: (String, Int, Int) -> Unit,
    onUyari: (String) -> Unit,
    onSil: (AntrenmanKaydi) -> Unit
) {
    var seciliHareket by remember { mutableStateOf("Şınav") }
    var ozelHareket by remember { mutableStateOf("") }
    var setSayisi by remember { mutableIntStateOf(3) }
    var tekrarSayisi by remember { mutableIntStateOf(20) }
    var plankSure by remember { mutableIntStateOf(60) }
    val plankSecili = seciliHareket == "Plank"

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Indigo), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Günlük Özet", color = IndigoAcik, style = MaterialTheme.typography.labelLarge)
                    Text(
                        "Bugün: ${ozet.toplamSet} Set • ${ozet.toplamTekrar} Tekrar • ${ozet.toplamKalori.roundToInt()} kcal",
                        color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        item {
            BeyazKart {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Timer, null, tint = Indigo, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Dinlenme Sayacı", fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        Text(sureMetni(kalanSaniye), fontWeight = FontWeight.Bold, color = Indigo, style = MaterialTheme.typography.titleMedium)
                    }
                    LinearProgressIndicator(
                        progress = { (kalanSaniye / 60f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                        color = Indigo, trackColor = IndigoAcik
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onSayacDegistir, Modifier.weight(1f)) { Text(if (sayacCalisiyor) "Durdur" else "Başlat") }
                        OutlinedButton(onSayacSifirla, Modifier.weight(1f)) { Text("Sıfırla") }
                    }
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Egzersiz Seç", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(Hareketler) { hareket ->
                        FilterChip(seciliHareket == hareket, { seciliHareket = hareket }, { Text(hareket) })
                    }
                }
                if (seciliHareket == "+ Özel") {
                    OutlinedTextField(ozelHareket, { ozelHareket = it }, Modifier.fillMaxWidth(), label = { Text("Özel hareket adı") }, singleLine = true)
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SayacKarti("Set", setSayisi, { if (setSayisi > 1) setSayisi -= 1 }, { setSayisi += 1 }, Modifier.weight(1f))
                if (plankSecili) {
                    SayacKarti("Süre (sn)", plankSure, { if (plankSure > 5) plankSure -= 5 }, { plankSure += 5 }, Modifier.weight(1f))
                } else {
                    SayacKarti("Tekrar", tekrarSayisi, { if (tekrarSayisi > 1) tekrarSayisi -= 1 }, { tekrarSayisi += 1 }, Modifier.weight(1f))
                }
            }
        }
        item {
            if (plankAktif) {
                BeyazKart {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Timer, null, tint = Altin, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Plank Sayacı", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text(sureMetni(plankKalanSaniye), fontWeight = FontWeight.Bold, color = Indigo, style = MaterialTheme.typography.titleLarge)
                        }
                        LinearProgressIndicator(
                            progress = { (plankKalanSaniye.toFloat() / plankHedefSaniye.coerceAtLeast(1)).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = Altin, trackColor = AltinAcik
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onPlankDuraklatDevam, Modifier.weight(1f)) {
                                Text(if (plankCalisiyor) "Duraklat" else "Devam Et")
                            }
                            OutlinedButton(onPlankBitir, Modifier.weight(1f)) {
                                Text("Bitir ve Kaydet")
                            }
                        }
                        TextButton(onPlankIptal, Modifier.align(Alignment.End)) {
                            Text("İptal", color = IkincilYazi)
                        }
                    }
                }
            } else if (plankSecili) {
                Button(
                    onClick = { onPlankBaslat(setSayisi, plankSure) },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.PlayArrow, null)
                    Spacer(Modifier.width(6.dp))
                    Text("Seti Başlat ($plankSure sn)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            } else {
                Button(
                    onClick = {
                        val hedefAd = if (seciliHareket == "+ Özel") ozelHareket.trim() else seciliHareket
                        if (hedefAd.isEmpty()) onUyari("Lütfen özel hareket adı girin.") else onKaydet(hedefAd, setSayisi, tekrarSayisi)
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("+ Seti Kaydet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
        item { Text("Bugünün Setleri", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        if (bugununKayitlari.isEmpty()) {
            item { BosKart("Bugün henüz kayıt yok. İlk setini ekleyerek başla!") }
        } else {
            items(bugununKayitlari, key = { it.id }) { kayit ->
                BeyazKart {
                    Row(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(kayit.hareketAdi, fontWeight = FontWeight.Bold)
                            Text("${kayit.setSayisi} Set x ${kayit.tekrarSayisi} ${birimMetni(kayit.hareketAdi)} • ${kayit.yakilanKalori.roundToInt()} kcal", color = IkincilYazi, style = MaterialTheme.typography.bodyMedium)
                        }
                        Text(kayit.saat, color = IkincilYazi, style = MaterialTheme.typography.labelMedium)
                        IconButton({ onSil(kayit) }) { Icon(Icons.Rounded.DeleteOutline, "Kaydı sil", tint = IkincilYazi) }
                    }
                }
            }
        }
    }
}

@Composable
private fun RekorlarEkrani(
    modifier: Modifier,
    rekorlar: List<KisiselRekor>,
    gecmisKaloriler: List<GunlukKaloriOzeti>,
    tumKayitlar: List<AntrenmanKaydi>
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Text("Kişisel Rekorlar", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        if (rekorlar.isEmpty()) {
            item { BosKart("Henüz kişisel rekor kaydı bulunmuyor.") }
        } else {
            items(rekorlar.chunked(2)) { satir ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    satir.forEach { rekor ->
                        BeyazKart(Modifier.weight(1f)) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(Modifier.size(36.dp).clip(CircleShape).background(AltinAcik), Alignment.Center) {
                                    Icon(Icons.Rounded.EmojiEvents, null, tint = Altin, modifier = Modifier.size(20.dp))
                                }
                                Text(rekor.hareketAdi, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                Text("${rekor.enYuksekTekrar} ${birimMetni(rekor.hareketAdi)}", color = Indigo, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                Text("Son Güncelleme: ${rekor.sonGuncelleme}", color = IkincilYazi, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                    if (satir.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
        item { Text("Geçmiş Kalori Listesi", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        if (gecmisKaloriler.isEmpty()) {
            item { BosKart("Henüz kalori geçmişi bulunmuyor.") }
        } else {
            items(gecmisKaloriler, key = { it.tarih }) { gun ->
                BeyazKart {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(36.dp).clip(CircleShape).background(AltinAcik), Alignment.Center) {
                            Icon(Icons.Rounded.LocalFireDepartment, null, tint = Altin, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(gun.tarih, fontWeight = FontWeight.Bold)
                            Text("${gun.toplamSet} Set", color = IkincilYazi, style = MaterialTheme.typography.labelMedium)
                        }
                        Text("${gun.toplamKalori.roundToInt()} kcal", color = Indigo, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
        item { Text("Geçmiş Antrenmanlar", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        if (tumKayitlar.isEmpty()) {
            item { BosKart("Geçmiş antrenman kaydı henüz yok.") }
        } else {
            items(tumKayitlar, key = { it.id }) { kayit ->
                BeyazKart {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(kayit.hareketAdi, fontWeight = FontWeight.Bold)
                            Text("${kayit.tarih} • ${kayit.saat}", color = IkincilYazi, style = MaterialTheme.typography.labelMedium)
                        }
                        Text("${kayit.setSayisi} Set • ${kayit.setSayisi * kayit.tekrarSayisi} ${birimMetni(kayit.hareketAdi)} • ${kayit.yakilanKalori.roundToInt()} kcal", color = IkincilYazi, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun SayacKarti(baslik: String, deger: Int, onAzalt: () -> Unit, onArtir: () -> Unit, modifier: Modifier) {
    BeyazKart(modifier) {
        Column(Modifier.padding(12.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(baslik, style = MaterialTheme.typography.labelLarge, color = IkincilYazi)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                FilledTonalIconButton(onAzalt) { Icon(Icons.Rounded.Remove, "$baslik azalt") }
                Text(deger.toString(), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                FilledTonalIconButton(onArtir) { Icon(Icons.Rounded.Add, "$baslik artır") }
            }
        }
    }
}

@Composable
private fun BeyazKart(modifier: Modifier = Modifier.fillMaxWidth(), content: @Composable ColumnScope.() -> Unit) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Kenarlik), shape = RoundedCornerShape(16.dp), content = content)
}

@Composable
private fun BosKart(mesaj: String) {
    BeyazKart { Text(mesaj, color = IkincilYazi, modifier = Modifier.padding(16.dp)) }
}
