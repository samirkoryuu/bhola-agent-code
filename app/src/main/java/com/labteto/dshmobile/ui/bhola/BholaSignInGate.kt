package com.labteto.dshmobile.ui.bhola

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.labteto.dshmobile.R

@Composable
fun BholaSignInGate(onSignedIn: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BholaColors.Background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Image(
            painter = painterResource(id = R.drawable.koryuu_mascot),
            contentDescription = "Koryuu mascot",
            modifier = Modifier.size(112.dp),
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Bhola Code",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = BholaColors.TextPrimary,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Plan free. Code real apps on your phone.",
            style = MaterialTheme.typography.bodyLarge,
            color = BholaColors.TextMuted,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(32.dp))
        Button(
            onClick = onSignedIn,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = BholaColors.Cyan,
                contentColor = BholaColors.Background,
            ),
        ) {
            Text("Continue with Google", fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = onSignedIn,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, BholaColors.Border),
        ) {
            Text("Create Account", color = BholaColors.TextPrimary)
        }
        Spacer(Modifier.height(12.dp))
        TextButton(onClick = onSignedIn) {
            Text("Dev Sign-In (Mock)", color = BholaColors.Cyan)
        }
    }
}
