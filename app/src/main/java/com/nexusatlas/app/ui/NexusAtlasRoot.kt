package com.nexusatlas.app.ui
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.nexusatlas.app.agents.AgentCatalog
import com.nexusatlas.app.data.*
import com.nexusatlas.app.domain.CommandRouter
import com.nexusatlas.app.security.AdminAuthenticator
import kotlinx.coroutines.launch
@Composable fun NexusAtlasRoot(database:NexusDatabase,authenticator:AdminAuthenticator){
 var unlocked by remember{mutableStateOf(false)}
 var configured by remember{mutableStateOf(authenticator.isConfigured())}
 if(!unlocked) AdminGate(configured,authenticator,{pin->val ok=authenticator.setup(pin.toCharArray());configured=authenticator.isConfigured();unlocked=ok},{pin->unlocked=authenticator.verify(pin.toCharArray())}) else AdminDashboard(database)
}
@Composable private fun AdminGate(configured:Boolean,authenticator:AdminAuthenticator,onSetup:(String)->Unit,onUnlock:(String)->Unit){
 var pin by remember{mutableStateOf("")};var confirmation by remember{mutableStateOf("")};var error by remember{mutableStateOf("")}
 Column(Modifier.fillMaxSize().padding(24.dp),verticalArrangement=Arrangement.Center){
  Text("NEXUS ATLAS",style=MaterialTheme.typography.headlineLarge)
  Text(if(configured)"Acesso administrativo" else "Configuração inicial do administrador")
  Spacer(Modifier.height(20.dp))
  OutlinedTextField(pin,{pin=it.filter(Char::isDigit).take(12);error=""},label={Text("PIN numérico (mínimo 8 dígitos)")},visualTransformation=PasswordVisualTransformation(),keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.NumberPassword),singleLine=true)
  if(!configured)OutlinedTextField(confirmation,{confirmation=it.filter(Char::isDigit).take(12);error=""},label={Text("Confirmar PIN")},visualTransformation=PasswordVisualTransformation(),keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.NumberPassword),singleLine=true)
  if(error.isNotBlank())Text(error,color=MaterialTheme.colorScheme.error)
  Button(onClick={
   if(configured){val ok=pin.length>=8&&authenticator.verify(pin.toCharArray());onUnlock(pin);error=if(ok)"" else "PIN inválido."}
   else if(pin.length<8||pin!=confirmation)error="Use pelo menos 8 dígitos e confirme corretamente."
   else{onSetup(pin);error=if(authenticator.isConfigured())"" else "Não foi possível configurar o PIN neste dispositivo."}
   pin="";confirmation=""
  },modifier=Modifier.padding(top=16.dp)){Text(if(configured)"Entrar" else "Criar acesso administrativo")}
  Text("O PIN é definido no primeiro acesso e não é armazenado em texto puro.",modifier=Modifier.padding(top=12.dp),style=MaterialTheme.typography.bodySmall)
 }
}
@Composable private fun AdminDashboard(database:NexusDatabase){
 val dao=database.dao();val scope=rememberCoroutineScope()
 val leadCount by dao.observeLeadCount().collectAsState(initial=0)
 val pendingCount by dao.observePendingApprovalCount().collectAsState(initial=0)
 val messages by dao.observeMessages().collectAsState(initial=emptyList())
 val agents by dao.observeAgents().collectAsState(initial=emptyList())
 var message by remember{mutableStateOf("")};var selected by remember{mutableStateOf("Visão geral")}
 LaunchedEffect(Unit){
  if(agents.isEmpty())dao.upsertAgents(AgentCatalog.initialAgents)
  if(messages.isEmpty())dao.insertMessage(ChatMessageEntity(role="system",content="NEXUS ATLAS inicializado localmente. Integrações externas ainda não estão ativas."))
 }
 Column(Modifier.fillMaxSize()){
  Text("NEXUS ATLAS",style=MaterialTheme.typography.headlineSmall,modifier=Modifier.padding(16.dp))
  val tabs=listOf("Visão geral","Chat","CRM","Conhecimento","Agentes","Aprovações")
  ScrollableTabRow(selectedTabIndex=tabs.indexOf(selected).coerceAtLeast(0)){tabs.forEach{tab->Tab(selected==tab,{selected=tab},text={Text(tab)})}}
  when(selected){
   "Chat"->Column(Modifier.weight(1f).padding(16.dp)){
    LazyColumn(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(8.dp)){items(messages,key={it.id}){item->ElevatedCard{Column(Modifier.padding(12.dp)){Text(item.role.uppercase(),style=MaterialTheme.typography.labelSmall);Text(item.content)}}}}
    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
     OutlinedTextField(message,{message=it},modifier=Modifier.weight(1f),label={Text("Comando administrativo")})
     Button(onClick={
      val outgoing=message.trim()
      if(outgoing.isNotEmpty())scope.launch{
       dao.insertMessage(ChatMessageEntity(role="admin",content=outgoing))
       val intent=CommandRouter.classify(outgoing)
       val reply=if(intent.requiresApproval){dao.insertApproval(ApprovalEntity(actionType=intent.area,summary="Ação solicitada: $outgoing"));"Solicitação registrada para aprovação. Nenhuma ação externa foi executada."}
       else "Comando recebido na área ${intent.area}. Orquestrador e integrações serão habilitados nas próximas etapas."
       dao.insertMessage(ChatMessageEntity(role="system",content=reply))
       dao.insertAudit(AuditEventEntity(actor="admin",action="CHAT_COMMAND",target=intent.area,details=outgoing.take(500)))
      }
      message=""
     }){Text("Enviar")}
    }
   }
   "CRM"->CrmScreen(dao)
   "Conhecimento"->KnowledgeScreen(dao)
   "Agentes"->LazyColumn(Modifier.weight(1f).padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){items(agents,key={it.id}){agent->ListItem(headlineContent={Text(agent.displayName)},supportingContent={Text(agent.specialty)},trailingContent={AssistChip(onClick={},label={Text(agent.status)})})}}
   "Aprovações"->{
    val approvals by dao.observeApprovals().collectAsState(initial=emptyList())
    LazyColumn(Modifier.weight(1f).padding(16.dp)){if(approvals.isEmpty())item{Text("Nenhuma aprovação pendente.")};items(approvals,key={it.id}){approval->Card(Modifier.padding(bottom=8.dp)){Column(Modifier.padding(12.dp)){Text(approval.actionType,style=MaterialTheme.typography.labelSmall);Text(approval.summary);Text("A decisão apenas registra a revisão; não executa a ação externa.",style=MaterialTheme.typography.bodySmall);Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){Button(onClick={scope.launch{dao.reviewApproval(approval.id,"APPROVED");dao.insertAudit(AuditEventEntity(actor="admin",action="APPROVAL_GRANTED",target=approval.id.toString()))}}){Text("Aprovar")};OutlinedButton(onClick={scope.launch{dao.reviewApproval(approval.id,"REJECTED");dao.insertAudit(AuditEventEntity(actor="admin",action="APPROVAL_REJECTED",target=approval.id.toString()))}}){Text("Rejeitar")}}}}}}
   }
   else->Column(Modifier.weight(1f).padding(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
    Text("Painel operacional",style=MaterialTheme.typography.titleLarge)
    Row(horizontalArrangement=Arrangement.spacedBy(12.dp)){MetricCard("Leads locais",leadCount.toString(),Modifier.weight(1f));MetricCard("Aprovações",pendingCount.toString(),Modifier.weight(1f))}
    MetricCard("Agentes cadastrados",agents.size.toString(),Modifier.fillMaxWidth())
    Text("Modo inicial: local e sem gastos. Nenhum envio, publicação, pagamento ou integração externa é executado automaticamente.")
   }
  }
 }
}
@Composable private fun MetricCard(label:String,value:String,modifier:Modifier=Modifier){ElevatedCard(modifier){Column(Modifier.padding(16.dp)){Text(label,style=MaterialTheme.typography.bodySmall);Text(value,style=MaterialTheme.typography.headlineMedium)}}}
