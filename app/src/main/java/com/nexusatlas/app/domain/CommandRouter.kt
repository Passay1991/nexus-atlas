package com.nexusatlas.app.domain
data class CommandIntent(val area:String,val description:String,val requiresApproval:Boolean)
object CommandRouter{
 private val approvalTerms=listOf("transferir","pagar","comprar","contratar","publicar","disparar","enviar em massa","sacar","alterar produção","excluir leads")
 fun classify(message:String):CommandIntent{
  val normalized=message.trim().lowercase();val approval=approvalTerms.any(normalized::contains)
  val area=when{
   listOf("lead","crm","contato","cliente").any(normalized::contains)->"CRM"
   listOf("crescimento","receita","conversão","margem","lucro").any(normalized::contains)->"GROWTH"
   listOf("pesquisar","mercado","concorrente","nicho","oportunidade").any(normalized::contains)->"RESEARCH"
   listOf("agente","sistema","código","integração").any(normalized::contains)->"SYSTEM"
   listOf("financeiro","saldo","pagamento","transferência").any(normalized::contains)->"FINANCE"
   else->"GENERAL"
  }
  return CommandIntent(area,message.trim(),approval)
 }
}
