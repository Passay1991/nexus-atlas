package com.nexusatlas.app.data
import android.content.Context
import androidx.room.*
@Database(entities=[ChatMessageEntity::class,LeadEntity::class,AgentEntity::class,AuditEventEntity::class,ApprovalEntity::class,KnowledgeRecordEntity::class],version=1,exportSchema=true)
abstract class NexusDatabase:RoomDatabase(){
 abstract fun dao():NexusDao
 companion object{
  @Volatile private var INSTANCE:NexusDatabase?=null
  fun get(context:Context):NexusDatabase=INSTANCE?: synchronized(this){
   INSTANCE?:Room.databaseBuilder(context.applicationContext,NexusDatabase::class.java,"nexus-atlas.db").build().also{INSTANCE=it}
  }
 }
}
