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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UgandaMockData
import com.example.model.UserProfile
import com.example.ui.components.ProductPhoto
import com.example.util.CameraCaptureHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.ui.theme.LowestPriceBg
import com.example.ui.theme.LowestPriceGreen
import com.example.ui.theme.UgashopBorder
import com.example.ui.theme.UgashopCreamBg
import com.example.ui.theme.UgashopInk
import com.example.ui.theme.UgashopMuted
import com.example.ui.theme.UgashopOrange
import com.example.ui.theme.UgashopPeach
import com.example.ui.theme.UgashopPeachSoft
import com.example.ui.theme.UgashopSurface
import com.example.ui.theme.UgashopSurfaceVariant

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostItemScreen(
    userProfile: UserProfile,
    onBack: () -> Unit,
    onSubmitItem: (
        name: String,
        category: String,
        priceUgx: Long,
        condition: String,
        description: String,
        shopName: String,
        whatsappNumber: String,
        locationArea: String,
        imageUrls: List<String>,
        freeDelivery: Boolean,
    ) -> Unit,
) {
    val areaOptions = remember { UgandaMockData.locations.drop(1).map { it.name } }
    val categoryOptions = remember { UgandaMockData.allCategories.map { it.title } }

    var itemName by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(categoryOptions.first()) }
    var categoryExpanded by remember { mutableStateOf(false) }
    var condition by remember { mutableStateOf("New") }
    var priceText by remember { mutableStateOf("") }
    var selectedLocation by remember(userProfile.selectedLocation) {
        mutableStateOf(
            if (areaOptions.contains(userProfile.selectedLocation)) userProfile.selectedLocation else "Kikuubo"
        )
    }
    var locationExpanded by remember { mutableStateOf(false) }
    var description by remember { mutableStateOf("") }
    var shopName by remember(userProfile.shopName) { mutableStateOf(userProfile.shopName) }
    var whatsappNumber by remember(userProfile.whatsappNumber) { mutableStateOf(userProfile.whatsappNumber) }
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var allowDelivery by remember { mutableStateOf(true) }
    val selectedPhotos = remember { mutableStateListOf<String>() }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(4),
    ) { uris ->
        coroutineScope.launch {
            uris.forEach { uri ->
                if (selectedPhotos.size < 4) {
                    val savedPath = withContext(Dispatchers.IO) {
                        CameraCaptureHelper.persistImageUri(context, uri, "product")
                    }
                    if (!selectedPhotos.contains(savedPath)) {
                        selectedPhotos.add(savedPath)
                    }
                }
            }
        }
    }

    val cameraCaptureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
    ) { success ->
        val uri = pendingCameraUri
        pendingCameraUri = null
        if (success && uri != null && selectedPhotos.size < 4) {
            coroutineScope.launch {
                val savedPath = withContext(Dispatchers.IO) {
                    CameraCaptureHelper.persistImageUri(context, uri, "product_cam")
                }
                if (!selectedPhotos.contains(savedPath)) {
                    selectedPhotos.add(savedPath)
                }
            }
        }
    }

    fun launchCameraCapture() {
        if (selectedPhotos.size >= 4) {
            errorMessage = "Maximum of 4 product photos reached."
            return
        }
        val outputUri = CameraCaptureHelper.createCameraOutputUri(context, "item")
        if (outputUri == null) {
            errorMessage = "Could not open camera storage. Try uploading from gallery."
            return
        }
        pendingCameraUri = outputUri
        cameraCaptureLauncher.launch(outputUri)
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            launchCameraCapture()
        } else {
            errorMessage = "Camera permission is required to take product photos, or tap Upload instead."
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(UgashopCreamBg)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("post_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = UgashopInk,
                )
            }
            Text(
                text = "Post Your Item, It's Free",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = UgashopInk,
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = UgashopPeach,
                modifier = Modifier.padding(end = 10.dp),
            ) {
                Text(
                    text = "Free",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = UgashopOrange,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }

        val filledFieldsCount = listOf(
            itemName.isNotBlank(),
            priceText.isNotBlank(),
            shopName.isNotBlank(),
            whatsappNumber.isNotBlank(),
        ).count { it }
        LinearProgressIndicator(
            progress = { (0.2f + filledFieldsCount * 0.2f).coerceAtMost(1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp),
            color = UgashopOrange,
            trackColor = UgashopPeach,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 116.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Photos Section
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Product Photos (Camera or Upload)",
                            style = MaterialTheme.typography.titleSmall,
                            color = UgashopInk,
                        )
                        Text(
                            text = "${selectedPhotos.size}/4",
                            style = MaterialTheme.typography.labelMedium,
                            color = UgashopMuted,
                        )
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        item {
                            Surface(
                                onClick = {
                                    if (CameraCaptureHelper.hasCameraPermission(context)) {
                                        launchCameraCapture()
                                    } else {
                                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = UgashopOrange,
                                modifier = Modifier
                                    .size(88.dp)
                                    .testTag("post_camera_photo_button"),
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize().padding(6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CameraAlt,
                                        contentDescription = "Take photo with camera",
                                        tint = Color.White,
                                        modifier = Modifier.size(26.dp),
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Camera",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White,
                                    )
                                }
                            }
                        }

                        item {
                            Surface(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = UgashopPeachSoft,
                                border = BorderStroke(1.5.dp, UgashopOrange.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .size(88.dp)
                                    .testTag("add_photos_button"),
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize().padding(6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AddPhotoAlternate,
                                        contentDescription = "Upload photos from device",
                                        tint = UgashopOrange,
                                        modifier = Modifier.size(26.dp),
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Upload",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = UgashopOrange,
                                    )
                                }
                            }
                        }

                        items(selectedPhotos) { photoUrl ->
                            Box(
                                modifier = Modifier
                                    .size(88.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(1.dp, UgashopBorder, RoundedCornerShape(14.dp)),
                            ) {
                                ProductPhoto(
                                    imageUrl = photoUrl,
                                    category = selectedCategory,
                                    contentDescription = "Selected item photo",
                                    modifier = Modifier.fillMaxSize(),
                                )
                                IconButton(
                                    onClick = { selectedPhotos.remove(photoUrl) },
                                    modifier = Modifier.align(Alignment.TopEnd),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(UgashopInk.copy(alpha = 0.75f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = "Remove photo",
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Item Name
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Item name *",
                        style = MaterialTheme.typography.titleSmall,
                        color = UgashopInk,
                    )
                    OutlinedTextField(
                        value = itemName,
                        onValueChange = { if (it.length <= 70) itemName = it },
                        placeholder = { Text("e.g. Samsung Galaxy A15 5G - 128GB") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("post_item_name_input"),
                    )
                    Text(
                        text = "${itemName.length}/70",
                        style = MaterialTheme.typography.bodySmall,
                        color = UgashopMuted,
                    )
                }
            }

            // Category + Condition row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(
                        modifier = Modifier.weight(1.25f),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "Category *",
                            style = MaterialTheme.typography.titleSmall,
                            color = UgashopInk,
                        )
                        ExposedDropdownMenuBox(
                            expanded = categoryExpanded,
                            onExpandedChange = { categoryExpanded = !categoryExpanded },
                        ) {
                            OutlinedTextField(
                                value = selectedCategory,
                                onValueChange = {},
                                readOnly = true,
                                singleLine = true,
                                trailingIcon = {
                                    Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null)
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = fieldColors,
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth()
                                    .testTag("post_category_dropdown"),
                            )
                            ExposedDropdownMenu(
                                expanded = categoryExpanded,
                                onDismissRequest = { categoryExpanded = false },
                            ) {
                                categoryOptions.forEach { cat ->
                                    DropdownMenuItem(
                                        text = { Text(cat) },
                                        onClick = {
                                            selectedCategory = cat
                                            categoryExpanded = false
                                        },
                                    )
                                }
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.weight(0.95f),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "Condition *",
                            style = MaterialTheme.typography.titleSmall,
                            color = UgashopInk,
                        )
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = UgashopSurfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                listOf("New", "Used").forEach { option ->
                                    val selected = condition == option
                                    Surface(
                                        onClick = { condition = option },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (selected) UgashopOrange else Color.Transparent,
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxSize()
                                            .testTag("condition_${option.lowercase()}"),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = option,
                                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                                color = if (selected) Color.White else UgashopMuted,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Price UGX
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Price (UGX) *",
                        style = MaterialTheme.typography.titleSmall,
                        color = UgashopInk,
                    )
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { input ->
                            priceText = input.filter { it.isDigit() }.take(10)
                        },
                        prefix = {
                            Text(
                                text = "UGX ",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = UgashopInk,
                            )
                        },
                        placeholder = { Text("520000") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("post_price_input"),
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = LowestPriceBg,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = LowestPriceGreen,
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Lowest priced items appear first in buyer searches",
                                style = MaterialTheme.typography.labelMedium,
                                color = LowestPriceGreen,
                            )
                        }
                    }
                }
            }

            // Location Dropdown + Mini Vector Map Card
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Location *",
                        style = MaterialTheme.typography.titleSmall,
                        color = UgashopInk,
                    )
                    ExposedDropdownMenuBox(
                        expanded = locationExpanded,
                        onExpandedChange = { locationExpanded = !locationExpanded },
                    ) {
                        OutlinedTextField(
                            value = selectedLocation,
                            onValueChange = {},
                            readOnly = true,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.LocationOn,
                                    contentDescription = null,
                                    tint = UgashopOrange,
                                )
                            },
                            trailingIcon = {
                                Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null)
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                                .testTag("post_location_dropdown"),
                        )
                        ExposedDropdownMenu(
                            expanded = locationExpanded,
                            onDismissRequest = { locationExpanded = false },
                        ) {
                            areaOptions.forEach { loc ->
                                DropdownMenuItem(
                                    text = { Text(loc) },
                                    onClick = {
                                        selectedLocation = loc
                                        locationExpanded = false
                                    },
                                )
                            }
                        }
                    }

                    // Clean Compose Canvas map preview for selected Ugandan market area
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, UgashopBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(104.dp),
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Canvas(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(0xFFF6F2EA)),
                            ) {
                                val w = size.width
                                val h = size.height
                                // Soft park tint
                                drawRect(
                                    color = Color(0xFFDCEFD8),
                                    topLeft = Offset(0f, 0f),
                                    size = androidx.compose.ui.geometry.Size(w * 0.28f, h * 0.55f),
                                )
                                // Major roads
                                val roadColor = Color.White
                                drawLine(roadColor, Offset(0f, h * 0.35f), Offset(w, h * 0.62f), strokeWidth = 14f)
                                drawLine(roadColor, Offset(w * 0.32f, 0f), Offset(w * 0.68f, h), strokeWidth = 12f)
                                drawLine(
                                    Color(0xFFFCE2B8),
                                    Offset(0f, h * 0.75f),
                                    Offset(w, h * 0.25f),
                                    strokeWidth = 10f,
                                    pathEffect = PathEffect.cornerPathEffect(12f),
                                )
                                // Radar halo around pin
                                drawCircle(
                                    color = UgashopOrange.copy(alpha = 0.2f),
                                    radius = 44f,
                                    center = Offset(w * 0.5f, h * 0.45f),
                                )
                            }
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = UgashopOrange,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .size(34.dp),
                            )
                            Surface(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(8.dp),
                                shape = RoundedCornerShape(8.dp),
                                color = UgashopSurface,
                                shadowElevation = 2.dp,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LocationOn,
                                        contentDescription = null,
                                        tint = UgashopOrange,
                                        modifier = Modifier.size(13.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "$selectedLocation Trading Centre",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = UgashopInk,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Description
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Description",
                        style = MaterialTheme.typography.titleSmall,
                        color = UgashopInk,
                    )
                    OutlinedTextField(
                        value = description,
                        onValueChange = { if (it.length <= 500) description = it },
                        placeholder = { Text("Describe condition, specs, warranty, or wholesale options...") },
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("post_description_input"),
                    )
                }
            }

            // Shop Name & WhatsApp Number
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Shop name *",
                            style = MaterialTheme.typography.titleSmall,
                            color = UgashopInk,
                        )
                        OutlinedTextField(
                            value = shopName,
                            onValueChange = { shopName = it },
                            placeholder = { Text("e.g. TechHub UG") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("post_shop_name_input"),
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "WhatsApp number *",
                            style = MaterialTheme.typography.titleSmall,
                            color = UgashopInk,
                        )
                        OutlinedTextField(
                            value = whatsappNumber,
                            onValueChange = { whatsappNumber = it },
                            placeholder = { Text("+256 772 410 885") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("post_whatsapp_input"),
                        )
                    }

                    // Allow delivery toggle
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = UgashopSurface,
                        border = BorderStroke(1.dp, UgashopBorder),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocalShipping,
                                    contentDescription = null,
                                    tint = UgashopOrange,
                                    modifier = Modifier.size(22.dp),
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Allow delivery",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = UgashopInk,
                                    )
                                    Text(
                                        text = "I can deliver around $selectedLocation",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = UgashopMuted,
                                    )
                                }
                            }
                            Switch(
                                checked = allowDelivery,
                                onCheckedChange = { allowDelivery = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = UgashopOrange,
                                ),
                            )
                        }
                    }
                }
            }

            if (errorMessage != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFFEE2E2),
                    ) {
                        Text(
                            text = errorMessage!!,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFB91C1C),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                        )
                    }
                }
            }

            // Big Orange Post Item button
            item {
                Button(
                    onClick = {
                        val parsedPrice = priceText.toLongOrNull() ?: 0L
                        when {
                            itemName.isBlank() -> errorMessage = "Please enter an item name."
                            parsedPrice <= 0L -> errorMessage = "Please enter a valid price in UGX."
                            shopName.isBlank() -> errorMessage = "Please enter your shop or seller name."
                            whatsappNumber.filter { it.isDigit() }.length < 9 ->
                                errorMessage = "Please enter a valid Ugandan WhatsApp number."
                            else -> {
                                errorMessage = null
                                onSubmitItem(
                                    itemName,
                                    selectedCategory,
                                    parsedPrice,
                                    condition,
                                    description.ifBlank {
                                        "$condition $itemName available at $shopName in $selectedLocation. Chat on WhatsApp for quick pickup or delivery."
                                    },
                                    shopName,
                                    whatsappNumber,
                                    selectedLocation,
                                    selectedPhotos.toList(),
                                    allowDelivery,
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("post_item_submit_button"),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = UgashopOrange),
                ) {
                    Text(
                        text = "Post Item",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                    )
                }
            }
        }
    }
}
