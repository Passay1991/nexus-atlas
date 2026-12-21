package com.nexusatlas.app.crm
import android.content.Context
import android.net.Uri
import com.nexusatlas.app.data.LeadEntity
import com.nexusatlas.app.data.NexusDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.text.Normalizer
import java.util.Locale

data class LeadImportResult(val imported:Int,val duplicates:Int,val invalid:Int,val message:String)

class CsvRecordReader(private val reader:BufferedReader){
 fun nextRecord():List<String>?{
  val fields=mutableListOf<String>();val field=StringBuilder();var quoted=false;var saw=false
  while(true){
   val code=reader.read()
   if(code==-1){
    if(!saw&&fields.isEmpty()&&field.isEmpty())return null
    fields+=field.toString();return fields
   }
   saw=true;val c=code.toChar()
   when{
    c=='"'&&quoted->{
     reader.mark(1);val next=reader.read()
     if(next=='"'.code)field.append('"') else {quoted=false;if(next!=-1)reader.reset()}
    }
    c=='"'&&!quoted&&field.isEmpty()->quoted=true
    c==','&&!quoted->{fields+=field.toString();field.setLength(0)}
    (c=='\n'||c=='\r')&&!quoted->{
     if(c=='\r'){reader.mark(1);val next=reader.read();if(next!=-1&&next!='\n'.code)reader.reset()}
     fields+=field.toString();return fields
    }
    else->field.append(c)
   }
  }
 }
}

object LeadCsvImporter{
 suspend fun import(context:Context,uri:Uri,dao:NexusDao):LeadImportResult=withContext(Dispatchers.IO){
  val input=context.contentResolver.openInputStream(uri)?:return@withContext LeadImportResult(0,0,0,"Não foi possível abrir o arquivo.")
  input.use{stream->BufferedReader(InputStreamReader(stream,Charsets.UTF_8)).use{reader->
   val csv=CsvRecordReader(reader);val headers=csv.nextRecord()?.map(::normalizeHeader)
    ?:return@withContext LeadImportResult(0,0,0,"Arquivo vazio.")
   val indexes=mapOf(
    "name" to find(headers,"nome","name","fullname","full_name","contato"),
    "email" to find(headers,"email","e_mail","correioeletronico"),
    "phone" to find(headers,"telefone","phone","celular","mobile","whatsapp"),
    "country" to find(headers,"pais","country","paisdeorigem"),
    "language" to find(headers,"idioma","language","lingua"),
    "source" to find(headers,"origem","source","fonte"),
    "permission" to find(headers,"consentimento","consent","permissionstatus","permissao","optin"),
    "optout" to find(headers,"optout","descadastrado","unsubscribe","nao_contatar")
   )
   var imported=0;var duplicates=0;var invalid=0
   val seen=HashSet<String>()
   val batch=ArrayList<LeadEntity>(250)
   fun cell(row:List<String>,key:String):String{val index=indexes[key]?:return "";return row.getOrNull(index)?.trim().orEmpty()}
   suspend fun flush(){if(batch.isNotEmpty()){val ids=dao.insertLeads(batch.toList());imported+=ids.count{it!=-1L};duplicates+=ids.count{it==-1L};batch.clear()}}
   while(true){
    val row=csv.nextRecord()?:break
    if(row.all{it.isBlank()})continue
    val name=cell(row,"name").take(200);val email=cell(row,"email").lowercase(Locale.ROOT).take(320);val phone=cell(row,"phone").take(40)
    if(email.isBlank()&&phone.isBlank()){invalid++;continue}
    val identity=if(email.isNotBlank())"e:$email" else "p:$phone"
    if(!seen.add(identity)){duplicates++;continue}
    val permission=permissionValue(cell(row,"permission"))
    val optOut=truthy(cell(row,"optout"))||permission=="OPT_OUT"
    batch+=LeadEntity(name=name,email=email.takeIf{it.isNotBlank()},phone=phone.takeIf{it.isNotBlank()},country=cell(row,"country").take(80),language=cell(row,"language").take(40),source=cell(row,"source").take(160),permissionStatus=permission,optOut=optOut)
    if(batch.size>=250)flush()
   }
   flush()
   LeadImportResult(imported,duplicates,invalid,"Importação concluída. Contatos sem permissão explícita permanecem bloqueados para marketing.")
  }}
 }
 private fun find(headers:List<String>,vararg names:String):Int?{val aliases=names.map(::normalizeHeader).toSet();return headers.indexOfFirst{it in aliases}.takeIf{it>=0}}
 private fun normalizeHeader(value:String):String=Normalizer.normalize(value.trimStart('\uFEFF').lowercase(Locale.ROOT),Normalizer.Form.NFD).replace("\\p{M}+".toRegex(),"").replace("[^a-z0-9]".toRegex(),"")
 private fun truthy(value:String)=value.trim().lowercase(Locale.ROOT) in setOf("1","true","yes","sim","s","x")
 private fun permissionValue(value:String):String=when(value.trim().lowercase(Locale.ROOT)){
  "1","true","yes","sim","s","opt-in","optin","consentido"->"OPT_IN"
  "0","false","no","nao","não","opt-out","optout","negado"->"OPT_OUT"
  else->"UNKNOWN"
 }
}
