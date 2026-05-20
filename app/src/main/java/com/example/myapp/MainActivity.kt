package com.example.myapp

import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapp.ui.theme.MyAppTheme
import java.util.Locale
import kotlin.system.measureTimeMillis

private const val TAG = "PrathamChikitse"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyAppTheme {
                PrathamChikitseApp()
            }
        }
    }
}

enum class AppLanguage { ENGLISH, KANNADA }

data class EmergencyGuide(
    val id: String,
    val titleEn: String,
    val titleKn: String,
    val emoji: String,
    val stepsEn: List<String>,
    val stepsKn: List<String>,
    val dosEn: List<String>,
    val dosKn: List<String>,
    val dontsEn: List<String>,
    val dontsKn: List<String>
)

data class Hospital(val name: String, val area: String, val distanceKm: Double)

sealed class Screen {
    data object Home : Screen()
    data class Guide(val emergency: EmergencyGuide) : Screen()
    data object Hospitals : Screen()
}

@Composable
fun PrathamChikitseApp() {
    var screen by remember { mutableStateOf<Screen>(Screen.Home) }
    var language by rememberSaveable { mutableStateOf(AppLanguage.ENGLISH) }
    val loadTimeMs = remember { mutableStateOf(0L) }
    val emergencies = remember {
        val data: List<EmergencyGuide>
        val duration = measureTimeMillis { data = emergencyGuides() }
        loadTimeMs.value = duration
        data
    }
    val hospitals = remember { hospitalData() }

    LaunchedEffect(loadTimeMs.value) {
        Log.d(TAG, "Offline content load time = ${loadTimeMs.value}ms")
    }

    Scaffold { innerPadding ->
        when (val current = screen) {
            Screen.Home -> HomeScreen(
                modifier = Modifier.padding(innerPadding),
                language = language,
                onToggleLanguage = {
                    language = if (language == AppLanguage.ENGLISH) AppLanguage.KANNADA else AppLanguage.ENGLISH
                },
                emergencies = emergencies,
                onEmergencyClick = { screen = Screen.Guide(it) },
                onHospitalsClick = { screen = Screen.Hospitals },
            )
            is Screen.Guide -> GuideScreen(
                modifier = Modifier.padding(innerPadding),
                emergency = current.emergency,
                language = language,
                onBack = { screen = Screen.Home }
            )
            Screen.Hospitals -> HospitalScreen(
                modifier = Modifier.padding(innerPadding),
                language = language,
                hospitals = hospitals,
                onBack = { screen = Screen.Home }
            )
        }
    }
}

@Composable
private fun HomeScreen(
    modifier: Modifier,
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    emergencies: List<EmergencyGuide>,
    onEmergencyClick: (EmergencyGuide) -> Unit,
    onHospitalsClick: () -> Unit,
) {
    // ── SEARCH STATE ──────────────────────────────────────────────────────────
    var searchQuery by remember { mutableStateOf("") }
    val filteredEmergencies = emergencies.filter {
        it.titleEn.contains(searchQuery, ignoreCase = true) ||
                it.titleKn.contains(searchQuery, ignoreCase = true)
    }
    // ─────────────────────────────────────────────────────────────────────────

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(Color(0xFFD32F2F), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "🚑", fontSize = 22.sp)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = if (language == AppLanguage.ENGLISH) "Pratham-Chikitse" else "ಪ್ರಥಮ-ಚಿಕಿತ್ಸೆ",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (language == AppLanguage.ENGLISH) "First Aid Guide" else "ಪ್ರಥಮ ಚಿಕಿತ್ಸೆ ಮಾರ್ಗದರ್ಶಿ",
                        fontSize = 11.sp,
                        color = Color(0xFF757575)
                    )
                }
            }
            AssistChip(
                onClick = onToggleLanguage,
                label = { Text(if (language == AppLanguage.ENGLISH) "English/Kannada" else "ಕನ್ನಡ/English") }
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = if (language == AppLanguage.ENGLISH)
                "Critical first-aid guidance works fully offline."
            else
                "ಮುಖ್ಯ ತುರ್ತು ನೆರವು ಮಾರ್ಗದರ್ಶನ ಸಂಪೂರ್ಣ ಆಫ್‌ಲೈನ್‌ನಲ್ಲಿ ಕಾರ್ಯನಿರ್ವಹಿಸುತ್ತದೆ."
        )

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = if (language == AppLanguage.ENGLISH) "Emergency Tiles" else "ತುರ್ತು ವಿಭಾಗಗಳು",
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))

        // ── SEARCH BAR ────────────────────────────────────────────────────────
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp),
            placeholder = {
                Text(
                    if (language == AppLanguage.ENGLISH)
                        "Search emergency..."
                    else
                        "ತುರ್ತು ಹುಡುಕಿ..."
                )
            },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = "Search")
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )
        // ─────────────────────────────────────────────────────────────────────

        // Show "no results" message if nothing matches
        if (filteredEmergencies.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (language == AppLanguage.ENGLISH)
                        "No results found for \"$searchQuery\""
                    else
                        "\"$searchQuery\" ಗೆ ಫಲಿತಾಂಶ ಇಲ್ಲ",
                    color = Color(0xFF757575)
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 80.dp),  // ← add this
                modifier = Modifier.weight(1f)
            ) {
                items(filteredEmergencies) { emergency ->
                    Card(
                        modifier = Modifier.fillMaxWidth().height(110.dp).clickable { onEmergencyClick(emergency) },
                        // TO THIS (darker, more readable)
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFBBDEFB))
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(10.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(text = emergency.emoji, fontSize = 24.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (language == AppLanguage.ENGLISH) emergency.titleEn else emergency.titleKn,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // ── HOSPITALS BUTTON PINNED TO BOTTOM ─────────────────────────────────
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = onHospitalsClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text(
                if (language == AppLanguage.ENGLISH)
                    "Nearest Emergency Hospitals"
                else
                    "ಹತ್ತಿರದ ತುರ್ತು ಆಸ್ಪತ್ರೆಗಳು"
            )
        }

    } // end Column
} // end HomeScreen

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun GuideScreen(
    modifier: Modifier,
    emergency: EmergencyGuide,
    language: AppLanguage,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var isPlaying by rememberSaveable { mutableStateOf(false) }
    var isTtsReady by remember { mutableStateOf(false) }
    val tts = remember { mutableStateOf<TextToSpeech?>(null) }

    val pagerState = rememberPagerState(pageCount = {
        if (language == AppLanguage.ENGLISH) emergency.stepsEn.size else emergency.stepsKn.size
    })

    val steps = if (language == AppLanguage.ENGLISH) emergency.stepsEn else emergency.stepsKn
    val dos = if (language == AppLanguage.ENGLISH) emergency.dosEn else emergency.dosKn

    // Manage TTS Lifecycle cleanly
    DisposableEffect(Unit) {
        val ttsInstance = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                // Instantiation complete, safe to interact now
                isTtsReady = true
            } else {
                Log.e("TTS", "Initialization failed completely.")
            }
        }
        tts.value = ttsInstance

        onDispose {
            ttsInstance.stop()
            ttsInstance.shutdown()
        }
    }

    // Explicit language configuration with availability fallback guards
    LaunchedEffect(language, isTtsReady) {
        if (isTtsReady) {
            val targetLocale = if (language == AppLanguage.KANNADA) {
                Locale("kn", "IN") // Explicit format for Kannada language engine
            } else {
                Locale.ENGLISH
            }

            val availability = tts.value?.isLanguageAvailable(targetLocale)
            if (availability == TextToSpeech.LANG_AVAILABLE || availability == TextToSpeech.LANG_COUNTRY_AVAILABLE) {
                tts.value?.language = targetLocale
            } else {
                Log.w("TTS", "Selected locale ($targetLocale) not found on device! Falling back to English.")
                tts.value?.language = Locale.ENGLISH
            }
        }
    }

    // Controlled audio triggering execution block
    LaunchedEffect(isPlaying, pagerState.currentPage, language, isTtsReady) {
        if (isPlaying && isTtsReady) {
            val currentText = "${steps[pagerState.currentPage]}. " +
                    (if (language == AppLanguage.ENGLISH) "Do: " else "ಮಾಡಿ: ") +
                    dos.joinToString(", ")

            tts.value?.setOnUtteranceProgressListener(object : android.speech.tts.UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}
                override fun onDone(utteranceId: String?) { isPlaying = false }
                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) { isPlaying = false }
            })

            // Bundle parameters explicitly to guarantee old API backward compatibility
            val params = Bundle().apply {
                putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, emergency.id)
            }

            val speakResult = tts.value?.speak(currentText, TextToSpeech.QUEUE_FLUSH, params, emergency.id)
            if (speakResult == TextToSpeech.ERROR) {
                Log.e("TTS", "Engine rejected the speak call instruction stream.")
                isPlaying = false
            }
        } else {
            tts.value?.stop()
        }
    }

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        TextButton(onClick = { tts.value?.stop(); onBack() }, contentPadding = PaddingValues(0.dp)) {
            Text(if (language == AppLanguage.ENGLISH) "← Back to emergencies" else "← ತುರ್ತು ವಿಭಾಗಗಳಿಗೆ ಹಿಂತಿರುಗಿ")
        }
        Text(
            text = if (language == AppLanguage.ENGLISH) emergency.titleEn else emergency.titleKn,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = if (language == AppLanguage.ENGLISH) "Call emergency services immediately." else "ತಕ್ಷಣ ತುರ್ತು ಸೇವೆಗೆ ಕರೆಮಾಡಿ.",
            color = Color(0xFFC62828),
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))
        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxWidth().weight(1f)) { page ->
            Card(modifier = Modifier.fillMaxSize(), colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1))) {
                Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    Text(
                        text = if (language == AppLanguage.ENGLISH) "Step ${page + 1}" else "ಹಂತ ${page + 1}",
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = steps[page], fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(14.dp))
                    DosDontsCard(title = if (language == AppLanguage.ENGLISH) "✅ Do's" else "✅ ಮಾಡಿ", items = dos, bg = Color(0xFFE8F5E9))
                    Spacer(modifier = Modifier.height(8.dp))
                    DosDontsCard(title = if (language == AppLanguage.ENGLISH) "❌ Don'ts" else "❌ ಮಾಡಬೇಡಿ", items = if (language == AppLanguage.ENGLISH) emergency.dontsEn else emergency.dontsKn, bg = Color(0xFFFFEBEE))
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = { isPlaying = !isPlaying },
            enabled = isTtsReady,
            modifier = Modifier.fillMaxWidth().height(70.dp),
            shape = RoundedCornerShape(18.dp)
        ) {
            Text(
                text = if (isPlaying) {
                    if (language == AppLanguage.ENGLISH) "⏸ Pause Audio Mode" else "⏸ ಆಡಿಯೋ ನಿಲ್ಲಿಸಿ"
                } else {
                    if (language == AppLanguage.ENGLISH) "🔊 Play Audio Mode" else "🔊 ಆಡಿಯೋ ಪ್ರಾರಂಭಿಸಿ"
                },
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
@Composable
private fun DosDontsCard(title: String, items: List<String>, bg: Color) {
    Column(modifier = Modifier.fillMaxWidth().background(bg, RoundedCornerShape(12.dp)).padding(12.dp)) {
        Text(text = title, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        items.forEach { Text(text = "• $it") }
    }
}

@Composable
private fun HospitalScreen(
    modifier: Modifier,
    language: AppLanguage,
    hospitals: List<Hospital>,
    onBack: () -> Unit
) {
    val nearestThree = hospitals.sortedBy { it.distanceKm }.take(5)
    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        TextButton(onClick = onBack, contentPadding = PaddingValues(0.dp)) {
            Text(if (language == AppLanguage.ENGLISH) "← Back to emergencies" else "← ತುರ್ತು ವಿಭಾಗಗಳಿಗೆ ಹಿಂತಿರುಗಿ")
        }
        Text(
            if (language == AppLanguage.ENGLISH) "Nearest Emergency Centers" else "ಹತ್ತಿರದ ತುರ್ತು ಚಿಕಿತ್ಸಾ ಕೇಂದ್ರಗಳು",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(if (language == AppLanguage.ENGLISH) "Offline simulated list (replace with GPS service later)." else "ಆಫ್‌ಲೈನ್ ಮಾದರಿ ಪಟ್ಟಿ (ಮುಂದೆ GPS ಸೇರಿಸಬಹುದು).")
        Spacer(modifier = Modifier.height(14.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(nearestThree.size) { index ->
                val hospital = nearestThree[index]
                Card {
                    Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(36.dp).background(Color(0xFFE3F2FD), RoundedCornerShape(18.dp)),
                            contentAlignment = Alignment.Center
                        ) { Text("${index + 1}", fontWeight = FontWeight.Bold) }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(hospital.name, fontWeight = FontWeight.SemiBold)
                            Text("${hospital.area} • ${hospital.distanceKm} km")
                        }
                    }
                }
            }
        }
    }
}

private fun hospitalData(): List<Hospital> = listOf(
    Hospital("Bowring & Lady Curzon Hospital", "Shivaji Nagar, Bengaluru - 560001", 1.2),
    Hospital("Victoria Hospital", "K.R. Market, Bengaluru - 560002", 1.8),
    Hospital("Manipal Hospital", "HAL Airport Road, Bengaluru - 560017", 2.1),
    Hospital("St. John's Medical College Hospital", "Sarjapur Road, Bengaluru - 560034", 2.6),
    Hospital("Fortis Hospital Bannerghatta", "Bannerghatta Road, Bengaluru - 560076", 3.0),
    Hospital("Apollo Hospital", "Bannerghatta Road, Bengaluru - 560076", 3.4),
    Hospital("Narayana Health City", "Bommasandra, Bengaluru - 560099", 4.1),
    Hospital("MS Ramaiah Memorial Hospital", "MSR Nagar, Bengaluru - 560054", 4.5),
    Hospital("Kidwai Memorial Institute", "Dr. M.H. Marigowda Road, Bengaluru - 560029", 5.0),
    Hospital("NIMHANS Emergency", "Hosur Road, Bengaluru - 560029", 5.3)
)

private fun emergencyGuides(): List<EmergencyGuide> = listOf(

    EmergencyGuide(
        id = "snake_bite", titleEn = "Snake Bite", titleKn = "ಹಾವಿನ ಕಚ್ಚು", emoji = "🐍",
        stepsEn = listOf("Move away from the snake immediately.", "Keep the bitten limb still and below heart level.", "Remove rings/watches near the bite.", "Mark the bite area with pen and note the time.", "Rush to hospital — do NOT wait for symptoms."),
        stepsKn = listOf("ತಕ್ಷಣ ಹಾವಿನಿಂದ ದೂರ ಸರಿಯಿರಿ.", "ಕಚ್ಚಿದ ಅಂಗವನ್ನು ಸ್ಥಿರವಾಗಿ ಮತ್ತು ಹೃದಯದ ಕೆಳಗಿಟ್ಟಿರಿ.", "ಕಚ್ಚಿದ ಜಾಗದ ಬಳಿ ಉಂಗುರ/ಗಡಿಯಾರ ತೆಗೆಯಿರಿ.", "ಕಚ್ಚಿದ ಜಾಗವನ್ನು ಪೆನ್ನಿನಿಂದ ಗುರುತಿಸಿ ಸಮಯ ಬರೆಯಿರಿ.", "ತಕ್ಷಣ ಆಸ್ಪತ್ರೆಗೆ ಹೋಗಿ — ರೋಗಲಕ್ಷಣಕ್ಕಾಗಿ ಕಾಯಬೇಡಿ."),
        dosEn = listOf("Keep the victim calm and still.", "Keep the bite below heart level.", "Go to hospital immediately."),
        dosKn = listOf("ರೋಗಿಯನ್ನು ಶಾಂತವಾಗಿ ಮತ್ತು ಸ್ಥಿರವಾಗಿಡಿ.", "ಕಚ್ಚಿದ ಜಾಗ ಹೃದಯದ ಕೆಳಗಿರಲಿ.", "ತಕ್ಷಣ ಆಸ್ಪತ್ರೆಗೆ ಹೋಗಿ."),
        dontsEn = listOf("Do NOT cut or suck the wound.", "Do NOT apply tourniquet.", "Do NOT give alcohol or food."),
        dontsKn = listOf("ಗಾಯವನ್ನು ಕತ್ತರಿಸಬೇಡಿ ಅಥವಾ ಹೀರಬೇಡಿ.", "ಟೂರ್ನಿಕೆಟ್ ಹಾಕಬೇಡಿ.", "ಮದ್ಯ ಅಥವಾ ಆಹಾರ ಕೊಡಬೇಡಿ.")
    ),

    EmergencyGuide(
        id = "heart_attack", titleEn = "Heart Attack", titleKn = "ಹೃದಯಾಘಾತ", emoji = "❤️",
        stepsEn = listOf("Call ambulance (108) immediately.", "Have the person sit or lie down comfortably.", "Loosen tight clothing around chest/neck.", "Give aspirin (325mg) if available and not allergic.", "Begin CPR if person becomes unconscious."),
        stepsKn = listOf("ತಕ್ಷಣ ಆಂಬುಲೆನ್ಸ್ (108) ಕರೆಮಾಡಿ.", "ವ್ಯಕ್ತಿಯನ್ನು ಆರಾಮದಾಯಕವಾಗಿ ಕೂರಿಸಿ ಅಥವಾ ಮಲಗಿಸಿ.", "ಎದೆ/ಕತ್ತಿನ ಬಳಿ ಬಿಗಿ ಉಡುಪನ್ನು ಸಡಿಲಿಸಿ.", "ಅಲರ್ಜಿ ಇಲ್ಲದಿದ್ದರೆ ಆಸ್ಪಿರಿನ್ ನೀಡಿ.", "ಪ್ರಜ್ಞೆ ತಪ್ಪಿದರೆ CPR ಪ್ರಾರಂಭಿಸಿ."),
        dosEn = listOf("Keep the person calm and still.", "Perform CPR if trained.", "Note the time symptoms started."),
        dosKn = listOf("ರೋಗಿಯನ್ನು ಶಾಂತವಾಗಿಡಿ.", "ತರಬೇತಿ ಇದ್ದರೆ CPR ಮಾಡಿ.", "ರೋಗಲಕ್ಷಣ ಪ್ರಾರಂಭವಾದ ಸಮಯ ಗಮನಿಸಿ."),
        dontsEn = listOf("Do NOT leave the person alone.", "Do NOT give water or food.", "Do NOT let them walk around."),
        dontsKn = listOf("ರೋಗಿಯನ್ನು ಒಬ್ಬಂಟಿಯಾಗಿ ಬಿಡಬೇಡಿ.", "ನೀರು ಅಥವಾ ಆಹಾರ ಕೊಡಬೇಡಿ.", "ನಡೆದಾಡಲು ಬಿಡಬೇಡಿ.")
    ),

    EmergencyGuide(
        id = "choking", titleEn = "Choking", titleKn = "ಉಸಿರುಗಟ್ಟಿಕೆ", emoji = "🫁",
        stepsEn = listOf("Ask if they can speak or cough.", "Encourage forceful coughing if mild.", "Give 5 firm back blows between shoulder blades.", "Give 5 abdominal thrusts (Heimlich maneuver).", "Call 108 if object not dislodged."),
        stepsKn = listOf("ಮಾತಾಡಬಲ್ಲರೇ ಅಥವಾ ಕೆಮ್ಮಬಲ್ಲರೇ ಎಂದು ಕೇಳಿ.", "ಸಾಧ್ಯವಾದರೆ ಬಲವಾಗಿ ಕೆಮ್ಮಲು ಹೇಳಿ.", "ಭುಜದ ಮಧ್ಯದಲ್ಲಿ 5 ಬಾರಿ ಬಲವಾಗಿ ತಟ್ಟಿ.", "ಹೊಟ್ಟೆ ಒತ್ತಿ 5 ಬಾರಿ ತಳ್ಳಿ (Heimlich).", "ವಸ್ತು ಹೊರಬರದಿದ್ದರೆ 108 ಕರೆಮಾಡಿ."),
        dosEn = listOf("Act quickly and stay calm.", "Use back blows and abdominal thrusts.", "Call for help if alone with the victim."),
        dosKn = listOf("ತ್ವರಿತವಾಗಿ ಮತ್ತು ಶಾಂತವಾಗಿ ಕಾರ್ಯನಿರ್ವಹಿಸಿ.", "ಬೆನ್ನು ತಟ್ಟುವಿಕೆ ಮತ್ತು ಹೊಟ್ಟೆ ಒತ್ತಡ ಬಳಸಿ.", "ಒಬ್ಬಂಟಿಯಾಗಿದ್ದರೆ ಸಹಾಯಕ್ಕೆ ಕರೆಯಿರಿ."),
        dontsEn = listOf("Do NOT do blind finger sweep.", "Do NOT give water to a choking person.", "Do NOT slap on the back if they can cough."),
        dontsKn = listOf("ಬೆರಳಿನಿಂದ ಕುರುಡಾಗಿ ಹುಡುಕಬೇಡಿ.", "ಉಸಿರುಗಟ್ಟಿದ ವ್ಯಕ್ತಿಗೆ ನೀರು ಕೊಡಬೇಡಿ.", "ಕೆಮ್ಮುತ್ತಿದ್ದರೆ ಬೆನ್ನು ತಟ್ಟಬೇಡಿ.")
    ),

    EmergencyGuide(
        id = "burn", titleEn = "Burn", titleKn = "ಬರ್ನ್ ಗಾಯ", emoji = "🔥",
        stepsEn = listOf("Remove from heat source immediately.", "Cool the burn under running water for 10–20 mins.", "Remove jewelry/clothing near the burn.", "Cover loosely with clean damp cloth.", "Seek medical help for severe burns."),
        stepsKn = listOf("ತಕ್ಷಣ ಶಾಖದ ಮೂಲದಿಂದ ದೂರ ಸರಿಸಿ.", "10-20 ನಿಮಿಷ ಹರಿಯುವ ನೀರಿನಲ್ಲಿ ತಣಿಸಿ.", "ಗಾಯದ ಬಳಿ ಆಭರಣ/ಬಟ್ಟೆ ತೆಗೆಯಿರಿ.", "ಸ್ವಚ್ಛ ತೇವ ಬಟ್ಟೆಯಿಂದ ಸಡಿಲವಾಗಿ ಮುಚ್ಚಿ.", "ತೀವ್ರ ಸುಟ್ಟಗಾಯಕ್ಕೆ ವೈದ್ಯಕೀಯ ಸಹಾಯ ಪಡೆಯಿರಿ."),
        dosEn = listOf("Cool with running water immediately.", "Cover with clean non-fluffy material.", "Seek medical help for large burns."),
        dosKn = listOf("ತಕ್ಷಣ ಹರಿಯುವ ನೀರಿನಲ್ಲಿ ತಂಪು ಮಾಡಿ.", "ಸ್ವಚ್ಛ ಬಟ್ಟೆಯಿಂದ ಮುಚ್ಚಿ.", "ದೊಡ್ಡ ಸುಟ್ಟಗಾಯಕ್ಕೆ ವೈದ್ಯರನ್ನು ಕಾಣಿ."),
        dontsEn = listOf("Do NOT use ice or ice water.", "Do NOT apply butter or toothpaste.", "Do NOT break blisters."),
        dontsKn = listOf("ಐಸ್ ಅಥವಾ ಐಸ್ ನೀರು ಬಳಸಬೇಡಿ.", "ಬೆಣ್ಣೆ ಅಥವಾ ಟೂತ್‌ಪೇಸ್ಟ್ ಹಚ್ಚಬೇಡಿ.", "ಗುಳ್ಳೆಗಳನ್ನು ಒಡೆಯಬೇಡಿ.")
    ),

    EmergencyGuide(
        id = "fracture", titleEn = "Fracture", titleKn = "ಎಲುಬು ಮುರಿವು", emoji = "🦴",
        stepsEn = listOf("Keep the injured area still — do not move it.", "Immobilize with a splint (stick, rolled newspaper).", "Apply ice pack wrapped in cloth to reduce swelling.", "Elevate the injured limb if possible.", "Get to hospital for X-ray and treatment."),
        stepsKn = listOf("ಗಾಯದ ಜಾಗವನ್ನು ಅಲ್ಲಾಡಿಸಬೇಡಿ.", "ಕೋಲು/ಮಡಚಿದ ಪೇಪರ್‌ನಿಂದ ಸ್ಥಿರಗೊಳಿಸಿ.", "ಊತ ಕಡಿಮೆ ಮಾಡಲು ಬಟ್ಟೆಯಲ್ಲಿ ಸುತ್ತಿದ ಐಸ್ ಹಾಕಿ.", "ಸಾಧ್ಯವಾದರೆ ಗಾಯದ ಅಂಗ ಎತ್ತರದಲ್ಲಿಡಿ.", "X-ರೇ ಮತ್ತು ಚಿಕಿತ್ಸೆಗೆ ಆಸ್ಪತ್ರೆಗೆ ಹೋಗಿ."),
        dosEn = listOf("Immobilize the fracture with a splint.", "Apply ice to reduce swelling.", "Keep victim calm and still."),
        dosKn = listOf("ಮುರಿದ ಜಾಗ ಸ್ಥಿರಗೊಳಿಸಿ.", "ಊತ ಕಡಿಮೆ ಮಾಡಲು ಐಸ್ ಹಾಕಿ.", "ರೋಗಿಯನ್ನು ಶಾಂತ ಮತ್ತು ಸ್ಥಿರವಾಗಿಡಿ."),
        dontsEn = listOf("Do NOT try to straighten the bone.", "Do NOT move the person unnecessarily.", "Do NOT ignore an open fracture."),
        dontsKn = listOf("ಎಲುಬನ್ನು ನೇರ ಮಾಡಲು ಪ್ರಯತ್ನಿಸಬೇಡಿ.", "ಅನಾವಶ್ಯಕವಾಗಿ ರೋಗಿಯನ್ನು ಸರಿಸಬೇಡಿ.", "ತೆರೆದ ಮುರಿವನ್ನು ನಿರ್ಲಕ್ಷಿಸಬೇಡಿ.")
    ),

    EmergencyGuide(
        id = "stroke", titleEn = "Stroke", titleKn = "ಸ್ಟ್ರೋಕ್", emoji = "🧠",
        stepsEn = listOf("Use FAST: Face drooping, Arm weakness, Speech difficulty, Time to call.", "Note the time symptoms started.", "Keep person lying down, head slightly elevated.", "Do not give food or water.", "Call 108 immediately — every minute matters."),
        stepsKn = listOf("FAST ನೆನಪಿಸಿ: ಮುಖ ಬಾಗು, ತೋಳು ದೌರ್ಬಲ್ಯ, ಮಾತು ತೊಂದರೆ, ಸಮಯ.", "ರೋಗಲಕ್ಷಣ ಪ್ರಾರಂಭವಾದ ಸಮಯ ಗುರುತಿಸಿ.", "ತಲೆ ಸ್ವಲ್ಪ ಎತ್ತರದಲ್ಲಿ ಮಲಗಿಸಿ.", "ಆಹಾರ ಅಥವಾ ನೀರು ಕೊಡಬೇಡಿ.", "ತಕ್ಷಣ 108 ಕರೆಮಾಡಿ."),
        dosEn = listOf("Act FAST — time is critical.", "Keep them comfortable and calm.", "Monitor breathing until help arrives."),
        dosKn = listOf("ತ್ವರಿತವಾಗಿ ಕಾರ್ಯನಿರ್ವಹಿಸಿ — ಸಮಯ ಮಹತ್ವದ್ದು.", "ರೋಗಿಯನ್ನು ಆರಾಮದಾಯಕ ಮತ್ತು ಶಾಂತವಾಗಿಡಿ.", "ಸಹಾಯ ಬರುವವರೆಗೆ ಉಸಿರಾಟ ಗಮನಿಸಿ."),
        dontsEn = listOf("Do NOT give aspirin for stroke.", "Do NOT let them sleep it off.", "Do NOT give food or drink."),
        dontsKn = listOf("ಸ್ಟ್ರೋಕ್‌ಗೆ ಆಸ್ಪಿರಿನ್ ಕೊಡಬೇಡಿ.", "ನಿದ್ದೆ ಮಾಡಲು ಬಿಡಬೇಡಿ.", "ಆಹಾರ ಅಥವಾ ನೀರು ಕೊಡಬೇಡಿ.")
    ),

    EmergencyGuide(
        id = "bleeding", titleEn = "Heavy Bleeding", titleKn = "ತೀವ್ರ ರಕ್ತಸ್ರಾವ", emoji = "🩸",
        stepsEn = listOf("Apply firm pressure with clean cloth.", "Keep pressing without removing cloth.", "Elevate the bleeding limb above heart.", "Add more cloth if soaked — do not remove first.", "Call 108 if bleeding doesn't stop in 10 minutes."),
        stepsKn = listOf("ಸ್ವಚ್ಛ ಬಟ್ಟೆಯಿಂದ ಗಟ್ಟಿಯಾಗಿ ಒತ್ತಿ ಹಿಡಿಯಿರಿ.", "ಬಟ್ಟೆ ತೆಗೆಯದೆ ಒತ್ತಿ ಹಿಡಿಯುತ್ತಿರಿ.", "ರಕ್ತಸ್ರಾವದ ಅಂಗ ಹೃದಯದ ಮೇಲೆ ಎತ್ತಿ ಹಿಡಿಯಿರಿ.", "ಬಟ್ಟೆ ನೆನೆದರೆ ಮೇಲೆ ಇನ್ನೊಂದು ಹಾಕಿ.", "10 ನಿಮಿಷದಲ್ಲಿ ನಿಲ್ಲದಿದ್ದರೆ 108 ಕರೆಮಾಡಿ."),
        dosEn = listOf("Apply continuous firm pressure.", "Elevate the wound above heart level.", "Use gloves or plastic bag if available."),
        dosKn = listOf("ನಿರಂತರ ಒತ್ತಡ ಹಾಕಿ.", "ಗಾಯ ಹೃದಯದ ಮೇಲಿರಲಿ.", "ಸಾಧ್ಯವಾದರೆ ಕೈಗವಸು ಅಥವಾ ಪ್ಲಾಸ್ಟಿಕ್ ಬ್ಯಾಗ್ ಬಳಸಿ."),
        dontsEn = listOf("Do NOT remove the cloth — add more on top.", "Do NOT use a tourniquet unless trained.", "Do NOT probe the wound."),
        dontsKn = listOf("ಬಟ್ಟೆ ತೆಗೆಯಬೇಡಿ — ಮೇಲೆ ಇನ್ನೊಂದು ಹಾಕಿ.", "ತರಬೇತಿ ಇಲ್ಲದಿದ್ದರೆ ಟೂರ್ನಿಕೆಟ್ ಬಳಸಬೇಡಿ.", "ಗಾಯದಲ್ಲಿ ಕೈ ಹಾಕಬೇಡಿ.")
    ),

    EmergencyGuide(
        id = "fainting", titleEn = "Fainting", titleKn = "ಮೂರ್ಛೆ", emoji = "😵",
        stepsEn = listOf("Lay the person flat on their back.", "Elevate legs 30 cm above heart level.", "Loosen tight clothing at neck and chest.", "Check for breathing — begin CPR if absent.", "Do not give anything by mouth until fully conscious."),
        stepsKn = listOf("ವ್ಯಕ್ತಿಯನ್ನು ಬೆನ್ನಿನ ಮೇಲೆ ಮಲಗಿಸಿ.", "ಕಾಲುಗಳನ್ನು 30 ಸೆಂ.ಮೀ ಮೇಲೆ ಎತ್ತಿ.", "ಕತ್ತು ಮತ್ತು ಎದೆ ಬಳಿ ಬಟ್ಟೆ ಸಡಿಲಿಸಿ.", "ಉಸಿರಾಟ ಪರಿಶೀಲಿಸಿ — ಇಲ್ಲದಿದ್ದರೆ CPR ಮಾಡಿ.", "ಪ್ರಜ್ಞೆ ಬರುವವರೆಗೆ ಏನೂ ಕೊಡಬೇಡಿ."),
        dosEn = listOf("Lay them flat and raise their legs.", "Ensure fresh air and loosen clothing.", "Monitor until fully recovered."),
        dosKn = listOf("ಮಲಗಿಸಿ ಕಾಲು ಎತ್ತಿ.", "ತಾಜಾ ಗಾಳಿ ಖಚಿತಪಡಿಸಿ ಬಟ್ಟೆ ಸಡಿಲಿಸಿ.", "ಚೇತರಿಸಿಕೊಳ್ಳುವವರೆಗೆ ಗಮನಿಸಿ."),
        dontsEn = listOf("Do NOT give water while unconscious.", "Do NOT leave them alone.", "Do NOT let them stand up too fast."),
        dontsKn = listOf("ಪ್ರಜ್ಞೆ ಇಲ್ಲದಾಗ ನೀರು ಕೊಡಬೇಡಿ.", "ಒಬ್ಬಂಟಿಯಾಗಿ ಬಿಡಬೇಡಿ.", "ತಕ್ಷಣ ಎದ್ದು ನಿಲ್ಲಲು ಬಿಡಬೇಡಿ.")
    ),

    EmergencyGuide(
        id = "seizure", titleEn = "Seizure", titleKn = "ಅಪಸ್ಮಾರ ದಾಳಿ", emoji = "⚡",
        stepsEn = listOf("Keep calm and note the time.", "Clear area of hard/sharp objects.", "Place something soft under their head.", "Turn them on their side after convulsions stop.", "Call 108 if seizure lasts more than 5 minutes."),
        stepsKn = listOf("ಶಾಂತವಾಗಿರಿ ಮತ್ತು ಸಮಯ ಗಮನಿಸಿ.", "ಕಠಿಣ/ತೀಕ್ಷ್ಣ ವಸ್ತುಗಳನ್ನು ಸ್ವಚ್ಛ ಮಾಡಿ.", "ತಲೆ ಕೆಳಗೆ ಮೃದು ವಸ್ತು ಇಡಿ.", "ಸೆಳೆತ ನಿಂತ ನಂತರ ಪಕ್ಕಕ್ಕೆ ತಿರುಗಿಸಿ.", "5 ನಿಮಿಷಕ್ಕಿಂತ ಹೆಚ್ಚಾದರೆ 108 ಕರೆಮಾಡಿ."),
        dosEn = listOf("Protect the person from injury.", "Time the seizure duration.", "Place in recovery position after."),
        dosKn = listOf("ಗಾಯವಾಗದಂತೆ ರಕ್ಷಿಸಿ.", "ಸೆಳೆತದ ಅವಧಿ ಗಮನಿಸಿ.", "ನಂತರ ಚೇತರಿಕೆ ಸ್ಥಾನದಲ್ಲಿ ಮಲಗಿಸಿ."),
        dontsEn = listOf("Do NOT hold them down forcefully.", "Do NOT put anything in their mouth.", "Do NOT give water during seizure."),
        dontsKn = listOf("ಬಲವಂತವಾಗಿ ಹಿಡಿಯಬೇಡಿ.", "ಬಾಯಿಯಲ್ಲಿ ಏನೂ ಹಾಕಬೇಡಿ.", "ಸೆಳೆತದ ಸಮಯದಲ್ಲಿ ನೀರು ಕೊಡಬೇಡಿ.")
    ),

    EmergencyGuide(
        id = "drowning", titleEn = "Drowning", titleKn = "ಮುಳುಗುವುದು", emoji = "🌊",
        stepsEn = listOf("Remove from water safely — use rope/branch.", "Check for breathing immediately.", "Begin CPR if not breathing.", "Keep warm — remove wet clothes.", "Call 108 even if person seems okay."),
        stepsKn = listOf("ಹಗ್ಗ/ಕೊಂಬೆ ಬಳಸಿ ಸುರಕ್ಷಿತವಾಗಿ ಹೊರ ತೆಗೆಯಿರಿ.", "ತಕ್ಷಣ ಉಸಿರಾಟ ಪರಿಶೀಲಿಸಿ.", "ಉಸಿರಾಡದಿದ್ದರೆ CPR ಪ್ರಾರಂಭಿಸಿ.", "ಒದ್ದೆ ಬಟ್ಟೆ ತೆಗೆದು ಬೆಚ್ಚಗಿಡಿ.", "ಸರಿಯಾಗಿ ತೋರಿದರೂ 108 ಕರೆಮಾಡಿ."),
        dosEn = listOf("Remove from water safely using rope or branch.", "Begin CPR if not breathing.", "Keep the person warm."),
        dosKn = listOf("ಹಗ್ಗ/ಕೊಂಬೆ ಬಳಸಿ ಸುರಕ್ಷಿತವಾಗಿ ಹೊರ ತೆಗೆಯಿರಿ.", "ಉಸಿರಾಡದಿದ್ದರೆ CPR ಮಾಡಿ.", "ವ್ಯಕ್ತಿಯನ್ನು ಬೆಚ್ಚಗಿಡಿ."),
        dontsEn = listOf("Do NOT jump in if untrained.", "Do NOT leave them alone after rescue.", "Do NOT assume they are fine without medical check."),
        dontsKn = listOf("ತರಬೇತಿ ಇಲ್ಲದಿದ್ದರೆ ನೀರಿಗೆ ಹಾರಬೇಡಿ.", "ರಕ್ಷಿಸಿದ ನಂತರ ಒಬ್ಬಂಟಿಯಾಗಿ ಬಿಡಬೇಡಿ.", "ವೈದ್ಯಕೀಯ ಪರೀಕ್ಷೆ ಇಲ್ಲದೆ ಸರಿಯಾಗಿದ್ದಾರೆ ಎಂದು ಭಾವಿಸಬೇಡಿ.")
    ),

    EmergencyGuide(
        id = "poisoning", titleEn = "Poisoning", titleKn = "ವಿಷ ಸೇವನೆ", emoji = "☠️",
        stepsEn = listOf("Identify the poison if possible.", "Call Poison Control or 108 immediately.", "If conscious, give water to dilute.", "Bring the poison container to hospital.", "Do not induce vomiting unless instructed."),
        stepsKn = listOf("ಸಾಧ್ಯವಾದರೆ ವಿಷವನ್ನು ಗುರುತಿಸಿ.", "ತಕ್ಷಣ 108 ಕರೆಮಾಡಿ.", "ಪ್ರಜ್ಞೆ ಇದ್ದರೆ ನೀರು ನೀಡಿ ದುರ್ಬಲಗೊಳಿಸಿ.", "ವಿಷದ ಡಬ್ಬಿ ಆಸ್ಪತ್ರೆಗೆ ತನ್ನಿ.", "ಸೂಚಿಸದ ಹೊರತು ವಾಂತಿ ಮಾಡಿಸಬೇಡಿ."),
        dosEn = listOf("Identify the poison and call 108.", "Bring the poison container to hospital.", "Keep the person conscious and calm."),
        dosKn = listOf("ವಿಷ ಗುರುತಿಸಿ 108 ಕರೆಮಾಡಿ.", "ವಿಷದ ಡಬ್ಬಿ ಆಸ್ಪತ್ರೆಗೆ ತನ್ನಿ.", "ರೋಗಿಯನ್ನು ಪ್ರಜ್ಞಾವಂತ ಮತ್ತು ಶಾಂತವಾಗಿಡಿ."),
        dontsEn = listOf("Do NOT induce vomiting without advice.", "Do NOT give milk or food.", "Do NOT leave them alone."),
        dontsKn = listOf("ಸೂಚನೆ ಇಲ್ಲದೆ ವಾಂತಿ ಮಾಡಿಸಬೇಡಿ.", "ಹಾಲು ಅಥವಾ ಆಹಾರ ಕೊಡಬೇಡಿ.", "ಒಬ್ಬಂಟಿಯಾಗಿ ಬಿಡಬೇಡಿ.")
    ),

    EmergencyGuide(
        id = "electric_shock", titleEn = "Electric Shock", titleKn = "ವಿದ್ಯುತ್ ಆಘಾತ", emoji = "⚠️",
        stepsEn = listOf("Turn off the power source immediately.", "Do NOT touch the person until power is off.", "Call 108 right away.", "Check for breathing — start CPR if needed.", "Treat burns and keep warm."),
        stepsKn = listOf("ತಕ್ಷಣ ವಿದ್ಯುತ್ ಮೂಲ ಆಫ್ ಮಾಡಿ.", "ವಿದ್ಯುತ್ ಆಫ್ ಆಗುವವರೆಗೆ ವ್ಯಕ್ತಿಯನ್ನು ಮುಟ್ಟಬೇಡಿ.", "ತಕ್ಷಣ 108 ಕರೆಮಾಡಿ.", "ಉಸಿರಾಟ ಪರಿಶೀಲಿಸಿ — ಅಗತ್ಯವಿದ್ದರೆ CPR ಪ್ರಾರಂಭಿಸಿ.", "ಸುಟ್ಟಗಾಯ ಚಿಕಿತ್ಸೆ ಮಾಡಿ ಮತ್ತು ಬೆಚ್ಚಗಿಡಿ."),
        dosEn = listOf("Switch off power before touching victim.", "Call 108 immediately.", "Treat burns with cool water."),
        dosKn = listOf("ಮುಟ್ಟುವ ಮೊದಲು ವಿದ್ಯುತ್ ಆಫ್ ಮಾಡಿ.", "ತಕ್ಷಣ 108 ಕರೆಮಾಡಿ.", "ಸುಟ್ಟಗಾಯವನ್ನು ತಂಪು ನೀರಿನಿಂದ ಚಿಕಿತ್ಸೆ ಮಾಡಿ."),
        dontsEn = listOf("Do NOT touch victim while power is on.", "Do NOT use wet hands.", "Do NOT ignore even minor shocks."),
        dontsKn = listOf("ವಿದ್ಯುತ್ ಇರುವಾಗ ಮುಟ್ಟಬೇಡಿ.", "ಒದ್ದೆ ಕೈಯಿಂದ ಮುಟ್ಟಬೇಡಿ.", "ಸಣ್ಣ ಆಘಾತವನ್ನೂ ನಿರ್ಲಕ್ಷಿಸಬೇಡಿ.")
    ),

    EmergencyGuide(
        id = "dog_bite", titleEn = "Dog Bite", titleKn = "ನಾಯಿ ಕಚ್ಚು", emoji = "🐕",
        stepsEn = listOf("Wash wound with soap and water for 15 mins.", "Apply antiseptic after washing.", "Cover with clean bandage.", "Visit doctor for anti-rabies injection.", "Report the dog to local authorities."),
        stepsKn = listOf("ಗಾಯವನ್ನು 15 ನಿಮಿಷ ಸಾಬೂನು ನೀರಿನಲ್ಲಿ ತೊಳೆಯಿರಿ.", "ತೊಳೆದ ನಂತರ ಆಂಟಿಸೆಪ್ಟಿಕ್ ಹಚ್ಚಿ.", "ಸ್ವಚ್ಛ ಪಟ್ಟಿಯಿಂದ ಕಟ್ಟಿ.", "ರೇಬೀಸ್ ವಿರೋಧಿ ಚುಚ್ಚುಮದ್ದಿಗೆ ವೈದ್ಯರನ್ನು ಕಾಣಿ.", "ನಾಯಿಯ ಬಗ್ಗೆ ಸ್ಥಳೀಯ ಅಧಿಕಾರಿಗಳಿಗೆ ತಿಳಿಸಿ."),
        dosEn = listOf("Wash wound with soap and water for 15 minutes.", "Get anti-rabies injection immediately.", "Visit doctor even for minor bites."),
        dosKn = listOf("15 ನಿಮಿಷ ಸಾಬೂನು ನೀರಿನಲ್ಲಿ ತೊಳೆಯಿರಿ.", "ತಕ್ಷಣ ರೇಬೀಸ್ ವಿರೋಧಿ ಚುಚ್ಚುಮದ್ದು ತೆಗೆದುಕೊಳ್ಳಿ.", "ಸಣ್ಣ ಕಚ್ಚಿನಿಂದಲೂ ವೈದ್ಯರನ್ನು ಕಾಣಿ."),
        dontsEn = listOf("Do NOT ignore a dog bite.", "Do NOT apply chili or turmeric.", "Do NOT delay anti-rabies vaccine."),
        dontsKn = listOf("ನಾಯಿ ಕಚ್ಚನ್ನು ನಿರ್ಲಕ್ಷಿಸಬೇಡಿ.", "ಮೆಣಸು ಅಥವಾ ಅರಿಸಿನ ಹಚ್ಚಬೇಡಿ.", "ರೇಬೀಸ್ ಲಸಿಕೆ ವಿಳಂಬಿಸಬೇಡಿ.")
    ),

    EmergencyGuide(
        id = "eye_injury", titleEn = "Eye Injury", titleKn = "ಕಣ್ಣಿನ ಗಾಯ", emoji = "👁️",
        stepsEn = listOf("Do not rub the eye.", "Flush with clean water for 15–20 minutes.", "Cover with clean cloth — do not apply pressure.", "Remove contact lenses if present.", "Seek medical help immediately."),
        stepsKn = listOf("ಕಣ್ಣನ್ನು ಉಜ್ಜಬೇಡಿ.", "15-20 ನಿಮಿಷ ಸ್ವಚ್ಛ ನೀರಿನಿಂದ ತೊಳೆಯಿರಿ.", "ಸ್ವಚ್ಛ ಬಟ್ಟೆಯಿಂದ ಮುಚ್ಚಿ — ಒತ್ತಡ ಹಾಕಬೇಡಿ.", "ಕಾಂಟ್ಯಾಕ್ಟ್ ಲೆನ್ಸ್ ಇದ್ದರೆ ತೆಗೆಯಿರಿ.", "ತಕ್ಷಣ ವೈದ್ಯಕೀಯ ಸಹಾಯ ಪಡೆಯಿರಿ."),
        dosEn = listOf("Flush with clean water immediately.", "Cover the eye gently without pressure.", "See a doctor as soon as possible."),
        dosKn = listOf("ತಕ್ಷಣ ಸ್ವಚ್ಛ ನೀರಿನಿಂದ ತೊಳೆಯಿರಿ.", "ಒತ್ತಡ ಇಲ್ಲದೆ ಕಣ್ಣು ಮುಚ್ಚಿ.", "ಶೀಘ್ರವಾಗಿ ವೈದ್ಯರನ್ನು ಕಾಣಿ."),
        dontsEn = listOf("Do NOT rub the eye.", "Do NOT apply eye drops without advice.", "Do NOT remove embedded objects."),
        dontsKn = listOf("ಕಣ್ಣನ್ನು ಉಜ್ಜಬೇಡಿ.", "ಸೂಚನೆ ಇಲ್ಲದೆ ಕಣ್ಣಿನ ಹನಿ ಹಾಕಬೇಡಿ.", "ಕಣ್ಣಲ್ಲಿ ಸಿಕ್ಕ ವಸ್ತು ತೆಗೆಯಬೇಡಿ.")
    ),

    EmergencyGuide(
        id = "heat_stroke", titleEn = "Heat Stroke", titleKn = "ಬಿಸಿ ಆಘಾತ", emoji = "☀️",
        stepsEn = listOf("Move to a cool, shaded area immediately.", "Remove excess clothing.", "Apply cool wet cloths to neck, armpits, groin.", "Give cool water to drink if conscious.", "Call 108 — heat stroke is life threatening."),
        stepsKn = listOf("ತಕ್ಷಣ ತಂಪಾದ ನೆರಳಿನ ಜಾಗಕ್ಕೆ ಸರಿಸಿ.", "ಹೆಚ್ಚಿನ ಬಟ್ಟೆ ತೆಗೆಯಿರಿ.", "ಕತ್ತು, ತೋಳಕಂಕುಳ, ತೊಡೆ ಸಂದಿಗೆ ತಂಪು ಬಟ್ಟೆ ಹಾಕಿ.", "ಪ್ರಜ್ಞೆ ಇದ್ದರೆ ತಂಪು ನೀರು ಕುಡಿಸಿ.", "108 ಕರೆಮಾಡಿ — ಇದು ಜೀವಕ್ಕೆ ಅಪಾಯಕಾರಿ."),
        dosEn = listOf("Move to cool area and apply cool cloths.", "Give cool water if conscious.", "Call 108 immediately."),
        dosKn = listOf("ತಂಪು ಜಾಗಕ್ಕೆ ಸರಿಸಿ ತಂಪು ಬಟ್ಟೆ ಹಾಕಿ.", "ಪ್ರಜ್ಞೆ ಇದ್ದರೆ ತಂಪು ನೀರು ಕೊಡಿ.", "ತಕ್ಷಣ 108 ಕರೆಮಾಡಿ."),
        dontsEn = listOf("Do NOT give water if unconscious.", "Do NOT use ice cold water — use cool water.", "Do NOT leave them in the sun."),
        dontsKn = listOf("ಪ್ರಜ್ಞೆ ಇಲ್ಲದಿದ್ದರೆ ನೀರು ಕೊಡಬೇಡಿ.", "ಮಂಜುಗಡ್ಡೆ ನೀರು ಬಳಸಬೇಡಿ — ತಂಪು ನೀರು ಬಳಸಿ.", "ಬಿಸಿಲಿನಲ್ಲಿ ಬಿಡಬೇಡಿ.")
    ),

    EmergencyGuide(
        id = "hypothermia", titleEn = "Hypothermia", titleKn = "ಅತಿಶೀತ", emoji = "🥶",
        stepsEn = listOf("Move to a warm, dry place.", "Remove wet clothing carefully.", "Wrap in blankets including head and neck.", "Give warm non-alcoholic drinks if conscious.", "Call 108 for severe hypothermia."),
        stepsKn = listOf("ಬೆಚ್ಚಗಿನ, ಒಣ ಜಾಗಕ್ಕೆ ಸರಿಸಿ.", "ಒದ್ದೆ ಬಟ್ಟೆ ಎಚ್ಚರಿಕೆಯಿಂದ ತೆಗೆಯಿರಿ.", "ತಲೆ ಮತ್ತು ಕತ್ತು ಸೇರಿ ಕಂಬಳಿಯಲ್ಲಿ ಸುತ್ತಿ.", "ಪ್ರಜ್ಞೆ ಇದ್ದರೆ ಬೆಚ್ಚಗಿನ ಮದ್ಯರಹಿತ ಪಾನೀಯ ಕೊಡಿ.", "ತೀವ್ರ ಅತಿಶೀತಕ್ಕೆ 108 ಕರೆಮಾಡಿ."),
        dosEn = listOf("Move to a warm dry place.", "Wrap in blankets including head.", "Give warm drinks if conscious."),
        dosKn = listOf("ಬೆಚ್ಚಗಿನ ಒಣ ಜಾಗಕ್ಕೆ ಸರಿಸಿ.", "ತಲೆ ಸೇರಿ ಕಂಬಳಿಯಲ್ಲಿ ಸುತ್ತಿ.", "ಪ್ರಜ್ಞೆ ಇದ್ದರೆ ಬೆಚ್ಚಗಿನ ಪಾನೀಯ ಕೊಡಿ."),
        dontsEn = listOf("Do NOT rub limbs vigorously.", "Do NOT give alcohol.", "Do NOT use direct heat like fire or heating pad."),
        dontsKn = listOf("ಕೈಕಾಲುಗಳನ್ನು ಜೋರಾಗಿ ಉಜ್ಜಬೇಡಿ.", "ಮದ್ಯ ಕೊಡಬೇಡಿ.", "ಬೆಂಕಿ ಅಥವಾ ಹೀಟಿಂಗ್ ಪ್ಯಾಡ್ ನೇರವಾಗಿ ಬಳಸಬೇಡಿ.")
    ),

    EmergencyGuide(
        id = "asthma", titleEn = "Asthma Attack", titleKn = "ಆಸ್ತಮಾ ದಾಳಿ", emoji = "🌬️",
        stepsEn = listOf("Help person sit upright and lean slightly forward.", "Give rescue inhaler (2 puffs) if available.", "Encourage slow, steady breathing.", "If no improvement in 15 mins, call 108.", "Keep them calm — anxiety worsens attack."),
        stepsKn = listOf("ವ್ಯಕ್ತಿಯನ್ನು ನೇರವಾಗಿ ಕೂರಿಸಿ ಮುಂದೆ ಸ್ವಲ್ಪ ಬಾಗಿಸಿ.", "ಇನ್ಹೇಲರ್ ಇದ್ದರೆ 2 ಪಫ್ ಕೊಡಿ.", "ನಿಧಾನ ಸ್ಥಿರ ಉಸಿರಾಟ ಪ್ರೋತ್ಸಾಹಿಸಿ.", "15 ನಿಮಿಷದಲ್ಲಿ ಸುಧಾರಣೆ ಇಲ್ಲದಿದ್ದರೆ 108 ಕರೆಮಾಡಿ.", "ಶಾಂತವಾಗಿಡಿ — ಆತಂಕ ಸ್ಥಿತಿ ಉಲ್ಬಣಿಸುತ್ತದೆ."),
        dosEn = listOf("Help them sit upright and stay calm.", "Give rescue inhaler immediately.", "Call 108 if no improvement."),
        dosKn = listOf("ನೇರವಾಗಿ ಕೂರಿಸಿ ಶಾಂತವಾಗಿಡಿ.", "ತಕ್ಷಣ ಇನ್ಹೇಲರ್ ಕೊಡಿ.", "ಸುಧಾರಣೆ ಇಲ್ಲದಿದ್ದರೆ 108 ಕರೆಮಾಡಿ."),
        dontsEn = listOf("Do NOT lay them flat.", "Do NOT leave them alone.", "Do NOT ignore worsening symptoms."),
        dontsKn = listOf("ಮಲಗಿಸಬೇಡಿ.", "ಒಬ್ಬಂಟಿಯಾಗಿ ಬಿಡಬೇಡಿ.", "ಉಲ್ಬಣಿಸುವ ರೋಗಲಕ್ಷಣ ನಿರ್ಲಕ್ಷಿಸಬೇಡಿ.")
    ),

    EmergencyGuide(
        id = "allergy", titleEn = "Severe Allergy", titleKn = "ತೀವ್ರ ಅಲರ್ಜಿ", emoji = "🤧",
        stepsEn = listOf("Remove or avoid the allergen immediately.", "Use EpiPen if available for anaphylaxis.", "Call 108 for severe reactions.", "Lay them flat with legs raised if dizzy.", "Monitor breathing and be ready for CPR."),
        stepsKn = listOf("ತಕ್ಷಣ ಅಲರ್ಜಿ ಕಾರಕ ವಸ್ತು ತೆಗೆಯಿರಿ.", "ತೀವ್ರ ಪ್ರತಿಕ್ರಿಯೆಗೆ EpiPen ಇದ್ದರೆ ಬಳಸಿ.", "ತೀವ್ರ ಪ್ರತಿಕ್ರಿಯೆಗೆ 108 ಕರೆಮಾಡಿ.", "ತಲೆ ತಿರುಗಿದರೆ ಕಾಲು ಎತ್ತಿ ಮಲಗಿಸಿ.", "ಉಸಿರಾಟ ಗಮನಿಸಿ CPR ಗೆ ಸಿದ್ಧರಾಗಿ."),
        dosEn = listOf("Remove the allergen source immediately.", "Use EpiPen if available.", "Call 108 for anaphylaxis."),
        dosKn = listOf("ತಕ್ಷಣ ಅಲರ್ಜಿ ಕಾರಕ ತೆಗೆಯಿರಿ.", "EpiPen ಇದ್ದರೆ ಬಳಸಿ.", "ತೀವ್ರ ಪ್ರತಿಕ್ರಿಯೆಗೆ 108 ಕರೆಮಾಡಿ."),
        dontsEn = listOf("Do NOT give antihistamines for anaphylaxis alone.", "Do NOT leave them unattended.", "Do NOT ignore throat swelling."),
        dontsKn = listOf("ತೀವ್ರ ಪ್ರತಿಕ್ರಿಯೆಗೆ ಕೇವಲ ಆಂಟಿಹಿಸ್ಟಮಿನ್ ಕೊಡಬೇಡಿ.", "ಒಂಟಿಯಾಗಿ ಬಿಡಬೇಡಿ.", "ಗಂಟಲು ಊತ ನಿರ್ಲಕ್ಷಿಸಬೇಡಿ.")
    ),

    EmergencyGuide(
        id = "head_injury", titleEn = "Head Injury", titleKn = "ತಲೆಯ ಗಾಯ", emoji = "🤕",
        stepsEn = listOf("Keep the person still — do not move their neck.", "Apply gentle pressure to stop bleeding.", "Watch for confusion, vomiting, or unequal pupils.", "Do NOT give painkillers — masks symptoms.", "Call 108 immediately for any head injury."),
        stepsKn = listOf("ವ್ಯಕ್ತಿಯನ್ನು ಸ್ಥಿರವಾಗಿಡಿ — ಕತ್ತನ್ನು ಅಲ್ಲಾಡಿಸಬೇಡಿ.", "ರಕ್ತ ನಿಲ್ಲಿಸಲು ಮೃದುವಾಗಿ ಒತ್ತಿ.", "ಗೊಂದಲ, ವಾಂತಿ ಅಥವಾ ಅಸಮಾನ ಕಣ್ಣಿನ ಬೆಳಕು ಗಮನಿಸಿ.", "ನೋವಿನ ಮಾತ್ರೆ ಕೊಡಬೇಡಿ — ರೋಗಲಕ್ಷಣ ಮರೆಮಾಚುತ್ತದೆ.", "ತಲೆ ಗಾಯಕ್ಕೆ ತಕ್ಷಣ 108 ಕರೆಮಾಡಿ."),
        dosEn = listOf("Keep the person still and calm.", "Monitor for confusion or vomiting.", "Call 108 for any significant head injury."),
        dosKn = listOf("ವ್ಯಕ್ತಿಯನ್ನು ಸ್ಥಿರ ಮತ್ತು ಶಾಂತವಾಗಿಡಿ.", "ಗೊಂದಲ ಅಥವಾ ವಾಂತಿ ಗಮನಿಸಿ.", "ತಲೆ ಗಾಯಕ್ಕೆ 108 ಕರೆಮಾಡಿ."),
        dontsEn = listOf("Do NOT move neck or spine.", "Do NOT give painkillers.", "Do NOT leave them alone after injury."),
        dontsKn = listOf("ಕತ್ತು ಅಥವಾ ಬೆನ್ನುಮೂಳೆ ಅಲ್ಲಾಡಿಸಬೇಡಿ.", "ನೋವಿನ ಮಾತ್ರೆ ಕೊಡಬೇಡಿ.", "ಗಾಯದ ನಂತರ ಒಂಟಿಯಾಗಿ ಬಿಡಬೇಡಿ.")
    ),

    EmergencyGuide(
        id = "road_accident", titleEn = "Road Accident", titleKn = "ರಸ್ತೆ ಅಪಘಾತ", emoji = "🚑",
        stepsEn = listOf("Ensure scene safety — turn on hazard lights.", "Call 108 immediately.", "Do NOT move the injured unless fire risk.", "Control bleeding with firm pressure.", "Keep victim warm and reassured until help arrives."),
        stepsKn = listOf("ಸ್ಥಳ ಸುರಕ್ಷಿತತೆ ಖಚಿತಪಡಿಸಿ — ಹ್ಯಾಜಾರ್ಡ್ ಲೈಟ್ ಹಾಕಿ.", "ತಕ್ಷಣ 108 ಕರೆಮಾಡಿ.", "ಬೆಂಕಿ ಅಪಾಯ ಇಲ್ಲದಿದ್ದರೆ ಗಾಯಾಳುವನ್ನು ಸರಿಸಬೇಡಿ.", "ಗಟ್ಟಿ ಒತ್ತಡದಿಂದ ರಕ್ತಸ್ರಾವ ನಿಯಂತ್ರಿಸಿ.", "ಸಹಾಯ ಬರುವವರೆಗೆ ಬೆಚ್ಚಗಿಡಿ ಮತ್ತು ಧೈರ್ಯ ತುಂಬಿ."),
        dosEn = listOf("Secure the scene and call 108.", "Control bleeding with pressure.", "Keep victim still and reassured."),
        dosKn = listOf("ಸ್ಥಳ ಸುರಕ್ಷಿತ ಮಾಡಿ 108 ಕರೆಮಾಡಿ.", "ಒತ್ತಡದಿಂದ ರಕ್ತಸ್ರಾವ ನಿಯಂತ್ರಿಸಿ.", "ಗಾಯಾಳುವನ್ನು ಸ್ಥಿರ ಮತ್ತು ಶಾಂತವಾಗಿಡಿ."),
        dontsEn = listOf("Do NOT move injured person unless necessary.", "Do NOT remove helmet if worn.", "Do NOT give food or water."),
        dontsKn = listOf("ಅಗತ್ಯವಿಲ್ಲದಿದ್ದರೆ ಗಾಯಾಳುವನ್ನು ಸರಿಸಬೇಡಿ.", "ಹೆಲ್ಮೆಟ್ ಧರಿಸಿದ್ದರೆ ತೆಗೆಯಬೇಡಿ.", "ಆಹಾರ ಅಥವಾ ನೀರು ಕೊಡಬೇಡಿ.")
    )
)