package com.example.flashcard9.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.flashcard9.model.Flashcard
import com.example.flashcard9.viewmodel.FlashcardViewModel

@Composable
fun FlashcardScreen(
    viewModel: FlashcardViewModel,
    onNavigateBack: () -> Unit = {}
) {
    val cardsToReview by viewModel.cardsToReview.collectAsState()
    
    FlashcardScreenContent(
        cardsToReview = cardsToReview,
        onUpdateProgress = { card, result -> viewModel.updateProgress(card, result) },
        onNavigateBack = onNavigateBack,
        onSpeak = { viewModel.speak(it) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlashcardScreenContent(
    cardsToReview: List<Flashcard>,
    onUpdateProgress: (Flashcard, FlashcardViewModel.ReviewResult) -> Unit,
    onNavigateBack: () -> Unit,
    onSpeak: (String) -> Unit = {}
) {
    var currentIndex by remember { mutableIntStateOf(0) }
    var isFlipped by remember { mutableStateOf(false) }

    LaunchedEffect(currentIndex) {
        if (cardsToReview.isNotEmpty() && currentIndex < cardsToReview.size) {
            onSpeak(cardsToReview[currentIndex].word)
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Ôn tập thẻ", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (cardsToReview.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Không có thẻ nào cần ôn tập!", style = MaterialTheme.typography.bodyLarge)
            }
        } else if (currentIndex >= cardsToReview.size) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🎉 Hoàn thành buổi ôn tập!", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(onClick = { currentIndex = 0; isFlipped = false }, shape = RoundedCornerShape(12.dp)) {
                        Text("Làm lại")
                    }
                }
            }
        } else {
            val currentCard = cardsToReview[currentIndex]
            
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Progress
                LinearProgressIndicator(
                    progress = { (currentIndex + 1).toFloat() / cardsToReview.size },
                    modifier = Modifier.fillMaxWidth().height(8.dp),
                    strokeCap = StrokeCap.Round
                )
                
                Spacer(modifier = Modifier.height(32.dp))

                // Card
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    FlipCard(
                        card = currentCard,
                        isFlipped = isFlipped,
                        onFlip = { isFlipped = !isFlipped },
                        onSpeak = { onSpeak(currentCard.word) }
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Action Buttons
                if (isFlipped) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onUpdateProgress(currentCard, FlashcardViewModel.ReviewResult.AGAIN); isFlipped = false; currentIndex++ },
                            modifier = Modifier.weight(1f).height(56.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF44336)),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("Chưa nhớ", fontSize = 12.sp, fontWeight = FontWeight.Bold) }

                        Button(
                            onClick = { onUpdateProgress(currentCard, FlashcardViewModel.ReviewResult.REVIEW); isFlipped = false; currentIndex++ },
                            modifier = Modifier.weight(1f).height(56.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800)),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("Ôn lại", fontSize = 12.sp, fontWeight = FontWeight.Bold) }

                        Button(
                            onClick = { onUpdateProgress(currentCard, FlashcardViewModel.ReviewResult.MASTER); isFlipped = false; currentIndex++ },
                            modifier = Modifier.weight(1f).height(56.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("Đã nhớ", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                    }
                } else {
                    Button(
                        onClick = { isFlipped = true },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Xem đáp án", fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
fun FlipCard(
    card: Flashcard,
    isFlipped: Boolean,
    onFlip: () -> Unit,
    onSpeak: () -> Unit
) {
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 500),
        label = "FlipAnimation"
    )

    Card(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .clickable { onFlip() },
        shape = RoundedCornerShape(32.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (rotation <= 90f) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            if (rotation <= 90f) {
                // Front
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                    IconButton(onClick = onSpeak, modifier = Modifier.align(Alignment.End)) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, "Speak", tint = MaterialTheme.colorScheme.primary)
                    }
                    Text(text = card.word, fontSize = 64.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = card.pinyin, fontSize = 24.sp, color = MaterialTheme.colorScheme.secondary, textAlign = TextAlign.Center)
                }
            } else {
                // Back
                Column(
                    modifier = Modifier.graphicsLayer { rotationY = 180f }.padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "Ý nghĩa", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = card.meaning, fontSize = 32.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    
                    if (card.example.isNotBlank()) {
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(text = "Ví dụ", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = card.example, fontSize = 18.sp, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f))
                    }
                }
            }
        }
    }
}
