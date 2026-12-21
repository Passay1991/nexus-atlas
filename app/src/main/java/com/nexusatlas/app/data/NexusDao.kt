package com.nexusatlas.app.data
import androidx.room.*
import kotlinx.coroutines.flow.Flow
@Dao interface NexusDao {
 @Query("SELECT * FROM chat_messages ORDER BY createdAt ASC") fun observeMessages():Flow<List<ChatMessageEntity>>
 @Insert suspend fun insertMessage(message:ChatMessageEntity):Long
 @Query("SELECT COUNT(*) FROM leads") fun observeLeadCount():Flow<Int>
 @Insert(onConflict=OnConflictStrategy.IGNORE) suspend fun insertLeads(leads:List<LeadEntity>):List<Long>
 @Query("SELECT * FROM leads WHERE (:query = '' OR name LIKE '%' || :query || '%' OR email LIKE '%' || :query || '%' OR phone LIKE '%' || :query || '%') ORDER BY id DESC LIMIT :limit OFFSET :offset") fun observeLeads(query:String,limit:Int,offset:Int):Flow<List<LeadEntity>>
 @Query("SELECT * FROM agents ORDER BY displayName") fun observeAgents():Flow<List<AgentEntity>>
 @Insert(onConflict=OnConflictStrategy.REPLACE) suspend fun upsertAgents(agents:List<AgentEntity>)
 @Query("SELECT * FROM audit_events ORDER BY createdAt DESC LIMIT :limit") fun observeAudit(limit:Int=100):Flow<List<AuditEventEntity>>
 @Insert suspend fun insertAudit(event:AuditEventEntity):Long
 @Query("SELECT * FROM approvals WHERE status = :status ORDER BY createdAt DESC") fun observeApprovals(status:String="PENDING"):Flow<List<ApprovalEntity>>
 @Insert suspend fun insertApproval(approval:ApprovalEntity):Long
 @Query("UPDATE approvals SET status = :status, reviewedAt = :reviewedAt WHERE id = :id") suspend fun reviewApproval(id:Long,status:String,reviewedAt:Long=System.currentTimeMillis())
 @Query("SELECT COUNT(*) FROM approvals WHERE status = 'PENDING'") fun observePendingApprovalCount():Flow<Int>
 @Query("SELECT * FROM knowledge_records ORDER BY createdAt DESC") fun observeKnowledge():Flow<List<KnowledgeRecordEntity>>
 @Insert suspend fun insertKnowledge(record:KnowledgeRecordEntity):Long
}
