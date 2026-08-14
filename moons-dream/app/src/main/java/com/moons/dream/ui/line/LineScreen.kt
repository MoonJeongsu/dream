package com.moons.dream.ui.line

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import com.moons.dream.MoonsDreamApp
import com.moons.dream.R
import com.moons.dream.data.model.LineItem
import com.moons.dream.ui.theme.GlassCard
import com.moons.dream.ui.theme.MoonGlow
import com.moons.dream.ui.theme.MoonSilver
import com.moons.dream.ui.theme.MoonlightHeader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LineListScreen(
    app: MoonsDreamApp,
    onLineClick: (Int) -> Unit,
) {
    val lines = remember { app.container.lineRepository.getLines() }

    Column(modifier = Modifier.fillMaxSize()) {
        MoonlightHeader(
            title = stringResource(R.string.tab_line),
            subtitle = "손바닥에 새겨진 삶의 이야기를 읽어보세요",
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            items(lines, key = { it.id }) { line ->
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onLineClick(line.id) },
                ) {
                    Text(
                        text = line.title,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 15.dp),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MoonSilver,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LineDetailScreen(
    app: MoonsDreamApp,
    lineId: Int,
    onBack: () -> Unit,
) {
    val line = remember(lineId) { app.container.lineRepository.getLine(lineId) }
    val context = LocalContext.current

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text(line?.title ?: stringResource(R.string.line_detail_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = MoonGlow,
                    navigationIconContentColor = MoonGlow,
                ),
            )
        },
    ) { padding ->
        if (line == null) {
            Text(
                text = stringResource(R.string.dream_no_results),
                modifier = Modifier.padding(padding).padding(16.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            Text(
                text = line.title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MoonSilver,
            )
            line.imageRes?.let { resName ->
                val resId = context.resources.getIdentifier(resName, "drawable", context.packageName)
                if (resId != 0) {
                    LineImage(resId = resId, modifier = Modifier.padding(vertical = 16.dp))
                }
            }
            Text(
                text = line.body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

@Composable
private fun LineImage(resId: Int, modifier: Modifier = Modifier) {
    androidx.compose.foundation.Image(
        painter = androidx.compose.ui.res.painterResource(resId),
        contentDescription = null,
        modifier = modifier.fillMaxWidth(),
        contentScale = ContentScale.FillWidth,
    )
}
