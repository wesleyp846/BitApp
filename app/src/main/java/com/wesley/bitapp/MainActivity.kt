package com.wesley.bitapp

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.wesley.bitapp.ui.theme.BitAppTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.NumberFormat
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BitAppTheme {
                AppWithDrawer()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppWithDrawer() {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val navController = rememberNavController()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Text("Menu", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(16.dp))
                NavigationDrawerItem(
                    label = { Text("Preço Bitcoin") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        navController.navigate("bitcoin")
                    }
                )
                NavigationDrawerItem(
                    label = { Text("Conversão de Moedas") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        navController.navigate("conversao")
                    }
                )
                NavigationDrawerItem(
                    label = { Text("Patrimônio Atual") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        navController.navigate("patrimonio")
                    }
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("BitApp") },
                    navigationIcon = {
                        IconButton(onClick = {
                            scope.launch { drawerState.open() }
                        }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    }
                )
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = "bitcoin",
                modifier = Modifier.padding(innerPadding)
            ) {
                composable("bitcoin") { BitcoinPriceScreen() }
                composable("conversao") { ConversaoMoedasScreen() }
                composable("patrimonio") { PatrimonioScreen() }
            }
        }
    }
}

@Composable
fun BitcoinPriceScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        var price by remember { mutableStateOf("Carregando...") }

        // Etapa 2: Texto price vai ser atualizadopela fetchBitcoinPrice()
        LaunchedEffect(Unit) {
            while (true) {
                price = fetchBitcoinPrice() // <<< Atualiza o preço com o resultado da requisição
                delay(30_000) // 30.000 milissegundos = 30 segundos
            }
        }
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp)){
                    Text(
                        text = "BitApp",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = price,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.headlineMedium
                    )
                }
            }
        }
    }
}

@Composable
fun ConversaoMoedasScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Tela Conversão de Moedas")
    }
}

@Composable
fun PatrimonioScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Investido R\$ 187,99 e \$33,56 em 23/07/25")
    }
}

suspend fun fetchBitcoinPrice(): String = withContext(Dispatchers.IO) {
    try {
        val url = URL("https://api.coingecko.com/api/v3/simple/price?ids=bitcoin&vs_currencies=eth,usd,brl")
        val connection = url.openConnection() as HttpURLConnection
        connection.requestMethod = "GET"
        connection.connectTimeout = 5000
        connection.readTimeout = 5000
        if (connection.responseCode == 200) {
            val response = connection.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(response)
            val eth = json.getJSONObject("bitcoin").getDouble("eth")
            val usd = json.getJSONObject("bitcoin").getDouble("usd")
            val brl = json.getJSONObject("bitcoin").getDouble("brl")
//            "R$ %.2f".format(brl)
            val formatoBR = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"))
            val formatoUS = NumberFormat.getCurrencyInstance(Locale.US)
            val formatoETH = NumberFormat.getNumberInstance().apply {
                maximumFractionDigits = 8 // ETH pode ter muitas casas decimais
            }

            val precoBRL = formatoBR.format(brl)
            val precoUSD = formatoUS.format(usd)
            val precoETH = formatoETH.format(eth)

            "Bitcoin:\nBRL: $precoBRL\nUSD: $precoUSD\nETH: $precoETH"
        } else {
            "Erro: Código ${connection.responseCode}"
        }
    } catch (e: Exception) {
        Log.e("BitApp", "Erro na conexão", e)
        "Erro na conexão"
    }
}