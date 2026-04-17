package com.example.practica2

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ContentValues.TAG
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.practica2.ui.theme.Practica2Theme
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Practica2Theme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    PantallaPrincipalOriginal()
                }
            }
        }
    }
}

private fun setAppLocale(context: Context, languageCode: String) {
    val locale = Locale(languageCode)
    Locale.setDefault(locale)
    val config = Configuration(context.resources.configuration)
    config.setLocale(locale)
    context.resources.updateConfiguration(config, context.resources.displayMetrics)
}

private fun Correo(context: Context) {
    val intent = Intent(Intent.ACTION_SENDTO).apply {
        data = Uri.parse("mailto:franklindroosevelt@altostrat.com")
        putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.email_subject))
        putExtra(Intent.EXTRA_TEXT, context.getString(R.string.email_body))
    }
    try { context.startActivity(intent) } catch (e: ActivityNotFoundException) { }
}

private fun Navegador(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW).apply { data = Uri.parse("https://www.youtube.com") }
    try { ContextCompat.startActivity(context, intent, null) } catch (e: ActivityNotFoundException) { }
}

private fun Contactos(context: Context) {
    val intent = Intent(ContactsContract.Intents.Insert.ACTION).apply {
        type = ContactsContract.RawContacts.CONTENT_TYPE
        putExtra(ContactsContract.Intents.Insert.NAME, "Diego Preciado Amador")
        putExtra(ContactsContract.Intents.Insert.PHONE, "4499910468")
        putExtra(ContactsContract.Intents.Insert.EMAIL, "22151167@gmail.com")
    }
    try { context.startActivity(intent) } catch (e: ActivityNotFoundException) { }
}

private fun openSettings(context: Context) {
    val intent = Intent(Settings.ACTION_SETTINGS)
    try { ContextCompat.startActivity(context, intent, null) } catch (e: ActivityNotFoundException) { }
}

private fun CerrarApp(context: Context) { (context as? Activity)?.finishAndRemoveTask() }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPrincipalOriginal() {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    var counter by rememberSaveable { mutableStateOf(0) }
    var showMenu by remember { mutableStateOf(false) }

    val carrusel = listOf(
        R.drawable.imagen1,
        R.drawable.imagen2,
        R.drawable.imagen3,
        R.drawable.imagen4,
        R.drawable.imagen5
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Panel Principal", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text(text = "Bienvenido", style = MaterialTheme.typography.labelLarge)
                        Text(text = "Explora las funciones", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }

            item {
                Image(
                    painter = painterResource(id = R.drawable.barca),
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(28.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    MiniCard("Correo", "Enviar", Modifier.weight(1f)) { Correo(context) }
                    MiniCard("Web", "Navegar", Modifier.weight(1f)) { Navegador(context) }
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth().clickable { counter++ }, shape = RoundedCornerShape(28.dp)) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text("Toques registrados", style = MaterialTheme.typography.titleMedium)
                        Text(counter.toString(), style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }

            item {
                Text("Galería", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(carrusel) { imagen ->
                        Image(
                            painter = painterResource(id = imagen),
                            contentDescription = null,
                            modifier = Modifier.size(160.dp).clip(RoundedCornerShape(20.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MiniCard(titulo: String, subtitulo: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(titulo, fontWeight = FontWeight.Bold)
            Text(subtitulo, style = MaterialTheme.typography.bodySmall)
        }
    }
}