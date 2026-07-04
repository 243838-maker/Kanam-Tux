package com.example.myapplication.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.*

@Composable
fun ScreenContainer(onBack: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    Box(modifier = Modifier.fillMaxSize().background(BgLight).imePadding()) {
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(contentAlignment = Alignment.TopCenter) {
                HeaderCanvas(modifier = Modifier.height(240.dp).fillMaxWidth())
                Card(modifier = Modifier.padding(top = 180.dp, bottom = 32.dp).padding(horizontal = 24.dp), shape = RoundedCornerShape(32.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(8.dp)) {
                    Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        if (onBack != null) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clickable { onBack() }.padding(bottom = 16.dp)) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp)); Text("Volver", color = Color.Gray, fontWeight = FontWeight.Medium)
                            }
                        }
                        content()
                    }
                }
            }
        }
    }
}

@Composable
fun HeaderCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width; val h = size.height; drawRect(color = HeaderGreen)
        val path = Path().apply { moveTo(0f, h * 0.75f); cubicTo(w * 0.25f, h * 0.65f, w * 0.45f, h * 0.95f, w * 0.65f, h * 0.8f); cubicTo(w * 0.85f, h * 0.7f, w, h * 0.9f, w, h * 0.85f); lineTo(w, h); lineTo(0f, h); close() }
        drawPath(path, WaveGreen.copy(alpha = 0.4f))
        val dropX = w / 2; val dropY = h / 2 - 10.dp.toPx()
        val dropPath = Path().apply { moveTo(dropX, dropY - 27.dp.toPx()); cubicTo(dropX + 18.dp.toPx(), dropY + 12.dp.toPx(), dropX + 18.dp.toPx(), dropY + 27.dp.toPx(), dropX, dropY + 27.dp.toPx()); cubicTo(dropX - 18.dp.toPx(), dropY + 27.dp.toPx(), dropX - 18.dp.toPx(), dropY + 12.dp.toPx(), dropX, dropY - 27.dp.toPx()); close() }
        drawPath(dropPath, WaterBlue); drawCircle(Color.White.copy(alpha = 0.5f), 4.dp.toPx(), Offset(dropX, dropY + 8.dp.toPx()))
    }
}

@Composable
fun StylizedDrop() {
    Box(Modifier.size(80.dp).background(WaterBlue.copy(alpha = 0.1f), CircleShape), Alignment.Center) {
        Canvas(Modifier.size(40.dp)) {
            val w = size.width; val h = size.height; val p = Path().apply { moveTo(w/2, 0f); cubicTo(w, h*0.7f, w, h, w/2, h); cubicTo(0f, h, 0f, h*0.7f, w/2, 0f); close() }
            drawPath(p, WaterBlue)
        }
    }
}

@Composable
fun CustomTextField(
    v: String,
    onV: (String) -> Unit,
    l: String,
    p: String,
    i: ImageVector,
    isP: Boolean = false,
    error: String? = null
) {
    var passwordVisible by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(
            text = l,
            color = DarkGreen,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            modifier = Modifier.padding(bottom = 4.dp)
        )

        TextField(
            value = v,
            onValueChange = onV,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(p, color = Color.Gray) },
            leadingIcon = { Icon(i, null, tint = HeaderGreen) },
            trailingIcon = {
                if (isP) {
                    val icon = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(icon, null, tint = Color.Gray)
                    }
                }
            },
            visualTransformation = if (isP && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = if (isP) KeyboardType.Password else KeyboardType.Text),
            shape = RoundedCornerShape(16.dp),
            isError = error != null,
            colors = TextFieldDefaults.colors(
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                errorTextColor = Color.Black,
                focusedContainerColor = TextFieldBg,
                unfocusedContainerColor = TextFieldBg,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                errorContainerColor = TextFieldBg,
                errorIndicatorColor = Color.Red,
                cursorColor = DarkGreen,
                errorCursorColor = Color.Red
            )
        )

        if (error != null) {
            Text(
                text = error,
                color = Color.Red,
                fontSize = 12.sp,
                modifier = Modifier.padding(start = 8.dp, top = 4.dp)
            )
        }
    }
}

@Composable
fun CustomButton(t: String, onClick: () -> Unit, enabled: Boolean = true) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().height(56.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = HeaderGreen,
            disabledContainerColor = Color.Gray
        )
    ) {
        Text(t, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
    }
}

@Composable
fun PaginationDots(sI: Int) {
    Row(Modifier.padding(top = 24.dp), Arrangement.Center) {
        repeat(3) { i -> Box(Modifier.padding(4.dp).size(if (i == sI) 10.dp else 8.dp).background(if (i == sI) HeaderGreen else Color.LightGray, CircleShape)) }
    }
}

fun isPasswordValid(password: String): Boolean {
    val hasMinLength = password.length >= 6
    val hasUppercase = password.any { it.isUpperCase() }
    val hasNumber = password.any { it.isDigit() }
    return hasMinLength && hasUppercase && hasNumber
}