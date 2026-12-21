package com.nexusatlas.app.domain
import org.junit.Assert.*
import org.junit.Test
class CommandRouterTest{
 @Test fun classifiesLeadRequests(){assertEquals("CRM",CommandRouter.classify("Importar leads").area)}
 @Test fun marksFinancialActionsForApproval(){assertTrue(CommandRouter.classify("Transferir 100 reais").requiresApproval)}
 @Test fun ordinaryResearchDoesNotRequireApproval(){assertFalse(CommandRouter.classify("Pesquisar oportunidades na Índia").requiresApproval)}
}
