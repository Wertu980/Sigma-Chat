package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ChatViewModel
import com.example.data.Contact
import com.example.data.Message
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(viewModel: ChatViewModel, modifier: Modifier = Modifier) {
    val isRegistered by viewModel.isRegistered.collectAsStateWithLifecycle()
    val isUnlocked by viewModel.isUnlocked.collectAsStateWithLifecycle()
    val totpSecret by viewModel.totpSecret.collectAsStateWithLifecycle()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DarkCharcoal)
    ) {
        if (!isRegistered) {
            // Screen 1A: Setup Google Authenticator Screen
            TotpSetupScreen(
                secret = totpSecret,
                viewModel = viewModel,
                onRegisterSuccess = {}
            )
        } else if (!isUnlocked) {
            // Screen 1B: Unlock Password Screen
            TotpUnlockScreen(
                viewModel = viewModel
            )
        } else {
            // Main Dashboard Console
            ChatDashboard(viewModel = viewModel)
        }
    }
}

// -------------------------------------------------------------
// SCREEN 1A: Setup Google Authenticator
// -------------------------------------------------------------
@Composable
fun TotpSetupScreen(
    secret: String,
    viewModel: ChatViewModel,
    onRegisterSuccess: () -> Unit
) {
    var otpInput by remember { mutableStateOf("") }
    var errorState by remember { mutableStateOf(false) }
    val liveToken by viewModel.liveTotpCode.collectAsStateWithLifecycle()
    val timeRemaining by viewModel.totpTimeRemaining.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val qrUri = "otpauth://totp/CipherChat:salmanmohdahmad567%40gmail.com?secret=$secret&issuer=CipherChat"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        item {
            Spacer(modifier = Modifier.height(30.dp))
            Icon(
                imageVector = Icons.Filled.Shield,
                contentDescription = null,
                tint = CyberGreen,
                modifier = Modifier.size(56.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "CIPHER_SETUP_INIT",
                color = CyberGreen,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Secure Google Authenticator",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Enable 2FA. Link this secure device to your standard Google Authenticator to seal the local encrypted partition.",
                color = Color.Gray,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            Spacer(modifier = Modifier.height(24.dp))
        }

        // Animated Vector QR Code
        item {
            Box(
                modifier = Modifier
                    .size(200.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(LightSlate)
                    .border(2.dp, CyberGreen.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                // Vector Canvas drawing futuristic glowing security grid glyphs representing actual QR pattern
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val size = this.size.width
                    val cols = 8
                    val cellSize = size / cols
                    
                    // Draw alignment patterns (the classic QR corner squares)
                    // Top-Left
                    drawRect(color = CyberGreen, topLeft = Offset(0f, 0f), size = androidx.compose.ui.geometry.Size(cellSize*2.2f, cellSize*2.2f))
                    drawRect(color = LightSlate, topLeft = Offset(cellSize*0.4f, cellSize*0.4f), size = androidx.compose.ui.geometry.Size(cellSize*1.4f, cellSize*1.4f))
                    // Top-Right
                    drawRect(color = CyberGreen, topLeft = Offset(size - cellSize*2.2f, 0f), size = androidx.compose.ui.geometry.Size(cellSize*2.2f, cellSize*2.2f))
                    drawRect(color = LightSlate, topLeft = Offset(size - cellSize*1.8f, cellSize*0.4f), size = androidx.compose.ui.geometry.Size(cellSize*1.4f, cellSize*1.4f))
                    // Bottom-Left
                    drawRect(color = CyberGreen, topLeft = Offset(0f, size - cellSize*2.2f), size = androidx.compose.ui.geometry.Size(cellSize*2.2f, cellSize*2.2f))
                    drawRect(color = LightSlate, topLeft = Offset(cellSize*0.4f, size - cellSize*1.8f), size = androidx.compose.ui.geometry.Size(cellSize*1.4f, cellSize*1.4f))

                    // Draw random cyber matrix coordinates inside
                    val random = java.util.Random(secret.hashCode().toLong())
                    for (r in 0 until cols) {
                        for (c in 0 until cols) {
                            if ((r < 3 && c < 3) || (r < 3 && c >= cols - 3) || (r >= cols - 3 && c < 3)) {
                                continue // skip corner anchor boxes
                            }
                            if (random.nextBoolean()) {
                                drawRect(
                                    color = CyberGreen.copy(alpha = if (random.nextBoolean()) 0.9f else 0.5f),
                                    topLeft = Offset(c * cellSize + 2f, r * cellSize + 2f),
                                    size = androidx.compose.ui.geometry.Size(cellSize - 4f, cellSize - 4f)
                                )
                            }
                        }
                    }
                }
                
                // Overlay Scanning Laser bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(
                            Brush.linearGradient(
                                listOf(TechBlue, CyberGreen, TechBlue)
                            )
                        )
                        .align(Alignment.Center)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Copy Key Field
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = LightSlate),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        clipboardManager.setText(AnnotatedString(secret))
                        Toast
                            .makeText(context, "Secret copied to clipboard!", Toast.LENGTH_SHORT)
                            .show()
                        viewModel.addLog("Copied setup secret key: $secret")
                    }
                    .border(1.dp, MediumGray, RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("SECRET KEY (BASE32)", color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(secret, color = CyberGreen, fontFamily = FontFamily.Monospace, fontSize = 16.sp, letterSpacing = 2.sp)
                    }
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy key",
                        tint = CyberGreen,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            
            // Link button
            Button(
                onClick = {
                    clipboardManager.setText(AnnotatedString(qrUri))
                    Toast.makeText(context, "Full dynamic import URI copied!", Toast.LENGTH_SHORT).show()
                    viewModel.addLog("Copied full Google Authenticator setup URI.")
                },
                colors = ButtonDefaults.buttonColors(containerColor = LightSlate, contentColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Link, contentDescription = null, tint = TechBlue, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Copy Full QR Import URI")
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        // Code verification
        item {
            Text(
                "ENTER 6-DIGIT GOOGLE AUTH CODE",
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Monospace
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Textfield numeric input
            OutlinedTextField(
                value = otpInput,
                onValueChange = { input ->
                    if (input.length <= 6 && input.all { it.isDigit() }) {
                        otpInput = input
                        errorState = false
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("totp_setup_input"),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                placeholder = { Text("000 000", color = Color.DarkGray) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberGreen,
                    unfocusedBorderColor = MediumGray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                textStyle = LocalTextStyle.current.copy(
                    textAlign = TextAlign.Center,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    letterSpacing = 6.sp
                ),
                singleLine = true
            )

            if (errorState) {
                Text(
                    "Invalid validation code. Time-drift mismatch.",
                    color = WarningRed,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val success = viewModel.registerTotp(otpInput)
                    if (!success) {
                        errorState = true
                    } else {
                        onRegisterSuccess()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("totp_register_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberGreen,
                    contentColor = DarkCharcoal
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("VERIFY & REGISTER SECURITY", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }

        // Live simulator helper badge (Ensures immediate ease of testing!)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CyberGreen.copy(alpha = 0.08f)),
                border = BorderStroke(1.dp, CyberGreen.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        progress = { timeRemaining.toFloat() / 30f },
                        modifier = Modifier.size(28.dp),
                        color = TechBlue,
                        strokeWidth = 3.dp
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "LIVE INTEGRATED AUTHENTICATOR:",
                            color = TechBlue,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = liveToken,
                                color = Color.White,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                modifier = Modifier.clickable {
                                    otpInput = liveToken
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "(Tap to Auto-Fill)",
                                color = Color.Gray,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

// -------------------------------------------------------------
// SCREEN 1B: Unlock Password Screen
// -------------------------------------------------------------
@Composable
fun TotpUnlockScreen(
    viewModel: ChatViewModel
) {
    var otpInput by remember { mutableStateOf("") }
    var errorState by remember { mutableStateOf(false) }
    val liveToken by viewModel.liveTotpCode.collectAsStateWithLifecycle()
    val timeRemaining by viewModel.totpTimeRemaining.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Lock,
                contentDescription = null,
                tint = CyberGreen,
                modifier = Modifier.size(72.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "SECURED CONSOLE LOCKED",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                "Enter active TOTP security code from your smartphone's Google Authenticator database app.",
                color = Color.Gray,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(30.dp))

            OutlinedTextField(
                value = otpInput,
                onValueChange = { input ->
                    if (input.length <= 6 && input.all { it.isDigit() }) {
                        otpInput = input
                        errorState = false
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("totp_unlock_input"),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                placeholder = { Text("000 000", color = Color.DarkGray) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberGreen,
                    unfocusedBorderColor = MediumGray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                textStyle = LocalTextStyle.current.copy(
                    textAlign = TextAlign.Center,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    letterSpacing = 6.sp
                ),
                singleLine = true
            )

            if (errorState) {
                Text(
                    "Decryption Signature failed. Code invalid.",
                    color = WarningRed,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    val success = viewModel.unlockWithTotp(otpInput)
                    if (!success) {
                        errorState = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("totp_unlock_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberGreen,
                    contentColor = DarkCharcoal
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("UNSEAL CIPHER DATABASE", fontWeight = FontWeight.Bold)
            }
            
            Spacer(modifier = Modifier.height(32.dp))

            // Simulated dynamic authenticator for convenient quick-testing
            Card(
                colors = CardDefaults.cardColors(containerColor = CyberGreen.copy(alpha = 0.08f)),
                border = BorderStroke(1.dp, CyberGreen.copy(alpha = 0.20f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        progress = { timeRemaining.toFloat() / 30f },
                        modifier = Modifier.size(24.dp),
                        color = TechBlue,
                        strokeWidth = 2.5.dp
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            "SIMULATED KEY (TEST OVERRIDE):",
                            color = TechBlue,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = liveToken,
                                color = Color.White,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable {
                                    otpInput = liveToken
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "(Tap to fill / override)",
                                color = Color.Gray,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            
            // Hard Reset Trigger for safety/demo recycling
            Text(
                "Factory Reset System Keys",
                color = WarningRed.copy(alpha = 0.7f),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier
                    .clickable { viewModel.regenerateDeviceKeys() }
                    .padding(8.dp)
            )
        }
    }
}

// -------------------------------------------------------------
// SCREEN 2 & 3: Main Dynamic Chat Dashboard Container
// -------------------------------------------------------------
@Composable
fun ChatDashboard(viewModel: ChatViewModel) {
    val contacts by viewModel.contacts.collectAsStateWithLifecycle()
    val activeContactId by viewModel.activeContactId.collectAsStateWithLifecycle()
    val consoleLogs by viewModel.cryptoLogs.collectAsStateWithLifecycle()

    var showConsoleLogs by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        // App Header Bar
        TopAppBarConsole(
            viewModel = viewModel,
            onToggleConsole = { showConsoleLogs = !showConsoleLogs },
            consoleActive = showConsoleLogs
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            if (activeContactId == null) {
                // Render Conversation thread list
                ContactListScreen(
                    contacts = contacts,
                    onContactSelected = { viewModel.selectContact(it.id) }
                )
            } else {
                // Render Active specific chat room
                ChattingScreen(
                    viewModel = viewModel
                )
            }
        }

        // Animated expansion of sliding terminal logger trace logs
        AnimatedVisibility(
            visible = showConsoleLogs,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
        ) {
            CryptoConsoleTerminal(
                logs = consoleLogs,
                onClear = { viewModel.regenerateDeviceKeys() }
            )
        }
    }
}

@Composable
fun TopAppBarConsole(
    viewModel: ChatViewModel,
    onToggleConsole: () -> Unit,
    consoleActive: Boolean
) {
    val activeContactId by viewModel.activeContactId.collectAsStateWithLifecycle()

    Card(
        colors = CardDefaults.cardColors(containerColor = LightSlate),
        shape = RoundedCornerShape(0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (activeContactId != null) {
                        IconButton(
                            onClick = { viewModel.selectContact(null) },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back to chats", tint = Color.LightGray)
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            tint = CyberGreen,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }

                    Column {
                        Text(
                            text = "CIPHERCHAT // E2EE",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(CyberGreen)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "GCM-128 TUNNEL SECURE",
                                color = CyberGreen,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Terminal console toggle badge
                    IconButton(
                        onClick = onToggleConsole,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeveloperMode,
                            contentDescription = "Show trace",
                            tint = if (consoleActive) TechBlue else Color.LightGray
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // Seal button
                    IconButton(
                        onClick = { viewModel.lockDatabase() },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PowerSettingsNew,
                            contentDescription = "Session locking",
                            tint = WarningRed
                        )
                    }
                }
            }
            HorizontalDivider(color = MediumGray)
        }
    }
}

// -------------------------------------------------------------
// CHAT THREADS LIST SCREEN
// -------------------------------------------------------------
@Composable
fun ContactListScreen(
    contacts: List<Contact>,
    onContactSelected: (Contact) -> Unit
) {
    if (contacts.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Outlined.Forum, contentDescription = null, tint = Color.DarkGray, modifier = Modifier.size(64.dp))
                Spacer(modifier = Modifier.height(12.dp))
                Text("Zero Secure Sessions Found", color = Color.Gray, fontSize = 14.sp)
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text(
                text = "ACTIVE END-TO-END PEERS",
                color = Color.Gray,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
            )
        }

        items(contacts) { contact ->
            if (contact.isSelf) return@items // skip rendering self user as chat contact
            
            val initial = contact.name.take(1)
            val color = try { Color(android.graphics.Color.parseColor(contact.avatarColorHex)) } catch (e: Exception) { CyberGreen }

            Card(
                onClick = { onContactSelected(contact) },
                colors = CardDefaults.cardColors(containerColor = LightSlate),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("contact_item_${contact.id}")
                    .border(1.dp, MediumGray.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(color.copy(alpha = 0.15f))
                            .border(1.dp, color, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initial,
                            color = color,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = contact.name,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Key, contentDescription = null, tint = TechBlue, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "SECURE",
                                    color = TechBlue,
                                    fontSize = 9.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "Fingerprint: " + contact.publicKey.take(15) + "...",
                            color = Color.Gray,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Default.ArrowForwardIos,
                        contentDescription = "Enter chats",
                        tint = Color.DarkGray,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------
// CHAT DETAILED DIALOG
// -------------------------------------------------------------
@Composable
fun ChattingScreen(
    viewModel: ChatViewModel
) {
    val activeContact by viewModel.activeContact.collectAsStateWithLifecycle()
    val messages by viewModel.activeMessages.collectAsStateWithLifecycle()
    val typingContact by viewModel.typingContactName.collectAsStateWithLifecycle()

    var showAttachMenu by remember { mutableStateOf(false) }
    var userMessageText by remember { mutableStateOf("") }
    
    // Multi-media Attachments sheets/dialog
    var showSketchPad by remember { mutableStateOf(false) }
    val isRecordingVoice by viewModel.isRecording.collectAsStateWithLifecycle()
    val recordingDuration by viewModel.recordingDuration.collectAsStateWithLifecycle()

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    // Scroll to latest message
    LaunchedEffect(messages.size, typingContact) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    if (activeContact == null) return

    Column(modifier = Modifier.fillMaxSize()) {
        
        // Active Chat Header bar
        ContactHeaderBar(contact = activeContact!!, typingContact = typingContact)

        // Messages Box and scroll list
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(DarkCharcoal)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages) { message ->
                    MessageBubbleRow(
                        message = message,
                        sharedSecret = activeContact!!.sharedSecret,
                        viewModel = viewModel
                    )
                }
                
                if (typingContact != null) {
                    item {
                        TypingIndicatorBubble(name = typingContact!!)
                    }
                }
            }
        }

        // Multimedia Attachments panel if recording/options active
        if (isRecordingVoice) {
            VoiceRecordingSimulatorLayout(
                viewModel = viewModel,
                durationSeconds = recordingDuration
            )
        }

        // Expanded Attachment Menu Sheet
        AnimatedVisibility(visible = showAttachMenu) {
            MultimediaOptionBar(
                onAttachSketch = {
                    showSketchPad = true
                    showAttachMenu = false
                },
                onAttachVoice = {
                    viewModel.startRecordingVoice()
                    showAttachMenu = false
                },
                onSelectAsset = { assetName ->
                    viewModel.sendMessage(
                        text = "Encrypted Vault Asset: $assetName",
                        attachmentType = "IMAGE_ASSET",
                        attachmentData = assetName
                    )
                    showAttachMenu = false
                }
            )
        }

        // Dynamic Chat message Input Box Bar
        ChatInputBar(
            value = userMessageText,
            onValueChange = { userMessageText = it },
            onSend = {
                if (userMessageText.trim().isNotEmpty()) {
                    viewModel.sendMessage(userMessageText.trim())
                    userMessageText = ""
                }
            },
            onToggleAttach = { showAttachMenu = !showAttachMenu },
            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
        )
    }

    // Drawing Canvas overlay pad
    if (showSketchPad) {
        SketchPadSheet(
            onDismiss = { showSketchPad = false },
            onSaveSketch = { coordinatesJson ->
                viewModel.sendSketch(coordinatesJson)
                showSketchPad = false
            }
        )
    }
}

@Composable
fun ContactHeaderBar(contact: Contact, typingContact: String?) {
    val color = try { Color(android.graphics.Color.parseColor(contact.avatarColorHex)) } catch (e: Exception) { CyberGreen }
    
    Card(
        colors = CardDefaults.cardColors(containerColor = LightSlate),
        shape = RoundedCornerShape(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.15f))
                    .border(1.dp, color, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(contact.name.take(1), color = color, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(contact.name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(
                    text = if (typingContact != null) "Typing encrypted message..." else contact.status,
                    color = if (typingContact != null) CyberGreen else Color.Gray,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = if (typingContact != null) FontWeight.SemiBold else FontWeight.Normal
                )
            }
        }
        HorizontalDivider(color = MediumGray)
    }
}

// -------------------------------------------------------------
// CHAT INPUT COMPONENT
// -------------------------------------------------------------
@Composable
fun ChatInputBar(
    value: String,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit,
    onToggleAttach: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = LightSlate),
        shape = RoundedCornerShape(0.dp),
        modifier = modifier
    ) {
        Column {
            HorizontalDivider(color = MediumGray)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onToggleAttach,
                    modifier = Modifier
                        .size(42.dp)
                        .testTag("attach_multimedia_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.AddCircleOutline,
                        contentDescription = "Attach multimedia",
                        tint = TechBlue
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                OutlinedTextField(
                    value = value,
                    onValueChange = onValueChange,
                    placeholder = { Text("E2EE MESSAGE...", color = Color.DarkGray, fontSize = 13.sp) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(max = 120.dp)
                        .testTag("chat_input_textfield"),
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = TechBlue.copy(alpha = 0.8f),
                        unfocusedBorderColor = MediumGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedContainerColor = DarkCharcoal,
                        unfocusedContainerColor = DarkCharcoal
                    ),
                    textStyle = TextStyle(fontSize = 14.sp),
                    singleLine = false,
                    maxLines = 4
                )

                Spacer(modifier = Modifier.width(6.dp))

                IconButton(
                    onClick = onSend,
                    enabled = value.trim().isNotEmpty(),
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(if (value.trim().isNotEmpty()) CyberGreen else MediumGray)
                        .testTag("send_msg_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "Send",
                        tint = if (value.trim().isNotEmpty()) DarkCharcoal else Color.Gray,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------
// SECURE MESSAGING BUBBLE ROW
// -------------------------------------------------------------
@Composable
fun MessageBubbleRow(
    message: Message,
    sharedSecret: String,
    viewModel: ChatViewModel
) {
    var expandedCryptInfo by remember { mutableStateOf(false) }
    
    // On-the-fly true decryption rendering
    val decryptedText = remember(message.id) {
        viewModel.decryptMessage(message, sharedSecret)
    }

    val alignment = if (message.isIncoming) Alignment.CenterStart else Alignment.CenterEnd
    val bubbleColor = if (message.isIncoming) LightSlate else CyberGreen.copy(alpha = 0.12f)
    val borderColor = if (message.isIncoming) MediumGray else CyberGreen.copy(alpha = 0.45f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        contentAlignment = alignment
    ) {
        Column(
            horizontalAlignment = if (message.isIncoming) Alignment.Start else Alignment.End,
            modifier = Modifier.widthIn(max = 290.dp)
        ) {
            // Main Bubble Card
            Card(
                onClick = { expandedCryptInfo = !expandedCryptInfo },
                colors = CardDefaults.cardColors(containerColor = bubbleColor),
                shape = RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 16.dp,
                    bottomStart = if (message.isIncoming) 4.dp else 16.dp,
                    bottomEnd = if (message.isIncoming) 16.dp else 4.dp
                ),
                border = BorderStroke(1.dp, borderColor)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    // Render multimedia according to type
                    when (message.attachmentType) {
                        "SKETCH" -> {
                            SketchThumbnailCanvas(pathsString = message.attachmentData)
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                        "VOICE" -> {
                            VoiceMemoPlaybackRow(voiceData = message.attachmentData, viewModel = viewModel)
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                        "IMAGE_ASSET" -> {
                            ImageAttachmentLayout(assetName = message.attachmentData)
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }

                    // Text display
                    Text(
                        text = decryptedText,
                        color = Color.White,
                        fontSize = 14.sp
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.align(Alignment.End),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(message.timestamp)),
                            color = Color.Gray,
                            fontSize = 9.sp
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = if (message.isIncoming) Icons.Default.Check else Icons.Default.DoneAll,
                            contentDescription = "Message status",
                            tint = if (message.isIncoming) Color.Gray else CyberGreen,
                            modifier = Modifier.size(11.dp)
                        )
                    }
                }
            }

            // Cryptographic Inspector Dropdown Panel
            AnimatedVisibility(visible = expandedCryptInfo) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkCharcoal),
                    border = BorderStroke(1.dp, TechBlue.copy(alpha = 0.40f)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = TechBlue, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("E2EE CIPHER PACKAGE INSPECTOR", color = TechBlue, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "ALGORITHM: AES/GCM/NoPadding (128-bit)",
                            color = Color.LightGray,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "IV: " + message.iv,
                            color = Color.Yellow,
                            fontSize = 8.sp,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "CIPHER: " + message.cipherText,
                            color = WarningRed,
                            fontSize = 8.sp,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// ADVANCED MULTIMEDIA COMPONENT 1: Vector-Based Drawing Board
// -------------------------------------------------------------
@Composable
fun SketchPadSheet(
    onDismiss: () -> Unit,
    onSaveSketch: (String) -> Unit
) {
    // Keep track of line collections
    var currentPath = remember { mutableStateOf<List<Offset>>(emptyList()) }
    var allPaths = remember { mutableStateListOf<List<Offset>>() }
    var selectedColor by remember { mutableStateOf(CyberGreen) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    // Stringify points list coordinates into standard E2E vector data representation
                    // format: X,Y,ColorHex;X,Y,ColorHex|X,Y,ColorHex...
                    val colorHex = "#" + Integer.toHexString(selectedColor.value.toInt()).uppercase()
                    val pathString = allPaths.joinToString("|") { path ->
                        path.joinToString(";") { "${it.x.toInt()},${it.y.toInt()}" }
                    } + if (currentPath.value.isNotEmpty()) {
                        "|" + currentPath.value.joinToString(";") { "${it.x.toInt()},${it.y.toInt()}" }
                    } else ""
                    onSaveSketch("$colorHex||$pathString")
                },
                colors = ButtonDefaults.buttonColors(containerColor = CyberGreen, contentColor = DarkCharcoal)
            ) {
                Text("Send Secure Sketch", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.Gray)
            }
        },
        title = {
            Text("Create Vector Sketch (E2EE)", color = Color.White, fontSize = 16.sp, fontFamily = FontFamily.Monospace)
        },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Draw freehand with your finger. Your strokes are fully encrypted into standard base64 data blocks.", color = Color.Gray, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(12.dp))

                // Brush color controller bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val colors = listOf(CyberGreen, TechBlue, WarningRed, Color.White, Color.Yellow)
                    colors.forEach { brushColor ->
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(brushColor)
                                .border(
                                    if (selectedColor == brushColor) 2.dp else 0.dp,
                                    Color.White,
                                    CircleShape
                                )
                                .clickable { selectedColor = brushColor }
                        )
                    }
                    IconButton(
                        onClick = {
                            allPaths.clear()
                            currentPath.value = emptyList()
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Clear board", tint = WarningRed)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Real-time gesture Canvas board
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(DarkCharcoal)
                        .border(1.dp, MediumGray, RoundedCornerShape(12.dp))
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = { offset ->
                                    currentPath.value = listOf(offset)
                                },
                                onDragEnd = {
                                    if (currentPath.value.isNotEmpty()) {
                                        allPaths.add(currentPath.value)
                                        currentPath.value = emptyList()
                                    }
                                },
                                onDragCancel = {
                                    currentPath.value = emptyList()
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    currentPath.value = currentPath.value + change.position
                                }
                            )
                        }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // Render past vectors
                        allPaths.forEach { path ->
                            if (path.size > 1) {
                                val drawPath = Path().apply {
                                    moveTo(path[0].x, path[0].y)
                                    for (i in 1 until path.size) {
                                        lineTo(path[i].x, path[i].y)
                                    }
                                }
                                drawPath(
                                    path = drawPath,
                                    color = selectedColor,
                                    style = Stroke(width = 6f, cap = StrokeCap.Round)
                                )
                            }
                        }

                        // Render active drawn paths
                        if (currentPath.value.size > 1) {
                            val activePath = Path().apply {
                                moveTo(currentPath.value[0].x, currentPath.value[0].y)
                                for (i in 1 until currentPath.value.size) {
                                    lineTo(currentPath.value[i].x, currentPath.value[i].y)
                                }
                            }
                            drawPath(
                                path = activePath,
                                color = selectedColor,
                                style = Stroke(width = 6f, cap = StrokeCap.Round)
                            )
                        }
                    }
                }
            }
        },
        containerColor = LightSlate,
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
fun SketchThumbnailCanvas(pathsString: String) {
    // Decodes path positions and reconstruct drawing vectors
    val parts = pathsString.split("||")
    if (parts.size < 2) return
    val selectedBrushColor = try { Color(android.graphics.Color.parseColor(parts[0])) } catch (e: Exception) { CyberGreen }
    val pathsRaw = parts[1].split("|")

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(DarkCharcoal)
            .border(1.dp, MediumGray, RoundedCornerShape(8.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            pathsRaw.forEach { rawLine ->
                val pointsRaw = rawLine.split(";")
                if (pointsRaw.size > 1) {
                    val path = Path()
                    var first = true
                    pointsRaw.forEach { rawPoint ->
                        val coords = rawPoint.split(",")
                        if (coords.size == 2) {
                            val x = coords[0].toFloatOrNull() ?: 0f
                            val y = coords[1].toFloatOrNull() ?: 0f
                            // Scale down coordinate matrices based on viewport drawing scales
                            val scaleX = x * (size.width / 340f) // raw dynamic scale fit
                            val scaleY = y * (size.height / 240f)
                            if (first) {
                                path.moveTo(scaleX, scaleY)
                                first = false
                            } else {
                                path.lineTo(scaleX, scaleY)
                            }
                        }
                    }
                    drawPath(
                        path = path,
                        color = selectedBrushColor,
                        style = Stroke(width = 4f, cap = StrokeCap.Round)
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------
// ADVANCED MULTIMEDIA COMPONENT 2: Audio Voice Recording Slider
// -------------------------------------------------------------
@Composable
fun VoiceRecordingSimulatorLayout(
    viewModel: ChatViewModel,
    durationSeconds: Int
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = LightSlate),
        shape = RoundedCornerShape(0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Bouncing flashing recording beacon
                val infiniteTransition = rememberInfiniteTransition()
                val pulseState by infiniteTransition.animateFloat(
                    initialValue = 0.3f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(600, easing = LinearEasing),
                        repeatMode = RepeatMode.Reverse
                    )
                )
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(WarningRed.copy(alpha = pulseState))
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "RECORDING E2EE VOICE: ${durationSeconds}s",
                    color = WarningRed,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }

            IconButton(
                onClick = { viewModel.stopAndSendVoice() },
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(WarningRed)
            ) {
                Icon(Icons.Default.Stop, contentDescription = null, tint = Color.White)
            }
        }
        
        // Dynamic simulated soundwave frequency visualizer row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .padding(start = 12.dp, end = 12.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val random = java.util.Random()
            (1..24).forEach { _ ->
                val h = random.nextInt(30) + 5
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(h.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(WarningRed)
                )
            }
        }
    }
}

@Composable
fun VoiceMemoPlaybackRow(
    voiceData: String,
    viewModel: ChatViewModel
) {
    val items = voiceData.split("|")
    val durationText = if (items.isNotEmpty()) items[0] + "s" else "Voice Memo"
    val waves = if (partsCount(items) > 1) items[1].split(",") else emptyList()

    var isPlaying by remember { mutableStateOf(false) }
    var playbackProgress by remember { mutableStateOf(0f) }

    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            playbackProgress = 0f
            while (playbackProgress < 1f) {
                delay(200)
                playbackProgress += 0.05f
            }
            isPlaying = false
            playbackProgress = 0f
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = { isPlaying = !isPlaying },
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(TechBlue)
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = null,
                tint = DarkCharcoal,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text("E2EE AUDIO INTERCEPT ($durationText)", color = TechBlue, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
            
            Spacer(modifier = Modifier.height(6.dp))
            
            // Draw matching mini soundwave frequencies
            Row(
                modifier = Modifier.fillMaxWidth().height(20.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                waves.forEachIndexed { idx, waveHeight ->
                    val hInt = waveHeight.toIntOrNull() ?: 15
                    val activeIndex = (playbackProgress * waves.size).toInt()
                    val barColor = if (isPlaying && idx < activeIndex) TechBlue else Color.DarkGray
                    
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(hInt.dp)
                            .clip(RoundedCornerShape(1.dp))
                            .background(barColor)
                    )
                }
            }
        }
    }
}

fun partsCount(list: List<String>): Int = list.size

// -------------------------------------------------------------
// ADVANCED MULTIMEDIA COMPONENT 3: Security Assets Attached
// -------------------------------------------------------------
@Composable
fun ImageAttachmentLayout(assetName: String) {
    LocalContext.current
    val color = when (assetName) {
        "MASTER-SHIELD" -> WarningRed
        "SECURE-KEY-VAULT" -> TechBlue
        "LOCAL-DECRYPTOR-GLYPH" -> CyberGreen
        else -> Color.Yellow
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.08f))
            .border(1.dp, color.copy(alpha = 0.40f), RoundedCornerShape(10.dp))
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = when (assetName) {
                    "MASTER-SHIELD" -> Icons.Default.Security
                    "SECURE-KEY-VAULT" -> Icons.Default.VpnKey
                    "LOCAL-DECRYPTOR-GLYPH" -> Icons.Default.SettingsSuggest
                    else -> Icons.Default.Layers
                },
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(54.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                assetName,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace
            )
            Text(
                "VERIFIED BINARY CONTAINER SEALED",
                color = color,
                fontSize = 8.sp,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

// -------------------------------------------------------------
// ADVANCED MULTIMEDIA SHEET ATTACHMENTS SELECTOR MENU
// -------------------------------------------------------------
@Composable
fun MultimediaOptionBar(
    onAttachSketch: () -> Unit,
    onAttachVoice: () -> Unit,
    onSelectAsset: (String) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = LightSlate),
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                "SECURED ENVELOPE MULTIMEDIA",
                color = Color.LightGray,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                OptionIconItem(
                    icon = Icons.Outlined.Brush,
                    label = "Sketch Pad",
                    color = CyberGreen,
                    onClick = onAttachSketch
                )
                OptionIconItem(
                    icon = Icons.Outlined.Mic,
                    label = "Voice Memo",
                    color = WarningRed,
                    onClick = onAttachVoice
                )
                OptionIconItem(
                    icon = Icons.Outlined.Shield,
                    label = "Shield Block",
                    color = TechBlue,
                    onClick = { onSelectAsset("MASTER-SHIELD") }
                )
                OptionIconItem(
                    icon = Icons.Outlined.Key,
                    label = "Key Vault",
                    color = Color.Yellow,
                    onClick = { onSelectAsset("SECURE-KEY-VAULT") }
                )
            }
        }
    }
}

@Composable
fun OptionIconItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .padding(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.12f))
                .border(1.dp, color.copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = color, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = label, color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}

// -------------------------------------------------------------
// SECURE BOUNCING DOTS TYPING BUBBLE
// -------------------------------------------------------------
@Composable
fun TypingIndicatorBubble(name: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.Start
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = LightSlate),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, MediumGray)
        ) {
            Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$name is digitizing...",
                    color = CyberGreen,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp
                )
            }
        }
    }
}

// -------------------------------------------------------------
// SECURITY CRYPTO TERMINAL DEBUG LOGGER VIEW
// -------------------------------------------------------------
@Composable
fun CryptoConsoleTerminal(
    logs: List<String>,
    onClear: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DarkCharcoal),
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp)
            .border(BorderStroke(2.dp, Brush.verticalGradient(listOf(TechBlue, Color.Transparent))), RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Terminal, contentDescription = null, tint = TerminalGreen, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "CRYPTOGRAPHY LIVE AUDIT CONSOLE",
                        color = TerminalGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
                
                // Clear keys resets
                Text(
                    "RESET KEYS",
                    color = WarningRed,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier
                        .clickable { onClear() }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = MediumGray)
            
            Spacer(modifier = Modifier.height(6.dp))
            
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(LightSlate.copy(alpha = 0.5f))
                    .border(1.dp, Color.DarkGray, RoundedCornerShape(4.dp))
                    .padding(6.dp)
            ) {
                if (logs.isEmpty()) {
                    item {
                        Text(
                            "Waiting for cryptographic pipelines...",
                            color = Color.DarkGray,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp
                        )
                    }
                } else {
                    items(logs) { log ->
                        Text(
                            text = log,
                            color = TerminalGreen,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            lineHeight = 13.sp
                        )
                    }
                }
            }
        }
    }
}
