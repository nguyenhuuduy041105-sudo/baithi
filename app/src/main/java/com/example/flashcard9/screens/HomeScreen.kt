package com.example.flashcard9.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.flashcard9.model.Flashcard

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.flashcard9.viewmodel.FlashcardViewModel

import androidx.compose.ui.tooling.preview.Preview
import com.example.flashcard9.ui.theme.Flashcard9Theme

import com.example.flashcard9.viewmodel.HomeUiState

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    Flashcard9Theme {
        HomeScreenContent(
            uiState = HomeUiState(
                itemList = listOf(
                    Flashcard(id = 1, word = "你好", pinyin = "nǐ hǎo", meaning = "Xin chào"),
                    Flashcard(id = 2, word = "苹果", pinyin = "píng guǒ", meaning = "Quả táo")
                ),
                countNew = 5,
                countLearning = 10,
                countMastered = 20
            ),
            onStartReview = {},
            onNavigateToSearch = {},
            onNavigateToAddCard = {},
            onNavigateToHSK = {},
            onNavigateToStatistics = {},
            onDeleteCard = {},
            onSellCard = {}
        )
    }
}

@Composable
fun HomeScreen(
    viewModel: FlashcardViewModel,
    onStartReview: () -> Unit = {},
    onNavigateToSearch: () -> Unit = {},
    onNavigateToAddCard: () -> Unit = {},
    onNavigateToHSK: () -> Unit = {},
    onNavigateToStatistics: () -> Unit = {}
) {
    val uiState by viewModel.homeUiState.collectAsState()

    HomeScreenContent(
        uiState = uiState,
        onStartReview = onStartReview,
        onNavigateToSearch = onNavigateToSearch,
        onNavigateToAddCard = onNavigateToAddCard,
        onNavigateToHSK = onNavigateToHSK,
        onNavigateToStatistics = onNavigateToStatistics,
        onDeleteCard = { viewModel.delete(it) },
        onSellCard = { viewModel.sellFlashcard(it) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenContent(
    uiState: HomeUiState,
    onStartReview: () -> Unit,
    onNavigateToSearch: () -> Unit,
    onNavigateToAddCard: () -> Unit,
    onNavigateToHSK: () -> Unit,
    onNavigateToStatistics: () -> Unit,
    onDeleteCard: (Flashcard) -> Unit,
    onSellCard: (Flashcard) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("LearnFlash HSK", fontWeight = FontWeight.Bold) }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAddCard,
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add New Word", tint = Color.White)
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Thanh tra cứu nhanh
            item {
                OutlinedCard(
                    onClick = onNavigateToSearch,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Tra cứu Trung - Việt nhanh...", color = Color.Gray)
                    }
                }
            }

            // Nút HSK Vocabulary (Đưa lên vị trí ưu tiên)
            item {
                Card(
                    onClick = onNavigateToHSK,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Học từ vựng HSK 1-6", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Text("Danh sách từ vựng tiêu chuẩn", style = MaterialTheme.typography.bodySmall)
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        Icon(Icons.Default.ArrowForwardIos, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }

            // Thống kê Section
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatCard(
                        label = "Mới",
                        count = uiState.countNew.toString(),
                        color = Color(0xFF42A5F5),
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToStatistics
                    )
                    StatCard(
                        label = "Chưa nhớ",
                        count = uiState.countAgain.toString(),
                        color = Color(0xFFEF5350),
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToStatistics
                    )
                    StatCard(
                        label = "Đang học",
                        count = uiState.countLearning.toString(),
                        color = Color(0xFFFFA726),
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToStatistics
                    )
                    StatCard(
                        label = "Đã thuộc",
                        count = uiState.countMastered.toString(),
                        color = Color(0xFF66BB6A),
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToStatistics
                    )
                }
            }

            // Nút Bắt đầu ôn tập
            item {
                Button(
                    onClick = onStartReview,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    enabled = uiState.countToReviewToday > 0
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (uiState.countToReviewToday > 0) 
                            "Ôn tập ngay (${uiState.countToReviewToday} thẻ)" 
                        else "Hết thẻ cần ôn tập", 
                        fontSize = 18.sp
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Từ vựng gần đây",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            // Danh sách từ vựng
            items(uiState.itemList) { card ->
                FlashcardItem(
                    card = card,
                    onDelete = { onDeleteCard(card) },
                    onSell = { onSellCard(card) }
                )
            }
        }
    }
}

@Composable
fun StatCard(label: String, count: String, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxHeight(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f))
    ) {
        Column(
            modifier = Modifier
                .padding(vertical = 12.dp, horizontal = 4.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = count,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = color,
                textAlign = TextAlign.Center
            )
            Text(
                text = label,
                fontSize = 11.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

@Composable
fun FlashcardItem(
    card: Flashcard,
    onDelete: () -> Unit,
    onSell: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = card.word, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(text = card.pinyin, fontSize = 14.sp, color = Color.Gray)
                Text(text = card.meaning, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
            }
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = Color.Red.copy(alpha = 0.6f)
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                Surface(
                    color = when (card.level) {
                        "Mastered" -> Color(0xFF66BB6A)
                        "Review" -> Color(0xFFFFA726)
                        "Learning" -> Color(0xFF42A5F5)
                        "Again" -> Color(0xFFEF5350)
                        else -> Color.LightGray
                    },
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = when(card.level) {
                            "Mastered" -> "Đã thuộc"
                            "Review" -> "Ôn tập"
                            "Learning" -> "Đang học"
                            "Again" -> "Chưa nhớ"
                            else -> "Mới"
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        color = Color.White,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}
