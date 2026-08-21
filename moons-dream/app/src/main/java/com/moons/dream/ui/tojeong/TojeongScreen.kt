package com.moons.dream.ui.tojeong

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.moons.dream.MoonsDreamApp
import com.moons.dream.R
import com.moons.dream.ads.InterstitialAdManager
import com.moons.dream.ui.theme.GlassCard
import com.moons.dream.ui.theme.Mist
import com.moons.dream.ui.theme.MoonGlow
import com.moons.dream.ui.theme.MoonlightHeader
import com.moons.dream.ui.theme.moonlightTextFieldColors
import java.time.LocalDate

@Composable
fun TojeongScreen(
    app: MoonsDreamApp,
    interstitialAdManager: InterstitialAdManager,
) {
    val repository = app.container.tojeongRepository
    var yearText by rememberSaveable { mutableStateOf("") }
    var monthText by rememberSaveable { mutableStateOf("") }
    var dayText by rememberSaveable { mutableStateOf("") }
    var resultCode by rememberSaveable { mutableStateOf<String?>(null) }
    var fortuneText by rememberSaveable { mutableStateOf<String?>(null) }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        MoonlightHeader(
            title = stringResource(R.string.tojeong_title),
            subtitle = "달의 흐름으로 한 해의 운세를 비춰봅니다",
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "${LocalDate.now().year}년 운세",
                        style = MaterialTheme.typography.titleLarge,
                        color = MoonGlow,
                    )
                    Text(
                        text = "음력 생년월일을 입력해 주세요",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Mist,
                        modifier = Modifier.padding(top = 3.dp, bottom = 14.dp),
                    )

                    MoonlightTextField(
                        value = yearText,
                        onValueChange = { yearText = it.filter { c -> c.isDigit() }.take(4) },
                        label = stringResource(R.string.tojeong_year_hint),
                    )
                    Spacer(modifier = Modifier.height(9.dp))
                    MoonlightTextField(
                        value = monthText,
                        onValueChange = { monthText = it.filter { c -> c.isDigit() }.take(2) },
                        label = stringResource(R.string.tojeong_month_hint),
                    )
                    Spacer(modifier = Modifier.height(9.dp))
                    MoonlightTextField(
                        value = dayText,
                        onValueChange = { dayText = it.filter { c -> c.isDigit() }.take(2) },
                        label = stringResource(R.string.tojeong_day_hint),
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            errorMessage = null

                            val year = yearText.toIntOrNull()
                            val month = monthText.toIntOrNull()
                            val day = dayText.toIntOrNull()

                            if (year == null || month == null || day == null) {
                                errorMessage = app.getString(R.string.tojeong_invalid_input)
                                resultCode = null
                                fortuneText = null
                                return@Button
                            }

                            val code = repository.calculate(year, month, day)
                            if (code == null) {
                                errorMessage = app.getString(R.string.tojeong_invalid_input)
                                resultCode = null
                                fortuneText = null
                                return@Button
                            }

                            interstitialAdManager.showThenContinue {
                                resultCode = code
                                fortuneText = repository.getFortune(code)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MoonGlow,
                            contentColor = Color.Black,
                        ),
                    ) {
                        Text(
                            text = stringResource(R.string.tojeong_submit),
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                        )
                    }
                }
            }

            errorMessage?.let { msg ->
                Text(
                    text = msg,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 12.dp),
                )
            }

            resultCode?.let {
                Spacer(modifier = Modifier.height(24.dp))
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = fortuneText ?: stringResource(R.string.tojeong_not_found),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun MoonlightTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = Mist) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = moonlightTextFieldColors(),
    )
}
