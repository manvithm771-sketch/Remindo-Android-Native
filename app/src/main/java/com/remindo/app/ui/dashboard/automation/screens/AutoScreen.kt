package com.remindo.app.features.automation.presentation.screens.auto

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.remindo.app.common.designsystem.components.SwipeActionButton
import com.remindo.app.common.designsystem.components.Timewheel
import com.remindo.app.core.presentation.state.RemindoUiState
import com.remindo.app.domain.automation.model.AutomationItem
import com.remindo.app.features.automation.presentation.AutomationViewModel
import java.util.Calendar
import java.util.Locale
import java.util.UUID

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.remindo.app.core.presentation.state.RemindoUiState
import com.remindo.app.domain.automation.model.AutomationItem
import com.remindo.app.features.automation.presentation.AutomationViewModel

import java.util.Locale

private val AutoBg = Color(0xFFFADFB6)
private val AutoInk = Color(0xFF302216)

@Composable
fun AutoScreen(viewModel: AutomationViewModel, onBack: () -> Unit, onAdd: () -> Unit, onEdit: (AutomationItem) -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val entries = (state.automations as? RemindoUiState.Success)?.data
        ?.filter { it.type == "REMINDER" && it.category == "auto" }
        ?.sortedWith(compareBy<AutomationItem> { it.hour }.thenBy { it.minute }).orEmpty()
    Column(Modifier.fillMaxSize().background(AutoBg).padding(18.dp)) {
        Row(verticalAlignment=Alignment.CenterVertically, modifier=Modifier.fillMaxWidth()) {
            IconButton(onClick=onBack) { Icon(Icons.Default.ArrowBack, null, tint=AutoInk) }
            Text("Auto Reminder", Modifier.weight(1f), color=AutoInk, style=MaterialTheme.typography.titleLarge, fontWeight=FontWeight.Bold)
        }
        Text("Daily tasks that remind you automatically", color=AutoInk.copy(alpha=.7f), modifier=Modifier.padding(start=12.dp, bottom=16.dp))
        when(val result=state.automations) {
            RemindoUiState.Loading -> Text("Loading auto reminders…", color=AutoInk)
            is RemindoUiState.Error -> Text(result.message, color=AutoInk)
            is RemindoUiState.Success -> if(entries.isEmpty()) {
                Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment=Alignment.CenterHorizontally, verticalArrangement=Arrangement.Center) {
                    Text("No auto reminders yet", color=AutoInk, style=MaterialTheme.typography.titleMedium, fontWeight=FontWeight.Bold)
                    Text("Create a daily task reminder to get started.", color=AutoInk.copy(alpha=.7f), modifier=Modifier.padding(top=6.dp))
                }
            } else {
                LazyColumn(Modifier.weight(1f).fillMaxWidth(), verticalArrangement=Arrangement.spacedBy(12.dp)) {
                    items(entries, key={it.id}) { item ->
                        Card(Modifier.fillMaxWidth().clickable { onEdit(item) }, shape=RoundedCornerShape(18.dp), colors=CardDefaults.cardColors(containerColor=Color(0xFFFFF4E2))) {
                            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment=Alignment.CenterVertically) {
                                Column(Modifier.weight(1f), verticalArrangement=Arrangement.spacedBy(5.dp)) {
                                    Text(item.title, color=AutoInk, style=MaterialTheme.typography.titleMedium, fontWeight=FontWeight.Bold)
                                    Text(item.subtitle.ifBlank { "Repeats every day" }, color=AutoInk.copy(alpha=.7f), style=MaterialTheme.typography.bodySmall)
                                }
                                Column(horizontalAlignment=Alignment.End) {
                                    Text(String.format(Locale.getDefault(), "%02d:%02d", item.hour, item.minute), color=AutoInk, fontWeight=FontWeight.Bold)
                                    Text(if(item.enabled) "Active" else "Paused", color=AutoInk.copy(alpha=.65f), style=MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }
        FloatingActionButton(onClick=onAdd, modifier=Modifier.align(Alignment.End).padding(top=12.dp), containerColor=AutoInk, contentColor=AutoBg) {
            Icon(Icons.Default.Add, contentDescription="Add auto reminder")
        }
    }
}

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
    var hour by remember(item?.id){mutableStateOf(item?.hour?:7)}
    var minute by remember(item?.id){mutableStateOf(item?.minute?:0)}
    var hasTime by remember(item?.id){mutableStateOf(item!=null)}
    var error by remember(item?.id){mutableStateOf<String?>(null)}
    var pending by remember(item?.id){mutableStateOf<AutomationItem?>(null)}
    Column(Modifier.fillMaxSize().background(AutoAddBg).padding(20.dp),verticalArrangement=Arrangement.spacedBy(15.dp)){
        Row(verticalAlignment=Alignment.CenterVertically,modifier=Modifier.fillMaxWidth()){
            IconButton(onClick=onBack){Icon(Icons.Default.ArrowBack,null,tint=AutoAddInk)}
            Text(if(item==null)"Add Auto Reminder" else "Edit Auto Reminder",color=AutoAddInk,style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold)
        }
        Text("Reminder Name",color=AutoAddInk,style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.SemiBold)
        OutlinedTextField(value=title,onValueChange={title=it;error=null},modifier=Modifier.fillMaxWidth(),singleLine=true,placeholder={Text("e.g. Morning walk")})
        Text("Description",color=AutoAddInk,style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.SemiBold)
        OutlinedTextField(value=details,onValueChange={details=it;error=null},modifier=Modifier.fillMaxWidth(),minLines=3,placeholder={Text("What should Remindo remind you about?")})
        Text("Reminder Time",color=AutoAddInk,style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.SemiBold)
        Timewheel(hour24=hour,minute=minute,isEmpty=!hasTime,onChange={h,m->hour=h;minute=m;hasTime=true;error=null})
        error?.let{Text(it,color=Color(0xFFB3261E))}
        SwipeActionButton(label=if(item==null)"Add Auto Reminder" else "Save Changes",activeLabel="Saving...",doneLabel="Saved",trackColor=Color(0xFFF97316),knobContentColor=Color(0xFFF97316),delayMillis=1000L,onBegin={
            val now=Calendar.getInstance();val chosen=(now.clone() as Calendar).apply{set(Calendar.HOUR_OF_DAY,hour);set(Calendar.MINUTE,minute);set(Calendar.SECOND,0);set(Calendar.MILLISECOND,0)}
            error=when{title.isBlank()->"Enter a reminder name.";details.isBlank()->"Enter a short description.";!hasTime->"Choose a reminder time.";chosen.timeInMillis<now.timeInMillis->"Choose a future time.";else->null}
            if(error==null){pending=AutomationItem(id=item?.id?:UUID.randomUUID().toString(),type="REMINDER",title=title.trim(),city="",hour=hour,minute=minute,language=item?.language?:"en",enabled=item?.enabled?:true,category="auto",subtitle=details.trim());true}else false
        },onComplete={pending?.let(onSave)})
        if(item!=null) SwipeActionButton(label="Delete Auto Reminder",activeLabel="Deleting...",doneLabel="Deleted",trackColor=Color(0xFFDC2626),knobContentColor=Color(0xFFDC2626),delayMillis=1200L,onComplete={onDelete(item.id)})
    }
}
