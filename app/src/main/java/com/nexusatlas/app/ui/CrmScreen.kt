package com.nexusatlas.app.ui
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.nexusatlas.app.crm.LeadCsvImporter
import com.nexusatlas.app.crm.LeadImportResult
import com.nexusatlas.app.data.NexusDao
import kotlinx.coroutines.launch

@Composable fun CrmScreen(dao:NexusDao){
 val context=LocalContext.current;val scope=rememberCoroutineScope()
 val leads by dao.observeLeads("",100,0).collectAsState(initial=emptyList())
 var result by remember{mutableStateOf<LeadImportResult?>(null)}
 var busy by remember{mutableStateOf(false)}
 val picker=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()){uri->
  if(uri!=null){busy=true;scope.launch{result=LeadCsvImporter.import(context,uri,dao);busy=false}}
 }
 Column(Modifier.fillMaxSize().padding(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
  Text("CRM e base de leads",style=MaterialTheme.typography.titleLarge)
  Text("Importação local CSV. A permissão de marketing fica UNKNOWN quando não há consentimento explícito.")
  Button(onClick={picker.launch(arrayOf("text/csv","text/comma-separated-values","application/vnd.ms-excel"))},enabled=!busy){Text(if(busy)"Importando..." else "Importar arquivo CSV")}
  result?.let{Text("Importados: ${it.imported} · Duplicados: ${it.duplicates} · Inválidos: ${it.invalid}\n${it.message}",style=MaterialTheme.typography.bodySmall)}
  Divider()
  Text("Registros recentes (até 100)",style=MaterialTheme.typography.titleMedium)
  LazyColumn(verticalArrangement=Arrangement.spacedBy(6.dp)){
   items(leads,key={it.id}){lead->
    ElevatedCard{Column(Modifier.padding(12.dp)){
     Text(lead.name.ifBlank{"Sem nome"},style=MaterialTheme.typography.titleSmall)
     if(!lead.email.isNullOrBlank())Text(lead.email)
     if(!lead.phone.isNullOrBlank())Text(lead.phone)
     Text("Permissão: ${lead.permissionStatus} · Opt-out: ${if(lead.optOut)"sim" else "não"}",style=MaterialTheme.typography.labelSmall)
    }}
   }
  }
 }
}
