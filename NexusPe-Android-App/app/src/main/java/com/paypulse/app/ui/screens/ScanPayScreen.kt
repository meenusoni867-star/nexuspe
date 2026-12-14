package com.paypulse.app.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.paypulse.app.domain.TransactionType
import com.paypulse.app.ui.theme.PulseAccent
import com.paypulse.app.ui.theme.PulsePurpleDark

@Composable
fun ScanPayScreen(
    onQrScanned: (name: String, upiId: String, amount: String, note: String, type: TransactionType) -> Unit
) {
    var torchOn by remember { mutableStateOf(false) }
    val infiniteTransition = rememberInfiniteTransition(label = "scan")
    val lineOffset by infiniteTransition.animateFloat(
        initialValue = 16f,
        targetValue = 216f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laser"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF14111D))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Scan any UPI QR",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White
            )
            IconButton(onClick = { torchOn = !torchOn }) {
                Icon(
                    imageVector = if (torchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                    contentDescription = "Toggle Torch",
                    tint = Color.White
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(240.dp)
                    .border(3.dp, PulseAccent, RoundedCornerShape(24.dp))
                    .background(PulsePurpleDark.copy(alpha = 0.35f), RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.TopCenter
            ) {
                Icon(
                    imageVector = Icons.Rounded.QrCode2,
                    contentDescription = "QR Viewfinder",
                    tint = Color.White.copy(alpha = 0.25f),
                    modifier = Modifier
                        .size(160.dp)
                        .align(Alignment.Center)
                )
                Box(
                    modifier = Modifier
                        .offset(y = lineOffset.dp)
                        .fillMaxWidth(0.86f)
                        .height(3.dp)
                        .background(Color(0xFF22D3EE))
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "CameraX + ML Kit QR Scanner Preview (Demo Mode)",
                color = Color.White.copy(alpha = 0.75f),
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Simulate a merchant QR scan:",
                color = Color.White.copy(alpha = 0.85f),
                style = MaterialTheme.typography.labelMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(
                    onClick = { onQrScanned("Chai Wala", "chaiwala@ybl", "30000", "Chai Wala Payment", TransactionType.SENT) },
                    label = { Text("Chai Wala ₹30,000") }
                )
                AssistChip(
                    onClick = { onQrScanned("Jaipur Metro", "jmrcl.upi@sbi", "35", "Metro Ticket", TransactionType.SENT) },
                    label = { Text("Metro ₹35") }
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { onQrScanned("Sharma Kirana", "sharmakirana@ybl", "240", "Groceries", TransactionType.SENT) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Simulate Merchant QR Pay")
            }
        }
    }
}
