package com.example.antrianshimazaya.screen

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.antrianshimazaya.data.model.Puskesmas
import com.example.antrianshimazaya.data.navigation.Screen
import com.example.antrianshimazaya.data.network.Result
import com.example.antrianshimazaya.screen.viewmodel.LoginViewModel
import com.pixplicity.easyprefs.library.Prefs
import org.koin.androidx.compose.koinViewModel

// ── Palette (dark – sama dengan HomeScreen) ───────────────────────────────────
private val Ink        = Color(0xFF0D0D0D)
private val Slate      = Color(0xFF1A1A2E)
private val Surface    = Color(0xFF16213E)
private val Card       = Color(0xFF1E2A45)
private val Accent     = Color(0xFF00C9A7)
private val AccentSoft = Color(0x2200C9A7)
private val TextPrim   = Color(0xFFF0F4F8)
private val TextSec    = Color(0xFF8A9BB0)
private val Warning    = Color(0xFFFFB347)
private val Danger     = Color(0xFFFF6B6B)

// Border & field helpers
private val FieldBorder      = Color(0xFF2A3A55)
private val FieldBorderFocus = Accent
private val FieldBorderError = Danger

// ── Data ──────────────────────────────────────────────────────────────────────
val daftarPuskesmas = listOf(
    Puskesmas("PKM001", "Puskesmas Pagaruyung",     "Pagaruyung",     "https://simazaya-pagaruyung.tanahdatar.go.id"),
    Puskesmas("PKM002", "Puskesmas Lintau Buo",     "Lintau Buo",     "https://simazaya-lintaubuo.tanahdatar.go.id"),
    Puskesmas("PKM003", "Puskesmas Padang Ganting", "Padang Ganting", "https://simazaya-padangganting.tanahdatar.go.id"),
)

// ── Reusable field ────────────────────────────────────────────────────────────
@Composable
private fun DarkField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    leadingIcon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    error: String = "",
    trailingIcon: (@Composable () -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    readOnly: Boolean = false,
    placeholder: String = "",
) {
    val focused = remember { mutableStateOf(false) }
    val borderColor = when {
        error.isNotEmpty() -> FieldBorderError
        focused.value      -> FieldBorderFocus
        else               -> FieldBorder
    }

    Column(modifier = modifier) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextSec,
            letterSpacing = 0.5.sp,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            readOnly = readOnly,
            placeholder = { Text(placeholder, color = TextSec.copy(alpha = .5f), fontSize = 14.sp) },
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            singleLine = true,
            isError = error.isNotEmpty(),
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { focused.value = it.isFocused },
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                // container
                focusedContainerColor   = Card,
                unfocusedContainerColor = Card,
                errorContainerColor     = Card,
                // border
                focusedBorderColor   = borderColor,
                unfocusedBorderColor = borderColor,
                errorBorderColor     = FieldBorderError,
                errorTextColor     = TextPrim,
                // text & cursor
                focusedTextColor   = TextPrim,
                unfocusedTextColor = TextPrim,
                cursorColor        = Accent,
                // icons
                focusedLeadingIconColor   = Accent,
                unfocusedLeadingIconColor = TextSec,
                errorLeadingIconColor     = Danger,
                focusedTrailingIconColor  = TextSec,
                unfocusedTrailingIconColor= TextSec,
            )
        )
        AnimatedVisibility(visible = error.isNotEmpty()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 4.dp, start = 4.dp)
            ) {
                Icon(Icons.Filled.ErrorOutline, null, tint = Danger, modifier = Modifier.size(13.dp))
                Spacer(Modifier.width(4.dp))
                Text(error, color = Danger, fontSize = 12.sp)
            }
        }
    }
}

// ── Screen ────────────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    navController: NavController,
    viewModel: LoginViewModel = koinViewModel(),
    onLoginSuccess: (username: String, puskesmas: Puskesmas) -> Unit = { _, _ -> }
) {
    val loginState by viewModel.loginData.observeAsState()
    val isLoading = loginState is Result.Loading

    var username          by remember { mutableStateOf("") }
    var password          by remember { mutableStateOf("") }
    var passwordVisible   by remember { mutableStateOf(false) }
    var selectedPuskesmas by remember { mutableStateOf<Puskesmas?>(null) }
    var dropdownExpanded  by remember { mutableStateOf(false) }
    var usernameError     by remember { mutableStateOf("") }
    var passwordError     by remember { mutableStateOf("") }
    var puskesmasError    by remember { mutableStateOf("") }

    fun validate(): Boolean {
        var ok = true
        usernameError  = if (username.isBlank())       { ok = false; "Username tidak boleh kosong" } else ""
        passwordError  = if (password.length < 6)      { ok = false; "Password minimal 6 karakter" } else ""
        puskesmasError = if (selectedPuskesmas == null) { ok = false; "Pilih puskesmas terlebih dahulu" } else ""
        return ok
    }

    LaunchedEffect(loginState) {
        when (val r = loginState) {
            is Result.Success -> {
                selectedPuskesmas?.let { onLoginSuccess(r.value.toString(), it) }
                navController.navigate(Screen.HomeScreen)
            }
            is Result.Error -> {
                passwordError = r.throwable.message ?: "Login gagal. Periksa kembali data Anda."
            }
            else -> Unit
        }
    }

    // ── Root ──────────────────────────────────────────────────────────────────
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Ink, Slate, Surface)))
    ) {

        // Decorative glow orb top-right
        Box(
            modifier = Modifier
                .size(260.dp)
                .offset(x = 100.dp, y = (-60).dp)
                .align(Alignment.TopEnd)
                .background(
                    Brush.radialGradient(listOf(AccentSoft, Color.Transparent)),
                    shape = CircleShape
                )
        )
        // Decorative glow orb bottom-left
        Box(
            modifier = Modifier
                .size(200.dp)
                .offset(x = (-60).dp, y = 60.dp)
                .align(Alignment.BottomStart)
                .background(
                    Brush.radialGradient(listOf(Color(0x11FFB347), Color.Transparent)),
                    shape = CircleShape
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(64.dp))

            // ── Brand Header ──────────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Card)
                    .border(1.5.dp, Accent.copy(alpha = .35f), RoundedCornerShape(22.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.MedicalServices,
                    contentDescription = "Logo",
                    tint = Accent,
                    modifier = Modifier.size(38.dp)
                )
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = "ANTRIAN",
                color = Accent,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 3.sp
            )
            Text(
                text = "Shimazaya",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrim
            )
            Text(
                text = "Sistem Antrian Puskesmas",
                fontSize = 13.sp,
                color = TextSec,
                modifier = Modifier.padding(top = 3.dp)
            )

            Spacer(Modifier.height(32.dp))

            // ── Form Card ─────────────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Card)
                    .border(1.dp, FieldBorder, RoundedCornerShape(20.dp))
                    .padding(24.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {

                    // Header
                    Column {
                        Text(
                            "Masuk ke Akun",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrim
                        )
                        Text(
                            "Pilih puskesmas dan masukkan kredensial Anda",
                            fontSize = 13.sp,
                            color = TextSec,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }

                    HorizontalDivider(color = FieldBorder, thickness = 0.5.dp)

                    // ── Pilih Puskesmas ───────────────────────────────────────
                    Column {
                        Text(
                            "PUSKESMAS",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextSec,
                            letterSpacing = 0.5.sp,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                        ExposedDropdownMenuBox(
                            expanded = dropdownExpanded,
                            onExpandedChange = { dropdownExpanded = it }
                        ) {
                            OutlinedTextField(
                                value = selectedPuskesmas?.nama ?: "",
                                onValueChange = {},
                                readOnly = true,
                                placeholder = {
                                    Text("Pilih puskesmas Anda", color = TextSec.copy(alpha = .5f), fontSize = 14.sp)
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Outlined.LocalHospital, null,
                                        tint = if (selectedPuskesmas != null) Accent else TextSec,
                                        modifier = Modifier.size(20.dp)
                                    )
                                },
                                trailingIcon = {
                                    Icon(
                                        if (dropdownExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                        null,
                                        tint = TextSec,
                                        modifier = Modifier.size(20.dp)
                                    )
                                },
                                isError = puskesmasError.isNotEmpty(),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().menuAnchor(),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor    = Surface,
                                    unfocusedContainerColor  = Surface,
                                    errorContainerColor      = Surface,
                                    focusedBorderColor   = if (puskesmasError.isNotEmpty()) Danger else Accent,
                                    unfocusedBorderColor = if (puskesmasError.isNotEmpty()) Danger else FieldBorder,
                                    errorBorderColor     = Danger,
                                    focusedTextColor     = TextPrim,
                                    unfocusedTextColor   = TextPrim,
                                    cursorColor          = Accent,
                                    focusedLeadingIconColor    = Accent,
                                    unfocusedLeadingIconColor  = TextSec,
                                    focusedTrailingIconColor   = TextSec,
                                    unfocusedTrailingIconColor = TextSec,
                                )
                            )

                            ExposedDropdownMenu(
                                expanded = dropdownExpanded,
                                onDismissRequest = { dropdownExpanded = false },
                                modifier = Modifier
                                    .background(Card)
                                    .border(1.dp, FieldBorder, RoundedCornerShape(12.dp))
                            ) {
                                daftarPuskesmas.forEachIndexed { idx, pkm ->
                                    val isSelected = selectedPuskesmas == pkm
                                    DropdownMenuItem(
                                        text = {
                                            Column(modifier = Modifier.padding(vertical = 2.dp)) {
                                                Text(
                                                    pkm.nama,
                                                    fontSize = 14.sp,
                                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                                    color = if (isSelected) Accent else TextPrim
                                                )
                                                Text(
                                                    "Kec. ${pkm.kecamatan}",
                                                    fontSize = 12.sp,
                                                    color = if (isSelected) Accent.copy(alpha = .7f) else TextSec
                                                )
                                            }
                                        },
                                        leadingIcon = {
                                            Box(
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isSelected) AccentSoft else Surface),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    Icons.Outlined.Place, null,
                                                    tint = if (isSelected) Accent else TextSec,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        },
                                        trailingIcon = if (isSelected) ({
                                            Icon(
                                                Icons.Filled.Check, null,
                                                tint = Accent,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }) else null,
                                        onClick = {
                                            selectedPuskesmas = pkm
                                            puskesmasError = ""
                                            dropdownExpanded = false
                                        },
                                        colors = MenuDefaults.itemColors(
                                            textColor = TextPrim,
                                        ),
                                        modifier = Modifier.background(
                                            if (isSelected) AccentSoft else Color.Transparent
                                        )
                                    )
                                    if (idx < daftarPuskesmas.lastIndex)
                                        HorizontalDivider(
                                            color = FieldBorder,
                                            thickness = 0.5.dp,
                                            modifier = Modifier.padding(horizontal = 16.dp)
                                        )
                                }
                            }
                        }
                        AnimatedVisibility(visible = puskesmasError.isNotEmpty()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                            ) {
                                Icon(Icons.Filled.ErrorOutline, null, tint = Danger, modifier = Modifier.size(13.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(puskesmasError, color = Danger, fontSize = 12.sp)
                            }
                        }
                    }

                    // ── Username ──────────────────────────────────────────────
                    DarkField(
                        value = username,
                        onValueChange = { username = it; usernameError = "" },
                        label = "USERNAME",
                        placeholder = "Masukkan username Anda",
                        error = usernameError,
                        leadingIcon = {
                            Icon(Icons.Outlined.Person, null, modifier = Modifier.size(20.dp))
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                    )

                    // ── Password ──────────────────────────────────────────────
                    DarkField(
                        value = password,
                        onValueChange = { password = it; passwordError = "" },
                        label = "PASSWORD",
                        placeholder = "Masukkan password Anda",
                        error = passwordError,
                        leadingIcon = {
                            Icon(Icons.Outlined.Lock, null, modifier = Modifier.size(20.dp))
                        },
                        trailingIcon = {
                            IconButton(
                                onClick = { passwordVisible = !passwordVisible },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                    if (passwordVisible) "Sembunyikan" else "Tampilkan",
                                    tint = TextSec,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None
                        else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )

                    // ── Login Button ──────────────────────────────────────────
                    Button(
                        onClick = {
                            if (validate()) {
                                selectedPuskesmas?.let { Prefs.putString("base_url", it.baseUrl) }
                                viewModel.login(username, password)
                            }
                        },
                        enabled = !isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor         = Accent,
                            contentColor           = TextPrim,
                            disabledContainerColor = Accent.copy(alpha = 0.4f),
                            disabledContentColor   = TextPrim.copy(alpha = 0.5f)
                        )
                    ) {
                        AnimatedContent(targetState = isLoading, label = "btn") { loading ->
                            if (loading) {
                                CircularProgressIndicator(
                                    color = TextPrim,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Filled.Login, null, modifier = Modifier.size(18.dp))
                                    Text(
                                        "Masuk",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.5.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // ── Footer ────────────────────────────────────────────────────────
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Outlined.Shield, null, tint = TextSec, modifier = Modifier.size(13.dp))
                Text("Sistem dilindungi enkripsi SSL", fontSize = 12.sp, color = TextSec)
            }

            Spacer(Modifier.height(8.dp))

            Text(
                "© 2025 Dinas Kesehatan Tanah Datar",
                fontSize = 11.sp,
                color = TextSec.copy(alpha = 0.5f)
            )

            Spacer(Modifier.height(40.dp))
        }
    }
}