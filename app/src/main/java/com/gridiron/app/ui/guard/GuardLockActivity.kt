package com.gridiron.app.ui.guard

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gridiron.app.R
import com.gridiron.app.data.GridIronRepository
import com.gridiron.app.data.PhoneMode
import com.gridiron.app.ui.main.MainActivity
import com.gridiron.app.ui.theme.GridIronTheme

class GuardLockActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val modeName = intent.getStringExtra(EXTRA_MODE)
        val mode = PhoneMode.entries.firstOrNull { it.name == modeName } ?: PhoneMode.BUSY
        val expired = intent.getBooleanExtra(EXTRA_EXPIRED, false)
        val themeId = GridIronRepository.getInstance(applicationContext).currentState().appThemeId

        setContent {
            GridIronTheme(themeId = themeId) {
                Scaffold { padding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        val title = if (expired) {
                            stringResource(R.string.session_ended_title)
                        } else {
                            stringResource(R.string.blocked_in_mode_title, mode.name.lowercase().replaceFirstChar { it.uppercase() })
                        }
                        val body = if (expired) {
                            stringResource(R.string.session_ended_body)
                        } else {
                            stringResource(R.string.blocked_in_mode_body)
                        }
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineSmall,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(24.dp))
                        Button(
                            onClick = {
                                val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
                                startActivity(home)
                                finish()
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(stringResource(R.string.go_home))
                        }
                        Spacer(Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = {
                                startActivity(Intent(this@GuardLockActivity, MainActivity::class.java))
                                finish()
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(stringResource(R.string.open_gridiron))
                        }
                    }
                }
            }
        }
    }

    companion object {
        const val EXTRA_MODE = "extra_mode"
        const val EXTRA_EXPIRED = "extra_expired"
        const val EXTRA_BLOCKED_PACKAGE = "extra_blocked_package"
    }
}
