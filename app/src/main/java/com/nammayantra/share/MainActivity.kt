package com.nammayantra.share

import android.app.Application
import android.os.Bundle
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nammayantra.share.data.LocalFarmRepository
import com.nammayantra.share.domain.Machine
import com.nammayantra.share.domain.MachineHealthCalculator
import com.nammayantra.share.domain.MachineType
import com.nammayantra.share.domain.PaymentRecord
import com.nammayantra.share.domain.PaymentStatus
import com.nammayantra.share.domain.PriceCalculator
import com.nammayantra.share.domain.RentalRequest
import com.nammayantra.share.domain.RequestStatus
import com.nammayantra.share.domain.VehicleAction
import com.nammayantra.share.domain.VehicleHistoryItem
import kotlin.math.roundToInt
import java.util.Date
import java.util.Locale
import java.text.SimpleDateFormat

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NammaYantraTheme {
                NammaYantraApp()
            }
        }
    }
}

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = LocalFarmRepository(application.applicationContext)
    var selectedTab by mutableStateOf(AppTab.Home)
        private set
    var selectedMachine by mutableStateOf<Machine?>(null)
        private set
    var selectedType by mutableStateOf<MachineType?>(null)
        private set
    var durationHours by mutableStateOf(4)
        private set
    var note by mutableStateOf("")
        private set
    var requests by mutableStateOf(repository.requests)
        private set
    var machines by mutableStateOf(repository.machines)
        private set
    var profile by mutableStateOf(repository.profile)
        private set
    var paymentHistory by mutableStateOf(repository.paymentHistory)
        private set
    var vehicleHistory by mutableStateOf(repository.vehicleHistory)
        private set

    val visibleMachines: List<Machine>
        get() = machines.filter { selectedType == null || it.type == selectedType }

    fun openTab(tab: AppTab) {
        selectedTab = tab
        selectedMachine = null
    }

    fun openMachine(machine: Machine) {
        selectedMachine = machine
    }

    fun backToHome() {
        selectedMachine = null
    }

    fun selectType(type: MachineType?) {
        selectedType = type
    }

    fun updateProfile(name: String, phone: String, avatarUri: String?) {
        profile = repository.updateProfile(name, phone, avatarUri)
    }

    fun addMachineListing(
        name: String,
        type: MachineType,
        brand: String,
        model: String,
        hourlyRate: Double,
        dailyRate: Double,
        address: String,
        description: String,
        imageUri: String?
    ) {
        repository.addMachineListing(name, type, brand, model, hourlyRate, dailyRate, address, description, imageUri)
        machines = repository.machines
        vehicleHistory = repository.vehicleHistory
    }

    fun setDuration(value: Int) {
        durationHours = value.coerceIn(1, 72)
    }

    fun updateNote(value: String) {
        note = value
    }

    fun sendRequest(machine: Machine) {
        requests = repository.addRequest(machine, durationHours, note)
        paymentHistory = repository.paymentHistory
        vehicleHistory = repository.vehicleHistory
        note = ""
        selectedTab = AppTab.Requests
        selectedMachine = null
    }

    fun updateRequest(request: RentalRequest, status: RequestStatus) {
        requests = repository.updateStatus(request.id, status)
        paymentHistory = repository.paymentHistory
        vehicleHistory = repository.vehicleHistory
    }
}

enum class AppTab(val label: String, val icon: ImageVector) {
    Home("Home", Icons.Filled.Home),
    Requests("Request", Icons.Filled.Assignment),
    Add("Add", Icons.Filled.AddCircle),
    Profile("Profile", Icons.Filled.Person)
}

private val SpaceBlack = Color(0xFF071118)
private val DeepField = Color(0xFF0D1F26)
private val PanelColor = Color(0xFFF8FCFA)
private val PanelAlt = Color(0xFFEFF7F4)
private val NeonGreen = Color(0xFF00C853)
private val CyberLime = Color(0xFFAEEA00)
private val ElectricBlue = Color(0xFF00B8D4)
private val SolarAmber = Color(0xFFFFB300)
private val SignalRed = Color(0xFFFF3D71)
private val InkText = Color(0xFF0B1F1A)
private val MutedText = Color(0xFF5F6F68)
private val Hairline = Color(0x3320E6A8)

@Composable
fun NammaYantraApp(vm: AppViewModel = viewModel()) {
    Scaffold(
        containerColor = SpaceBlack,
        bottomBar = {
            AppNavigationBar(vm.selectedTab) { vm.openTab(it) }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFFEAFBF4), Color(0xFFF7FAF3), Color(0xFFE8F3FF))
                    )
                )
                .padding(padding)
        ) {
            if (vm.selectedMachine != null) {
                MachineDetailsScreen(vm, vm.selectedMachine!!)
            } else {
                when (vm.selectedTab) {
                    AppTab.Home -> HomeScreen(vm)
                    AppTab.Requests -> RequestsScreen(vm)
                    AppTab.Add -> AddMachineScreen(vm)
                    AppTab.Profile -> ProfileScreen(vm)
                }
            }
        }
    }
}

@Composable
private fun AppNavigationBar(selected: AppTab, onSelect: (AppTab) -> Unit) {
    NavigationBar(containerColor = Color(0xFF071B1E), tonalElevation = 0.dp) {
        AppTab.entries.forEach { tab ->
            NavigationBarItem(
                selected = selected == tab,
                onClick = { onSelect(tab) },
                icon = { Icon(tab.icon, contentDescription = tab.label) },
                label = { Text(tab.label) },
                alwaysShowLabel = true,
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = SpaceBlack,
                    selectedTextColor = CyberLime,
                    unselectedIconColor = Color(0xFF9CB4AF),
                    unselectedTextColor = Color(0xFF9CB4AF),
                    indicatorColor = CyberLime
                )
            )
        }
    }
}

@Composable
fun HomeScreen(vm: AppViewModel) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { Header(vm.profile.address) }
        item { MachineTypeFilters(vm.selectedType, vm::selectType) }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Nearby machinery",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Text("${vm.machines.size} available", color = MutedText)
            }
        }
        items(vm.visibleMachines) { machine ->
            MachineCard(machine = machine, onClick = { vm.openMachine(machine) })
        }
    }
}

@Composable
private fun Header(location: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF061B24), Color(0xFF008C72), Color(0xFFAEEA00))
                )
            )
            .padding(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Namma-Yantra Share", color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Share. Rent. Grow Together.", color = Color(0xFFE9FFF5), style = MaterialTheme.typography.bodyLarge)
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color.White.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Current area", color = Color(0xFFCFFFF0), style = MaterialTheme.typography.labelMedium)
                        Text(location, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Text("Live farm grid", color = CyberLime, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun MachineTypeFilters(selected: MachineType?, onSelected: (MachineType?) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(vertical = 2.dp), modifier = Modifier.fillMaxWidth()) {
        item { FuturisticFilterChip(selected = selected == null, onClick = { onSelected(null) }, label = "All") }
        items(MachineType.entries) { type ->
            FuturisticFilterChip(selected = selected == type, onClick = { onSelected(type) }, label = "${type.icon} ${type.shortName}")
        }
    }
}

@Composable
private fun FuturisticFilterChip(selected: Boolean, onClick: () -> Unit, label: String) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
        shape = RoundedCornerShape(8.dp),
        border = FilterChipDefaults.filterChipBorder(
            borderColor = if (selected) NeonGreen else Hairline,
            selectedBorderColor = NeonGreen,
            enabled = true,
            selected = selected
        ),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = Color.White.copy(alpha = 0.72f),
            selectedContainerColor = Color(0xFF09221D),
            labelColor = InkText,
            selectedLabelColor = CyberLime
        )
    )
}

@Composable
private fun MachineCard(machine: Machine, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = PanelColor),
        border = BorderStroke(1.dp, Hairline),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            MachineImage(machine, Modifier.size(72.dp))
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(machine.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    AvailabilityDot(machine.available)
                }
                Text("${machine.brand} ${machine.model} • ${machine.type.label}", color = MutedText, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(6.dp))
                Text("%.1f km away • %.1f condition".format(machine.distanceKm, machine.conditionRating), style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PricePill("₹${machine.hourlyRate.roundToInt()}/hr")
                    PricePill("₹${machine.dailyRate.roundToInt()}/day")
                }
            }
        }
    }
}

@Composable
private fun MachineIcon(machine: Machine) {
    Box(
        modifier = Modifier
            .size(72.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Brush.linearGradient(listOf(machine.type.tint, Color.White, PanelAlt))),
        contentAlignment = Alignment.Center
    ) {
        Text(machine.type.icon, style = MaterialTheme.typography.headlineMedium)
    }
}

@Composable
private fun MachineImage(machine: Machine, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val imageBitmap = remember(machine.imageUri, context) { loadImageBitmap(context, machine.imageUri) }
    if (imageBitmap != null) {
        Image(
            bitmap = imageBitmap,
            contentDescription = machine.name,
            modifier = modifier.clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop
        )
    } else {
        Box(
            modifier = modifier
                .clip(RoundedCornerShape(8.dp))
                .background(Brush.linearGradient(listOf(machine.type.tint, Color.White, PanelAlt))),
            contentAlignment = Alignment.Center
        ) {
            Text(machine.type.icon, style = MaterialTheme.typography.headlineMedium)
        }
    }
}

@Composable
private fun AvailabilityDot(available: Boolean) {
    Box(
        modifier = Modifier
            .size(12.dp)
            .clip(CircleShape)
            .background(if (available) NeonGreen else SignalRed)
    )
}

@Composable
private fun PricePill(text: String) {
    Surface(shape = RoundedCornerShape(16.dp), color = Color(0xFF09221D), border = BorderStroke(1.dp, Color(0x5520E6A8))) {
        Text(text, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), color = CyberLime, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun MachineDetailsScreen(vm: AppViewModel, machine: Machine) {
    val health = MachineHealthCalculator.calculate(machine.lastServiceDaysAgo, machine.conditionRating, machine.totalRentals)
    val price = PriceCalculator.calculate(machine.hourlyRate, machine.dailyRate, vm.durationHours)
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            TextButton(onClick = vm::backToHome) { Text("Back") }
            MachineHero(machine)
        }
        item {
            InfoCard("Owner") {
                Text(machine.ownerName, fontWeight = FontWeight.Bold)
                Text("${machine.address} • %.1f km from your field".format(machine.distanceKm), color = MutedText)
            }
        }
        item {
            InfoCard("Machine health") {
                Text("${health.status} • ${health.scorePercent}% score")
                Text("Last serviced ${machine.lastServiceDaysAgo} days ago. ${health.recommendation}", color = MutedText)
            }
        }
        item {
            InfoCard("Price calculator") {
                Text("Duration: ${vm.durationHours} hours", fontWeight = FontWeight.SemiBold)
                Slider(
                    value = vm.durationHours.toFloat(),
                    onValueChange = { vm.setDuration(it.roundToInt()) },
                    valueRange = 1f..72f,
                    steps = 70
                )
                PriceBreakdown(price)
            }
        }
        item {
            InfoCard("Rental request") {
                OutlinedTextField(
                    value = vm.note,
                    onValueChange = vm::updateNote,
                    label = { Text("Purpose or special request") },
                    placeholder = { Text("Ploughing, delivery needs, preferred time") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { vm.sendRequest(machine) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = machine.available,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF071B1E), contentColor = CyberLime)
                ) {
                    Text(if (machine.available) "Send rental request" else "Currently booked")
                }
            }
        }
    }
}

@Composable
private fun MachineHero(machine: Machine) {
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = PanelColor),
        border = BorderStroke(1.dp, Hairline),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MachineImage(machine, Modifier.size(72.dp))
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(machine.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("${machine.type.label} • ${machine.brand} ${machine.model}", color = MutedText)
                }
            }
            HorizontalDivider(Modifier.padding(vertical = 14.dp))
            Text(machine.description)
        }
    }
}

@Composable
private fun InfoCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = PanelColor),
        border = BorderStroke(1.dp, Hairline),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = InkText)
            Spacer(Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
private fun PriceBreakdown(price: com.nammayantra.share.domain.PriceBreakdown) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("Rate used: ${price.recommendedType}", color = Color(0xFF008C72), fontWeight = FontWeight.Bold)
        Text("Subtotal: ₹${price.subtotal.roundToInt()}")
        Text("Service fee: ₹${price.serviceFee.roundToInt()}")
        HorizontalDivider()
        Text("Total: ₹${price.total.roundToInt()}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        if (price.savings > 0) {
            Text("Daily rate saves ₹${price.savings.roundToInt()} for this duration.", color = SolarAmber)
        }
    }
}

@Composable
fun RequestsScreen(vm: AppViewModel) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("My Requests", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Sent and owner-side requests are visible offline.", color = MutedText)
        }
        if (vm.requests.isEmpty()) {
            item {
                EmptyState("No requests yet", "Browse nearby machines and send your first rental request.")
            }
        } else {
            items(vm.requests) { request ->
                RequestCard(request, onAccept = { vm.updateRequest(request, RequestStatus.ACCEPTED) }, onDecline = { vm.updateRequest(request, RequestStatus.DECLINED) })
            }
        }
    }
}

@Composable
private fun RequestCard(request: RentalRequest, onAccept: () -> Unit, onDecline: () -> Unit) {
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = PanelColor),
        border = BorderStroke(1.dp, Hairline),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(request.machineName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                RequestStatusChip(request.status)
            }
            Text("Request #${request.id} • ${request.durationHours} hours • ₹${request.totalPrice.roundToInt()}")
            Text("Purpose: ${request.note.ifBlank { "General farm work" }}", color = MutedText)
            if (request.status == RequestStatus.PENDING) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onDecline, modifier = Modifier.weight(1f)) { Text("Decline") }
                    Button(
                        onClick = onAccept,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF071B1E), contentColor = CyberLime)
                    ) { Text("Accept") }
                }
            }
        }
    }
}

@Composable
private fun RequestStatusChip(status: RequestStatus) {
    val color = when (status) {
        RequestStatus.PENDING -> SolarAmber
        RequestStatus.ACCEPTED -> NeonGreen
        RequestStatus.DECLINED -> SignalRed
        RequestStatus.COMPLETED -> ElectricBlue
        RequestStatus.CANCELLED -> MutedText
    }
    Surface(shape = RoundedCornerShape(16.dp), color = color.copy(alpha = 0.14f), border = BorderStroke(1.dp, color.copy(alpha = 0.36f))) {
        Text(status.name.lowercase().replaceFirstChar { it.uppercase() }, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), color = color, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun AddMachineScreen(vm: AppViewModel) {
    var selectedType by remember { mutableStateOf(MachineType.TRACTOR) }
    var machineName by remember { mutableStateOf("") }
    var brand by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    var hourlyRate by remember { mutableStateOf("") }
    var dailyRate by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<String?>(null) }
    var statusText by remember { mutableStateOf("") }
    val context = LocalContext.current
    val imageBitmap = remember(imageUri) { loadImageBitmap(context, imageUri) }
    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            try {
                context.contentResolver.takePersistableUriPermission(it, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: Exception) {
            }
            imageUri = it.toString()
        }
    }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("List Your Machine", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Save a new listing locally and see it appear in your farm history.", color = MutedText)
        }
        item {
            InfoCard("Machine information") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(vertical = 2.dp), modifier = Modifier.fillMaxWidth()) {
                        items(MachineType.entries) { type ->
                            FilterChip(
                                selected = selectedType == type,
                                onClick = { selectedType = type },
                                label = { Text(type.shortName) },
                                shape = RoundedCornerShape(8.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFF09221D),
                                    selectedLabelColor = CyberLime
                                )
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = PanelAlt,
                        border = BorderStroke(1.dp, Hairline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clickable { pickImage.launch(arrayOf("image/*")) }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            if (imageBitmap != null) {
                                Image(
                                    bitmap = imageBitmap,
                                    contentDescription = "Selected machine image",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Tap to add machine image", fontWeight = FontWeight.SemiBold)
                                    Text("Optional photo from gallery", color = MutedText)
                                }
                            }
                        }
                    }
                    if (imageUri != null) {
                        TextButton(onClick = { imageUri = null }) { Text("Remove selected image") }
                    }
                    OutlinedTextField(machineName, { machineName = it }, label = { Text("Machine name") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(brand, { brand = it }, label = { Text("Brand") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(model, { model = it }, label = { Text("Model") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(hourlyRate, { hourlyRate = it }, label = { Text("Hourly rate") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(dailyRate, { dailyRate = it }, label = { Text("Daily rate") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(address, { address = it }, label = { Text("Location / address") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(description, { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                    Button(
                        onClick = {
                            val hourly = hourlyRate.toDoubleOrNull()
                            val daily = dailyRate.toDoubleOrNull()
                            if (!machineName.isBlank() && !brand.isBlank() && !model.isBlank() && hourly != null && daily != null && !address.isBlank()) {
                                vm.addMachineListing(
                                    name = machineName,
                                    type = selectedType,
                                    brand = brand,
                                    model = model,
                                    hourlyRate = hourly,
                                    dailyRate = daily,
                                    address = address,
                                    description = description.ifBlank { "Locally added machine listing" },
                                    imageUri = imageUri
                                )
                                machineName = ""
                                brand = ""
                                model = ""
                                hourlyRate = ""
                                dailyRate = ""
                                address = ""
                                description = ""
                                imageUri = null
                                statusText = "Saved locally and added to history"
                                vm.openTab(AppTab.Home)
                            } else {
                                statusText = "Please fill in all fields with valid rates."
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF071B1E), contentColor = CyberLime)
                    ) { Text("Save listing locally") }
                    if (statusText.isNotBlank()) {
                        Text(statusText, color = Color(0xFF008C72), fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
        item {
            InfoCard("Owner summary") {
                Text("Total machines saved: ${vm.machines.size}")
                Text("Active listings: ${vm.machines.count { it.available }}")
                Text("Locally added vehicles: ${vm.vehicleHistory.count { it.action == VehicleAction.LISTED }}")
            }
        }
    }
}

@Composable
fun ProfileScreen(vm: AppViewModel) {
    val profile = vm.profile
    val context = LocalContext.current
    var name by remember(profile.id) { mutableStateOf(profile.name) }
    var phone by remember(profile.id) { mutableStateOf(profile.phone) }
    var avatarUri by remember(profile.id) { mutableStateOf(profile.avatarUri) }
    var editing by remember { mutableStateOf(false) }
    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            try {
                context.contentResolver.takePersistableUriPermission(it, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: Exception) {
            }
            avatarUri = it.toString()
        }
    }
    val avatarImage = remember(avatarUri) { loadAvatarBitmap(context, avatarUri) }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Card(
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = PanelColor),
                border = BorderStroke(1.dp, Hairline),
                elevation = CardDefaults.cardElevation(6.dp)
            ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ProfileAvatar(name = name, avatar = avatarImage, onPickImage = { pickImage.launch(arrayOf("image/*")) })
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                            Text(phone)
                            Text("${profile.userType} • ${profile.memberSinceLabel}", color = MutedText)
                        }
                    }
                    OutlinedTextField(name, { name = it }, label = { Text("Change name") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(phone, { phone = it }, label = { Text("Change phone number") }, modifier = Modifier.fillMaxWidth())
                    if (!editing) {
                        Button(
                            onClick = { editing = true },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF071B1E), contentColor = CyberLime)
                        ) { Text("Edit profile") }
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { pickImage.launch(arrayOf("image/*")) }, modifier = Modifier.weight(1f)) {
                                Text(if (avatarUri == null) "Add profile image" else "Change image")
                            }
                            Button(
                                onClick = {
                                    vm.updateProfile(name, phone, avatarUri)
                                    editing = false
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF071B1E), contentColor = CyberLime)
                            ) {
                                Text("Save profile")
                            }
                        }
                        Text("All updates are saved locally on this device.", color = MutedText)
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                ProfileStatCard("Rented", vm.vehicleHistory.count { it.action == VehicleAction.RENTED || it.action == VehicleAction.RETURNED }.toString(), Modifier.weight(1f))
                ProfileStatCard("Added", vm.vehicleHistory.count { it.action == VehicleAction.LISTED }.toString(), Modifier.weight(1f))
                ProfileStatCard("Payments", vm.paymentHistory.size.toString(), Modifier.weight(1f))
            }
        }

        item {
            SectionTitle("Payment history")
        }
        if (vm.paymentHistory.isEmpty()) {
            item { EmptyState("No payments yet", "Saved payments and rental charges will appear here.") }
        } else {
            items(vm.paymentHistory) { payment ->
                PaymentHistoryCard(payment)
            }
        }

        item {
            SectionTitle("Vehicle history")
        }
        if (vm.vehicleHistory.isEmpty()) {
            item { EmptyState("No vehicle history yet", "Add or rent a vehicle to see the timeline here.") }
        } else {
            items(vm.vehicleHistory) { history ->
                VehicleHistoryCard(history)
            }
        }
    }
}

@Composable
private fun ProfileAvatar(name: String, avatar: androidx.compose.ui.graphics.ImageBitmap?, onPickImage: () -> Unit) {
    Surface(
        modifier = Modifier.size(84.dp).clickable(onClick = onPickImage),
        shape = CircleShape,
        color = Color(0xFF09221D),
        border = BorderStroke(2.dp, NeonGreen.copy(alpha = 0.55f))
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            if (avatar != null) {
                Image(bitmap = avatar, contentDescription = "Profile image", modifier = Modifier.fillMaxSize())
            } else {
                Text(name.take(1).uppercase(Locale.getDefault()), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = CyberLime)
            }
        }
    }
}

@Composable
private fun ProfileStatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = PanelColor),
        border = BorderStroke(1.dp, Hairline),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(label, color = MutedText)
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
}

@Composable
private fun PaymentHistoryCard(payment: PaymentRecord) {
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = PanelColor),
        border = BorderStroke(1.dp, Hairline),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(payment.title, modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
                PaymentStatusChip(payment.status)
            }
            Text("Amount: ${formatMoney(payment.amount)}")
            Text(formatTimestamp(payment.timestamp), color = MutedText)
        }
    }
}

@Composable
private fun VehicleHistoryCard(history: VehicleHistoryItem) {
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = PanelColor),
        border = BorderStroke(1.dp, Hairline),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(history.title, modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
                HistoryBadge(history.action)
            }
            Text(history.details)
            Text(formatTimestamp(history.timestamp), color = MutedText)
        }
    }
}

@Composable
private fun HistoryBadge(action: VehicleAction) {
    val color = when (action) {
        VehicleAction.LISTED -> NeonGreen
        VehicleAction.RENTED -> SolarAmber
        VehicleAction.RETURNED -> ElectricBlue
    }
    Surface(shape = RoundedCornerShape(16.dp), color = color.copy(alpha = 0.14f), border = BorderStroke(1.dp, color.copy(alpha = 0.36f))) {
        Text(action.name.lowercase().replaceFirstChar { it.uppercase() }, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), color = color, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun PaymentStatusChip(status: PaymentStatus) {
    val color = when (status) {
        PaymentStatus.PENDING -> SolarAmber
        PaymentStatus.COMPLETED -> NeonGreen
        PaymentStatus.FAILED -> SignalRed
        PaymentStatus.REFUNDED -> ElectricBlue
    }
    Surface(shape = RoundedCornerShape(16.dp), color = color.copy(alpha = 0.14f), border = BorderStroke(1.dp, color.copy(alpha = 0.36f))) {
        Text(status.name.lowercase().replaceFirstChar { it.uppercase() }, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), color = color, fontWeight = FontWeight.Bold)
    }
}

private fun formatMoney(amount: Double): String = "₹${amount.roundToInt()}"

private fun formatTimestamp(timestamp: Long): String {
    val formatter = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    return formatter.format(Date(timestamp))
}

private fun loadAvatarBitmap(context: android.content.Context, avatarUri: String?): androidx.compose.ui.graphics.ImageBitmap? {
    if (avatarUri.isNullOrBlank()) return null
    return runCatching {
        context.contentResolver.openInputStream(Uri.parse(avatarUri))?.use { stream ->
            BitmapFactory.decodeStream(stream)?.asImageBitmap()
        }
    }.getOrNull()
}

private fun loadImageBitmap(context: android.content.Context, imageUri: String?): androidx.compose.ui.graphics.ImageBitmap? = loadAvatarBitmap(context, imageUri)

@Composable
private fun EmptyState(title: String, subtitle: String) {
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = PanelColor),
        border = BorderStroke(1.dp, Hairline),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(subtitle, color = MutedText)
        }
    }
}

@Composable
fun NammaYantraTheme(content: @Composable () -> Unit) {
    val colorScheme = androidx.compose.material3.lightColorScheme(
        primary = Color(0xFF008C72),
        onPrimary = Color.White,
        secondary = SolarAmber,
        onSecondary = SpaceBlack,
        tertiary = ElectricBlue,
        background = Color(0xFFEAFBF4),
        surface = PanelColor,
        onSurface = InkText,
        error = SignalRed
    )
    MaterialTheme(colorScheme = colorScheme, content = content)
}
