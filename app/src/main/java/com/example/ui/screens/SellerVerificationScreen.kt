package com.example.ui.screens

import android.Manifest
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.MobileMoneyCarrier
import com.example.model.SellerApplication
import com.example.model.SellerVerificationStatus
import com.example.ui.components.AirtelMoneyIcon
import com.example.ui.components.MtnMomoIcon
import com.example.ui.theme.DangerRed
import com.example.ui.theme.LowestPriceBg
import com.example.ui.theme.LowestPriceGreen
import com.example.ui.theme.UgashopBorder
import com.example.ui.theme.UgashopCreamBg
import com.example.ui.theme.UgashopInk
import com.example.ui.theme.UgashopMuted
import com.example.ui.theme.UgashopOrange
import com.example.ui.theme.UgashopOrangeDark
import com.example.ui.theme.UgashopPeach
import com.example.ui.theme.UgashopPeachSoft
import com.example.ui.theme.UgashopSurface
import com.example.ui.theme.UgashopSurfaceVariant
import com.example.util.CameraCaptureHelper
import com.example.util.DeviceLocationHelper
import com.example.util.IdScanResult
import com.example.util.LocationLookupResult
import com.example.util.NationalIdScanner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class VerificationCameraTarget {
    SHOP_FRONT,
    ID_FRONT,
    ID_BACK,
    SELFIE,
}

private val ugandaDistricts = listOf(
    "Kampala",
    "Wakiso",
    "Mukono",
    "Jinja",
    "Mbarara",
    "Gulu",
    "Mbale",
    "Arua",
    "Entebbe",
    "Lira",
    "Masaka",
)

private val districtCoordinates = mapOf(
    "Kampala" to "0.3133° N, 32.5815° E",
    "Wakiso" to "0.4044° N, 32.4594° E",
    "Mukono" to "0.3533° N, 32.7553° E",
    "Jinja" to "0.4244° N, 33.2041° E",
    "Mbarara" to "0.6072° S, 30.6545° E",
    "Gulu" to "2.7724° N, 32.2881° E",
    "Mbale" to "1.0821° N, 34.1750° E",
    "Arua" to "3.0201° N, 30.9111° E",
    "Entebbe" to "0.0512° N, 32.4637° E",
    "Lira" to "2.2499° N, 32.8998° E",
    "Masaka" to "0.3338° S, 31.7341° E",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SellerVerificationScreen(
    existingApplication: SellerApplication?,
    defaultShopName: String,
    defaultFullName: String,
    onBackExit: () -> Unit,
    onSubmitForReview: (SellerApplication) -> Unit,
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var currentStep by remember { mutableIntStateOf(1) }
    var stepError by remember { mutableStateOf<String?>(null) }

    // Step 1: Shop Location
    var shopName by remember { mutableStateOf(existingApplication?.shopName ?: defaultShopName) }
    var district by remember { mutableStateOf(existingApplication?.district ?: "Kampala") }
    var districtExpanded by remember { mutableStateOf(false) }
    var town by remember { mutableStateOf(existingApplication?.town ?: "") }
    var streetAddress by remember { mutableStateOf(existingApplication?.streetAddress ?: "") }
    var gpsPinned by remember { mutableStateOf(existingApplication?.gpsPinLabel?.isNotBlank() == true) }
    var gpsPinLabel by remember {
        mutableStateOf(existingApplication?.gpsPinLabel?.takeIf { it.isNotBlank() } ?: "0.3133° N, 32.5815° E")
    }
    var isPinningGps by remember { mutableStateOf(false) }
    var gpsErrorMsg by remember { mutableStateOf<String?>(null) }
    var shopFrontPhotoUri by remember { mutableStateOf(existingApplication?.shopFrontPhotoUri) }

    fun fetchAndPinShopLocation() {
        if (isPinningGps) return
        isPinningGps = true
        gpsErrorMsg = null
        coroutineScope.launch {
            val result = DeviceLocationHelper.fetchCurrentLocation(context)
            isPinningGps = false
            when (result) {
                is LocationLookupResult.Success -> {
                    gpsPinned = true
                    gpsPinLabel = result.coordinatesLabel
                    if (town.isBlank()) town = result.areaName
                    if (streetAddress.isBlank() && !result.street.isNullOrBlank()) {
                        streetAddress = result.street
                    }
                    ugandaDistricts.firstOrNull {
                        result.district.contains(it, ignoreCase = true) ||
                            result.city.contains(it, ignoreCase = true)
                    }?.let { district = it }
                }
                LocationLookupResult.PermissionMissing -> {
                    gpsErrorMsg = "Location permission is required to pin your live GPS shop location."
                }
                LocationLookupResult.LocationServicesDisabled -> {
                    gpsErrorMsg = "Device Location (GPS) is turned off. Turn it on in Settings."
                }
                is LocationLookupResult.Unavailable -> {
                    gpsErrorMsg = result.reason
                }
            }
        }
    }

    val gpsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
            DeviceLocationHelper.hasLocationPermission(context)
        if (granted) {
            fetchAndPinShopLocation()
        } else {
            gpsErrorMsg = "Location permission refused. Tap Settings to enable location access."
        }
    }

    fun requestOrPinShopLocation() {
        if (DeviceLocationHelper.hasLocationPermission(context)) {
            fetchAndPinShopLocation()
        } else {
            gpsPermissionLauncher.launch(DeviceLocationHelper.REQUIRED_PERMISSIONS)
        }
    }

    // Step 2: National ID + OCR Scanner
    var idFrontUri by remember { mutableStateOf(existingApplication?.idFrontPhotoUri) }
    var idBackUri by remember { mutableStateOf(existingApplication?.idBackPhotoUri) }
    var idFrontScan by remember { mutableStateOf<IdScanResult?>(null) }
    var idBackScan by remember { mutableStateOf<IdScanResult?>(null) }
    var isScanningId by remember { mutableStateOf(false) }
    var fullName by remember { mutableStateOf(existingApplication?.nationalIdFullName ?: defaultFullName) }
    var nin by remember { mutableStateOf(existingApplication?.nin ?: "") }
    var dateOfBirth by remember { mutableStateOf(existingApplication?.dateOfBirth ?: "") }

    // Step 3: Phone Verification (Mobile Money + OTP auto-advance)
    var carrier by remember { mutableStateOf(existingApplication?.carrier ?: MobileMoneyCarrier.MTN) }
    var phoneNumber by remember { mutableStateOf(existingApplication?.phoneNumber ?: "772345678") }
    var mobileMoneyName by remember { mutableStateOf(existingApplication?.mobileMoneyName ?: "") }
    var otpSent by remember { mutableStateOf(false) }
    val otpDigits = remember { mutableStateListOf("", "", "", "") }
    val otpFocusRequesters = remember { List(4) { FocusRequester() } }

    // Step 4: Selfie
    var selfieUri by remember { mutableStateOf(existingApplication?.selfiePhotoUri) }

    fun handleScannedId(isFront: Boolean, persistedUri: String) {
        coroutineScope.launch {
            isScanningId = true
            stepError = null
            val scanResult = NationalIdScanner.scanIdDocument(context, persistedUri)
            isScanningId = false
            if (isFront) {
                idFrontUri = persistedUri
                idFrontScan = scanResult
            } else {
                idBackUri = persistedUri
                idBackScan = scanResult
            }
            if (nin.isBlank() && !scanResult.extractedNin.isNullOrBlank()) {
                nin = scanResult.extractedNin
            }
            if (dateOfBirth.isBlank() && !scanResult.extractedDob.isNullOrBlank()) {
                dateOfBirth = scanResult.extractedDob
            }
            if (fullName.isBlank() && !scanResult.extractedName.isNullOrBlank()) {
                fullName = scanResult.extractedName
            }
            if (!scanResult.looksReadable) {
                stepError = scanResult.scanStatusMessage
            }
        }
    }

    // Unified Camera Capture + Permission handling
    var pendingCameraTarget by remember { mutableStateOf<VerificationCameraTarget?>(null) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val cameraCaptureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
    ) { success ->
        val uri = pendingCameraUri
        val target = pendingCameraTarget
        pendingCameraUri = null
        pendingCameraTarget = null
        if (success && uri != null && target != null) {
            coroutineScope.launch {
                val savedUri = withContext(Dispatchers.IO) {
                    CameraCaptureHelper.persistImageUri(context, uri, target.name.lowercase())
                }
                when (target) {
                    VerificationCameraTarget.SHOP_FRONT -> shopFrontPhotoUri = savedUri
                    VerificationCameraTarget.ID_FRONT -> handleScannedId(isFront = true, persistedUri = savedUri)
                    VerificationCameraTarget.ID_BACK -> handleScannedId(isFront = false, persistedUri = savedUri)
                    VerificationCameraTarget.SELFIE -> selfieUri = savedUri
                }
            }
        }
    }

    fun startCameraFor(target: VerificationCameraTarget) {
        val outputUri = CameraCaptureHelper.createCameraOutputUri(context, target.name.lowercase())
        if (outputUri == null) {
            stepError = "Could not open camera storage. Try uploading a photo instead."
            return
        }
        pendingCameraTarget = target
        pendingCameraUri = outputUri
        cameraCaptureLauncher.launch(outputUri)
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        val target = pendingCameraTarget
        if (granted && target != null) {
            startCameraFor(target)
        } else {
            pendingCameraTarget = null
            stepError = "Camera permission is required to scan documents or take a selfie. You can also upload a photo."
        }
    }

    fun requestCameraFor(target: VerificationCameraTarget) {
        stepError = null
        if (CameraCaptureHelper.hasCameraPermission(context)) {
            startCameraFor(target)
        } else {
            pendingCameraTarget = target
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // Zero-permission Photo Pickers
    val shopPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                shopFrontPhotoUri = withContext(Dispatchers.IO) {
                    CameraCaptureHelper.persistImageUri(context, uri, "shop_front")
                }
            }
        }
    }

    val idFrontPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                val saved = withContext(Dispatchers.IO) {
                    CameraCaptureHelper.persistImageUri(context, uri, "id_front")
                }
                handleScannedId(isFront = true, persistedUri = saved)
            }
        }
    }

    val idBackPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                val saved = withContext(Dispatchers.IO) {
                    CameraCaptureHelper.persistImageUri(context, uri, "id_back")
                }
                handleScannedId(isFront = false, persistedUri = saved)
            }
        }
    }

    val selfiePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                selfieUri = withContext(Dispatchers.IO) {
                    CameraCaptureHelper.persistImageUri(context, uri, "seller_selfie")
                }
            }
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = UgashopOrange,
        unfocusedBorderColor = UgashopBorder,
        focusedContainerColor = UgashopSurface,
        unfocusedContainerColor = UgashopSurface,
        focusedLabelColor = UgashopOrange,
        cursorColor = UgashopOrange,
    )

    val namesMatch = remember(fullName, mobileMoneyName) {
        val idNorm = fullName.trim().replace(Regex("\\s+"), " ")
        val momoNorm = mobileMoneyName.trim().replace(Regex("\\s+"), " ")
        idNorm.isNotEmpty() && momoNorm.isNotEmpty() && idNorm.equals(momoNorm, ignoreCase = true)
    }
    val nameMismatchError = mobileMoneyName.isNotBlank() && !namesMatch

    val carrierPrefixError = remember(carrier, phoneNumber) {
        if (phoneNumber.filter { it.isDigit() }.length >= 2) {
            NationalIdScanner.validateMobileMoneyCarrier(carrier, phoneNumber)
        } else {
            null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(UgashopCreamBg)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(
                onClick = {
                    if (currentStep > 1) {
                        stepError = null
                        currentStep -= 1
                    } else {
                        onBackExit()
                    }
                },
                modifier = Modifier.testTag("verification_top_back"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = UgashopInk,
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                UgashopVectorBagLogo(modifier = Modifier.size(26.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Ugashop",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = UgashopInk,
                )
            }

            TextButton(onClick = onBackExit) {
                Text(
                    text = "Save & exit",
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                    color = UgashopOrange,
                )
            }
        }

        // Title + Step Badge + Progress Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Become a Seller",
                    style = MaterialTheme.typography.headlineMedium,
                    color = UgashopInk,
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = UgashopPeach,
                    modifier = Modifier.testTag("verification_step_badge"),
                ) {
                    Text(
                        text = "Step $currentStep/4",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = UgashopOrangeDark,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    )
                }
            }

            Text(
                text = "Instant seller verification builds trust with buyers across Uganda.",
                style = MaterialTheme.typography.bodySmall,
                color = UgashopMuted,
            )

            val stepLabels = listOf("Location", "National ID", "Phone", "Selfie")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                stepLabels.forEachIndexed { idx, label ->
                    val stepNum = idx + 1
                    val isActiveOrDone = stepNum <= currentStep
                    val isCurrent = stepNum == currentStep
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(50))
                                .background(if (isActiveOrDone) UgashopOrange else UgashopBorder),
                        )
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(
                            text = if (isCurrent) "• $label" else label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = if (isCurrent) UgashopOrangeDark else UgashopMuted,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            when (currentStep) {
                // STEP 1: SHOP LOCATION
                1 -> {
                    item {
                        StepSectionCard(
                            stepNumber = 1,
                            title = "Shop Location",
                            subtitle = "Where is your physical shop or pickup point?",
                        ) {
                            OutlinedTextField(
                                value = shopName,
                                onValueChange = { shopName = it },
                                label = { Text("Shop name *") },
                                placeholder = { Text("e.g. TechHub UG") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = fieldColors,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("verify_shop_name"),
                            )

                            ExposedDropdownMenuBox(
                                expanded = districtExpanded,
                                onExpandedChange = { districtExpanded = !districtExpanded },
                            ) {
                                OutlinedTextField(
                                    value = district,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("District *") },
                                    leadingIcon = {
                                        Icon(Icons.Filled.LocationOn, contentDescription = null, tint = UgashopOrange)
                                    },
                                    trailingIcon = {
                                        Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null)
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = fieldColors,
                                    modifier = Modifier
                                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                        .fillMaxWidth()
                                        .testTag("verify_district_dropdown"),
                                )
                                ExposedDropdownMenu(
                                    expanded = districtExpanded,
                                    onDismissRequest = { districtExpanded = false },
                                ) {
                                    ugandaDistricts.forEach { d ->
                                        DropdownMenuItem(
                                            text = { Text(d) },
                                            onClick = {
                                                district = d
                                                gpsPinLabel = districtCoordinates[d] ?: "0.3133° N, 32.5815° E"
                                                districtExpanded = false
                                            },
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                OutlinedTextField(
                                    value = town,
                                    onValueChange = { town = it },
                                    label = { Text("Town / Area *") },
                                    placeholder = { Text("e.g. Kikuubo") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = fieldColors,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("verify_town"),
                                )
                                OutlinedTextField(
                                    value = streetAddress,
                                    onValueChange = { streetAddress = it },
                                    label = { Text("Street Address *") },
                                    placeholder = { Text("Nabugabo Rd") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = fieldColors,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("verify_street"),
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, if (gpsPinned) UgashopOrange else UgashopBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(146.dp)
                                    .clickable { requestOrPinShopLocation() },
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    Canvas(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color(0xFFF3EFE6)),
                                    ) {
                                        val w = size.width
                                        val h = size.height
                                        drawRect(
                                            color = Color(0xFFD9EED6),
                                            topLeft = Offset(w * 0.65f, 0f),
                                            size = androidx.compose.ui.geometry.Size(w * 0.35f, h * 0.55f),
                                        )
                                        drawLine(Color.White, Offset(0f, h * 0.32f), Offset(w, h * 0.58f), strokeWidth = 14f)
                                        drawLine(Color.White, Offset(w * 0.25f, 0f), Offset(w * 0.58f, h), strokeWidth = 14f)
                                        drawLine(
                                            Color(0xFFFBE2B4),
                                            Offset(0f, h * 0.72f),
                                            Offset(w, h * 0.20f),
                                            strokeWidth = 10f,
                                            pathEffect = PathEffect.cornerPathEffect(12f),
                                        )
                                        drawCircle(
                                            color = UgashopOrange.copy(alpha = if (gpsPinned) 0.28f else 0.14f),
                                            radius = if (gpsPinned) 54f else 36f,
                                            center = Offset(w * 0.5f, h * 0.48f),
                                        )
                                    }

                                    Icon(
                                        imageVector = Icons.Filled.LocationOn,
                                        contentDescription = null,
                                        tint = UgashopOrange,
                                        modifier = Modifier
                                            .align(Alignment.Center)
                                            .size(38.dp),
                                    )

                                    Surface(
                                        onClick = { requestOrPinShopLocation() },
                                        shape = RoundedCornerShape(10.dp),
                                        color = UgashopSurface,
                                        shadowElevation = 3.dp,
                                        border = BorderStroke(1.dp, UgashopOrange.copy(alpha = 0.4f)),
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(8.dp)
                                            .testTag("pin_shop_gps_button"),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            if (isPinningGps) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(14.dp),
                                                    strokeWidth = 2.dp,
                                                    color = UgashopOrange,
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = Icons.Filled.MyLocation,
                                                    contentDescription = null,
                                                    tint = UgashopOrange,
                                                    modifier = Modifier.size(15.dp),
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Text(
                                                text = when {
                                                    isPinningGps -> "Locating..."
                                                    gpsPinned -> "Pinned"
                                                    else -> "Pin my shop location"
                                                },
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = UgashopOrangeDark,
                                            )
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = UgashopSurface,
                                        shadowElevation = 2.dp,
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(8.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.LocationOn,
                                                contentDescription = null,
                                                tint = if (gpsPinned) LowestPriceGreen else UgashopOrange,
                                                modifier = Modifier.size(13.dp),
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (gpsPinned) "PIN: $gpsPinLabel" else "Tap GPS button to pin shop",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = UgashopInk,
                                            )
                                        }
                                    }
                                }
                            }

                            if (!gpsErrorMsg.isNullOrBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color(0xFFFEF2F2),
                                    border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.35f)),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = gpsErrorMsg ?: "",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = DangerRed,
                                            modifier = Modifier.weight(1f),
                                        )
                                        TextButton(
                                            onClick = {
                                                if (DeviceLocationHelper.hasLocationPermission(context) &&
                                                    !DeviceLocationHelper.isLocationEnabled(context)
                                                ) {
                                                    DeviceLocationHelper.openLocationSettings(context)
                                                } else {
                                                    DeviceLocationHelper.openAppSettings(context)
                                                }
                                            },
                                        ) {
                                            Text(
                                                text = "Settings",
                                                color = UgashopOrange,
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }
                                    }
                                }
                            }

                            UploadBoxCard(
                                title = "Shop Front Photo *",
                                subtitle = if (shopFrontPhotoUri != null) {
                                    "Shop front photo captured"
                                } else {
                                    "Take or upload a clear photo of your shop entrance"
                                },
                                photoUri = shopFrontPhotoUri,
                                icon = Icons.Filled.Storefront,
                                onCameraClick = { requestCameraFor(VerificationCameraTarget.SHOP_FRONT) },
                                onUploadClick = {
                                    shopPhotoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                cameraTestTag = "shop_front_camera_button",
                                uploadTestTag = "upload_shop_front_button",
                            )
                        }
                    }
                }

                // STEP 2: NATIONAL ID + SCANNER
                2 -> {
                    item {
                        StepSectionCard(
                            stepNumber = 2,
                            title = "National ID Scanner & Verification",
                            subtitle = "Scan with camera or upload clear Front & Back photos of your Ugandan National ID. Entered details are cross-checked with the ID.",
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                IdScanTile(
                                    label = "ID Front *",
                                    photoUri = idFrontUri,
                                    scanResult = idFrontScan,
                                    onScanCameraClick = { requestCameraFor(VerificationCameraTarget.ID_FRONT) },
                                    onUploadClick = {
                                        idFrontPicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    modifier = Modifier.weight(1f),
                                    cameraTestTag = "scan_id_front_camera",
                                    uploadTestTag = "upload_id_front_button",
                                )
                                IdScanTile(
                                    label = "ID Back *",
                                    photoUri = idBackUri,
                                    scanResult = idBackScan,
                                    onScanCameraClick = { requestCameraFor(VerificationCameraTarget.ID_BACK) },
                                    onUploadClick = {
                                        idBackPicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    modifier = Modifier.weight(1f),
                                    cameraTestTag = "scan_id_back_camera",
                                    uploadTestTag = "upload_id_back_button",
                                )
                            }

                            if (isScanningId) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = UgashopPeachSoft,
                                    border = BorderStroke(1.dp, UgashopOrange.copy(alpha = 0.4f)),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = UgashopOrange,
                                        )
                                        Text(
                                            text = "Scanning National ID text & verifying readability...",
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = UgashopOrangeDark,
                                        )
                                    }
                                }
                            } else if (idFrontScan != null || idBackScan != null) {
                                val frontStatus = idFrontScan?.scanStatusMessage
                                val backStatus = idBackScan?.scanStatusMessage
                                val readable = (idFrontScan?.looksReadable ?: true) && (idBackScan?.looksReadable ?: true)
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (readable) LowestPriceBg else Color(0xFFFEE2E2),
                                    border = BorderStroke(1.dp, if (readable) LowestPriceGreen.copy(alpha = 0.5f) else DangerRed),
                                    modifier = Modifier.testTag("id_scanner_status_card"),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(
                                            imageVector = if (readable) Icons.Filled.DocumentScanner else Icons.Filled.ErrorOutline,
                                            contentDescription = null,
                                            tint = if (readable) LowestPriceGreen else DangerRed,
                                            modifier = Modifier.size(19.dp),
                                        )
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            if (!frontStatus.isNullOrBlank()) {
                                                Text(
                                                    text = "Front: $frontStatus",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = if (readable) UgashopInk else DangerRed,
                                                )
                                            }
                                            if (!backStatus.isNullOrBlank()) {
                                                Text(
                                                    text = "Back: $backStatus",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = if (readable) UgashopInk else DangerRed,
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = fullName,
                                onValueChange = { fullName = it },
                                label = { Text("Full Name (as printed on ID) *") },
                                placeholder = { Text("e.g. MUGISHA BRIAN") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                                shape = RoundedCornerShape(12.dp),
                                colors = fieldColors,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("verify_id_full_name"),
                            )

                            OutlinedTextField(
                                value = nin,
                                onValueChange = { if (it.length <= 14) nin = it.uppercase().filter { ch -> ch.isLetterOrDigit() } },
                                label = { Text("NIN (14 characters, CM/CF + birth year) *") },
                                placeholder = { Text("CM92015108452K") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                                shape = RoundedCornerShape(12.dp),
                                colors = fieldColors,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("verify_nin"),
                            )

                            OutlinedTextField(
                                value = dateOfBirth,
                                onValueChange = { dateOfBirth = it },
                                label = { Text("Date of Birth (DD/MM/YYYY) *") },
                                placeholder = { Text("14/05/1992") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = fieldColors,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("verify_dob"),
                            )
                        }
                    }
                }

                // STEP 3: PHONE VERIFICATION (MTN / AIRTEL + PREFIX + EXACT NAME MATCH + AUTO-ADVANCE OTP)
                3 -> {
                    item {
                        StepSectionCard(
                            stepNumber = 3,
                            title = "Phone & Mobile Money",
                            subtitle = "Payouts & buyer trust are linked to your Mobile Money number.",
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                val isMtn = carrier == MobileMoneyCarrier.MTN
                                Surface(
                                    onClick = { carrier = MobileMoneyCarrier.MTN },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isMtn) Color(0xFFFEF08A) else UgashopSurfaceVariant,
                                    border = BorderStroke(
                                        width = if (isMtn) 2.dp else 1.dp,
                                        color = if (isMtn) Color(0xFFEAB308) else UgashopBorder,
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp)
                                        .testTag("carrier_mtn"),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                    ) {
                                        MtnMomoIcon(modifier = Modifier.size(28.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "MTN MoMo",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = Color(0xFF111827),
                                            maxLines = 1,
                                        )
                                    }
                                }

                                val isAirtel = carrier == MobileMoneyCarrier.AIRTEL
                                Surface(
                                    onClick = { carrier = MobileMoneyCarrier.AIRTEL },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isAirtel) Color(0xFFFEE2E2) else UgashopSurfaceVariant,
                                    border = BorderStroke(
                                        width = if (isAirtel) 2.dp else 1.dp,
                                        color = if (isAirtel) Color(0xFFDC2626) else UgashopBorder,
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp)
                                        .testTag("carrier_airtel"),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                    ) {
                                        AirtelMoneyIcon(modifier = Modifier.size(28.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Airtel Money",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = Color(0xFFB91C1C),
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = phoneNumber,
                                onValueChange = { input -> phoneNumber = input.filter { it.isDigit() }.take(10) },
                                label = { Text("${carrier.label} Number *") },
                                prefix = {
                                    Text(
                                        text = "+256 ",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = UgashopInk,
                                    )
                                },
                                placeholder = {
                                    Text(if (carrier == MobileMoneyCarrier.MTN) "772 345 678" else "701 345 678")
                                },
                                isError = carrierPrefixError != null,
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                shape = RoundedCornerShape(12.dp),
                                colors = fieldColors,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("verify_momo_phone"),
                            )

                            if (carrierPrefixError != null) {
                                Text(
                                    text = carrierPrefixError,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DangerRed,
                                )
                            }

                            OutlinedTextField(
                                value = mobileMoneyName,
                                onValueChange = { mobileMoneyName = it },
                                label = { Text("Mobile Money Registered Name *") },
                                placeholder = { Text("Must match ${fullName.ifBlank { "National ID Name" }}") },
                                singleLine = true,
                                isError = nameMismatchError,
                                trailingIcon = {
                                    if (namesMatch) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = "Names match",
                                            tint = LowestPriceGreen,
                                        )
                                    } else if (nameMismatchError) {
                                        Icon(
                                            imageVector = Icons.Filled.ErrorOutline,
                                            contentDescription = "Names do not match",
                                            tint = DangerRed,
                                        )
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = fieldColors,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("verify_momo_name"),
                            )

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (nameMismatchError) Color(0xFFFEE2E2) else UgashopPeachSoft,
                                border = BorderStroke(
                                    1.dp,
                                    if (nameMismatchError) DangerRed else UgashopOrange.copy(alpha = 0.35f),
                                ),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = if (nameMismatchError) Icons.Filled.ErrorOutline else Icons.Filled.Shield,
                                        contentDescription = null,
                                        tint = if (nameMismatchError) DangerRed else UgashopOrange,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "Mobile Money name must match National ID name exactly.",
                                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp),
                                            color = if (nameMismatchError) DangerRed else UgashopInk,
                                        )
                                        if (nameMismatchError) {
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "ID Name: \"${fullName.trim()}\" — update Mobile Money name to match.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = DangerRed,
                                            )
                                        } else if (namesMatch) {
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "Names match! Ready for OTP verification.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = LowestPriceGreen,
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "4-Digit OTP Verification",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = UgashopInk,
                                )
                                Button(
                                    onClick = {
                                        otpSent = true
                                        stepError = null
                                        runCatching { otpFocusRequesters[0].requestFocus() }
                                    },
                                    shape = RoundedCornerShape(50),
                                    colors = ButtonDefaults.buttonColors(containerColor = UgashopOrange),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("send_otp_button"),
                                ) {
                                    Text(
                                        text = if (otpSent) "Resend OTP" else "Send OTP",
                                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp),
                                    )
                                }
                            }

                            if (otpSent) {
                                Text(
                                    text = "OTP sent to +256 $phoneNumber (Code: 4829) — cursor advances automatically",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                    color = LowestPriceGreen,
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                            ) {
                                for (i in 0 until 4) {
                                    OtpDigitBox(
                                        value = otpDigits[i],
                                        focusRequester = otpFocusRequesters[i],
                                        onValueChange = { rawInput ->
                                            val digitsOnly = rawInput.filter { it.isDigit() }
                                            when {
                                                rawInput.isEmpty() -> {
                                                    otpDigits[i] = ""
                                                }
                                                digitsOnly.length > 1 -> {
                                                    val startIdx = if (digitsOnly.length >= 4) 0 else i
                                                    digitsOnly.take(4 - startIdx).forEachIndexed { offset, ch ->
                                                        otpDigits[startIdx + offset] = ch.toString()
                                                    }
                                                    val nextFocus = (startIdx + digitsOnly.length).coerceAtMost(3)
                                                    runCatching { otpFocusRequesters[nextFocus].requestFocus() }
                                                }
                                                digitsOnly.length == 1 -> {
                                                    val digit = digitsOnly
                                                    if (otpDigits[i].isNotEmpty() && i < 3) {
                                                        // If user kept typing into a filled box, replace with new char and advance
                                                        val typedChar = digitsOnly
                                                        otpDigits[i] = typedChar
                                                    } else {
                                                        otpDigits[i] = digit
                                                    }
                                                    if (i < 3) {
                                                        runCatching { otpFocusRequesters[i + 1].requestFocus() }
                                                    }
                                                }
                                            }
                                        },
                                        onBackspaceWhenEmpty = {
                                            if (i > 0) {
                                                otpDigits[i - 1] = ""
                                                runCatching { otpFocusRequesters[i - 1].requestFocus() }
                                            }
                                        },
                                        modifier = Modifier.testTag("otp_box_$i"),
                                    )
                                }
                            }
                        }
                    }
                }

                // STEP 4: SELFIE & INSTANT VERIFICATION
                else -> {
                    item {
                        StepSectionCard(
                            stepNumber = 4,
                            title = "Seller Face Verification",
                            subtitle = "Take a selfie with your camera or upload a clear photo. Your face photo will appear on your verified Ugashop seller profile.",
                        ) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = if (selfieUri != null) LowestPriceBg else UgashopPeachSoft,
                                border = BorderStroke(
                                    1.5.dp,
                                    if (selfieUri != null) LowestPriceGreen else UgashopOrange.copy(alpha = 0.5f),
                                ),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(116.dp)
                                            .clip(CircleShape)
                                            .background(Color.White)
                                            .border(
                                                3.dp,
                                                if (selfieUri != null) LowestPriceGreen else UgashopOrange,
                                                CircleShape,
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (selfieUri != null) {
                                            AsyncImage(
                                                model = selfieUri,
                                                contentDescription = "Captured seller face",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .clip(CircleShape)
                                                    .testTag("verification_selfie_preview"),
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Filled.Face,
                                                contentDescription = "Selfie placeholder",
                                                tint = UgashopOrange,
                                                modifier = Modifier.size(56.dp),
                                            )
                                        }
                                    }

                                    Text(
                                        text = if (selfieUri != null) {
                                            "Seller photo ready! It will appear on your profile & shop."
                                        } else {
                                            "Take a selfie with your camera or upload a clear face photo"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = UgashopInk,
                                        textAlign = TextAlign.Center,
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Button(
                                            onClick = { requestCameraFor(VerificationCameraTarget.SELFIE) },
                                            shape = RoundedCornerShape(50),
                                            colors = ButtonDefaults.buttonColors(containerColor = UgashopOrange),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .testTag("take_selfie_camera_button"),
                                        ) {
                                            Icon(Icons.Filled.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Take Selfie", maxLines = 1)
                                        }

                                        OutlinedButton(
                                            onClick = {
                                                selfiePicker.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                )
                                            },
                                            shape = RoundedCornerShape(50),
                                            border = BorderStroke(1.2.dp, UgashopOrange),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .testTag("upload_selfie_button"),
                                        ) {
                                            Icon(Icons.Filled.Upload, contentDescription = null, tint = UgashopOrange, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Upload", color = UgashopOrange, maxLines = 1)
                                        }
                                    }
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = UgashopSurfaceVariant,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = "Verification Summary",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = UgashopInk,
                                    )
                                    SummaryLine("Shop", "$shopName ($town, $district)")
                                    SummaryLine("National ID", "${fullName.uppercase()} • $nin")
                                    SummaryLine("Mobile Money", "${carrier.label} • +256 $phoneNumber")
                                }
                            }
                        }
                    }
                }
            }

            if (stepError != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFFEE2E2),
                        border = BorderStroke(1.dp, DangerRed),
                        modifier = Modifier.testTag("verification_error_banner"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ErrorOutline,
                                contentDescription = null,
                                tint = DangerRed,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stepError!!,
                                style = MaterialTheme.typography.bodyMedium,
                                color = DangerRed,
                            )
                        }
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = {
                            when (currentStep) {
                                1 -> {
                                    when {
                                        shopName.isBlank() -> stepError = "Please enter your shop name."
                                        town.isBlank() -> stepError = "Please enter your town or trading centre."
                                        streetAddress.isBlank() -> stepError = "Please enter your street or building address."
                                        shopFrontPhotoUri == null -> stepError = "Please take or upload your shop front photo."
                                        else -> {
                                            stepError = null
                                            currentStep = 2
                                        }
                                    }
                                }
                                2 -> {
                                    val idCheck = NationalIdScanner.validateUgandanNationalId(
                                        fullName = fullName,
                                        nin = nin,
                                        dob = dateOfBirth,
                                        idFrontScan = idFrontScan,
                                        idBackScan = idBackScan,
                                        hasFrontImage = idFrontUri != null,
                                        hasBackImage = idBackUri != null,
                                    )
                                    if (!idCheck.isValid) {
                                        stepError = idCheck.errors.firstOrNull()
                                    } else {
                                        stepError = null
                                        currentStep = 3
                                    }
                                }
                                3 -> {
                                    val otpEntered = otpDigits.joinToString("")
                                    val carrierErr = NationalIdScanner.validateMobileMoneyCarrier(carrier, phoneNumber)
                                    when {
                                        carrierErr != null -> stepError = carrierErr
                                        mobileMoneyName.isBlank() -> stepError = "Please enter your registered Mobile Money name."
                                        !namesMatch -> stepError = "Mobile Money name must match National ID name exactly."
                                        otpEntered.length < 4 -> stepError = "Please tap Send OTP and enter the 4-digit OTP code."
                                        else -> {
                                            stepError = null
                                            currentStep = 4
                                        }
                                    }
                                }
                                4 -> {
                                    val carrierErr = NationalIdScanner.validateMobileMoneyCarrier(carrier, phoneNumber)
                                    val idCheck = NationalIdScanner.validateUgandanNationalId(
                                        fullName = fullName,
                                        nin = nin,
                                        dob = dateOfBirth,
                                        idFrontScan = idFrontScan,
                                        idBackScan = idBackScan,
                                        hasFrontImage = idFrontUri != null,
                                        hasBackImage = idBackUri != null,
                                    )
                                    when {
                                        selfieUri == null -> stepError = "Please take a selfie or upload your verification face photo."
                                        !idCheck.isValid -> stepError = idCheck.errors.firstOrNull()
                                        carrierErr != null -> stepError = carrierErr
                                        !namesMatch -> stepError = "Mobile Money name must match National ID name exactly."
                                        else -> {
                                            stepError = null
                                            onSubmitForReview(
                                                SellerApplication(
                                                    id = "app_user_current",
                                                    shopName = shopName.trim(),
                                                    district = district,
                                                    town = town.trim(),
                                                    streetAddress = streetAddress.trim(),
                                                    gpsPinLabel = gpsPinLabel,
                                                    shopFrontPhotoUri = shopFrontPhotoUri,
                                                    idFrontPhotoUri = idFrontUri,
                                                    idBackPhotoUri = idBackUri,
                                                    nationalIdFullName = fullName.trim().uppercase(),
                                                    nin = nin.trim().uppercase(),
                                                    dateOfBirth = dateOfBirth.trim(),
                                                    carrier = carrier,
                                                    phoneNumber = phoneNumber.trim(),
                                                    mobileMoneyName = mobileMoneyName.trim(),
                                                    selfiePhotoUri = selfieUri,
                                                    status = SellerVerificationStatus.APPROVED,
                                                    submittedAtLabel = "Verified",
                                                    isCurrentUser = true,
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        },
                        enabled = !(currentStep == 3 && nameMismatchError),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("verification_next_submit_button"),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = UgashopOrange,
                            disabledContainerColor = UgashopBorder,
                        ),
                    ) {
                        Text(
                            text = if (currentStep < 4) "Next" else "Verify & Activate Seller Account",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                        )
                        if (currentStep < 4) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }

                    if (currentStep > 1) {
                        TextButton(
                            onClick = {
                                stepError = null
                                currentStep -= 1
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("verification_back_button"),
                        ) {
                            Text(
                                text = "Back",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = UgashopOrange,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            tint = UgashopMuted,
                            modifier = Modifier.size(13.dp),
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Your ID information is scanned and verified securely on device.",
                            style = MaterialTheme.typography.bodySmall,
                            color = UgashopMuted,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SellerVerificationGateScreen(
    status: SellerVerificationStatus,
    onStartVerification: () -> Unit,
    onGoBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(UgashopCreamBg)
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(92.dp)
                .clip(CircleShape)
                .background(if (status == SellerVerificationStatus.REJECTED) Color(0xFFFEE2E2) else UgashopPeach),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (status == SellerVerificationStatus.REJECTED) Icons.Filled.ErrorOutline else Icons.Filled.VerifiedUser,
                contentDescription = null,
                tint = if (status == SellerVerificationStatus.REJECTED) DangerRed else UgashopOrange,
                modifier = Modifier.size(46.dp),
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = if (status == SellerVerificationStatus.REJECTED) {
                "Seller Verification Required"
            } else {
                "Verify to Start Selling"
            },
            style = MaterialTheme.typography.headlineMedium,
            color = UgashopInk,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Verify your Shop Location, National ID (scanned & matched), Mobile Money name, and Seller Selfie to activate selling immediately.",
            style = MaterialTheme.typography.bodyMedium,
            color = UgashopMuted,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(22.dp))
        Button(
            onClick = onStartVerification,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("gate_become_seller_button"),
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = UgashopOrange),
        ) {
            Text(
                text = "Become a Verified Seller",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        TextButton(onClick = onGoBack, modifier = Modifier.height(48.dp)) {
            Text("Back to Home", color = UgashopMuted)
        }
        Spacer(modifier = Modifier.height(64.dp))
    }
}

@Composable
private fun StepSectionCard(
    stepNumber: Int,
    title: String,
    subtitle: String,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = UgashopSurface,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, UgashopBorder),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(UgashopOrange),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stepNumber.toString(),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = UgashopInk,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = UgashopMuted,
                    )
                }
            }
            content()
        }
    }
}

@Composable
private fun UploadBoxCard(
    title: String,
    subtitle: String,
    photoUri: String?,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onCameraClick: () -> Unit,
    onUploadClick: () -> Unit,
    cameraTestTag: String,
    uploadTestTag: String,
) {
    val isUploaded = photoUri != null
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isUploaded) LowestPriceBg else UgashopPeachSoft,
        border = BorderStroke(
            1.dp,
            if (isUploaded) LowestPriceGreen else UgashopOrange.copy(alpha = 0.4f),
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White),
                    contentAlignment = Alignment.Center,
                ) {
                    if (photoUri != null) {
                        AsyncImage(
                            model = photoUri,
                            contentDescription = title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = UgashopOrange,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = UgashopInk,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isUploaded) LowestPriceGreen else UgashopMuted,
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onCameraClick,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = UgashopOrange),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag(cameraTestTag),
                ) {
                    Icon(Icons.Filled.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Camera", style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onUploadClick,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, UgashopOrange),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag(uploadTestTag),
                ) {
                    Icon(Icons.Filled.Upload, contentDescription = null, tint = UgashopOrange, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Upload", style = MaterialTheme.typography.labelLarge, color = UgashopOrange)
                }
            }
        }
    }
}

@Composable
private fun IdScanTile(
    label: String,
    photoUri: String?,
    scanResult: IdScanResult?,
    onScanCameraClick: () -> Unit,
    onUploadClick: () -> Unit,
    modifier: Modifier = Modifier,
    cameraTestTag: String,
    uploadTestTag: String,
) {
    val isUploaded = photoUri != null
    val readable = scanResult?.looksReadable ?: true
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = when {
            isUploaded && !readable -> Color(0xFFFEE2E2)
            isUploaded -> LowestPriceBg
            else -> UgashopPeachSoft
        },
        border = BorderStroke(
            1.dp,
            when {
                isUploaded && !readable -> DangerRed
                isUploaded -> LowestPriceGreen
                else -> UgashopOrange.copy(alpha = 0.45f)
            },
        ),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White),
                contentAlignment = Alignment.Center,
            ) {
                if (photoUri != null) {
                    AsyncImage(
                        model = photoUri,
                        contentDescription = label,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.Badge,
                        contentDescription = null,
                        tint = UgashopOrange,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp),
                color = UgashopInk,
            )
            Button(
                onClick = onScanCameraClick,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isUploaded && readable) LowestPriceGreen else UgashopOrange,
                ),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag(cameraTestTag),
            ) {
                Icon(Icons.Filled.DocumentScanner, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (isUploaded) "Re-scan" else "Scan ID",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    maxLines = 1,
                )
            }
            OutlinedButton(
                onClick = onUploadClick,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, UgashopOrange),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag(uploadTestTag),
            ) {
                Icon(Icons.Filled.Upload, contentDescription = null, tint = UgashopOrange, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Upload",
                    style = MaterialTheme.typography.labelMedium,
                    color = UgashopOrange,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun OtpDigitBox(
    value: String,
    focusRequester: FocusRequester,
    onValueChange: (String) -> Unit,
    onBackspaceWhenEmpty: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.size(54.dp),
        shape = RoundedCornerShape(14.dp),
        color = UgashopSurface,
        border = BorderStroke(1.5.dp, if (value.isNotEmpty()) UgashopOrange else UgashopBorder),
    ) {
        Box(contentAlignment = Alignment.Center) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                cursorBrush = SolidColor(UgashopOrange),
                textStyle = MaterialTheme.typography.headlineMedium.copy(
                    textAlign = TextAlign.Center,
                    color = UgashopInk,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
                    .onPreviewKeyEvent { event ->
                        if (event.type == KeyEventType.KeyDown &&
                            event.key == Key.Backspace &&
                            value.isEmpty()
                        ) {
                            onBackspaceWhenEmpty()
                            true
                        } else {
                            false
                        }
                    },
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.Center) {
                        if (value.isEmpty()) {
                            Text(
                                text = "•",
                                style = MaterialTheme.typography.headlineMedium,
                                color = UgashopBorder,
                            )
                        }
                        inner()
                    }
                },
            )
        }
    }
}

@Composable
private fun SummaryLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = UgashopMuted)
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp),
            color = UgashopInk,
        )
    }
}
