package hu.turanaplo.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

private val trailColors = lightColorScheme(
    primary = Color(0xFF315643),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCEBC8),
    onPrimaryContainer = Color(0xFF182F22),
    secondaryContainer = Color(0xFFE7E0C9),
    onSecondaryContainer = Color(0xFF39331F),
    background = Color(0xFFF5F7EF),
    onBackground = Color(0xFF18291F),
    surface = Color(0xFFFCFDF7),
    onSurface = Color(0xFF18291F),
    surfaceVariant = Color(0xFFE1E9DD),
    onSurfaceVariant = Color(0xFF414D43),
    outline = Color(0xFF677568)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(0, 0),
            navigationBarStyle = SystemBarStyle.light(0, 0xFFE1E9DD.toInt())
        )

        setContent {
            MaterialTheme(colorScheme = trailColors) {
                var signedIn by rememberSaveable { mutableStateOf(false) }
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    if (signedIn) {
                        val model: TourViewModel = viewModel()
                        TourListScreen(model, onLogout = { signedIn = false })
                    } else {
                        LoginScreen(onLogin = { signedIn = true })
                    }
                }
            }
        }
    }
}

@Composable
private fun LoginScreen(onLogin: () -> Unit) {
    var username by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var invalidLogin by rememberSaveable { mutableStateOf(false) }

    Box(
        modifier = Modifier.fillMaxSize().safeDrawingPadding().imePadding()
            .verticalScroll(rememberScrollState()).padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.widthIn(max = 440.dp).fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Image(
                    painterResource(R.drawable.ic_hike),
                    contentDescription = null,
                    modifier = Modifier.size(56.dp)
                )
                Text("TúraNapló", style = MaterialTheme.typography.headlineLarge)
                Text("Lépj be a saját túralistádhoz.")
                OutlinedTextField(
                    value = username,
                    onValueChange = {
                        username = it
                        invalidLogin = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Felhasználónév") },
                    singleLine = true,
                    isError = invalidLogin
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        invalidLogin = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Jelszó") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    isError = invalidLogin,
                    supportingText = {
                        Text(
                            if (invalidLogin) "Hibás felhasználónév vagy jelszó."
                            else "Demóbelépés: admin / 1234"
                        )
                    }
                )
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        if (username.trim() == "admin" && password == "1234") onLogin()
                        else invalidLogin = true
                    }
                ) { Text("Belépés") }
            }
        }
    }
}
