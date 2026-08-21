package com.moons.dream.ui.dream

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moons.dream.MoonsDreamApp
import com.moons.dream.R
import com.moons.dream.ads.InterstitialAdManager
import com.moons.dream.data.entity.DreamEntity
import com.moons.dream.ui.theme.GlassCard
import com.moons.dream.ui.theme.MoonGlow
import com.moons.dream.ui.theme.MoonSilver
import com.moons.dream.ui.theme.MoonlightHeader
import com.moons.dream.ui.theme.moonlightTextFieldColors
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class DreamViewModel(
    private val app: MoonsDreamApp,
) : ViewModel() {
    private val repository = app.container.dreamRepository

    /** TextField에만 반영. 타이핑해도 검색/결과는 바뀌지 않음. */
    private val _inputQuery = MutableStateFlow("")
    val inputQuery: StateFlow<String> = _inputQuery.asStateFlow()

    /** 돋보기/키보드 검색으로 확정된 쿼리. 이 값으로만 검색. */
    private val _submittedQuery = MutableStateFlow("")
    val submittedQuery: StateFlow<String> = _submittedQuery.asStateFlow()

    private val _loading = MutableStateFlow(true)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    val results: StateFlow<List<DreamEntity>> = _submittedQuery
        .flatMapLatest { q -> repository.search(q) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _loading.value = false
        }
    }

    fun onInputChange(value: String) {
        _inputQuery.value = value
    }

    fun submitSearch() {
        _submittedQuery.value = _inputQuery.value.trim()
    }
}

@Composable
fun DreamScreen(
    viewModel: DreamViewModel,
    interstitialAdManager: InterstitialAdManager,
) {
    val inputQuery by viewModel.inputQuery.collectAsState()
    val submittedQuery by viewModel.submittedQuery.collectAsState()
    val results by viewModel.results.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    fun runSearch() {
        val query = inputQuery.trim()
        fun finishSearch() {
            viewModel.submitSearch()
            keyboardController?.hide()
            focusManager.clearFocus()
        }
        if (query.isBlank()) {
            finishSearch()
            return
        }
        interstitialAdManager.showThenContinue { finishSearch() }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        MoonlightHeader(
            title = stringResource(R.string.tab_dream),
            subtitle = "밤의 기억 속에 숨은 의미를 찾아보세요",
        )
        OutlinedTextField(
            value = inputQuery,
            onValueChange = viewModel::onInputChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            placeholder = { Text(stringResource(R.string.dream_search_hint)) },
            leadingIcon = {
                IconButton(onClick = ::runSearch) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = stringResource(R.string.dream_search_action),
                    )
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { runSearch() }),
            shape = RoundedCornerShape(18.dp),
            colors = moonlightTextFieldColors(),
        )
        DreamAlarmSettingsCard()

        Box(modifier = Modifier.weight(1f)) {
            when {
                loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = MoonGlow)
                    }
                }
                submittedQuery.isBlank() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(R.string.dream_empty_query),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                results.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(R.string.dream_no_results),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                    ) {
                        items(results, key = { it.id }) { dream ->
                            DreamResultCard(dream)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DreamResultCard(dream: DreamEntity) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = dream.keyword,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MoonSilver,
            )
            if (dream.interpretation.isNotBlank()) {
                Text(
                    text = dream.interpretation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }
    }
}
