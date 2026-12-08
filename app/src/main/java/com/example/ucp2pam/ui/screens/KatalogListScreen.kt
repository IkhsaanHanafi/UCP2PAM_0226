package com.example.ucp2pam.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2pam.data.remote.Katalog
import com.example.ucp2pam.ui.viewmodel.KatalogViewModel
import com.example.ucp2pam.ui.viewmodel.VMFactory
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KatalogListScreen(
    onAdd: () -> Unit,
    onEdit: (String) -> Unit,
    onLogout: () -> Unit,
    vm: KatalogViewModel = viewModel(factory = VMFactory.Factory)
) {
    val s by vm.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var toDelete by remember { mutableStateOf<Katalog?>(null) }

    // Refresh setiap kali layar tampil lagi (mis. kembali dari form tambah/edit)
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.load() }

    // Token kadaluarsa / tidak valid -> paksa login ulang
    LaunchedEffect(s.unauthorized) {
        if (s.unauthorized) {
            vm.logout()
            onLogout()
        }
    }
    LaunchedEffect(s.message) {
        s.message?.let {
            snackbar.showSnackbar(it)
            vm.messageShown()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Katalog Ternak") },
                actions = {
                    TextButton(onClick = { vm.logout(); onLogout() }) { Text("Keluar") }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) { Icon(Icons.Default.Add, contentDescription = "Tambah") }
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { pad ->
        Column(Modifier.padding(pad).fillMaxSize().padding(horizontal = 16.dp)) {
            OutlinedTextField(
                value = s.query,
                onValueChange = vm::onQuery,
                label = { Text("Cari nama / jenis") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Box(Modifier.fillMaxSize()) {
                when {
                    s.loading && s.items.isEmpty() ->
                        CircularProgressIndicator(Modifier.align(Alignment.Center))

                    s.error != null && s.items.isEmpty() ->
                        Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(s.error ?: "", color = MaterialTheme.colorScheme.error)
                            Button(onClick = vm::load, modifier = Modifier.padding(top = 12.dp)) { Text("Coba lagi") }
                        }

                    s.filtered.isEmpty() ->
                        Text("Belum ada data katalog.", Modifier.align(Alignment.Center))

                    else -> LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(top = 12.dp)
                    ) {
                        items(s.filtered, key = { it.id ?: it.hashCode() }) { item ->
                            KatalogCard(
                                item = item,
                                onEdit = { item.id?.let(onEdit) },
                                onDelete = { toDelete = item }
                            )
                        }
                    }
                }
            }
        }
    }

    toDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Hapus data?") },
            text = { Text("\"${item.nama ?: "-"}\" akan dihapus permanen.") },
            confirmButton = {
                TextButton(onClick = { vm.delete(item); toDelete = null }) { Text("Hapus") }
            },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Batal") } }
        )
    }
}

@Composable
private fun KatalogCard(item: Katalog, onEdit: () -> Unit, onDelete: () -> Unit) {
    val rupiah = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
    Card(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(item.nama ?: "-", style = MaterialTheme.typography.titleMedium)
                Text(item.jenis ?: "-", style = MaterialTheme.typography.bodyMedium)
                Text(
                    "${item.harga?.let { rupiah.format(it) } ?: "-"}  •  ${item.status?.replaceFirstChar { c -> c.uppercase() } ?: "-"}",
                    style = MaterialTheme.typography.bodySmall
                )
                if (!item.tanggalLahir.isNullOrBlank()) {
                    Text("Lahir: ${item.tanggalLahir.take(10)}", style = MaterialTheme.typography.bodySmall)
                }
            }
            IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, contentDescription = "Edit") }
            IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = "Hapus") }
        }
    }
}