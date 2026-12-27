package com.remindo.app.features.automation.presentation.screens.weather.add

import androidx.compose.ui.unit.sp

import com.remindo.app.common.designsystem.theme.RemindoFonts

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.text.TextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.remindo.app.common.designsystem.components.CalendarDateField
import com.remindo.app.common.designsystem.components.Timewheel
import com.remindo.app.common.designsystem.components.combineCalendarDateAndTime
import com.remindo.app.common.designsystem.components.SwipeActionButton
import com.remindo.app.domain.automation.model.AutomationItem
import com.remindo.app.platform.speech.mithi.MithiVoicePreferences
import java.text.DateFormat
import java.util.Date
import java.util.Calendar
import java.util.UUID

private val WeatherAddBg=Color(0xFFFADFB6)
private val WeatherAddInk=Color(0xFF263B32)

@Composable
fun AddWeatherReportScreen(item:AutomationItem?,defaultCity:String,onBack:()->Unit,onSave:(AutomationItem)->Unit,onDelete:(String)->Unit){
    var city by remember(item?.id,defaultCity){mutableStateOf(item?.city?.ifBlank{null}?:defaultCity)}
    var language by remember(item?.id){mutableStateOf(item?.language?.ifBlank{null}?:"en")}
    var languageMenuExpanded by remember { mutableStateOf(false) }
    var selectedDate by remember(item?.id){mutableStateOf(item?.startAt ?: System.currentTimeMillis())}
    var hour by remember(item?.id){mutableStateOf(item?.hour?:7)}
    var minute by remember(item?.id){mutableStateOf(item?.minute?:0)}
    var hasTime by remember(item?.id){mutableStateOf(item!=null)}
    var selectedFollowUps by remember(item?.id){mutableStateOf(item?.followUpMinutes.orEmpty().filter { it in 5..30 && it % 5 == 0 }.distinct().sorted())}
    var error by remember(item?.id){mutableStateOf<String?>(null)}
    var pending by remember(item?.id){mutableStateOf<AutomationItem?>(null)}
    Column(Modifier.fillMaxSize().background(WeatherAddBg).padding(20.dp),verticalArrangement=Arrangement.spacedBy(16.dp)){
        Box(modifier=Modifier.fillMaxWidth().height(56.dp),contentAlignment=Alignment.Center){
            IconButton(onClick=onBack,modifier=Modifier.align(Alignment.CenterStart)){Text("<", color = WeatherAddInk, fontFamily = RemindoFonts.App, fontSize = 32.sp)}
            Text(if(item==null)"Add Weather Report" else "Edit Weather Report",color=WeatherAddInk,style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold,fontFamily=RemindoFonts.Fredoka,textAlign=TextAlign.Center)
        }
        Text("City",color=WeatherAddInk,style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.SemiBold,fontFamily=RemindoFonts.Sniglet)
        Box(
            modifier=Modifier.fillMaxWidth().height(48.dp)
                .border(1.2.dp, WeatherAddInk, RoundedCornerShape(14.dp))
                .padding(horizontal=14.dp),
            contentAlignment=Alignment.CenterStart
        ) {
            BasicTextField(
                value=city,
                onValueChange={city=it;error=null},
                modifier=Modifier.fillMaxWidth(),
                singleLine=true,
                textStyle=TextStyle(color=WeatherAddInk,fontSize=15.sp,fontFamily=RemindoFonts.Sniglet),
                decorationBox={ innerTextField ->
                    if(city.isEmpty()) Text("Enter city name",color=WeatherAddInk.copy(alpha=0.55f),fontSize=15.sp,fontFamily=RemindoFonts.Sniglet)
                    innerTextField()
                }
            )
        }
        Text("Language",color=WeatherAddInk,style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.SemiBold,fontFamily=RemindoFonts.Sniglet)
        Box {
            Row(
                modifier=Modifier.fillMaxWidth().height(48.dp)
                    .border(1.2.dp, WeatherAddInk, RoundedCornerShape(14.dp))
                    .clickable { languageMenuExpanded = true }
                    .padding(horizontal=14.dp),
                verticalAlignment=Alignment.CenterVertically
            ) {
                Text(
                    MithiVoicePreferences.languages.firstOrNull { it.code == language }?.name ?: "English",
                    color=WeatherAddInk,
                    fontSize=15.sp,
                    fontFamily=RemindoFonts.Sniglet,
                    modifier=Modifier.weight(1f)
                )
                Text("⌄",color=WeatherAddInk,fontSize=20.sp,fontFamily=RemindoFonts.Sniglet)
            }
            DropdownMenu(
                expanded=languageMenuExpanded,
                onDismissRequest={languageMenuExpanded=false}
            ) {
                MithiVoicePreferences.languages.forEach { option ->
                    DropdownMenuItem(
                        text={Text(option.name,fontFamily=RemindoFonts.Sniglet)},
                        onClick={language=option.code;languageMenuExpanded=false}
                    )
                }
            }
        }
        Text("Date",color=WeatherAddInk,style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.SemiBold,fontFamily=RemindoFonts.Sniglet)
        CalendarDateField(selectedDateMillis=selectedDate,onDateSelected={selectedDate=it;error=null},fontFamily=RemindoFonts.Sniglet)
        Text("Time",color=WeatherAddInk,style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.SemiBold,fontFamily=RemindoFonts.Sniglet)
        Timewheel(
            hour24=hour,
            minute=minute,
            isEmpty=!hasTime,
            modifier=Modifier.fillMaxWidth().height(48.dp),
            selectedDateMillis=selectedDate,
            allowPastTime=false,
            emptyText="Select time",
            fieldShape=RoundedCornerShape(14.dp),
            fieldFontFamily=RemindoFonts.Sniglet,
            fieldBorderColor=WeatherAddInk,
            alignFieldTextStart=true,
            onChange={h,m->hour=h;minute=m;hasTime=true;error=null}
        )
        if(hasTime) {
            Text("If you missed the report, report again",color=WeatherAddInk,style=MaterialTheme.typography.titleSmall,fontWeight=FontWeight.SemiBold,fontFamily=RemindoFonts.Sniglet)
            val followUpBaseMillis = combineCalendarDateAndTime(selectedDate,hour,minute)
            val followUpLabels = (1..6).map { step ->
                val followUpCalendar = Calendar.getInstance().apply {
                    timeInMillis = followUpBaseMillis
                    add(Calendar.MINUTE, step * 5)
                }
                step * 5 to DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(followUpCalendar.timeInMillis))
            }
            followUpLabels.chunked(3).forEach { rowItems ->
                Row(modifier=Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    rowItems.forEach { (offset,label) ->
                        val selected = offset in selectedFollowUps
                        Box(
                            modifier=Modifier.weight(1f).height(42.dp)
                                .background(if(selected) Color(0x1FF28C28) else Color.Transparent,RoundedCornerShape(10.dp))
                                .border(if(selected) 2.dp else 1.dp,if(selected) Color(0xFFF28C28) else WeatherAddInk.copy(alpha=0.65f),RoundedCornerShape(10.dp))
                                .clickable { selectedFollowUps = if(selected) selectedFollowUps - offset else (selectedFollowUps + offset).distinct().sorted() },
                            contentAlignment=Alignment.Center
                        ) {
                            Text(label,color=WeatherAddInk,fontSize=14.sp,fontFamily=RemindoFonts.Sniglet,fontWeight=if(selected) FontWeight.Bold else FontWeight.Medium,textAlign=TextAlign.Center)
                        }
                    }
                }
            }
            }
        error?.let{Text(it,color=Color(0xFFB3261E),fontFamily=RemindoFonts.Sniglet)}
        SwipeActionButton(label=if(item==null)"Add Weather Report" else "Save Changes",activeLabel="Saving...",doneLabel="Saved",trackColor=Color(0xFFF28C28),knobContentColor=Color(0xFFF28C28),delayMillis=1000L,labelFontFamily=RemindoFonts.Sniglet,onBegin={
            val currentMinute=Calendar.getInstance().apply { set(Calendar.SECOND,0); set(Calendar.MILLISECOND,0) }.timeInMillis
            val chosenMillis=combineCalendarDateAndTime(selectedDate,hour,minute)
            error=when{city.trim().isBlank()->"Enter a city for the weather report.";!hasTime->"Choose a report time.";chosenMillis<=System.currentTimeMillis()->"Choose an upcoming time.";else->null}
            if(error==null){pending=AutomationItem(id=item?.id?:UUID.randomUUID().toString(),type="WEATHER",title="Weather - ${city.trim()}",city=city.trim(),hour=hour,minute=minute,language=language,enabled=item?.enabled?:true,category="weather",startAt=chosenMillis,followUpMinutes=selectedFollowUps);true}else false
        },onComplete={pending?.let(onSave)})
        if(item!=null) SwipeActionButton(label="Delete Weather Report",activeLabel="Deleting...",doneLabel="Deleted",trackColor=Color(0xFFDC2626),knobContentColor=Color(0xFFDC2626),delayMillis=1200L,labelFontFamily=RemindoFonts.Sniglet,onComplete={onDelete(item.id)})
    }
}

