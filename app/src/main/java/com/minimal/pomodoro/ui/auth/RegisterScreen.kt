package com.minimal.pomodoro.ui.auth

import android.app.Activity
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.GoogleAuthProvider
import com.minimal.pomodoro.R
import com.minimal.pomodoro.ui.theme.BackgroundWhite
import com.minimal.pomodoro.ui.theme.GrayText
import com.minimal.pomodoro.ui.theme.NavyBlue

@Composable
fun RegisterScreen(
    onNavigateToLogin: () -> Unit,
    onRegisterSuccess: () -> Unit,
    onGoogleLoginSuccess: () -> Unit,
    viewModel: AuthViewModel = viewModel()
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val context = LocalContext.current

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)
                val credential = GoogleAuthProvider.getCredential(account.idToken, null)
                viewModel.signInWithGoogleCredential(credential, onGoogleLoginSuccess)
            } catch (e: Exception) {
                Log.e("Auth", "Google sign in failed", e)
            }
        }
    }

    Scaffold(
        containerColor = BackgroundWhite,
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            
            Text(
                text = "Yeni Hesap Oluştur",
                color = NavyBlue,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Start)
            )
            
            Spacer(modifier = Modifier.height(24.dp))

            if (errorMessage != null) {
                Text(
                    text = errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 16.dp),
                    textAlign = TextAlign.Center
                )
            }
            
            // AD SOYAD ALANI
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "AD SOYAD",
                    color = GrayText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { 
                        name = it 
                        viewModel.clearError()
                    },
                    placeholder = { Text("İsminizi girin", color = GrayText.copy(alpha=0.5f)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NavyBlue,
                        unfocusedBorderColor = GrayText.copy(alpha=0.3f),
                        focusedTextColor = NavyBlue,
                        unfocusedTextColor = NavyBlue
                    ),
                    singleLine = true
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // E-POSTA ALANI
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "E-POSTA",
                    color = GrayText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = { 
                        email = it
                        viewModel.clearError() 
                    },
                    placeholder = { Text("example@mail.com", color = GrayText.copy(alpha=0.5f)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NavyBlue,
                        unfocusedBorderColor = GrayText.copy(alpha=0.3f),
                        focusedTextColor = NavyBlue,
                        unfocusedTextColor = NavyBlue
                    ),
                    singleLine = true
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // ŞİFRE ALANI
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "ŞİFRE",
                    color = GrayText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { 
                        password = it 
                        viewModel.clearError()
                    },
                    placeholder = { Text("••••••••", color = GrayText.copy(alpha=0.5f)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    visualTransformation = PasswordVisualTransformation(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NavyBlue,
                        unfocusedBorderColor = GrayText.copy(alpha=0.3f),
                        focusedTextColor = NavyBlue,
                        unfocusedTextColor = NavyBlue
                    ),
                    singleLine = true
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // KAYIT OL BUTONU
            Button(
                onClick = { viewModel.register(name, email, password, onRegisterSuccess) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NavyBlue),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = BackgroundWhite, modifier = Modifier.size(24.dp))
                } else {
                    Text(
                        text = "Kayıt Ol",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = BackgroundWhite
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // VEYA ŞUNLARLA DEVAM ET
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = GrayText.copy(alpha=0.2f))
                Text(
                    text = "VEYA ŞUNLARLA DEVAM ET",
                    color = GrayText.copy(alpha=0.6f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                HorizontalDivider(modifier = Modifier.weight(1f), color = GrayText.copy(alpha=0.2f))
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // SADECE GOOGLE BUTONU
            OutlinedButton(
                onClick = { 
                    val clientIdRes = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
                    if (clientIdRes != 0) {
                        val clientId = context.getString(clientIdRes)
                        if (clientId.isNotBlank()) {
                            val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                                .requestIdToken(clientId) 
                                .requestEmail()
                                .build()
                            val googleSignInClient = GoogleSignIn.getClient(context, gso)
                            launcher.launch(googleSignInClient.signInIntent)
                        } else {
                            android.widget.Toast.makeText(context, "Hata: Firebase 'Web Client ID' boş geldi.", android.widget.Toast.LENGTH_LONG).show()
                        }
                    } else {
                        android.widget.Toast.makeText(context, "Google girişi Firebase konsolunda aktif edilmemiş.", android.widget.Toast.LENGTH_LONG).show()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = BackgroundWhite),
                border = null
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Google ile devam et",
                        color = NavyBlue,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // ZATEN HESABINIZ VAR MI?
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Zaten hesabınız var mı? ",
                    color = GrayText,
                    fontSize = 14.sp
                )
                Text(
                    text = "Giriş Yap",
                    color = NavyBlue,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { 
                        viewModel.clearError()
                        onNavigateToLogin() 
                    }
                )
            }
        }
    }
}
