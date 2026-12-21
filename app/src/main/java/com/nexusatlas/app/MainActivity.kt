package com.nexusatlas.app
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.nexusatlas.app.data.NexusDatabase
import com.nexusatlas.app.security.AdminAuthenticator
import com.nexusatlas.app.ui.NexusAtlasRoot
class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){
  super.onCreate(savedInstanceState)
  val database=NexusDatabase.get(applicationContext)
  val authenticator=AdminAuthenticator(applicationContext)
  setContent{MaterialTheme{Surface{NexusAtlasRoot(database,authenticator)}}}
 }
}
