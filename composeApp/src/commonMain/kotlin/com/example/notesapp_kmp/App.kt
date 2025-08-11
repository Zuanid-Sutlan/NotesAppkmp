package com.example.notesapp_kmp

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.notesapp_kmp.domain.AuthRepository
import com.example.notesapp_kmp.domain.AuthRepositoryImpl
import com.example.notesapp_kmp.domain.Note
import com.example.notesapp_kmp.domain.NotesRepositoryImpl
import com.example.notesapp_kmp.domain.supabase.Supabase
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.launch
import notesappkmp.composeapp.generated.resources.Res
import notesappkmp.composeapp.generated.resources.compose_multiplatform
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import kotlin.math.sign

@Composable
@Preview
fun App() {
    /*MaterialTheme {
        var showContent by remember { mutableStateOf(false) }
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.primaryContainer)
                .safeContentPadding()
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Button(onClick = { showContent = !showContent }) {
                Text("Click me!")
            }
            AnimatedVisibility(showContent) {
                val greeting = remember { Greeting().greet() }
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Image(painterResource(Res.drawable.compose_multiplatform), null)
                    Text("Compose: $greeting")
                }
            }
        }
    }*/
    Supabase.init()


    val repository = AuthRepositoryImpl(Supabase.client)
    val scope = rememberCoroutineScope()

    MaterialTheme {

        AuthScreen(repository) {
            NotesScreen({
                scope.launch {
                    repository.signOut()
                }
            })
        }

    }

}

@Composable
fun AuthScreen(repository: AuthRepository, content: @Composable () -> Unit) {
    val scope = rememberCoroutineScope()
    val session = repository.sessionStatus()
        .collectAsStateWithLifecycle(SessionStatus.NotAuthenticated(false))


    var email by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }

    var signUp by remember { mutableStateOf(true) }

    if (session.value is SessionStatus.Authenticated) {
        content()
    } else {
        Column(modifier = Modifier.fillMaxSize()) {
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 16.dp),
                value = email,
                onValueChange = {
                    email = it
                },
                label = {
                    Text("enter your email")
                }
            )
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 16.dp),
                value = pass,
                onValueChange = {
                    pass = it
                },
                label = {
                    Text("enter your password")
                }
            )
            Button(
                onClick = {
                    if (signUp) {
                        scope.launch {
                            repository.signUp(email, pass)
                        }
                    } else {
                        scope.launch {
                            repository.login(email, pass)
                        }
                    }
                }
            ) {
                Text(text = if (signUp) "Sign Up" else "Login")
            }
            Text(
                modifier = Modifier.clickable { signUp = !signUp },
                text = if (signUp) "Already have an account! Try Login" else "Not have an account? SignUp Now"
            )
        }
    }
}

@Composable
fun NotesScreen(signOutClicked: () -> Unit) {

    val repository = NotesRepositoryImpl(Supabase.client)
    val notes = remember { mutableStateListOf<Note>() }
    val scope = rememberCoroutineScope()
    var text by remember { mutableStateOf("") }


    LaunchedEffect(Unit) {
        repository.retrieveMessages().collect {
            notes.clear()
            notes.addAll(it)
        }
    }


    Column(modifier = Modifier.fillMaxSize()) {
        Image(
            modifier = Modifier.size(42.dp).clickable(onClick = signOutClicked),
            painter = painterResource(Res.drawable.compose_multiplatform),
            contentDescription = null
        )
        Text(
            modifier = Modifier.padding(start = 16.dp, top = 16.dp),
            text = "Greetings! from Sultan",
            fontSize = 18.sp
        )
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 16.dp),
            value = text,
            onValueChange = {
                text = it
            },
            label = {
                Text("enter your note")
            },
            trailingIcon = {
                IconButton(
                    onClick = {
                        scope.launch {
                            notes.add(repository.createMessage(text))
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Send,
                        contentDescription = null
                    )
                }
            }
        )

//            Spacer(modifier = Modifier.height(16.dp))
//
//            IconButton(onClick = {
//                scope.launch {
//                    repository.retrieveMessages().collect {
//                        notes.clear()
//                        notes.addAll(it)
//                    }
//                }
//            }){
//                Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
//            }
//
        Spacer(modifier = Modifier.height(16.dp))

        // notes list
        LazyColumn {
            items(notes) {
                OutlinedCard(
                    modifier = Modifier.padding(
                        start = 16.dp,
                        end = 16.dp,
                        bottom = 16.dp
                    )
                ) {
                    Box(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        Text(modifier = Modifier.align(Alignment.CenterStart), text = it.body)
                        IconButton(
                            modifier = Modifier.align(Alignment.CenterEnd),
                            onClick = {
                                scope.launch {
                                    kotlin.runCatching {
                                        repository.deleteMessage(it.id)
                                        notes.remove(it)
                                    }
                                }
                            },
                            colors = IconButtonColors(
                                contentColor = MaterialTheme.colorScheme.error,
                                containerColor = MaterialTheme.colorScheme.errorContainer,
                                disabledContainerColor = MaterialTheme.colorScheme.onErrorContainer,
                                disabledContentColor = MaterialTheme.colorScheme.onError
                            )
                        ) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = null)
                        }
                    }
                }
            }
        }
    }
}