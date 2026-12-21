package com.nexusatlas.app.agents
import com.nexusatlas.app.data.AgentEntity
object AgentCatalog{
 val initialAgents=listOf(
 AgentEntity(key="supervisor",displayName="Supervisor Central",specialty="Orquestração, políticas e delegação"),
 AgentEntity(key="crm",displayName="CRM & Leads",specialty="Importação, qualidade, segmentação e consentimento"),
 AgentEntity(key="growth",displayName="Growth Intelligence",specialty="Métricas, cenários, orçamento e crescimento"),
 AgentEntity(key="global-research",displayName="Global Intelligence",specialty="Pesquisa de mercados e localização"),
 AgentEntity(key="opportunities",displayName="Business Opportunity",specialty="Nichos, demanda e validação de oportunidades"),
 AgentEntity(key="knowledge",displayName="Knowledge & Learning",specialty="Fontes, evidências, hipóteses e experimentos"),
 AgentEntity(key="marketing",displayName="Marketing & Social",specialty="Conteúdo, campanhas e redes sociais"),
 AgentEntity(key="seo",displayName="SEO & Content",specialty="Pesquisa de palavras-chave e conteúdo útil"),
 AgentEntity(key="messaging",displayName="WhatsApp & Email",specialty="Relacionamento e comunicação autorizada"),
 AgentEntity(key="launches",displayName="Launch Intelligence",specialty="Planejamento e análise de lançamentos"),
 AgentEntity(key="products",displayName="Digital Products",specialty="Produtos digitais e entrega"),
 AgentEntity(key="commerce",displayName="Commerce & Marketplaces",specialty="Comércio, lojas e marketplaces"),
 AgentEntity(key="finance",displayName="Global Finance",specialty="Conciliação, cenários e solicitações financeiras"),
 AgentEntity(key="evolution",displayName="System Evolution",specialty="Desenvolvimento, testes e evolução em sandbox")
 )
}
