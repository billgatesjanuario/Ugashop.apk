package com.example.data

import com.example.model.CategoryInfo
import com.example.model.LocationArea
import com.example.model.NotificationAlert
import com.example.model.Product
import com.example.model.SpecItem
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

object UgandaMockData {

    val allCategories: List<CategoryInfo> = listOf(
        CategoryInfo("Phones & Tablets", "Phones & Tablets", "Phones", "2,340 items"),
        CategoryInfo("Fashion", "Fashion", "Fashion", "3,120 items"),
        CategoryInfo("Shoes", "Shoes", "Shoes", "1,640 items"),
        CategoryInfo("Electronics", "Electronics", "Electronics", "1,876 items"),
        CategoryInfo("TVs", "TVs", "TVs", "620 items"),
        CategoryInfo("Home & Furniture", "Home & Furniture", "Home", "1,540 items"),
        CategoryInfo("Beauty", "Beauty", "Beauty", "980 items"),
        CategoryInfo("Cars & Bikes", "Cars & Bikes", "Cars", "720 items"),
        CategoryInfo("Food & Groceries", "Food & Groceries", "Food", "2,050 items"),
        CategoryInfo("Building Materials", "Building Materials", "Building", "760 items"),
        CategoryInfo("Farming", "Farming", "Farming", "890 items"),
        CategoryInfo("Services", "Services", "Services", "430 items"),
    )

    val homeQuickCategories: List<CategoryInfo> = listOf(
        allCategories[0], // Phones
        allCategories[1], // Fashion
        allCategories[3], // Electronics
        allCategories[5], // Home
        allCategories[6], // Beauty
        allCategories[7], // Cars
        allCategories[8], // Food
    )

    val locations: List<LocationArea> = listOf(
        LocationArea("Kampala, Uganda", "All areas & markets", "Kampala", isAllAreas = true, latitude = 0.3136, longitude = 32.5811),
        LocationArea("Rubirizi", "Rubirizi Town & Trading Centre", "Rubirizi", latitude = -0.2644, longitude = 30.1072),
        LocationArea("Kikuubo", "Downtown wholesale & retail", "Kampala", latitude = 0.3133, longitude = 32.5815),
        LocationArea("Owino", "St. Balikuddembe Market", "Kampala", latitude = 0.3088, longitude = 32.5738),
        LocationArea("Namirembe", "Namirembe Road plazas", "Kampala", latitude = 0.3121, longitude = 32.5612),
        LocationArea("Kawempe", "Kawempe Market area", "Kampala", latitude = 0.3792, longitude = 32.5574),
        LocationArea("Wandegeya", "Wandegeya & Makerere", "Kampala", latitude = 0.3326, longitude = 32.5705),
        LocationArea("Ntinda", "Ntinda Trading Centre", "Kampala", latitude = 0.3516, longitude = 32.6130),
        LocationArea("Najjera", "Najjera Kira Road", "Kampala", latitude = 0.3910, longitude = 32.6250),
        LocationArea("Kira", "Kira Trading Centre", "Wakiso", latitude = 0.3960, longitude = 32.6410),
        LocationArea("Kansanga/Ggaba", "Ggaba Road & Kansanga", "Kampala", latitude = 0.2810, longitude = 32.6070),
        LocationArea("Entebbe Road", "Zana, Kajjansi & Seguku", "Wakiso", latitude = 0.2360, longitude = 32.5480),
        LocationArea("Entebbe", "Entebbe Town & Victoria Mall", "Entebbe", latitude = 0.0512, longitude = 32.4637),
        LocationArea("Wakiso", "Wakiso Town & Nansana", "Wakiso", latitude = 0.3980, longitude = 32.4780),
        LocationArea("Nansana", "Nansana Hoima Road", "Wakiso", latitude = 0.3639, longitude = 32.5286),
        LocationArea("Bweyogerere", "Bweyogerere & Kirinya", "Wakiso", latitude = 0.3536, longitude = 32.6626),
        LocationArea("Kireka", "Kireka Jinja Road", "Wakiso", latitude = 0.3474, longitude = 32.6486),
        LocationArea("Kololo", "Kololo & Acacia Avenue", "Kampala", latitude = 0.3304, longitude = 32.5936),
        LocationArea("Nakasero", "Nakasero Market & City Centre", "Kampala", latitude = 0.3168, longitude = 32.5825),
        LocationArea("Bugolobi", "Bugolobi & Village Mall", "Kampala", latitude = 0.3160, longitude = 32.6186),
        LocationArea("Makindye", "Makindye & Salaama Road", "Kampala", latitude = 0.2827, longitude = 32.5897),
        LocationArea("Rubaga", "Rubaga & Nateete", "Kampala", latitude = 0.3017, longitude = 32.5515),
        LocationArea("Munyonyo", "Munyonyo & Buziga", "Kampala", latitude = 0.2435, longitude = 32.6203),
        LocationArea("Luzira", "Luzira & Port Bell", "Kampala", latitude = 0.2994, longitude = 32.6431),
        LocationArea("Kamwokya", "Kamwokya & Kisementi", "Kampala", latitude = 0.3396, longitude = 32.5880),
        LocationArea("Bukoto", "Bukoto & Kabira", "Kampala", latitude = 0.3504, longitude = 32.5973),
        LocationArea("Kisaasi", "Kisaasi & Bahai Road", "Kampala", latitude = 0.3662, longitude = 32.6001),
        LocationArea("Kyanja", "Kyanja Ring Road", "Kampala", latitude = 0.3881, longitude = 32.5994),
        LocationArea("Mukono", "Mukono Town Centre", "Mukono", latitude = 0.3533, longitude = 32.7553),
        LocationArea("Lugazi", "Lugazi Town & Market", "Buikwe", latitude = 0.3753, longitude = 32.9317),
        LocationArea("Jinja", "Main Street & Amber Court", "Jinja", latitude = 0.4244, longitude = 33.2041),
        LocationArea("Iganga", "Iganga Main Street", "Iganga", latitude = 0.6092, longitude = 33.4686),
        LocationArea("Mbale", "Republic Street & Clock Tower", "Mbale", latitude = 1.0821, longitude = 34.1750),
        LocationArea("Tororo", "Tororo Town Centre", "Tororo", latitude = 0.6928, longitude = 34.1811),
        LocationArea("Busia", "Busia Border Market", "Busia", latitude = 0.4608, longitude = 34.0922),
        LocationArea("Soroti", "Soroti Main Market", "Soroti", latitude = 1.7146, longitude = 33.6111),
        LocationArea("Mbarara", "High Street & Makhan Singh", "Mbarara", latitude = -0.6072, longitude = 30.6545),
        LocationArea("Bushenyi", "Bushenyi Town", "Bushenyi", latitude = -0.5439, longitude = 30.1939),
        LocationArea("Ishaka", "Ishaka Trading Centre", "Bushenyi", latitude = -0.5447, longitude = 30.1381),
        LocationArea("Kasese", "Kasese Town & Market", "Kasese", latitude = 0.1833, longitude = 30.0833),
        LocationArea("Fort Portal", "Fort Portal City Centre", "Kabarole", latitude = 0.6710, longitude = 30.2748),
        LocationArea("Kabale", "Kabale Main Street", "Kabale", latitude = -1.2486, longitude = 29.9899),
        LocationArea("Rukungiri", "Rukungiri Town Centre", "Rukungiri", latitude = -0.7833, longitude = 29.9333),
        LocationArea("Ntungamo", "Ntungamo Town", "Ntungamo", latitude = -0.8794, longitude = 30.2642),
        LocationArea("Masaka", "Masaka Town & Nyendo", "Masaka", latitude = -0.3338, longitude = 31.7341),
        LocationArea("Mityana", "Mityana Town", "Mityana", latitude = 0.4175, longitude = 32.0228),
        LocationArea("Mubende", "Mubende Town", "Mubende", latitude = 0.5585, longitude = 31.3949),
        LocationArea("Hoima", "Hoima City Centre", "Hoima", latitude = 1.4331, longitude = 31.3524),
        LocationArea("Masindi", "Masindi Town & Market", "Masindi", latitude = 1.6744, longitude = 31.7150),
        LocationArea("Luweero", "Luweero Town", "Luweero", latitude = 0.8492, longitude = 32.4731),
        LocationArea("Gulu", "Gulu Main Market", "Gulu", latitude = 2.7724, longitude = 32.2881),
        LocationArea("Lira", "Lira Main Market & Oyam Rd", "Lira", latitude = 2.2499, longitude = 32.8998),
        LocationArea("Arua", "Arua Hill & Market", "Arua", latitude = 3.0201, longitude = 30.9111),
    )

    fun searchLocations(query: String): List<LocationArea> {
        val trimmed = query.trim().lowercase()
        val areaList = locations.drop(1)
        if (trimmed.isEmpty()) return areaList
        val startsWith = areaList.filter {
            it.name.lowercase().startsWith(trimmed) || it.city.lowercase().startsWith(trimmed)
        }
        val contains = areaList.filter {
            it !in startsWith && (
                it.name.lowercase().contains(trimmed) ||
                    it.subtitle.lowercase().contains(trimmed) ||
                    it.city.lowercase().contains(trimmed)
                )
        }
        return startsWith + contains
    }

    fun coordinatesForArea(areaOrCity: String): Pair<Double, Double> {
        val trimmed = areaOrCity.trim()
        val exact = locations.firstOrNull {
            it.name.equals(trimmed, ignoreCase = true) ||
                it.city.equals(trimmed, ignoreCase = true)
        } ?: locations.firstOrNull {
            it.name.contains(trimmed, ignoreCase = true) ||
                trimmed.contains(it.name, ignoreCase = true)
        }
        return if (exact != null) exact.latitude to exact.longitude else 0.3136 to 32.5811
    }

    fun distanceKm(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLng / 2) * sin(dLng / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return (earthRadiusKm * c).coerceAtLeast(0.2)
    }

    val notifications: List<NotificationAlert> = listOf(
        NotificationAlert(
            id = "n1",
            title = "Price Drop in Kikuubo!",
            message = "Samsung Galaxy A15 5G dropped to UGX 520,000 at TechHub UG.",
            timeAgo = "15m ago",
            isUnread = true,
            targetQuery = "Samsung Galaxy A15",
        ),
        NotificationAlert(
            id = "n2",
            title = "Lowest Price Alert: Shoes",
            message = "Nike Air Force 1 White now UGX 95,000 in Owino Market.",
            timeAgo = "2h ago",
            isUnread = true,
            targetQuery = "Air Force",
        ),
        NotificationAlert(
            id = "n3",
            title = "Free Delivery in Kampala",
            message = "Verified shops in Kikuubo & Namirembe offer free same-day boda delivery over UGX 100,000.",
            timeAgo = "1d ago",
            isUnread = false,
            targetQuery = null,
        ),
    )

    private const val NOW = 1767052800000L // Fixed reference base timestamp

    val initialProducts: List<Product> = listOf(
        // 1. Samsung Galaxy A15 - 3 price tiers (520k, 545k, 580k)
        Product(
            id = "p_samsung_kikuubo",
            name = "Samsung Galaxy A15 5G (128GB)",
            compareKey = "samsung-galaxy-a15",
            category = "Phones & Tablets",
            priceUgx = 520_000,
            oldPriceUgx = 610_000,
            condition = "New",
            description = "Brand new sealed Samsung Galaxy A15 5G with 128GB storage and 6GB RAM. 6.5\" Super AMOLED 90Hz display, 50MP triple camera, 5000mAh fast-charging battery. 1-year warranty included.",
            specifications = listOf(
                SpecItem("Display", "6.5\" Super AMOLED, 90Hz"),
                SpecItem("Storage / RAM", "128GB / 6GB RAM"),
                SpecItem("Camera", "50MP + 5MP + 2MP"),
                SpecItem("Battery", "5000mAh (25W Fast Charge)"),
                SpecItem("SIM", "Dual SIM, 5G Ready"),
                SpecItem("Warranty", "1 Year - TechHub UG"),
            ),
            shopName = "TechHub UG",
            isVerifiedShop = true,
            shopSalesCount = 1420,
            locationArea = "Kikuubo",
            city = "Kampala",
            distanceKm = 0.8,
            rating = 4.9,
            whatsappNumber = "256772410885",
            imageUrls = listOf(
                "https://images.unsplash.com/photo-1610945415295-d9bbf067e59c?auto=format&fit=crop&w=800&q=80",
                "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?auto=format&fit=crop&w=800&q=80",
            ),
            freeDelivery = true,
            createdAtMillis = NOW - 3_600_000L * 6,
        ),
        Product(
            id = "p_samsung_ntinda",
            name = "Samsung Galaxy A15 5G (128GB)",
            compareKey = "samsung-galaxy-a15",
            category = "Phones & Tablets",
            priceUgx = 545_000,
            oldPriceUgx = 600_000,
            condition = "New",
            description = "Original Samsung Galaxy A15 5G sealed in box with free tempered glass & silicone cover. Same-day delivery across Ntinda, Naguru, and Bukoto.",
            specifications = listOf(
                SpecItem("Display", "6.5\" Super AMOLED, 90Hz"),
                SpecItem("Storage / RAM", "128GB / 6GB RAM"),
                SpecItem("Camera", "50MP Triple Camera"),
                SpecItem("Battery", "5000mAh"),
            ),
            shopName = "Nile Mobile Store",
            isVerifiedShop = true,
            shopSalesCount = 680,
            locationArea = "Ntinda",
            city = "Kampala",
            distanceKm = 5.4,
            rating = 4.7,
            whatsappNumber = "256752198340",
            imageUrls = listOf(
                "https://images.unsplash.com/photo-1598327105666-5b89351aff97?auto=format&fit=crop&w=800&q=80",
                "https://images.unsplash.com/photo-1610945415295-d9bbf067e59c?auto=format&fit=crop&w=800&q=80",
            ),
            freeDelivery = true,
            createdAtMillis = NOW - 3_600_000L * 18,
        ),
        Product(
            id = "p_samsung_kawempe",
            name = "Samsung Galaxy A15 5G (128GB)",
            compareKey = "samsung-galaxy-a15",
            category = "Phones & Tablets",
            priceUgx = 580_000,
            oldPriceUgx = 630_000,
            condition = "New",
            description = "Brand new Galaxy A15 128GB available at Kawempe Trading Centre. Includes original charging cable and 6 months shop warranty.",
            specifications = listOf(
                SpecItem("Display", "6.5\" AMOLED"),
                SpecItem("Storage / RAM", "128GB / 6GB"),
                SpecItem("Battery", "5000mAh"),
            ),
            shopName = "Kawempe Phone Hub",
            isVerifiedShop = false,
            shopSalesCount = 210,
            locationArea = "Kawempe",
            city = "Kampala",
            distanceKm = 4.2,
            rating = 4.5,
            whatsappNumber = "256782334109",
            imageUrls = listOf(
                "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?auto=format&fit=crop&w=800&q=80",
            ),
            freeDelivery = false,
            createdAtMillis = NOW - 3_600_000L * 36,
        ),

        // 2. Oraimo FreePods Pro - 2 price tiers
        Product(
            id = "p_oraimo_namirembe",
            name = "Oraimo FreePods Pro ANC Earbuds",
            compareKey = "oraimo-freepods-pro",
            category = "Electronics",
            priceUgx = 85_000,
            oldPriceUgx = 120_000,
            condition = "New",
            description = "Authentic Oraimo FreePods Pro with Active Noise Cancellation, 35-hour playtime, HavyBass tuning, and fast USB-C charging. Sealed box.",
            specifications = listOf(
                SpecItem("ANC", "Active Noise Cancellation"),
                SpecItem("Battery", "35 Hours Total Playtime"),
                SpecItem("Bluetooth", "v5.3 Low Latency"),
                SpecItem("Waterproof", "IPX5 Sweat Resistant"),
            ),
            shopName = "AudioZone UG",
            isVerifiedShop = true,
            shopSalesCount = 930,
            locationArea = "Namirembe",
            city = "Kampala",
            distanceKm = 1.4,
            rating = 4.8,
            whatsappNumber = "256701884221",
            imageUrls = listOf(
                "https://images.unsplash.com/photo-1590658268037-6bf12165a8df?auto=format&fit=crop&w=800&q=80",
                "https://images.unsplash.com/photo-1606220588913-b3aacb4d2f46?auto=format&fit=crop&w=800&q=80",
            ),
            freeDelivery = true,
            createdAtMillis = NOW - 3_600_000L * 4,
        ),
        Product(
            id = "p_oraimo_wandegeya",
            name = "Oraimo FreePods Pro ANC Earbuds",
            compareKey = "oraimo-freepods-pro",
            category = "Electronics",
            priceUgx = 98_000,
            oldPriceUgx = 125_000,
            condition = "New",
            description = "Original Oraimo FreePods Pro available near Makerere Wandegeya. Comes with protective silicone case.",
            specifications = listOf(
                SpecItem("Battery", "35 Hours"),
                SpecItem("Charging", "USB-C Fast Charge"),
            ),
            shopName = "Makerere Tech Spot",
            isVerifiedShop = true,
            shopSalesCount = 415,
            locationArea = "Wandegeya",
            city = "Kampala",
            distanceKm = 2.6,
            rating = 4.6,
            whatsappNumber = "256774902112",
            imageUrls = listOf(
                "https://images.unsplash.com/photo-1606220588913-b3aacb4d2f46?auto=format&fit=crop&w=800&q=80",
            ),
            freeDelivery = false,
            createdAtMillis = NOW - 3_600_000L * 28,
        ),

        // 3. Nike Air Force 1 - 2 price tiers
        Product(
            id = "p_af1_owino",
            name = "Nike Air Force 1 Low White",
            compareKey = "nike-af1-white",
            category = "Shoes",
            priceUgx = 95_000,
            oldPriceUgx = 140_000,
            condition = "New",
            description = "Clean crisp white Air Force 1 sneakers in sizes 38–45. Heavy durable sole, stitched leather upper. Wholesale & single pair prices available in Owino.",
            specifications = listOf(
                SpecItem("Sizes", "EU 38 – 45"),
                SpecItem("Upper", "Stitched Synthetic Leather"),
                SpecItem("Color", "Triple White"),
            ),
            shopName = "Kampala Kicks",
            isVerifiedShop = true,
            shopSalesCount = 1150,
            locationArea = "Owino",
            city = "Kampala",
            distanceKm = 1.1,
            rating = 4.8,
            whatsappNumber = "256789112450",
            imageUrls = listOf(
                "https://images.unsplash.com/photo-1549298916-b41d501d3772?auto=format&fit=crop&w=800&q=80",
                "https://images.unsplash.com/photo-1595950653106-6c9ebd614d3a?auto=format&fit=crop&w=800&q=80",
            ),
            freeDelivery = true,
            createdAtMillis = NOW - 3_600_000L * 8,
        ),
        Product(
            id = "p_af1_najjera",
            name = "Nike Air Force 1 Low White",
            compareKey = "nike-af1-white",
            category = "Shoes",
            priceUgx = 125_000,
            oldPriceUgx = 155_000,
            condition = "New",
            description = "Fresh boxed Air Force 1 Triple White delivered to your doorstep in Najjera, Kiwatule, and Kira.",
            specifications = listOf(
                SpecItem("Sizes", "EU 39 – 44"),
                SpecItem("Boxed", "Original Box Included"),
            ),
            shopName = "Urban Soles Najjera",
            isVerifiedShop = false,
            shopSalesCount = 190,
            locationArea = "Najjera",
            city = "Kampala",
            distanceKm = 8.9,
            rating = 4.5,
            whatsappNumber = "256706554321",
            imageUrls = listOf(
                "https://images.unsplash.com/photo-1595950653106-6c9ebd614d3a?auto=format&fit=crop&w=800&q=80",
            ),
            freeDelivery = true,
            createdAtMillis = NOW - 3_600_000L * 40,
        ),

        // 4. Hisense 43" Smart TV - 2 price tiers
        Product(
            id = "p_tv_kikuubo",
            name = "Hisense 43\" Smart Full HD LED TV",
            compareKey = "hisense-43-tv",
            category = "TVs",
            priceUgx = 790_000,
            oldPriceUgx = 920_000,
            condition = "New",
            description = "Hisense 43-inch VIDAA Smart TV with YouTube, Netflix, built-in Wi-Fi, 2 HDMI ports, and free wall bracket included. 2-year official warranty.",
            specifications = listOf(
                SpecItem("Screen Size", "43 Inches FHD (1080p)"),
                SpecItem("Smart OS", "VIDAA U6 + YouTube & Netflix"),
                SpecItem("Ports", "2x HDMI, 2x USB, Optical"),
                SpecItem("Extras", "Free Wall Bracket"),
            ),
            shopName = "Crane Electronics",
            isVerifiedShop = true,
            shopSalesCount = 870,
            locationArea = "Kikuubo",
            city = "Kampala",
            distanceKm = 0.7,
            rating = 4.9,
            whatsappNumber = "256772900441",
            imageUrls = listOf(
                "https://images.unsplash.com/photo-1593359677879-a4bb92f829d1?auto=format&fit=crop&w=800&q=80",
            ),
            freeDelivery = true,
            createdAtMillis = NOW - 3_600_000L * 10,
        ),
        Product(
            id = "p_tv_entebbe",
            name = "Hisense 43\" Smart Full HD LED TV",
            compareKey = "hisense-43-tv",
            category = "TVs",
            priceUgx = 845_000,
            oldPriceUgx = 950_000,
            condition = "New",
            description = "Genuine Hisense 43\" Smart TV with DSTV/Free-to-Air decoder built in. Pick up along Entebbe Road or order fast van delivery.",
            specifications = listOf(
                SpecItem("Screen Size", "43 Inches"),
                SpecItem("Tuner", "DVB-T2/S2 Built-in"),
            ),
            shopName = "Victoria Appliances",
            isVerifiedShop = true,
            shopSalesCount = 520,
            locationArea = "Entebbe Road",
            city = "Wakiso",
            distanceKm = 9.5,
            rating = 4.7,
            whatsappNumber = "256755443322",
            imageUrls = listOf(
                "https://images.unsplash.com/photo-1593784991095-a205069470b6?auto=format&fit=crop&w=800&q=80",
            ),
            freeDelivery = true,
            createdAtMillis = NOW - 3_600_000L * 48,
        ),

        // 5. Mama's Choice Rice 5kg
        Product(
            id = "p_rice_kawempe",
            name = "Mama's Choice Super Rice 5kg",
            compareKey = "mamas-rice-5kg",
            category = "Food & Groceries",
            priceUgx = 18_500,
            oldPriceUgx = 23_000,
            condition = "New",
            description = "Clean aromatic long-grain Ugandan Super Rice 5kg pack. Stone-free, freshly milled, and great for family meals or wholesale shops.",
            specifications = listOf(
                SpecItem("Weight", "5 Kilograms"),
                SpecItem("Origin", "Eastern Uganda"),
                SpecItem("Grade", "Grade A Long Grain"),
            ),
            shopName = "FreshMart UG",
            isVerifiedShop = true,
            shopSalesCount = 2100,
            locationArea = "Kawempe",
            city = "Kampala",
            distanceKm = 3.9,
            rating = 4.8,
            whatsappNumber = "256776223344",
            imageUrls = listOf(
                "https://images.unsplash.com/photo-1586201375761-83865001e31c?auto=format&fit=crop&w=800&q=80",
            ),
            freeDelivery = false,
            createdAtMillis = NOW - 3_600_000L * 5,
        ),

        // 6. Ladies Leather Handbag
        Product(
            id = "p_handbag_jinja",
            name = "Ladies Tan Leather Handbag",
            compareKey = "ladies-tan-handbag",
            category = "Fashion",
            priceUgx = 60_000,
            oldPriceUgx = 85_000,
            condition = "New",
            description = "Elegant tan leather tote handbag with detachable shoulder strap, inner laptop sleeve, and zippered pockets. Ideal for office and travel.",
            specifications = listOf(
                SpecItem("Material", "Premium PU Leather"),
                SpecItem("Dimensions", "34cm x 26cm x 14cm"),
                SpecItem("Strap", "Detachable Crossbody"),
            ),
            shopName = "Fashion Point Jinja",
            isVerifiedShop = true,
            shopSalesCount = 640,
            locationArea = "Jinja",
            city = "Jinja",
            distanceKm = 79.0,
            rating = 4.8,
            whatsappNumber = "256779441100",
            imageUrls = listOf(
                "https://images.unsplash.com/photo-1584917865442-de89df76afd3?auto=format&fit=crop&w=800&q=80",
            ),
            freeDelivery = true,
            createdAtMillis = NOW - 3_600_000L * 14,
        ),

        // 7. Tecno Spark 20 Pro
        Product(
            id = "p_tecno_namirembe",
            name = "Tecno Spark 20 Pro (256GB)",
            compareKey = "tecno-spark-20-pro",
            category = "Phones & Tablets",
            priceUgx = 465_000,
            oldPriceUgx = 530_000,
            condition = "New",
            description = "108MP ultra-sensing main camera, 256GB storage + 8GB RAM, 120Hz punch-hole display, 33W super charge. Official Carlcare warranty.",
            specifications = listOf(
                SpecItem("Camera", "108MP Ultra Clear"),
                SpecItem("Memory", "256GB + 8GB RAM"),
                SpecItem("Refresh Rate", "120Hz FHD+"),
            ),
            shopName = "PhoneWorld UG",
            isVerifiedShop = true,
            shopSalesCount = 980,
            locationArea = "Namirembe",
            city = "Kampala",
            distanceKm = 1.3,
            rating = 4.7,
            whatsappNumber = "256758009911",
            imageUrls = listOf(
                "https://images.unsplash.com/photo-1592899677977-9c10ca588bbd?auto=format&fit=crop&w=800&q=80",
            ),
            freeDelivery = true,
            createdAtMillis = NOW - 3_600_000L * 7,
        ),

        // 8. Infinix Hot 40i
        Product(
            id = "p_infinix_wandegeya",
            name = "Infinix Hot 40i 128GB",
            compareKey = "infinix-hot-40i",
            category = "Phones & Tablets",
            priceUgx = 385_000,
            oldPriceUgx = 440_000,
            condition = "New",
            description = "Affordable smooth 90Hz smartphone with 50MP AI camera, 32MP selfie, and 5000mAh all-day battery.",
            specifications = listOf(
                SpecItem("Storage", "128GB / 4GB+4GB RAM"),
                SpecItem("Battery", "5000mAh USB-C"),
            ),
            shopName = "GadgetZone UG",
            isVerifiedShop = true,
            shopSalesCount = 540,
            locationArea = "Wandegeya",
            city = "Kampala",
            distanceKm = 2.4,
            rating = 4.6,
            whatsappNumber = "256771234567",
            imageUrls = listOf(
                "https://images.unsplash.com/photo-1574944985070-8f3ebc6b79d2?auto=format&fit=crop&w=800&q=80",
            ),
            freeDelivery = true,
            createdAtMillis = NOW - 3_600_000L * 16,
        ),

        // 9. HP EliteBook Laptop
        Product(
            id = "p_hp_wandegeya",
            name = "HP EliteBook 840 G6 Core i5",
            compareKey = "hp-elitebook-840",
            category = "Electronics",
            priceUgx = 1_150_000,
            oldPriceUgx = 1_380_000,
            condition = "Used",
            description = "UK Used Grade-A slim aluminum business laptop. Intel Core i5 8th Gen, 16GB RAM, 512GB NVMe SSD, backlit keyboard, 6-hour battery.",
            specifications = listOf(
                SpecItem("Processor", "Intel Core i5 8th Gen"),
                SpecItem("RAM / SSD", "16GB RAM / 512GB SSD"),
                SpecItem("Screen", "14\" Anti-Glare FHD"),
                SpecItem("Condition", "UK Used Clean"),
            ),
            shopName = "Campus Laptops",
            isVerifiedShop = true,
            shopSalesCount = 460,
            locationArea = "Wandegeya",
            city = "Kampala",
            distanceKm = 2.5,
            rating = 4.9,
            whatsappNumber = "256783990022",
            imageUrls = listOf(
                "https://images.unsplash.com/photo-1496181133206-80ce9b88a853?auto=format&fit=crop&w=800&q=80",
            ),
            freeDelivery = true,
            createdAtMillis = NOW - 3_600_000L * 12,
        ),

        // 10. Kitenge Dress (Fashion)
        Product(
            id = "p_kitenge_owino",
            name = "Kitenge Ankara Floral Maxi Dress",
            compareKey = "kitenge-maxi-dress",
            category = "Fashion",
            priceUgx = 55_000,
            oldPriceUgx = 75_000,
            condition = "New",
            description = "Tailored 100% cotton wax-print Kitenge dress with side pockets. Vibrant colors that never fade. Custom sizing available.",
            specifications = listOf(
                SpecItem("Fabric", "100% Cotton Wax Print"),
                SpecItem("Sizes", "S, M, L, XL, XXL"),
            ),
            shopName = "Mama Sarah Fabrics",
            isVerifiedShop = true,
            shopSalesCount = 780,
            locationArea = "Owino",
            city = "Kampala",
            distanceKm = 1.0,
            rating = 4.9,
            whatsappNumber = "256775612300",
            imageUrls = listOf(
                "https://images.unsplash.com/photo-1572804013309-59a88b7e92f1?auto=format&fit=crop&w=800&q=80",
            ),
            freeDelivery = false,
            createdAtMillis = NOW - 3_600_000L * 20,
        ),

        // 11. 4-Seater Mahogany Sofa (Home & Furniture)
        Product(
            id = "p_sofa_kansanga",
            name = "4-Seater Mahogany Sofa Set",
            compareKey = "mahogany-sofa-set",
            category = "Home & Furniture",
            priceUgx = 1_450_000,
            oldPriceUgx = 1_800_000,
            condition = "New",
            description = "Handcrafted seasoned Ugandan mahogany frame with high-density orthopedic foam and washable velvet fabric.",
            specifications = listOf(
                SpecItem("Frame", "Solid Seasoned Mahogany"),
                SpecItem("Fabric", "Stain-Resistant Velvet"),
                SpecItem("Pieces", "3-Seater + 1-Seater + Ottoman"),
            ),
            shopName = "Kampala Woodcraft",
            isVerifiedShop = true,
            shopSalesCount = 310,
            locationArea = "Kansanga/Ggaba",
            city = "Kampala",
            distanceKm = 5.8,
            rating = 4.8,
            whatsappNumber = "256777812345",
            imageUrls = listOf(
                "https://images.unsplash.com/photo-1555041469-a586c61ea9bc?auto=format&fit=crop&w=800&q=80",
            ),
            freeDelivery = true,
            createdAtMillis = NOW - 3_600_000L * 30,
        ),

        // 12. Beauty Skincare Set
        Product(
            id = "p_beauty_kikuubo",
            name = "Nivea Radiant Glow Body Bundle",
            compareKey = "nivea-glow-bundle",
            category = "Beauty",
            priceUgx = 38_000,
            oldPriceUgx = 48_000,
            condition = "New",
            description = "Original Nivea Radiant & Beauty 400ml lotion + roll-on deodorant combo. 100% genuine wholesale beauty stock from Kikuubo.",
            specifications = listOf(
                SpecItem("Volume", "400ml Lotion + 50ml Roll-on"),
                SpecItem("Skin Type", "Melanin-Rich / All Skin Types"),
            ),
            shopName = "Glow Cosmetics UG",
            isVerifiedShop = true,
            shopSalesCount = 1320,
            locationArea = "Kikuubo",
            city = "Kampala",
            distanceKm = 0.6,
            rating = 4.9,
            whatsappNumber = "256702334455",
            imageUrls = listOf(
                "https://images.unsplash.com/photo-1556228720-195a672e8a03?auto=format&fit=crop&w=800&q=80",
            ),
            freeDelivery = false,
            createdAtMillis = NOW - 3_600_000L * 11,
        ),

        // 13. Bajaj Boxer Motorcycle (Cars & Bikes)
        Product(
            id = "p_bajaj_mukono",
            name = "Bajaj Boxer BM150 Motorcycle",
            compareKey = "bajaj-boxer-150",
            category = "Cars & Bikes",
            priceUgx = 4_850_000,
            oldPriceUgx = 5_200_000,
            condition = "New",
            description = "Brand new 2025 Bajaj Boxer 150cc with 5-speed gearbox, heavy-duty suspension, and URA registration support.",
            specifications = listOf(
                SpecItem("Engine", "144.8cc 4-Stroke"),
                SpecItem("Gearbox", "5-Speed Manual"),
                SpecItem("Fuel Tank", "11 Liters"),
            ),
            shopName = "Mukono Motors",
            isVerifiedShop = true,
            shopSalesCount = 145,
            locationArea = "Mukono",
            city = "Mukono",
            distanceKm = 21.5,
            rating = 4.8,
            whatsappNumber = "256774112233",
            imageUrls = listOf(
                "https://images.unsplash.com/photo-1558981403-c5f9899a28bc?auto=format&fit=crop&w=800&q=80",
            ),
            freeDelivery = false,
            createdAtMillis = NOW - 3_600_000L * 24,
        ),

        // 14. Toyota Premio (Cars & Bikes)
        Product(
            id = "p_premio_entebbe",
            name = "Toyota Premio 2012 (UBP Series)",
            compareKey = "toyota-premio-2012",
            category = "Cars & Bikes",
            priceUgx = 29_500_000,
            oldPriceUgx = 32_000_000,
            condition = "Used",
            description = "Very clean Toyota Premio 1.8L Valvematic, push-start, reverse camera, cold AC, clean interior. Inspection welcome along Entebbe Road.",
            specifications = listOf(
                SpecItem("Engine", "1800cc Petrol"),
                SpecItem("Mileage", "92,000 km"),
                SpecItem("Transmission", "Automatic"),
            ),
            shopName = "Pearl Auto Yard",
            isVerifiedShop = true,
            shopSalesCount = 89,
            locationArea = "Entebbe Road",
            city = "Wakiso",
            distanceKm = 11.2,
            rating = 4.7,
            whatsappNumber = "256772556677",
            imageUrls = listOf(
                "https://images.unsplash.com/photo-1549317661-bd32c8ce0db2?auto=format&fit=crop&w=800&q=80",
            ),
            freeDelivery = false,
            createdAtMillis = NOW - 3_600_000L * 50,
        ),

        // 15. Building Materials - Tororo Cement
        Product(
            id = "p_cement_wakiso",
            name = "Tororo Cement 50kg Bag (32.5R)",
            compareKey = "tororo-cement-50kg",
            category = "Building Materials",
            priceUgx = 28_500,
            oldPriceUgx = 31_000,
            condition = "New",
            description = "Fresh factory-sealed Tororo 32.5R general purpose cement for construction, plastering, and bricklaying. Bulk truck discounts available.",
            specifications = listOf(
                SpecItem("Weight", "50 kg"),
                SpecItem("Grade", "CEM II 32.5R"),
                SpecItem("Min Order", "1 Bag+"),
            ),
            shopName = "Builders Depot UG",
            isVerifiedShop = true,
            shopSalesCount = 3400,
            locationArea = "Wakiso",
            city = "Wakiso",
            distanceKm = 14.0,
            rating = 4.8,
            whatsappNumber = "256782778899",
            imageUrls = listOf(
                "https://images.unsplash.com/photo-1504307651254-35680f356dfd?auto=format&fit=crop&w=800&q=80",
            ),
            freeDelivery = false,
            createdAtMillis = NOW - 3_600_000L * 22,
        ),

        // 16. Solar Kit (Farming / Electronics)
        Product(
            id = "p_solar_mbarara",
            name = "200W Solar Panel & Water Pump Kit",
            compareKey = "solar-water-pump-200w",
            category = "Farming",
            priceUgx = 650_000,
            oldPriceUgx = 760_000,
            condition = "New",
            description = "Complete farm irrigation DC solar pump + 200W monocrystalline panel + 20m cable. Ideal for cattle watering & vegetable gardens.",
            specifications = listOf(
                SpecItem("Solar Panel", "200W Monocrystalline"),
                SpecItem("Max Head", "35 Meters"),
                SpecItem("Flow Rate", "2,400 Liters/hr"),
            ),
            shopName = "AgroSolar West",
            isVerifiedShop = true,
            shopSalesCount = 275,
            locationArea = "Mbarara",
            city = "Mbarara",
            distanceKm = 265.0,
            rating = 4.9,
            whatsappNumber = "256772301990",
            imageUrls = listOf(
                "https://images.unsplash.com/photo-1509391366360-2e959784a276?auto=format&fit=crop&w=800&q=80",
            ),
            freeDelivery = true,
            createdAtMillis = NOW - 3_600_000L * 32,
        ),

        // 17. Hybrid Maize Seeds (Farming)
        Product(
            id = "p_seeds_gulu",
            name = "Longe 10H Hybrid Maize Seeds 10kg",
            compareKey = "longe-10h-maize-10kg",
            category = "Farming",
            priceUgx = 48_000,
            oldPriceUgx = 55_000,
            condition = "New",
            description = "Certified high-yield drought-tolerant Longe 10H maize seed 10kg pack. Germination rate tested 96%+.",
            specifications = listOf(
                SpecItem("Weight", "10 kg"),
                SpecItem("Maturity", "115 – 120 Days"),
            ),
            shopName = "Northern Agro Supply",
            isVerifiedShop = true,
            shopSalesCount = 410,
            locationArea = "Gulu",
            city = "Gulu",
            distanceKm = 330.0,
            rating = 4.7,
            whatsappNumber = "256778120345",
            imageUrls = listOf(
                "https://images.unsplash.com/photo-1551754655-cd27e38d2076?auto=format&fit=crop&w=800&q=80",
            ),
            freeDelivery = false,
            createdAtMillis = NOW - 3_600_000L * 45,
        ),

        // 18. Services - Boda & Van Delivery
        Product(
            id = "p_service_kikuubo",
            name = "Same-Day Boda & Cargo Delivery",
            compareKey = "swiftug-delivery",
            category = "Services",
            priceUgx = 15_000,
            oldPriceUgx = 20_000,
            condition = "New",
            description = "Reliable insured parcel pickup from Kikuubo, Owino, or Namirembe to anywhere in Greater Kampala, Kira, Najjera, and Mukono.",
            specifications = listOf(
                SpecItem("Coverage", "Kampala, Wakiso, Mukono"),
                SpecItem("ETA", "45 – 90 Minutes"),
            ),
            shopName = "SwiftUg Logistics",
            isVerifiedShop = true,
            shopSalesCount = 1850,
            locationArea = "Kikuubo",
            city = "Kampala",
            distanceKm = 0.5,
            rating = 4.8,
            whatsappNumber = "256700918273",
            imageUrls = listOf(
                "https://images.unsplash.com/photo-1580674285054-bed31e145f59?auto=format&fit=crop&w=800&q=80",
            ),
            freeDelivery = false,
            createdAtMillis = NOW - 3_600_000L * 9,
        ),

        // 19. Mbale Arabica Coffee (Food & Groceries)
        Product(
            id = "p_coffee_mbale",
            name = "Mt. Elgon Arabica Ground Coffee 500g",
            compareKey = "elgon-arabica-500g",
            category = "Food & Groceries",
            priceUgx = 24_000,
            oldPriceUgx = 30_000,
            condition = "New",
            description = "Freshly medium-roasted AA Mt. Elgon Arabica coffee from Mbale. Rich chocolate & citrus notes. Available whole bean or ground.",
            specifications = listOf(
                SpecItem("Origin", "Mt. Elgon, Mbale"),
                SpecItem("Weight", "500 Grams"),
                SpecItem("Roast", "Medium Roast"),
            ),
            shopName = "Elgon Roasters",
            isVerifiedShop = true,
            shopSalesCount = 520,
            locationArea = "Mbale",
            city = "Mbale",
            distanceKm = 225.0,
            rating = 4.9,
            whatsappNumber = "256773665544",
            imageUrls = listOf(
                "https://images.unsplash.com/photo-1559056199-641a0ac8b55e?auto=format&fit=crop&w=800&q=80",
            ),
            freeDelivery = true,
            createdAtMillis = NOW - 3_600_000L * 26,
        ),

        // 20. Arua Shea Butter (Beauty)
        Product(
            id = "p_shea_arua",
            name = "Pure Unrefined Shea Butter 1kg",
            compareKey = "arua-shea-1kg",
            category = "Beauty",
            priceUgx = 22_000,
            oldPriceUgx = 28_000,
            condition = "New",
            description = "Cold-pressed organic West Nile Nilotica shea butter from Arua. Rich in vitamins A & E for glowing skin and soft hair.",
            specifications = listOf(
                SpecItem("Weight", "1 kg Sealed Tub"),
                SpecItem("Type", "Organic Nilotica"),
            ),
            shopName = "West Nile Naturals",
            isVerifiedShop = false,
            shopSalesCount = 310,
            locationArea = "Arua",
            city = "Arua",
            distanceKm = 420.0,
            rating = 4.8,
            whatsappNumber = "256779001122",
            imageUrls = listOf(
                "https://images.unsplash.com/photo-1608248597279-f99d160bfcbc?auto=format&fit=crop&w=800&q=80",
            ),
            freeDelivery = false,
            createdAtMillis = NOW - 3_600_000L * 38,
        ),

        // 21. Dining Table & Chairs in Kira (Home & Furniture)
        Product(
            id = "p_dining_kira",
            name = "4-Seater Pine Dining Table Set",
            compareKey = "pine-dining-set",
            category = "Home & Furniture",
            priceUgx = 580_000,
            oldPriceUgx = 690_000,
            condition = "New",
            description = "Modern compact 4-seater dining table with cushioned chairs, varnished in warm walnut finish. Great for apartments in Kira & Najjera.",
            specifications = listOf(
                SpecItem("Material", "Treated Pine + Cushion"),
                SpecItem("Seats", "4 People"),
            ),
            shopName = "Kira Home Studio",
            isVerifiedShop = true,
            shopSalesCount = 195,
            locationArea = "Kira",
            city = "Wakiso",
            distanceKm = 11.8,
            rating = 4.7,
            whatsappNumber = "256751123987",
            imageUrls = listOf(
                "https://images.unsplash.com/photo-1617806118233-18e1de247200?auto=format&fit=crop&w=800&q=80",
            ),
            freeDelivery = true,
            createdAtMillis = NOW - 3_600_000L * 19,
            latitude = 0.3960,
            longitude = 32.6410,
        ),

        // 22-25. Rubirizi items (matching Kampala compareKeys so traveling Rubirizi -> Kampala triggers nearby deals!)
        Product(
            id = "p_samsung_rubirizi",
            name = "Samsung Galaxy A15 5G (128GB)",
            compareKey = "samsung-galaxy-a15",
            category = "Phones & Tablets",
            priceUgx = 560_000,
            oldPriceUgx = 625_000,
            condition = "New",
            description = "Brand new Samsung Galaxy A15 5G stocked at Rubirizi Town Centre. Dual SIM, 128GB storage, 1-year warranty.",
            specifications = listOf(
                SpecItem("Display", "6.5\" Super AMOLED"),
                SpecItem("Storage / RAM", "128GB / 6GB RAM"),
            ),
            shopName = "Bunyaruguru Phones",
            isVerifiedShop = true,
            shopSalesCount = 240,
            locationArea = "Rubirizi",
            city = "Rubirizi",
            distanceKm = 0.6,
            rating = 4.8,
            whatsappNumber = "256772814500",
            imageUrls = listOf(
                "https://images.unsplash.com/photo-1610945415295-d9bbf067e59c?auto=format&fit=crop&w=800&q=80",
            ),
            freeDelivery = false,
            createdAtMillis = NOW - 3_600_000L * 3,
            latitude = -0.2644,
            longitude = 30.1072,
        ),
        Product(
            id = "p_af1_rubirizi",
            name = "Nike Air Force 1 Low White",
            compareKey = "nike-af1-white",
            category = "Shoes",
            priceUgx = 115_000,
            oldPriceUgx = 145_000,
            condition = "New",
            description = "Crisp white Air Force 1 sneakers in Rubirizi Main Street Fashion Arcade. Sizes 38–44.",
            specifications = listOf(
                SpecItem("Sizes", "EU 38 – 44"),
                SpecItem("Color", "Triple White"),
            ),
            shopName = "Katerera Styles",
            isVerifiedShop = true,
            shopSalesCount = 175,
            locationArea = "Rubirizi",
            city = "Rubirizi",
            distanceKm = 0.9,
            rating = 4.7,
            whatsappNumber = "256704312890",
            imageUrls = listOf(
                "https://images.unsplash.com/photo-1549298916-b41d501d3772?auto=format&fit=crop&w=800&q=80",
            ),
            freeDelivery = false,
            createdAtMillis = NOW - 3_600_000L * 7,
            latitude = -0.2638,
            longitude = 30.1066,
        ),
        Product(
            id = "p_oraimo_rubirizi",
            name = "Oraimo FreePods Pro ANC Earbuds",
            compareKey = "oraimo-freepods-pro",
            category = "Electronics",
            priceUgx = 96_000,
            oldPriceUgx = 125_000,
            condition = "New",
            description = "Original Oraimo FreePods Pro ANC available at Rubirizi Trading Centre.",
            specifications = listOf(
                SpecItem("Battery", "35 Hours"),
                SpecItem("ANC", "Active Noise Cancellation"),
            ),
            shopName = "Rubirizi Sound Hub",
            isVerifiedShop = false,
            shopSalesCount = 92,
            locationArea = "Rubirizi",
            city = "Rubirizi",
            distanceKm = 1.1,
            rating = 4.6,
            whatsappNumber = "256781992200",
            imageUrls = listOf(
                "https://images.unsplash.com/photo-1590658268037-6bf12165a8df?auto=format&fit=crop&w=800&q=80",
            ),
            freeDelivery = false,
            createdAtMillis = NOW - 3_600_000L * 15,
            latitude = -0.2651,
            longitude = 30.1080,
        ),
        Product(
            id = "p_tv_rubirizi",
            name = "Hisense 43\" Smart Full HD LED TV",
            compareKey = "hisense-43-tv",
            category = "TVs",
            priceUgx = 835_000,
            oldPriceUgx = 940_000,
            condition = "New",
            description = "Genuine Hisense 43-inch Smart TV stocked at Rubirizi Town. Official warranty.",
            specifications = listOf(
                SpecItem("Screen Size", "43 Inches FHD"),
                SpecItem("Smart OS", "VIDAA + YouTube"),
            ),
            shopName = "Western Appliances Rubirizi",
            isVerifiedShop = true,
            shopSalesCount = 130,
            locationArea = "Rubirizi",
            city = "Rubirizi",
            distanceKm = 0.7,
            rating = 4.8,
            whatsappNumber = "256775109822",
            imageUrls = listOf(
                "https://images.unsplash.com/photo-1593359677879-a4bb92f829d1?auto=format&fit=crop&w=800&q=80",
            ),
            freeDelivery = false,
            createdAtMillis = NOW - 3_600_000L * 11,
            latitude = -0.2640,
            longitude = 30.1078,
        ),
    ).map { product ->
        val (lat, lng) = coordinatesForArea(product.locationArea)
        if (product.latitude == 0.3136 && product.longitude == 32.5811 && product.locationArea != "Kampala, Uganda") {
            product.copy(latitude = lat, longitude = lng)
        } else {
            product
        }
    }

    val samplePhotoChoices: List<Pair<String, String>> = listOf(
        "Smartphone" to "https://images.unsplash.com/photo-1610945415295-d9bbf067e59c?auto=format&fit=crop&w=800&q=80",
        "Sneakers" to "https://images.unsplash.com/photo-1549298916-b41d501d3772?auto=format&fit=crop&w=800&q=80",
        "Laptop" to "https://images.unsplash.com/photo-1496181133206-80ce9b88a853?auto=format&fit=crop&w=800&q=80",
        "Smart TV" to "https://images.unsplash.com/photo-1593359677879-a4bb92f829d1?auto=format&fit=crop&w=800&q=80",
        "Sofa" to "https://images.unsplash.com/photo-1555041469-a586c61ea9bc?auto=format&fit=crop&w=800&q=80",
        "Handbag" to "https://images.unsplash.com/photo-1584917865442-de89df76afd3?auto=format&fit=crop&w=800&q=80",
    )
}
