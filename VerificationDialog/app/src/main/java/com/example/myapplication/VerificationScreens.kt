package com.example.verificationui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun VerificationDemo() {
    var showBadDialog by remember { mutableStateOf(false) }
    var showGoodDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F8FB)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Button(
                onClick = { showBadDialog = true },
                modifier = Modifier.width(200.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE74C3C))
            ) {
                Text("❌ Bad Example")
            }

            Button(
                onClick = { showGoodDialog = true },
                modifier = Modifier.width(200.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2ECC71))
            ) {
                Text("✅ Good Example")
            }
        }
    }

    if (showBadDialog) {
        AlertDialog(
            onDismissRequest = { showBadDialog = false },
            confirmButton = {},
            text = { WrongVerificationCard(onClose = { showBadDialog = false }) },
            containerColor = Color.White,
            shape = RoundedCornerShape(24.dp)
        )
    }

    if (showGoodDialog) {
        AlertDialog(
            onDismissRequest = { showGoodDialog = false },
            confirmButton = {},
            text = { RightVerificationCard(onClose = { showGoodDialog = false }) },
            containerColor = Color.White,
            shape = RoundedCornerShape(24.dp)
        )
    }
}

@Composable
fun WrongVerificationCard(onClose: () -> Unit) {
    var code by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 8.dp)
            .background(Color.White),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Please check your e-mail", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        Text("We’ve sent a code to support@uxpeak.com", color = Color.Gray, fontSize = 14.sp)

        BasicTextField(
            value = code,
            onValueChange = { input ->
                if (input.length <= 6 && input.all { it.isDigit() }) code = input
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
                .background(Color.White)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = TextStyle(fontSize = 18.sp)
        )

        TextButton(onClick = { /* resend code */ }) {
            Text("Didn’t get a code? Click to resend", fontSize = 13.sp)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            OutlinedButton(onClick = { onClose() }) {
                Text("Cancel")
            }
            Button(onClick = { /* verify */ }) {
                Text("Verify")
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun RightVerificationCard(onClose: () -> Unit) {
    val focusManager = LocalFocusManager.current
    val focusRequesters = List(4) { FocusRequester() }

    var code by remember { mutableStateOf(List(4) { "" }) }
    var isVerified by remember { mutableStateOf(false) }
    var timer by remember { mutableStateOf(60) }
    var canResend by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    // Countdown timer for resend
    LaunchedEffect(Unit) {
        while (timer > 0) {
            delay(1000)
            timer--
        }
        canResend = true
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 8.dp)
            .background(Color.White),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Please check your e-mail", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        Text("We’ve sent a code to support@uxpeak.com", color = Color.Gray, fontSize = 14.sp)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            code.forEachIndexed { index, value ->
                var isFocused by remember { mutableStateOf(false) }

                val borderColor by animateColorAsState(
                    targetValue = if (isFocused) Color(0xFF2196F3) else Color.LightGray,
                    label = "focusAnimation"
                )

                BasicTextField(
                    value = value,
                    onValueChange = { input ->
                        if (input.length <= 1 && input.all { it.isDigit() }) {
                            val newCode = code.toMutableList()
                            newCode[index] = input
                            code = newCode

                            if (input.isNotEmpty() && index < 3) {
                                focusManager.moveFocus(FocusDirection.Next)
                            }
                        }
                    },
                    modifier = Modifier
                        .width(56.dp)
                        .height(56.dp)
                        .border(2.dp, borderColor, RoundedCornerShape(8.dp))
                        .background(Color.White)
                        .onFocusChanged { isFocused = it.isFocused }
                        .focusRequester(focusRequesters[index]),
                    textStyle = TextStyle(
                        textAlign = TextAlign.Center,
                        fontSize = 20.sp,
                        color = Color.Black
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    decorationBox = { innerTextField ->
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            innerTextField()
                        }
                    }
                )
            }
        }

        if (!isVerified) {
            if (canResend) {
                TextButton(onClick = {
                    timer = 30
                    canResend = false
                    coroutineScope.launch {
                        while (timer > 0) {
                            delay(1000)
                            timer--
                        }
                        canResend = true
                    }
                }) {
                    Text("Didn’t get a code? Click to resend", fontSize = 13.sp)
                }
            } else {
                Text("Resend available in ${timer}s", color = Color.Gray, fontSize = 13.sp)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedButton(onClick = { onClose() }) {
                    Text("Cancel")
                }
                Button(onClick = {
                    if (code.joinToString("") == "8411") { // giả lập đúng code
                        isVerified = true
                    }
                }) {
                    Text("Verify")
                }
            }
        } else {
            Text(
                "✅ Verify Success!",
                color = Color(0xFF2ECC71),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Button(onClick = onClose) {
                Text("Close")
            }
        }
    }
}
