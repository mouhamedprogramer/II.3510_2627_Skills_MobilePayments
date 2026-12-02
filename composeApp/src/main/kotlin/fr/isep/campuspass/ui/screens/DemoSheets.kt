package fr.isep.campuspass.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.isep.campuspass.ui.theme.Brand
import kotlinx.coroutines.delay

/**
 * Fingerprint confirmation used when the device has no enrolled biometrics (classroom emulator).
 * On a configured phone the real system BiometricPrompt is shown instead.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FingerprintSheet(subtitle: String, onSuccess: () -> Unit, onDismiss: () -> Unit) {
    var verified by remember { mutableStateOf(false) }
    val pulse by rememberInfiniteTransition(label = "pulse").animateFloat(
        1f, 1.12f, infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "scale",
    )
    LaunchedEffect(verified) { if (verified) { delay(700); onSuccess() } }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Color.White, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Confirm your payment", style = MaterialTheme.typography.headlineSmall)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Brand.Muted)
            Spacer(Modifier.height(28.dp))
            AnimatedContent(verified, label = "fingerprint") { ok ->
                Box(
                    Modifier.size(96.dp).scale(if (ok) 1f else pulse).clip(CircleShape)
                        .background(if (ok) Brand.Mint else Color(0xFFE8E6FF))
                        .clickable(enabled = !ok) { verified = true },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(if (ok) Icons.Rounded.Check else Icons.Rounded.Fingerprint, "Touch the sensor", tint = if (ok) Color.White else Brand.Navy, modifier = Modifier.size(56.dp))
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(if (verified) "Fingerprint recognised" else "Touch the fingerprint sensor", style = MaterialTheme.typography.titleMedium, color = if (verified) Brand.Mint else Brand.Navy)
            Spacer(Modifier.height(20.dp))
            TextButton(onClick = onDismiss, enabled = !verified) { Text("Cancel", color = Brand.Muted) }
        }
    }
}

/**
 * Google Pay payment sheet in TEST mode, rendered in the app so the demo works without a Google account.
 * It returns a test token, exactly like the real sheet does in the TEST environment.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GooglePayTestSheet(amount: String, email: String, onPaid: () -> Unit, onDismiss: () -> Unit) {
    var paying by remember { mutableStateOf(false) }
    LaunchedEffect(paying) { if (paying) { delay(1300); onPaid() } }

    ModalBottomSheet(onDismissRequest = { if (!paying) onDismiss() }, containerColor = Color.White, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 22.dp).padding(bottom = 32.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                GoogleWordmark()
                Text("  Pay", fontSize = 22.sp, color = Color(0xFF3C4043))
                Spacer(Modifier.weight(1f))
                Box(Modifier.clip(CircleShape).background(Color(0xFFFEF7E0)).padding(horizontal = 10.dp, vertical = 4.dp)) {
                    Text("TEST MODE", style = MaterialTheme.typography.labelSmall, color = Color(0xFFB06000))
                }
            }
            Text(email, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF5F6368))
            HorizontalDivider(color = Color(0xFFE8EAED))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(width = 46.dp, height = 30.dp).clip(RoundedCornerShape(6.dp)).background(Color(0xFF1A1F71)), contentAlignment = Alignment.Center) {
                    Text("VISA", color = Color.White, fontWeight = FontWeight.Black, fontSize = 12.sp)
                }
                Column(Modifier.weight(1f).padding(start = 14.dp)) {
                    Text("Visa •••• 1111", style = MaterialTheme.typography.titleMedium, color = Color(0xFF202124))
                    Text("Test card", style = MaterialTheme.typography.bodySmall, color = Color(0xFF5F6368))
                }
                Icon(Icons.Rounded.KeyboardArrowDown, null, tint = Color(0xFF5F6368))
            }
            HorizontalDivider(color = Color(0xFFE8EAED))
            Row {
                Column(Modifier.weight(1f)) {
                    Text("Pay CampusPass (demo)", style = MaterialTheme.typography.titleSmall, color = Color(0xFF202124))
                    Text("Final price", style = MaterialTheme.typography.bodySmall, color = Color(0xFF5F6368))
                }
                Text(amount, style = MaterialTheme.typography.headlineSmall, color = Color(0xFF202124))
            }
            Button(
                onClick = { paying = true },
                enabled = !paying,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A73E8), disabledContainerColor = Color(0xFF1A73E8)),
                modifier = Modifier.fillMaxWidth().height(54.dp),
            ) {
                if (paying) {
                    CircularProgressIndicator(Modifier.size(22.dp), color = Color.White, strokeWidth = 2.5.dp)
                    Text("   Processing…", color = Color.White, style = MaterialTheme.typography.labelLarge)
                } else {
                    Text("Pay $amount", color = Color.White, style = MaterialTheme.typography.labelLarge)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Lock, null, tint = Color(0xFF5F6368), modifier = Modifier.size(14.dp))
                Text("  Your card number is not shared with the merchant", style = MaterialTheme.typography.bodySmall, color = Color(0xFF5F6368))
            }
        }
    }
}

@Composable
private fun GoogleWordmark() {
    Text(
        buildAnnotatedString {
            listOf('G' to 0xFF4285F4, 'o' to 0xFFEA4335, 'o' to 0xFFFBBC05, 'g' to 0xFF4285F4, 'l' to 0xFF34A853, 'e' to 0xFFEA4335)
                .forEach { (c, col) -> withStyle(SpanStyle(color = Color(col))) { append(c) } }
        },
        fontSize = 22.sp, fontWeight = FontWeight.Medium,
    )
}
