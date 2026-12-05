package com.prism.intelligence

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

        repository = PrismRepository(applicationContext)
        auth = PrismAuth(applicationContext)

        setContent {

            PrismTheme {

                PrismRoot(
                    repo = repository,
                    auth = auth,
                    onSignOut = {
                        auth.signOut()
                    }
                )
            }
        }
    }
}
