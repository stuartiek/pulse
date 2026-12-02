package com.example.pulse.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.pulse.model.ServiceStatus

@Composable
fun ServiceStatusCard(
    service: ServiceStatus,
    OnPinToggle: () -> Unit,
    modifier: Modifier = Modifier,
    onCardClick: () -> Unit = {}
) {
    val (backgroundColor, textColor) = when (service.status.uppercase()) {
        "OPERATIONAL" -> Color(0xFFE8F5E9) to Color(0xFF2E7D32)
        "DEGRADED" -> Color(0xFFFFF3E0) to Color(0xFFE65100)
        "OUTAGE" -> Color(0xFFFFEBEE) to Color(0xFFC62828)
        else -> Color(0xFFEEEEEE) to Color(0xFF424242)
    }

    Card(
        onClick = onCardClick,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = service.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = service.description,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    color = backgroundColor,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = service.status,
                        color = textColor,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            IconButton(onClick = OnPinToggle) {
                Icon(
                    imageVector = if (service.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                    contentDescription = "Pin Service"
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ServiceStatusCardPreview() {
    ServiceStatusCard(
        service = ServiceStatus(
            id = "1",
            name = "Authentication Service",
            description = "Handles user logins and OAuth2 tokens",
            status = "OPERATIONAL",
            isPinned = true
        ),
        OnPinToggle = {}
    )
}