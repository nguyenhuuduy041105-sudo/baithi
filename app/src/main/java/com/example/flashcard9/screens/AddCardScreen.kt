package com.example.flashcard9.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.flashcard9.model.Flashcard
import com.example.flashcard9.viewmodel.FlashcardViewModel

@Composable
fun AddCardScreen(
    viewModel: FlashcardViewModel,
    onNavigateBack: () -> Unit = {}
) {
    val searchResult by viewModel.searchResult.collectAsStateWithLifecycle()

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { 
            viewModel.importFromUri(it)
            onNavigateBack()
        }
    }

    AddCardScreenContent(
        onSave = { word, pinyin, meaning, example ->
            viewModel.insert(
                Flashcard(
                    word = word,
                    pinyin = pinyin,
                    meaning = meaning,
                    example = example
                )
            )
            onNavigateBack()
        },
        onNavigateBack = onNavigateBack,
        onSearch = { word ->
            viewModel.searchWord(word)
        },
        onImportFile = { filePickerLauncher.launch("text/*") },
        searchResult = searchResult
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCardScreenContent(
    onSave: (String, String, String, String) -> Unit,
    onNavigateBack: () -> Unit,
    onSearch: (String) -> Unit,
    onImportFile: () -> Unit,
    searchResult: String? = null
) {
    var word by remember { mutableStateOf(TextFieldValue("")) }
    var pinyin by remember { mutableStateOf(TextFieldValue("")) }
    var meaning by remember { mutableStateOf(TextFieldValue("")) }
    var example by remember { mutableStateOf(TextFieldValue("")) }

    // Tự động điền khi có kết quả search (Nghĩa tiếng Việt)
    LaunchedEffect(searchResult) {
        searchResult?.let { result ->
            meaning = TextFieldValue(result)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Thêm từ vựng mới", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onImportFile) {
                        Icon(Icons.Default.FileUpload, contentDescription = "Nhập từ file")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Thanh tra cứu trên cùng
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = word,
                        onValueChange = { word = it },
                        label = { Text("Tra cứu & Từ vựng (Tiếng Trung)") },
                        modifier = Modifier.weight(1f),
                        singleLine = false,
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                            keyboardType = androidx.compose.ui.text.input.KeyboardType.Text,
                            imeAction = androidx.compose.ui.text.input.ImeAction.Next,
                            autoCorrectEnabled = true // Cho phép gõ tiếng Việt có dấu
                        )
                    )
                    IconButton(
                        onClick = { if (word.text.isNotBlank()) onSearch(word.text) },
                        modifier = Modifier.padding(start = 8.dp)
                    ) {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                    }
                }
            }

            OutlinedTextField(
                value = pinyin,
                onValueChange = { pinyin = it },
                label = { Text("Phiên âm (Pinyin)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = false,
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Text,
                    imeAction = androidx.compose.ui.text.input.ImeAction.Next,
                    autoCorrectEnabled = true
                )
            )

            OutlinedTextField(
                value = meaning,
                onValueChange = { meaning = it },
                label = { Text("Nghĩa (Tiếng Việt)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                singleLine = false,
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Text,
                    imeAction = androidx.compose.ui.text.input.ImeAction.Default,
                    autoCorrectEnabled = true
                )
            )

            OutlinedTextField(
                value = example,
                onValueChange = { example = it },
                label = { Text("Ví dụ (Tùy chọn)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                singleLine = false,
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Text,
                    imeAction = androidx.compose.ui.text.input.ImeAction.Default,
                    autoCorrectEnabled = true
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (word.text.isNotBlank() && meaning.text.isNotBlank()) {
                        onSave(word.text, pinyin.text, meaning.text, example.text)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                enabled = word.text.isNotBlank() && meaning.text.isNotBlank()
            ) {
                Text("Lưu vào bộ nhớ", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
