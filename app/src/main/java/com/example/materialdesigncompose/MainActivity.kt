package com.example.materialdesigncompose

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import com.example.materialdesigncompose.ui.theme.MaterialDesignComposeTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // SplashScreen API (Android 12+)
        installSplashScreen()

        // Edge-to-Edge
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )

        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            MaterialDesignComposeTheme {
                MainScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    var showSplash by remember { mutableStateOf(true) }
    val coroutineScope = rememberCoroutineScope()

    // ✅ Splash Screen логика (замена CountDownTimer)
    LaunchedEffect(Unit) {
        delay(2000) // Имитация загрузки
        showSplash = false
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Splash Screen
        AnimatedVisibility(
            visible = showSplash,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut()
        ) {
            SplashScreen()
        }

        // Main Form
        AnimatedVisibility(
            visible = !showSplash,
            enter = fadeIn(animationSpec = tween(600))
        ) {
            FormScreen()
        }
    }
}

@Composable
private fun SplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                painter = painterResource(id = R.drawable.img),
                contentDescription = null,
                modifier = Modifier.size(100.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(24.dp))
            CircularProgressIndicator()
        }
    }
}

@SuppressLint("UnrememberedMutableState")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FormScreen() {
    val scrollState = rememberScrollState()
    var firstName by remember { mutableStateOf(TextFieldValue("")) }
    var secondName by remember { mutableStateOf(TextFieldValue("")) }
    var password by remember { mutableStateOf(TextFieldValue("")) }
    var feedback by remember { mutableStateOf(TextFieldValue("")) }

    // Логика ошибки пароля (замена TextWatcher)
    val passwordError by derivedStateOf {
        if (password.text.length < 10) null else "Неверный пароль"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .systemBarsPadding()
            .padding(16.dp)
    ) {
        // First Name
        OutlinedTextField(
            value = firstName,
            onValueChange = { firstName = it },
            label = { Text(stringResource(R.string.first_name_hint)) },
            singleLine = true,
            trailingIcon = {
                if (firstName.text.isNotEmpty()) {
                    IconButton(onClick = { firstName = TextFieldValue("") }) {
                        Icon(painterResource(R.drawable.ic_clear), null)
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Second Name
        OutlinedTextField(
            value = secondName,
            onValueChange = { secondName = it },
            label = { Text(stringResource(R.string.second_name_hint)) },
            singleLine = true,
            trailingIcon = {
                if (secondName.text.isNotEmpty()) {
                    IconButton(onClick = { secondName = TextFieldValue("") }) {
                        Icon(painterResource(R.drawable.ic_clear), null)
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Password (с ошибкой!)
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text(stringResource(R.string.password_hint)) },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            isError = passwordError != null,
            supportingText = { passwordError?.let { Text(it) } },
            leadingIcon = {
                Icon(
                    painterResource(id = R.drawable.password_icon),
                    contentDescription = stringResource(R.string.password_icon_content_description)
                )
            },
            trailingIcon = {
                IconButton(onClick = { password = TextFieldValue("") }) {
                    Icon(painterResource(R.drawable.ic_visibility), null)
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Feedback (с счётчиком!)
        OutlinedTextField(
            value = feedback,
            onValueChange = { newValue ->
                if (newValue.text.length <= 10) feedback = newValue
            },
            label = { Text(stringResource(R.string.give_us_your_thoughts_hint)) },
            maxLines = 3,
            supportingText = {
                Text(
                    text = "${feedback.text.length}/10",
                    style = MaterialTheme.typography.bodySmall
                )
            },
            trailingIcon = {
                if (feedback.text.isNotEmpty()) {
                    IconButton(onClick = { feedback = TextFieldValue("") }) {
                        Icon(painterResource(R.drawable.ic_clear), null)
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Sign In Button
        Button(
            onClick = {
                // Логика входа
                println("First: ${firstName.text}, Second: ${secondName.text}")
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.sign_in_button))
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}