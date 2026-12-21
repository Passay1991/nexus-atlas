package com.nexusatlas.app.ui
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nexusatlas.app.data.AuditEventEntity
import com.nexusatlas.app.data.KnowledgeRecordEntity
import com.nexusatlas.app.data.NexusDao
import kotlinx.coroutines.launch

@Composable fun KnowledgeScreen(dao:NexusDao){
 val records by dao.observeKnowledge().collectAsState(initial=emptyList())
 val scope=rememberCoroutineScope()
 var title by remember{mutableStateOf("")}
 var topic by remember{mutableStateOf("")}
 var summary by remember{mutableStateOf("")}
 var sourceName by remember{mutableStateOf("")}
 var sourceUrl by remember{mutableStateOf("")}
 var confidence by remember{mutableFloatStateOf(0.5f)}
 var status by remember{mutableStateOf("")}
 Column(Modifier.fillMaxSize().padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
  Text("Biblioteca de conhecimento",style=MaterialTheme.typography.titleLarge)
  Text("Registre hipóteses e informações com origem e nível de confiança. Não substitui a verificação das fontes.")
  OutlinedTextField(title,{title=it},label={Text("Título")},singleLine=true,modifier=Modifier.fillMaxWidth())
  OutlinedTextField(topic,{topic=it},label={Text("Tema")},singleLine=true,modifier=Modifier.fillMaxWidth())
  OutlinedTextField(summary,{summary=it},label={Text("Resumo / evidência")},modifier=Modifier.fillMaxWidth(),minLines=2)
  OutlinedTextField(sourceName,{sourceName=it},label={Text("Fonte")},singleLine=true,modifier=Modifier.fillMaxWidth())
  OutlinedTextField(sourceUrl,{sourceUrl=it},label={Text("URL da fonte (opcional)")},singleLine=true,modifier=Modifier.fillMaxWidth())
  Text("Confiança registrada: ${(confidence*100).toInt()}%")
  Slider(value=confidence,onValueChange={confidence=it},valueRange=0f..1f)
  Button(onClick={
   if(title.isBlank()||topic.isBlank()||summary.isBlank()){status="Preencha título, tema e resumo."}
   else scope.launch{
    val id=dao.insertKnowledge(KnowledgeRecordEntity(title=title.trim(),topic=topic.trim(),summary=summary.trim(),sourceName=sourceName.trim(),sourceUrl=sourceUrl.trim(),confidence=confidence))
    dao.insertAudit(AuditEventEntity(actor="admin",action="KNOWLEDGE_RECORD_CREATED",target=id.toString(),details=topic.take(120)))
    title="";topic="";summary="";sourceName="";sourceUrl="";confidence=0.5f;status="Registro salvo localmente."
   }
  }){Text("Salvar registro")}
  if(status.isNotBlank())Text(status,style=MaterialTheme.typography.bodySmall)
  Divider()
  Text("Registros",style=MaterialTheme.typography.titleMedium)
  LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp)){
   items(records,key={it.id}){record->ElevatedCard{Column(Modifier.padding(12.dp),verticalArrangement=Arrangement.spacedBy(4.dp)){
    Text(record.title,style=MaterialTheme.typography.titleSmall)
    Text(record.topic,style=MaterialTheme.typography.labelMedium)
    Text(record.summary)
    if(record.sourceName.isNotBlank())Text("Fonte: ${record.sourceName}",style=MaterialTheme.typography.bodySmall)
    if(record.sourceUrl.isNotBlank())Text(record.sourceUrl,style=MaterialTheme.typography.bodySmall)
    Text("Confiança registrada: ${(record.confidence*100).toInt()}%",style=MaterialTheme.typography.labelSmall)
   }}}
  }
 }
}
