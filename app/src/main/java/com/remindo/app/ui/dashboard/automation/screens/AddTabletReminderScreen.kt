package com.remindo.app.features.automation.presentation.screens.tablets

import androidx.compose.ui.unit.sp

import com.remindo.app.common.designsystem.theme.RemindoFonts

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.remindo.app.common.designsystem.components.CalendarDateField
import com.remindo.app.common.designsystem.components.combineCalendarDateAndTime
import com.remindo.app.common.designsystem.components.SwipeActionButton
import com.remindo.app.common.designsystem.components.Timewheel
import com.remindo.app.domain.automation.model.AutomationItem
import com.remindo.app.domain.automation.policy.tablets.TabletMealTimingPolicy
import com.remindo.app.features.automation.presentation.tablets.TabletMealTimingSelector
import java.text.DateFormat
import java.util.Date
import java.util.Calendar
import java.util.UUID

private val TabletAddBg=Color(0xFFFADFB6)
private val TabletAddInk=Color(0xFF302216)
private val TabletFieldInk=Color(0xFF17130F)
private val TabletFieldShape=RoundedCornerShape(14.dp)

@Composable
fun AddTabletReminderScreen(item: AutomationItem?, onBack:()->Unit, onSave:(AutomationItem)->Unit, onDelete:(String)->Unit) {
    var name by remember(item?.id){ mutableStateOf(item?.title.orEmpty()) }
    var selectedDate by remember(item?.id){ mutableStateOf(item?.startAt ?: System.currentTimeMillis()) }
    var hour by remember(item?.id){ mutableStateOf(item?.hour ?: 7) }
    var minute by remember(item?.id){ mutableStateOf(item?.minute ?: 0) }
    var hasTime by remember(item?.id){ mutableStateOf(item!=null) }
    var selectedFollowUps by remember(item?.id){ mutableStateOf(item?.followUpMinutes.orEmpty().filter { it in 5..30 && it % 5 == 0 }.distinct().sorted()) }
    var meal by remember(item?.id){ mutableStateOf(item?.mealTiming.orEmpty()) }
    var error by remember(item?.id){ mutableStateOf<String?>(null) }
    var pending by remember(item?.id){ mutableStateOf<AutomationItem?>(null) }
    val options=TabletMealTimingPolicy.availableOptions(hour)
    Column(Modifier.fillMaxSize().background(TabletAddBg).padding(20.dp), verticalArrangement=Arrangement.spacedBy(16.dp)) {
        Box(modifier=Modifier.fillMaxWidth(), contentAlignment=Alignment.Center) {
            IconButton(onClick=onBack, modifier=Modifier.align(Alignment.CenterStart)){
                Text("←", color = TabletAddInk, fontFamily = RemindoFonts.App, fontSize = 28.sp)
            }
            Text(if(item==null) "Add Tablets Reminder" else "Edit Tablets Reminder", color=TabletAddInk, style=MaterialTheme.typography.titleLarge, fontWeight=FontWeight.Bold, fontFamily=RemindoFonts.Fredoka)
        }
        Text("Tablet Name", color=TabletAddInk, style=MaterialTheme.typography.titleMedium, fontWeight=FontWeight.SemiBold, fontFamily=RemindoFonts.Sniglet)
        Box(
            modifier=Modifier.fillMaxWidth().height(48.dp)
                .border(1.2.dp,TabletFieldInk,TabletFieldShape)
                .padding(horizontal=14.dp),
            contentAlignment=Alignment.CenterStart
        ) {
            if(name.isEmpty()) {
                Text("Enter tablet name",color=TabletFieldInk.copy(alpha=0.55f),fontSize=15.sp,fontFamily=RemindoFonts.Sniglet)
            }
            BasicTextField(
                value=name,
                onValueChange={name=it;error=null},
                modifier=Modifier.fillMaxWidth(),
                singleLine=true,
                textStyle=TextStyle(fontFamily=RemindoFonts.Sniglet,fontSize=15.sp,color=Color.Black),
                cursorBrush=SolidColor(Color.Black)
            )
        }
        Text("Date", color=TabletAddInk, style=MaterialTheme.typography.titleMedium, fontWeight=FontWeight.SemiBold, fontFamily=RemindoFonts.Sniglet)
        CalendarDateField(selectedDateMillis=selectedDate,onDateSelected={selectedDate=it;error=null},fontFamily=RemindoFonts.Sniglet)
        Text("Time", color=TabletAddInk, style=MaterialTheme.typography.titleMedium, fontWeight=FontWeight.SemiBold, fontFamily=RemindoFonts.Sniglet)
        Timewheel(
            hour24=hour,
            minute=minute,
            isEmpty=!hasTime,
            modifier=Modifier.fillMaxWidth().height(48.dp),
            selectedDateMillis=selectedDate,
            allowPastTime=false,
            fieldShape=TabletFieldShape,
            fieldBorderColor=TabletFieldInk,
            fieldFontFamily=RemindoFonts.Sniglet,
            alignFieldTextStart=true,
            onChange={h,m->hour=h;minute=m;hasTime=true;if(TabletMealTimingPolicy.availableOptions(h).none{it==meal})meal="";error=null}
        )
        if (hasTime && options.isNotEmpty()) {
            TabletMealTimingSelector(
                options=options,
                selectedTiming=meal,
                fontFamily=RemindoFonts.Sniglet,
                onSelectionChanged={ meal=it; error=null }
            )
        }
        if (hasTime && meal.isNotBlank()) {
            Text("If you missed the Reminder, Remind again",color=TabletAddInk,style=MaterialTheme.typography.titleSmall,fontWeight=FontWeight.SemiBold,fontFamily=RemindoFonts.Sniglet)
            val followUpBaseMillis = combineCalendarDateAndTime(selectedDate,hour,minute)
            val followUpLabels = (1..6).map { step ->
                val followUpCalendar = Calendar.getInstance().apply {
                    timeInMillis = followUpBaseMillis
                    add(Calendar.MINUTE,step*5)
                }
                step*5 to DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(followUpCalendar.timeInMillis))
            }
            followUpLabels.chunked(3).forEach { rowItems ->
                Row(modifier=Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    rowItems.forEach { (offset,label) ->
                        val selected = offset in selectedFollowUps
                        Box(
                            modifier=Modifier.weight(1f).height(42.dp)
                                .background(if(selected) Color(0x1FF28C28) else Color.Transparent,RoundedCornerShape(10.dp))
                                .border(if(selected) 2.dp else 1.dp,if(selected) Color(0xFFF28C28) else TabletAddInk.copy(alpha=0.65f),RoundedCornerShape(10.dp))
                                .clickable { selectedFollowUps = if(selected) selectedFollowUps-offset else (selectedFollowUps+offset).distinct().sorted() },
                            contentAlignment=Alignment.Center
                        ) {
                            Text(label,color=TabletAddInk,fontSize=14.sp,fontFamily=RemindoFonts.Sniglet,fontWeight=if(selected) FontWeight.Bold else FontWeight.Medium,textAlign=TextAlign.Center)
                        }
                    }
                }
            }
        }
        error?.let{Text(it,color=Color(0xFFB3261E),fontFamily=RemindoFonts.Sniglet)}
        SwipeActionButton(label=if(item==null)"Add Tablet Reminder" else "Save Changes",activeLabel="Saving...",doneLabel="Saved",trackColor=Color(0xFFF28C28),knobContentColor=Color(0xFFF28C28),delayMillis=1000L,labelFontFamily=RemindoFonts.Sniglet,onBegin={
            val chosenMillis=combineCalendarDateAndTime(selectedDate,hour,minute)
            error=when {name.isBlank()->"Enter tablet name.";!hasTime->"Choose a reminder time.";options.isNotEmpty()&&meal !in options->"Choose before or after meal timing.";chosenMillis<=System.currentTimeMillis()->"Choose an upcoming time.";else->null}
            if(error==null){pending=AutomationItem(id=item?.id?:UUID.randomUUID().toString(),type="REMINDER",title=name.trim(),city="",hour=hour,minute=minute,language=item?.language?:"en",enabled=item?.enabled?:true,category="tablets",mealTiming=meal,startAt=chosenMillis,followUpMinutes=selectedFollowUps);true}else false
        },onComplete={pending?.let(onSave)})
        if(item!=null) SwipeActionButton(label="Delete Tablet Reminder",activeLabel="Deleting...",doneLabel="Deleted",trackColor=Color(0xFFDC2626),knobContentColor=Color(0xFFDC2626),delayMillis=1200L,labelFontFamily=RemindoFonts.Sniglet,onComplete={onDelete(item.id)})
    }
}
