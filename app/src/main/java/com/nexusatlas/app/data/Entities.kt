package com.nexusatlas.app.data
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
@Entity(tableName="chat_messages",indices=[Index("createdAt")])
data class ChatMessageEntity(@PrimaryKey(autoGenerate=true) val id:Long=0,val role:String,val content:String,val createdAt:Long=System.currentTimeMillis(),val deliveryState:String="LOCAL")
@Entity(tableName="leads",indices=[Index(value=["email"],unique=true),Index(value=["phone"],unique=true),Index("country"),Index("permissionStatus")])
data class LeadEntity(@PrimaryKey(autoGenerate=true) val id:Long=0,val name:String="",val email:String?=null,val phone:String?=null,val country:String="",val language:String="",val source:String="",val permissionStatus:String="UNKNOWN",val optOut:Boolean=false,val createdAt:Long=System.currentTimeMillis(),val updatedAt:Long=System.currentTimeMillis())
@Entity(tableName="agents",indices=[Index(value=["key"],unique=true)])
data class AgentEntity(@PrimaryKey(autoGenerate=true) val id:Long=0,val key:String,val displayName:String,val specialty:String,val status:String="PLANNED",val permissionsJson:String="[]")
@Entity(tableName="audit_events",indices=[Index("createdAt"),Index("action")])
data class AuditEventEntity(@PrimaryKey(autoGenerate=true) val id:Long=0,val actor:String,val action:String,val target:String="",val details:String="",val createdAt:Long=System.currentTimeMillis())
@Entity(tableName="approvals",indices=[Index("status"),Index("createdAt")])
data class ApprovalEntity(@PrimaryKey(autoGenerate=true) val id:Long=0,val actionType:String,val summary:String,val payloadJson:String="{}",val status:String="PENDING",val createdAt:Long=System.currentTimeMillis(),val reviewedAt:Long?=null)
@Entity(tableName="knowledge_records",indices=[Index("topic"),Index("createdAt")])
data class KnowledgeRecordEntity(@PrimaryKey(autoGenerate=true) val id:Long=0,val title:String,val topic:String,val summary:String,val sourceUrl:String="",val sourceName:String="",val confidence:Float=0f,val createdAt:Long=System.currentTimeMillis())
