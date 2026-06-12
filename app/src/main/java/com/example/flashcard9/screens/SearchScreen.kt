package com.example.flashcard9.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.flashcard9.model.Flashcard
import com.example.flashcard9.viewmodel.FlashcardViewModel
import kotlinx.coroutines.delay

@Composable
fun SearchScreen(
    viewModel: FlashcardViewModel,
    onNavigateBack: () -> Unit = {}
) {
    var queryState by remember { mutableStateOf(TextFieldValue("")) }
    var isVietToZh by remember { mutableStateOf(true) } 
    val searchResult by viewModel.searchResult.collectAsState()
    val pinyinResult by viewModel.pinyinResult.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    // Tự động tra cứu sau khi ngừng nhập 800ms
    LaunchedEffect(queryState.text, isVietToZh) {
        if (queryState.text.isNotBlank()) {
            delay(800)
            viewModel.searchWord(queryState.text, isVietToZh)
        }
    }

    SearchScreenContent(
        searchResult = searchResult,
        pinyinResult = pinyinResult,
        isLoading = isLoading,
        query = queryState,
        isVietToZh = isVietToZh,
        onQueryChange = { queryState = it },
        onToggleLang = { 
            isVietToZh = !isVietToZh
        },
        onSpeak = { viewModel.speak(it) },
        onAddCard = { 
            viewModel.insert(it)
            onNavigateBack()
        },
        onNavigateBack = onNavigateBack
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreenContent(
    searchResult: String?,
    pinyinResult: String? = null,
    isLoading: Boolean = false,
    query: TextFieldValue = TextFieldValue(""),
    isVietToZh: Boolean = false,
    onQueryChange: (TextFieldValue) -> Unit = {},
    onToggleLang: () -> Unit = {},
    onSpeak: (String) -> Unit = {},
    onAddCard: (Flashcard) -> Unit,
    onNavigateBack: () -> Unit
) {
    var customWord by remember { mutableStateOf(TextFieldValue("")) }
    var customPinyin by remember { mutableStateOf(TextFieldValue("")) }
    var customMeaning by remember { mutableStateOf(TextFieldValue("")) }

    // Đồng bộ hóa tất cả kết quả vào Form cùng lúc
    LaunchedEffect(searchResult, pinyinResult) {
        if (!searchResult.isNullOrBlank() && 
            searchResult != "Không tìm thấy kết quả" && 
            searchResult != "Không tìm thấy nghĩa" &&
            !searchResult.startsWith("Lỗi kết nối")) {

            if (isVietToZh) {
                customWord = TextFieldValue(searchResult)
                customMeaning = TextFieldValue(query.text)
            } else {
                customWord = TextFieldValue(query.text)
                customMeaning = TextFieldValue(searchResult)
            }
        }
        if (!pinyinResult.isNullOrBlank()) {
            customPinyin = TextFieldValue(pinyinResult)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        if (isVietToZh) "Việt - Trung" else "Trung - Việt", 
                        fontWeight = FontWeight.Bold 
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onToggleLang) {
                        Icon(Icons.Default.SwapHoriz, contentDescription = "Đổi hướng")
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
                .verticalScroll(rememberScrollState())
        ) {
            // Ô tìm kiếm chính
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(if (isVietToZh) "Nhập tiếng Việt (v.d: nhỏ)..." else "Nhập chữ Hán...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.text.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange(TextFieldValue("")) }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear")
                        }
                    }
                },
                singleLine = false,
                maxLines = 3,
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Text,
                    autoCorrectEnabled = true, // QUAN TRỌNG: Phải bật để gõ được dấu tiếng Việt
                    capitalization = androidx.compose.ui.text.input.KeyboardCapitalization.None
                )
            )

            Spacer(modifier = Modifier.height(20.dp))

            if (isLoading) {
                Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (query.text.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Nhập từ vựng để bắt đầu", color = Color.Gray)
                }
            } else if (searchResult != null) {
                if (searchResult.startsWith("Lỗi") || searchResult.startsWith("Không tìm thấy")) {
                    // Hiển thị trạng thái Lỗi chuyên nghiệp
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = searchResult,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center
                        )
                        if (searchResult.startsWith("Lỗi")) {
                            Text(
                                text = "Vui lòng kiểm tra kết nối internet",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }
                    }
                } else {
                    // Hiển thị kết quả thành công
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = customWord.text,
                                fontSize = 48.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            
                            if (customPinyin.text.isNotBlank()) {
                                Text(
                                    text = customPinyin.text,
                                    fontSize = 20.sp,
                                    color = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            }

                            Text(
                                text = customMeaning.text,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Medium
                            )

                            Spacer(modifier = Modifier.height(16.dp))
                            
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { onSpeak(customWord.text) }) {
                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, "Phát âm", tint = MaterialTheme.colorScheme.primary)
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Button(
                                    onClick = {
                                        onAddCard(Flashcard(word = customWord.text, pinyin = customPinyin.text, meaning = customMeaning.text))
                                    },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.Add, null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Lưu vào bộ thẻ")
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Text("Chỉnh sửa thủ công nếu cần:", style = MaterialTheme.typography.labelLarge, color = Color.Gray)
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = customWord,
                        onValueChange = { customWord = it },
                        label = { Text("Chữ Hán") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        singleLine = false,
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                            keyboardType = androidx.compose.ui.text.input.KeyboardType.Text,
                            autoCorrectEnabled = true
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = customPinyin,
                        onValueChange = { customPinyin = it },
                        label = { Text("Pinyin") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        placeholder = { Text("Pinyin...") },
                        singleLine = false,
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                            keyboardType = androidx.compose.ui.text.input.KeyboardType.Text,
                            autoCorrectEnabled = true
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = customMeaning,
                        onValueChange = { customMeaning = it },
                        label = { Text("Nghĩa Việt") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        singleLine = false,
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                            keyboardType = androidx.compose.ui.text.input.KeyboardType.Text,
                            autoCorrectEnabled = true
                        )
                    )
                }
            }
        }
    }
}
