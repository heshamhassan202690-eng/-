package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.components.PanelCard
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.SecondaryActionButton
import com.example.ui.components.TagPill
import com.example.ui.theme.AmberPremium
import com.example.ui.theme.AmberSurface
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.SkyLight
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

private val freeFeatures = listOf(
    "Personal question bank & explanations",
    "Pomodoro focus timer & session log",
    "Study planner with native date/time picker",
    "Active-recall flashcard decks"
)

private val proFeatures = listOf(
    "Full curated premium question bank",
    "Unlimited timed mock exams",
    "Advanced learning-gap analytics",
    "Smart revision & error tracking",
    "Spaced repetition scheduling",
    "Downloadable study guides"
)

@Composable
fun MembershipScreen() {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(AmberSurface),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WorkspacePremium,
                        contentDescription = null,
                        tint = AmberPremium,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Text("MEDICORE MEMBERSHIP", style = MaterialTheme.typography.labelMedium, color = SkyLight)
                Text(
                    text = "Unlock your full potential",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Premium access is activated only after verified server-side payment confirmation.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Free Plan
        item {
            PanelCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Free", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    Text("EGP 0", style = MaterialTheme.typography.displaySmall, color = TextPrimary)
                    Text("Start building a consistent study routine.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    freeFeatures.forEach { feat ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(18.dp))
                            Text(feat, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    SecondaryActionButton(
                        text = "Current starter plan",
                        enabled = false,
                        onClick = {},
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Pro Plan
        item {
            PanelCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = SkyPrimary.copy(alpha = 0.45f)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("Pro", style = MaterialTheme.typography.titleLarge, color = TextPrimary, fontWeight = FontWeight.Bold)
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = SkyLight, modifier = Modifier.size(18.dp))
                        }
                        TagPill(text = "PREMIUM", color = AmberPremium, backgroundColor = AmberSurface)
                    }
                    Text("Set by platform owner", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                    Text("Monthly / semester / annual plans.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    proFeatures.forEach { feat ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = SkyLight, modifier = Modifier.size(18.dp))
                            Text(feat, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    PrimaryActionButton(
                        text = "Payment integration required",
                        enabled = false,
                        onClick = {},
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Outlined.Shield, contentDescription = null, tint = TextMuted, modifier = Modifier.size(15.dp))
                        Text(
                            text = "No payments are simulated. Configure verified billing before accepting charges.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}
