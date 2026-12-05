
package com.prism.intelligence

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

class ComposeActivity : ComponentActivity() {

    private lateinit var repository: PrismRepository
    private lateinit var auth: PrismAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        auth = PrismAuth(applicationContext)
        repository = PrismRepository(applicationContext)

        if (!auth.isLoggedIn()) {
            openAuthentication()
            return
        }

        PrismPush.register(this)

        setContent {
            PrismTheme {
                PrismRoot(
                    repo = repository,
                    auth = auth,
                    onSignOut = {
                        auth.signOut()
                        openAuthentication()
                    }
                )
            }
        }
    }

    private fun openAuthentication() {
        val intent = Intent(this, AuthActivity::class.java)

        intent.flags =
            Intent.FLAG_ACTIVITY_NEW_TASK or
            Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
        finish()
    }
}
