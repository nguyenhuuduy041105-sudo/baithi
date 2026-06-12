package com.example.flashcard9.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.example.flashcard9.viewmodel.FlashcardViewModel

import androidx.compose.ui.tooling.preview.Preview
import com.example.flashcard9.ui.theme.Flashcard9Theme

import com.example.flashcard9.model.Flashcard

@Preview(showBackground = true)
@Composable
fun LibraryScreenPreview() {
    Flashcard9Theme {
        LibraryScreenContent(
            cards = listOf(
                Flashcard(id = 1, word = "你好", pinyin = "nǐ hǎo", meaning = "Xin chào"),
                Flashcard(id = 2, word = "苹果", pinyin = "píng guǒ", meaning = "Quả táo")
            ),
            onDeleteCard = {},
            onSellCard = {}
        )
    }
}

@Composable
fun LibraryScreen(viewModel: FlashcardViewModel) {
    val uiState by viewModel.homeUiState.collectAsState()
    val hskWords by viewModel.hskWords.collectAsState()
    
    LibraryScreenContent(
        cards = uiState.itemList,
        onDeleteCard = { viewModel.delete(it) },
        onSellCard = { viewModel.sellFlashcard(it) },
        hskWords = hskWords,
        onImportHsk = { viewModel.addAllHskWords(it) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreenContent(
    cards: List<Flashcard>,
    onDeleteCard: (Flashcard) -> Unit,
    onSellCard: (Flashcard) -> Unit,
    hskWords: List<com.example.flashcard9.viewmodel.HSKWord> = emptyList(),
    onImportHsk: (List<com.example.flashcard9.viewmodel.HSKWord>) -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf(TextFieldValue("")) }
    var showImportDialog by remember { mutableStateOf(false) }

    val filteredCards = cards.filter {
        it.word.contains(searchQuery.text, ignoreCase = true) ||
                it.meaning.contains(searchQuery.text, ignoreCase = true)
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text("Nhập dữ liệu HSK") },
            text = { Text("Bạn có muốn nhập ${hskWords.size} từ vựng HSK vào thư viện không?") },
            confirmButton = {
                TextButton(onClick = {
                    onImportHsk(hskWords)
                    showImportDialog = false
                }) { Text("Nhập") }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) { Text("Hủy") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Thư viện thẻ HSK", fontWeight = FontWeight.Bold) },
                actions = {
                    if (hskWords.isNotEmpty()) {
                        TextButton(onClick = { showImportDialog = true }) {
                            Text("Import HSK")
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Tìm kiếm từ vựng...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = false,
                maxLines = 2,
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Text,
                    autoCorrectEnabled = true
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (filteredCards.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Thư viện trống hoặc không tìm thấy thẻ")
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredCards) { card ->
                        FlashcardItem(
                            card = card,
                            onDelete = { onDeleteCard(card) },
                            onSell = { onSellCard(card) }
                        )
                    }
                }
            }
        }
    }
}
