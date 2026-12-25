package com.remindo.app.features.automation.presentation.familycare

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.remindo.app.common.designsystem.theme.RemindoFonts

private val FamilyPaper = Color(0xFFFADFB6)
private val FamilyBrown = Color(0xFF5B3A25)
private val FamilyCard = Color(0xFFFFEBD0)
private val FamilyInk = Color(0xFF514943)

@Composable
internal fun FamilyCareScreen(\n    onBack: () -> Unit,\n    onOpenTablets: () -> Unit,\n    onOpenReminders: () -> Unit\n) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FamilyPaper)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                Text("←", color = FamilyBrown, fontSize = 29.sp)
            }
            Text(
                text = "Family Care",
                color = FamilyBrown,
                fontFamily = RemindoFonts.Fredoka,
                fontSize = 25.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = FamilyCard),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("👨‍👩‍👧‍👦", fontSize = 48.sp)
                Text(
                    text = "Stay connected with your family",
                    color = FamilyBrown,
                    fontFamily = RemindoFonts.Fredoka,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Family Care is designed to help family members stay in sync by sharing important reminders and family photos across their devices.",
                    color = FamilyInk,
                    fontFamily = RemindoFonts.ComicNeue,
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        Text(
            text = "Your family space",
            color = FamilyBrown,
            fontFamily = RemindoFonts.Fredoka,
            fontSize = 19.sp,
            fontWeight = FontWeight.Medium
        )

        Card(
            modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenTablets),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = FamilyCard),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("💊", fontSize = 30.sp)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Tablets Reminder", color = FamilyBrown, fontFamily = RemindoFonts.Sniglet, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text("Open and manage shared tablet reminders.", color = FamilyInk, fontFamily = RemindoFonts.ComicNeue, fontSize = 14.sp)
                }
                Text("›", color = FamilyBrown, fontSize = 28.sp)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenReminders),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = FamilyCard),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("🔔", fontSize = 30.sp)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Normal Reminder", color = FamilyBrown, fontFamily = RemindoFonts.Sniglet, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text("Open and manage regular reminders.", color = FamilyInk, fontFamily = RemindoFonts.ComicNeue, fontSize = 14.sp)
                }
                Text("›", color = FamilyBrown, fontSize = 28.sp)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = FamilyCard),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Connect family devices",
                    color = FamilyBrown,
                    fontFamily = RemindoFonts.Sniglet,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Device pairing will let you invite family members into your shared Remindo space.",
                    color = FamilyInk,
                    fontFamily = RemindoFonts.ComicNeue,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = FamilyCard),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Shared reminders and photos",
                    color = FamilyBrown,
                    fontFamily = RemindoFonts.Sniglet,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Keep useful family reminders and memorable photos together in one shared space.",
                    color = FamilyInk,
                    fontFamily = RemindoFonts.ComicNeue,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            }
        }
        Spacer(Modifier.height(4.dp))
    }
}
