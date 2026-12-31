package com.example.util

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import com.example.model.MobileMoneyCarrier
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.util.Calendar
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

data class IdScanResult(
    val rawText: String = "",
    val extractedNin: String? = null,
    val extractedDob: String? = null,
    val extractedName: String? = null,
    val imageWidth: Int = 0,
    val imageHeight: Int = 0,
    val looksReadable: Boolean = true,
    val scanStatusMessage: String = "",
)

data class IdValidationResult(
    val isValid: Boolean,
    val errors: List<String>,
)

object NationalIdScanner {

    private val NIN_REGEX = Regex("^C[MF][0-9]{2}[A-Z0-9]{10}$")
    private val NIN_SEARCH_REGEX = Regex("\\bC[MF][0-9]{2}[A-Z0-9]{10}\\b")
    private val DOB_REGEX = Regex("^(\\d{2})/(\\d{2})/(\\d{4})$")
    private val DOB_SEARCH_REGEX = Regex("\\b(\\d{2})[./-](\\d{2})[./-](\\d{4})\\b")

    private val HEADER_IGNORE_TOKENS = setOf(
        "REPUBLIC", "UGANDA", "NATIONAL", "IDENTIFICATION", "CARD",
        "SURNAME", "GIVEN", "NAME", "NAMES", "SEX", "DATE", "BIRTH",
        "EXPIRY", "NIN", "NATIONALITY", "UGA", "MALE", "FEMALE",
        "SIGNATURE", "HOLDER", "AUTHORITY", "NIRA",
    )

    suspend fun scanIdDocument(context: Context, imageUriString: String): IdScanResult {
        val uri = runCatching { Uri.parse(imageUriString) }.getOrNull()
            ?: return IdScanResult(looksReadable = false, scanStatusMessage = "Could not open ID image file.")

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        runCatching {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
        }
        val width = bounds.outWidth
        val height = bounds.outHeight
        if (width in 1..239 || height in 1..159) {
            return IdScanResult(
                imageWidth = width,
                imageHeight = height,
                looksReadable = false,
                scanStatusMessage = "ID photo resolution is too low (${width}x${height}). Please take or upload a clearer photo.",
            )
        }

        val recognizedText = runCatching {
            val inputImage = InputImage.fromFilePath(context, uri)
            val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            suspendCancellableCoroutine<String> { cont ->
                recognizer.process(inputImage)
                    .addOnSuccessListener { result ->
                        if (cont.isActive) cont.resume(result.text.orEmpty())
                    }
                    .addOnFailureListener {
                        if (cont.isActive) cont.resume("")
                    }
            }
        }.getOrDefault("")

        return parseRecognizedIdText(
            rawText = recognizedText,
            imageWidth = width,
            imageHeight = height,
        )
    }

    fun parseRecognizedIdText(
        rawText: String,
        imageWidth: Int = 0,
        imageHeight: Int = 0,
    ): IdScanResult {
        val upper = rawText.uppercase()
        val compactUpper = upper.replace(" ", "")
        val extractedNin = NIN_SEARCH_REGEX.find(upper)?.value
            ?: NIN_SEARCH_REGEX.find(compactUpper)?.value

        val dobMatch = DOB_SEARCH_REGEX.find(upper)
        val extractedDob = dobMatch?.let {
            val day = it.groupValues[1]
            val month = it.groupValues[2]
            val year = it.groupValues[3]
            "$day/$month/$year"
        }

        val candidateNames = rawText.lines()
            .map { it.trim().uppercase() }
            .filter { line ->
                line.length in 5..48 &&
                    line.count { it.isLetter() } >= 4 &&
                    line.none { it.isDigit() } &&
                    line.split(Regex("\\s+")).none { token -> token in HEADER_IGNORE_TOKENS }
            }
        val extractedName = when {
            candidateNames.size >= 2 -> "${candidateNames[0]} ${candidateNames[1]}"
            candidateNames.isNotEmpty() -> candidateNames[0]
            else -> null
        }

        val message = when {
            extractedNin != null && extractedName != null ->
                "ID scanned: NIN $extractedNin • $extractedName"
            extractedNin != null ->
                "ID scanned: detected NIN $extractedNin"
            rawText.isNotBlank() ->
                "ID scanned (${rawText.lines().size} lines read). Verify fields match your ID exactly."
            else ->
                "ID image captured. Ensure details below match the printed ID card exactly."
        }

        return IdScanResult(
            rawText = rawText,
            extractedNin = extractedNin,
            extractedDob = extractedDob,
            extractedName = extractedName,
            imageWidth = imageWidth,
            imageHeight = imageHeight,
            looksReadable = true,
            scanStatusMessage = message,
        )
    }

    fun validateUgandanNationalId(
        fullName: String,
        nin: String,
        dob: String,
        idFrontScan: IdScanResult?,
        idBackScan: IdScanResult?,
        hasFrontImage: Boolean,
        hasBackImage: Boolean,
    ): IdValidationResult {
        val errors = mutableListOf<String>()

        if (!hasFrontImage || !hasBackImage) {
            errors += "Scan or upload both the Front and Back of your Ugandan National ID."
        }
        if (idFrontScan != null && !idFrontScan.looksReadable) {
            errors += idFrontScan.scanStatusMessage.ifBlank { "ID Front image is blurry or unreadable." }
        }
        if (idBackScan != null && !idBackScan.looksReadable) {
            errors += idBackScan.scanStatusMessage.ifBlank { "ID Back image is blurry or unreadable." }
        }

        val nameWords = fullName.trim()
            .split(Regex("\\s+"))
            .filter { word -> word.count { it.isLetter() } >= 2 }
        if (nameWords.size < 2) {
            errors += "Enter your full name (at least 2 names as printed on your National ID)."
        }

        val cleanNin = nin.trim().uppercase()
        if (!NIN_REGEX.matches(cleanNin)) {
            errors += "NIN must be 14 characters starting with CM or CF followed by 2 year digits (e.g. CM92015108452K)."
        }

        val dobClean = dob.trim()
        val dobMatch = DOB_REGEX.matchEntire(dobClean)
        if (dobMatch == null) {
            errors += "Date of Birth must use DD/MM/YYYY format (e.g. 14/05/1992)."
        } else {
            val day = dobMatch.groupValues[1].toIntOrNull() ?: 0
            val month = dobMatch.groupValues[2].toIntOrNull() ?: 0
            val year = dobMatch.groupValues[3].toIntOrNull() ?: 0
            val currentYear = Calendar.getInstance().get(Calendar.YEAR)
            val age = currentYear - year
            val validMonthDays = when (month) {
                1, 3, 5, 7, 8, 10, 12 -> 31
                4, 6, 9, 11 -> 30
                2 -> if (year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)) 29 else 28
                else -> 0
            }
            if (month !in 1..12 || day !in 1..validMonthDays) {
                errors += "Date of Birth ($dobClean) is not a valid calendar date."
            } else if (age < 18 || age > 110) {
                errors += "Sellers must be 18 years or older according to their National ID."
            } else if (NIN_REGEX.matches(cleanNin)) {
                val ninYearSuffix = cleanNin.substring(2, 4)
                val dobYearSuffix = (year % 100).toString().padStart(2, '0')
                if (ninYearSuffix != dobYearSuffix) {
                    errors += "NIN birth year digits ($ninYearSuffix) do not match your Date of Birth year ($year)."
                }
            }
        }

        // Cross-check against OCR text when the scanner actually extracted text from the uploaded ID
        val combinedOcrUpper = listOfNotNull(idFrontScan?.rawText, idBackScan?.rawText)
            .joinToString("\n")
            .uppercase()

        if (combinedOcrUpper.length >= 15) {
            val scannedNin = idFrontScan?.extractedNin ?: idBackScan?.extractedNin
            if (scannedNin != null && NIN_REGEX.matches(cleanNin) && scannedNin != cleanNin) {
                errors += "Scanned ID NIN ($scannedNin) does not match entered NIN ($cleanNin)."
            }
            val scannedDob = idFrontScan?.extractedDob ?: idBackScan?.extractedDob
            if (scannedDob != null && dobMatch != null && scannedDob != dobClean) {
                errors += "Scanned ID Date of Birth ($scannedDob) does not match entered DOB ($dobClean)."
            }
            if (nameWords.size >= 2) {
                val longNameTokens = nameWords.map { it.uppercase().filter { ch -> ch.isLetter() } }.filter { it.length >= 3 }
                val matchedTokens = longNameTokens.count { token -> combinedOcrUpper.contains(token) }
                if (longNameTokens.isNotEmpty() && matchedTokens == 0) {
                    errors += "Entered name (${fullName.trim().uppercase()}) was not found on the scanned ID image."
                }
            }
        }

        return IdValidationResult(
            isValid = errors.isEmpty(),
            errors = errors,
        )
    }

    fun validateMobileMoneyCarrier(carrier: MobileMoneyCarrier, rawPhone: String): String? {
        val digits = FormatUtils.normalizeUgandanPhone(rawPhone)
        val localNine = if (digits.startsWith("256") && digits.length >= 12) {
            digits.drop(3)
        } else {
            digits.takeLast(9)
        }
        if (localNine.length != 9 || !localNine.all { it.isDigit() }) {
            return "Enter a valid 9-digit Ugandan mobile number (e.g. 772 345 678)."
        }
        val prefix = localNine.take(2)
        val mtnPrefixes = setOf("77", "78", "76", "79", "39")
        val airtelPrefixes = setOf("70", "75", "74", "20")
        return when (carrier) {
            MobileMoneyCarrier.MTN ->
                if (prefix !in mtnPrefixes) {
                    "Number +256 $localNine does not match MTN Uganda (expected 077, 078, 076, 079, or 039)."
                } else null
            MobileMoneyCarrier.AIRTEL ->
                if (prefix !in airtelPrefixes) {
                    "Number +256 $localNine does not match Airtel Uganda (expected 070, 075, 074, or 020)."
                } else null
        }
    }
}
