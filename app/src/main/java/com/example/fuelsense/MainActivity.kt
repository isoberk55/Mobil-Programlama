package com.example.fuelsense

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.google.gson.reflect.TypeToken
import java.text.Collator
import java.util.Locale
import kotlin.math.*

// --- VERİ MODELLERİ ---
data class Vehicle(
    @SerializedName("brand") val brand: String,
    @SerializedName("model") val model: String,
    @SerializedName("category") val category: String? = "Otomobil",
    @SerializedName("fuel_consumption_combined") val fuel: Double? = 0.0,
    @SerializedName("hp") val hp: Int? = 0,
    @SerializedName("torque") val torque: Int? = 0,
    @SerializedName("tank_capacity") val tank: Double? = 0.0
)

data class City(val n: String, val lat: Double, val lon: Double)

data class TollRoad(
    val name: String,
    val carPrice: Double,
    val motoPrice: Double,
    val truckPrice: Double
)

class MainActivity : ComponentActivity() {

    // ŞEHİR LİSTESİ (Türkçe Alfabeye Göre Sıralı)
    private val sehirListesi = run {
        val trLocale = Locale("tr", "TR")
        val collator = Collator.getInstance(trLocale)
        listOf(
            City("Adana", 37.0, 35.32), City("Adıyaman", 37.76, 38.27), City("Afyon", 38.75, 30.53), City("Ağrı", 39.71, 43.04), City("Aksaray", 38.36, 34.02), City("Amasya", 40.65, 35.83), City("Ankara", 39.93, 32.85), City("Antalya", 36.88, 30.7), City("Ardahan", 41.11, 42.7), City("Artvin", 41.18, 41.81), City("Aydın", 37.84, 27.84), City("Balıkesir", 39.64, 27.88), City("Bartın", 41.63, 32.33), City("Batman", 37.88, 41.12), City("Bayburt", 40.25, 40.22), City("Bilecik", 40.14, 29.97), City("Bingöl", 38.88, 40.49), City("Bitlis", 38.4, 42.1), City("Bolu", 40.73, 31.6), City("Burdur", 37.71, 30.28), City("Bursa", 40.18, 29.06), City("Çanakkale", 40.14, 26.4), City("Çankırı", 40.6, 33.61), City("Çorum", 40.54, 34.95), City("Denizli", 37.77, 29.08), City("Diyarbakır", 37.91, 40.23), City("Düzce", 40.84, 31.15), City("Edirne", 41.67, 26.55), City("Elazığ", 38.67, 39.22), City("Erzincan", 39.74, 39.49), City("Erzurum", 39.9, 41.27), City("Eskişehir", 39.77, 30.52), City("Gaziantep", 37.06, 37.38), City("Giresun", 40.91, 38.38), City("Gümüşhane", 40.46, 39.47), City("Hakkari", 37.57, 43.73), City("Hatay", 36.2, 36.16), City("Iğdır", 39.91, 44.04), City("Isparta", 37.76, 30.55), City("İstanbul", 41.0, 28.97), City("İzmir", 38.41, 27.12), City("Kahramanmaraş", 37.57, 36.92), City("Karabük", 41.19, 32.62), City("Karaman", 37.18, 33.21), City("Kars", 40.6, 43.09), City("Kastamonu", 41.37, 33.77), City("Kayseri", 38.72, 35.48), City("Kilis", 36.71, 37.11), City("Kırıkkale", 39.84, 33.5), City("Kırklareli", 41.73, 27.22), City("Kırşehir", 39.14, 34.15), City("Kocaeli", 40.76, 29.91), City("Konya", 37.87, 32.48), City("Kütahya", 39.41, 29.98), City("Malatya", 38.35, 38.31), City("Manisa", 38.61, 27.42), City("Mardin", 37.31, 40.73), City("Mersin", 36.81, 34.63), City("Muğla", 37.21, 28.36), City("Muş", 38.74, 41.49), City("Nevşehir", 38.62, 34.71), City("Niğde", 37.96, 34.67), City("Ordu", 40.98, 37.87), City("Osmaniye", 37.07, 36.24), City("Rize", 41.02, 40.51), City("Sakarya", 40.77, 30.4), City("Samsun", 41.28, 36.33), City("Şanlıurfa", 37.15, 38.79), City("Siirt", 37.92, 41.94), City("Sinop", 42.02, 35.15), City("Şırnak", 37.51, 42.45), City("Sivas", 39.74, 37.01), City("Tekirdağ", 40.97, 27.51), City("Tokat", 40.31, 36.54), City("Trabzon", 41.0, 39.71), City("Tunceli", 39.1, 39.54), City("Uşak", 38.67, 29.4), City("Van", 38.5, 43.37), City("Yalova", 40.65, 29.27), City("Yozgat", 39.81, 34.81), City("Zonguldak", 41.45, 31.79)
        ).sortedWith { s1, s2 -> collator.compare(s1.n, s2.n) }
    }

    // ÜCRETLİ YOLLAR (2026 GÜNCEL)
    private val tollRoads = listOf(
        TollRoad("Yavuz Sultan Selim Köprüsü", 95.0, 40.0, 620.0),
        TollRoad("Osmangazi Köprüsü", 995.0, 275.0, 2450.0),
        TollRoad("1915 Çanakkale Köprüsü", 995.0, 150.0, 2100.0),
        TollRoad("Avrasya Tüneli (Gündüz)", 280.0, 110.0, 280.0),
        TollRoad("Kuzey Marmara Otoyolu", 450.0, 120.0, 1150.0),
        TollRoad("İstanbul-İzmir Otoyolu", 2465.0, 450.0, 5800.0),
        TollRoad("Ankara-Niğde Otoyolu", 740.0, 210.0, 1850.0),
        TollRoad("15 Temmuz Şehitler Köprüsü", 35.0, 15.0, 35.0),
        TollRoad("Fatih Sultan Mehmet Köprüsü", 35.0, 15.0, 35.0)
    )

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var showSelectionScreen by remember { mutableStateOf(false) }
            var aracListesi by remember { mutableStateOf(listOf<Vehicle>()) }
            var selectedCategoryFilter by remember { mutableStateOf("Otomobil") }

            var kayitliAracAdi by remember { mutableStateOf(getSavedVehicleName()) }
            var kayitliTuketim by remember { mutableStateOf(getSavedConsumption()) }
            var kayitliDepo by remember { mutableStateOf(getSavedTank()) }
            var kayitliTork by remember { mutableStateOf(getSavedTorque()) }
            var kayitliHP by remember { mutableStateOf(getSavedHP()) }

            var yakitFiyati by remember { mutableStateOf("43.50") }
            var kalkis by remember { mutableStateOf(sehirListesi.find { it.n == "İstanbul" } ?: sehirListesi[0]) }
            var varis by remember { mutableStateOf(sehirListesi.find { it.n == "Ankara" } ?: sehirListesi[0]) }
            val selectedTolls = remember { mutableStateListOf<TollRoad>() }

            val mesafe = getSmartDistance(kalkis, varis)
            val cleanFPrice = yakitFiyati.replace(",", ".").toDoubleOrNull() ?: 0.0

            val totalTollCost = selectedTolls.sumOf { toll ->
                when (selectedCategoryFilter) {
                    "Motosiklet" -> toll.motoPrice
                    "Tır" -> toll.truckPrice
                    else -> toll.carPrice
                }
            }
            val fuelCost = (mesafe / 100.0) * kayitliTuketim * cleanFPrice
            val totalCost = fuelCost + totalTollCost

            LaunchedEffect(selectedCategoryFilter, showSelectionScreen) {
                if(showSelectionScreen) {
                    val fileName = when(selectedCategoryFilter) {
                        "Tır" -> "vehicles/truck_data_sample.json"
                        "Motosiklet" -> "vehicles/motorcycle_data_sample.json"
                        else -> "vehicles/vehicle_data_sample.json"
                    }
                    aracListesi = loadJson(fileName)
                }
            }

            MaterialTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                    Scaffold(modifier = Modifier.fillMaxSize(), containerColor = Color(0xFFF1F3F5)) { p ->
                        Column(modifier = Modifier.padding(p).padding(horizontal = 16.dp).verticalScroll(rememberScrollState())) {
                            Spacer(Modifier.height(16.dp))
                            Text("FuelSense", fontSize = 28.sp, fontWeight = FontWeight.Black, color = Color(0xFF1B5E20))

                            Card(modifier = Modifier.fillMaxWidth().padding(top = 12.dp).shadow(10.dp, RoundedCornerShape(24.dp)), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                                Column(modifier = Modifier.padding(20.dp)) {
                                    CityDropdown("Nereden", kalkis, sehirListesi) { kalkis = it }
                                    Text("${mesafe.toInt()} KM", modifier = Modifier.align(Alignment.CenterHorizontally).padding(6.dp), fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                                    CityDropdown("Nereye", varis, sehirListesi) { varis = it }

                                    OutlinedTextField(value = yakitFiyati, onValueChange = { yakitFiyati = it }, label = { Text("Litre Fiyatı (₺)") }, modifier = Modifier.fillMaxWidth().padding(top = 12.dp), shape = RoundedCornerShape(12.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))

                                    Spacer(Modifier.height(20.dp))
                                    Text("Geçiş Ücretli Yollar (Sınıf Bazlı)", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        tollRoads.forEach { toll ->
                                            val isSelected = selectedTolls.contains(toll)
                                            val currentTollPrice = when (selectedCategoryFilter) {
                                                "Motosiklet" -> toll.motoPrice
                                                "Tır" -> toll.truckPrice
                                                else -> toll.carPrice
                                            }
                                            Box(modifier = Modifier.width(180.dp).height(85.dp).clip(RoundedCornerShape(16.dp)).background(if (isSelected) Color(0xFF2E7D32) else Color(0xFFF1F3F5)).clickable { if (isSelected) selectedTolls.remove(toll) else selectedTolls.add(toll) }.padding(12.dp)) {
                                                Column(verticalArrangement = Arrangement.Center, modifier = Modifier.fillMaxSize()) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Text(toll.name, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (isSelected) Color.White else Color.Black, modifier = Modifier.weight(1f), maxLines = 2)
                                                        if (isSelected) Icon(Icons.Default.Check, null, Modifier.size(16.dp), tint = Color.White)
                                                    }
                                                    Text("${currentTollPrice.toInt()} ₺", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = if (isSelected) Color.White.copy(0.9f) else Color(0xFF2E7D32))
                                                }
                                            }
                                        }
                                    }

                                    Spacer(Modifier.height(20.dp))
                                    Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Brush.horizontalGradient(listOf(Color(0xFF2E7D32), Color(0xFF43A047)))).padding(20.dp)) {
                                        Column {
                                            Text("TOPLAM MALİYET", color = Color.White.copy(0.7f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            Text("${String.format("%.2f", totalCost)} ₺", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Black)
                                            Text("Yakıt: ${String.format("%.2f", fuelCost)} ₺ | Geçiş: ${totalTollCost.toInt()} ₺", color = Color.White.copy(0.8f), fontSize = 11.sp)
                                            Text("Araç: $kayitliAracAdi", color = Color.White.copy(0.9f), fontSize = 12.sp)
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(24.dp))
                            Button(onClick = { showSelectionScreen = true }, modifier = Modifier.fillMaxWidth().height(55.dp), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))) {
                                Icon(Icons.Default.DirectionsCar, null)
                                Spacer(Modifier.width(8.dp))
                                Text("Taşıt Seçimi")
                            }
                            Spacer(Modifier.height(40.dp))
                        }
                    }

                    // --- SEÇİM EKRANI ---
                    AnimatedVisibility(visible = showSelectionScreen, enter = slideInVertically(initialOffsetY = { it }) + fadeIn(), exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()) {
                        BackHandler { showSelectionScreen = false }
                        Surface(modifier = Modifier.fillMaxSize(), color = Color.White) {
                            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { showSelectionScreen = false }) { Icon(Icons.Default.Close, null) }
                                    Text("Taşıt Seçimi", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                }
                                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("Otomobil", "Motosiklet", "Tır").forEach { cat ->
                                        FilterChip(selected = selectedCategoryFilter == cat, onClick = { selectedCategoryFilter = cat }, label = { Text(cat) })
                                    }
                                }
                                var search by remember { mutableStateOf("") }
                                OutlinedTextField(value = search, onValueChange = { search = it }, placeholder = { Text("Marka/Model ara...") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                                LazyColumn(Modifier.fillMaxSize().padding(top = 16.dp)) {
                                    val filtered = aracListesi.filter { v -> v.brand.contains(search, true) || v.model.contains(search, true) }
                                    items(filtered) { v ->
                                        val icon = when(selectedCategoryFilter) { "Motosiklet" -> Icons.Default.TwoWheeler; "Tır" -> Icons.Default.LocalShipping; else -> Icons.Default.DirectionsCar }
                                        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable {
                                            kayitliAracAdi = "${v.brand} ${v.model}"; kayitliTuketim = v.fuel ?: 0.0
                                            kayitliDepo = v.tank ?: 0.0; kayitliTork = v.torque ?: 0; kayitliHP = v.hp ?: 0
                                            saveVehicle(kayitliAracAdi, kayitliTuketim, kayitliDepo, kayitliTork, kayitliHP)
                                            showSelectionScreen = false
                                        }, shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA))) {
                                            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Icon(icon, null, tint = Color(0xFF2E7D32), modifier = Modifier.size(28.dp))
                                                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                                                    Text("${v.brand} ${v.model}", fontWeight = FontWeight.Bold)
                                                    Text("${v.hp} HP | ${v.torque} Nm", fontSize = 12.sp, color = Color.Gray)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun CityDropdown(l: String, s: City, list: List<City>, onSet: (City) -> Unit) {
        var exp by remember { mutableStateOf(false) }
        ExposedDropdownMenuBox(expanded = exp, onExpandedChange = { exp = !exp }) {
            OutlinedTextField(value = s.n, onValueChange = {}, readOnly = true, label = { Text(l) }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = exp) }, modifier = Modifier.menuAnchor().fillMaxWidth(), shape = RoundedCornerShape(12.dp))
            ExposedDropdownMenu(expanded = exp, onDismissRequest = { exp = false }) {
                list.forEach { c -> DropdownMenuItem(text = { Text(c.n) }, onClick = { onSet(c); exp = false }) }
            }
        }
    }

    private fun loadJson(p: String): List<Vehicle> = try {
        val jsonString = assets.open(p).bufferedReader().use { it.readText() }
        Gson().fromJson(jsonString, object : TypeToken<List<Vehicle>>() {}.type) ?: emptyList()
    } catch(e: Exception) { emptyList() }

    private fun getSmartDistance(c1: City, c2: City): Double {
        val a = sin(Math.toRadians(c2.lat-c1.lat)/2).pow(2) + cos(Math.toRadians(c1.lat))*cos(Math.toRadians(c2.lat))*sin(Math.toRadians(c2.lon-c1.lon)/2).pow(2)
        return 6371.0 * 2 * atan2(sqrt(a), sqrt(1-a)) * 1.25
    }

    private fun saveVehicle(n: String, c: Double, t: Double, trq: Int, hp: Int) = getSharedPreferences("F", Context.MODE_PRIVATE).edit().putString("n", n).putFloat("c", c.toFloat()).putFloat("t", t.toFloat()).putInt("trq", trq).putInt("hp", hp).apply()
    private fun getSavedVehicleName() = getSharedPreferences("F", Context.MODE_PRIVATE).getString("n", "Seçilmedi") ?: "Seçilmedi"
    private fun getSavedConsumption() = getSharedPreferences("F", Context.MODE_PRIVATE).getFloat("c", 0f).toDouble()
    private fun getSavedTank() = getSharedPreferences("F", Context.MODE_PRIVATE).getFloat("t", 0f).toDouble()
    private fun getSavedTorque() = getSharedPreferences("F", Context.MODE_PRIVATE).getInt("trq", 0)
    private fun getSavedHP() = getSharedPreferences("F", Context.MODE_PRIVATE).getInt("hp", 0)
}