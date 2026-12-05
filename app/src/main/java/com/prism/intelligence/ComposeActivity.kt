package com.prism.intelligence
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner

class ComposeActivity:ComponentActivity(){
 private val repo by lazy{PrismRepository(applicationContext)}
 override fun onCreate(savedInstanceState:Bundle?){
  super.onCreate(savedInstanceState);enableEdgeToEdge()
  ProcessLifecycleOwner.get().lifecycle.addObserver(object:DefaultLifecycleObserver{
   override fun onStart(owner:LifecycleOwner){repo.session{valid->if(!valid&&!isFinishing){startActivity(Intent(this@ComposeActivity,AuthActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP));finish()}}}
  })
  setContent{PrismTheme{PrismRoot(repo){signOut()}}}
 }
 private fun signOut(){getSharedPreferences(PrismConfig.PREFS,MODE_PRIVATE).edit().remove(PrismConfig.ACCESS_TOKEN).remove(PrismConfig.REFRESH_TOKEN).remove(PrismConfig.USER_ID).apply();startActivity(Intent(this,AuthActivity::class.java));finish()}
}
