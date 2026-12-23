package com.remindo.app.features.automation.presentation.screens.auto

import androidx.compose.ui.unit.sp

import com.remindo.app.common.designsystem.theme.RemindoFonts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.remindo.app.common.designsystem.components.CalendarDateField
import com.remindo.app.common.designsystem.components.combineCalendarDateAndTime
import com.remindo.app.common.designsystem.components.SwipeActionButton
import com.remindo.app.common.designsystem.components.Timewheel
import com.remindo.app.domain.automation.model.AutomationItem
import java.util.Calendar
import java.util.UUID

private val AutoAddBg=Color(0xFFFADFB6)
private val AutoAddInk=Color(0xFF302216)

@Composable
fun AddAutoReminderScreen(item:AutomationItem?,onBack:()->Unit,onSave:(AutomationItem)->Unit,onDelete:(String)->Unit) {
    var title by remember(item?.id){mutableStateOf(item?.title.orEmpty())}
    var details by remember(item?.id){mutableStateOf(item?.subtitle.orEmpty())}
    var selectedDate by remember(item?.id){mutableStateOf(item?.startAt ?: System.currentTimeMillis())}
    var hour by remember(item?.id){mutableStateOf(item?.hour?:7)}
    var minute by remember(item?.id){mutableStateOf(item?.minute?:0)}
    var hasTime by remember(item?.id){mutableStateOf(item!=null)}
    var error by remember(item?.id){mutableStateOf<String?>(null)}
    var pending by remember(item?.id){mutableStateOf<AutomationItem?>(null)}
    Column(Modifier.fillMaxSize().background(AutoAddBg).padding(20.dp),verticalArrangement=Arrangement.spacedBy(15.dp)){
        Row(verticalAlignment=Alignment.CenterVertically,modifier=Modifier.fillMaxWidth()){
            IconButton(onClick=onBack){Text("←", color = AutoAddInk, fontFamily = RemindoFonts.App, fontSize = 28.sp)}
            Text(if(item==null)"Add Auto Reminder" else "Edit Auto Reminder",color=AutoAddInk,style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold,fontFamily=RemindoFonts.Fredoka)
        }
        Text("Reminder Name",color=AutoAddInk,style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.SemiBold,fontFamily=RemindoFonts.Sniglet)
        OutlinedTextField(value=title,onValueChange={title=it;error=null},modifier=Modifier.fillMaxWidth(),singleLine=true,placeholder={Text("e.g. Morning walk",fontFamily=RemindoFonts.Sniglet)},textStyle=androidx.compose.ui.text.TextStyle(fontFamily=RemindoFonts.Sniglet))
        Text("Description",color=AutoAddInk,style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.SemiBold,fontFamily=RemindoFonts.Sniglet)
        OutlinedTextField(value=details,onValueChange={details=it;error=null},modifier=Modifier.fillMaxWidth(),minLines=3,placeholder={Text("What should Remindo remind you about?",fontFamily=RemindoFonts.Sniglet)},textStyle=androidx.compose.ui.text.TextStyle(fontFamily=RemindoFonts.Sniglet))
        Text("Date",color=AutoAddInk,style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.SemiBold,fontFamily=RemindoFonts.Sniglet)
        CalendarDateField(selectedDateMillis=selectedDate,onDateSelected={selectedDate=it;error=null},fontFamily=RemindoFonts.Sniglet)
        Text("Reminder Time",color=AutoAddInk,style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.SemiBold,fontFamily=RemindoFonts.Sniglet)
        Timewheel(hour24=hour,minute=minute,isEmpty=!hasTime,selectedDateMillis=selectedDate,allowPastTime=false,fieldFontFamily=RemindoFonts.Sniglet,onChange={h,m->hour=h;minute=m;hasTime=true;error=null})
        error?.let{Text(it,color=Color(0xFFB3261E),fontFamily=RemindoFonts.Sniglet)}
        SwipeActionButton(label=if(item==null)"Add Auto Reminder" else "Save Changes",activeLabel="Saving...",doneLabel="Saved",trackColor=Color(0xFF23865C),knobContentColor=Color(0xFF23865C),delayMillis=1000L,labelFontFamily=RemindoFonts.Sniglet,onBegin={
            val currentMinute=Calendar.getInstance().apply { set(Calendar.SECOND,0); set(Calendar.MILLISECOND,0) }.timeInMillis
            val chosenMillis=combineCalendarDateAndTime(selectedDate,hour,minute)
            error=when{title.isBlank()->"Enter a reminder name.";details.isBlank()->"Enter a short description.";!hasTime->"Choose a reminder time.";chosenMillis<currentMinute->"Choose the current time or a future time.";else->null}
            if(error==null){pending=AutomationItem(id=item?.id?:UUID.randomUUID().toString(),type="REMINDER",title=title.trim(),city="",hour=hour,minute=minute,language=item?.language?:"en",enabled=item?.enabled?:true,category="auto",subtitle=details.trim(),startAt=chosenMillis);true}else false
        },onComplete={pending?.let(onSave)})
        if(item!=null) SwipeActionButton(label="Delete Auto Reminder",activeLabel="Deleting...",doneLabel="Deleted",trackColor=Color(0xFFDC2626),knobContentColor=Color(0xFFDC2626),delayMillis=1200L,labelFontFamily=RemindoFonts.Sniglet,onComplete={onDelete(item.id)})
    }
}
