package com.antoniocoronil.climadestino.presentation.ui.detail

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.antoniocoronil.climadestino.presentation.R
import com.antoniocoronil.climadestino.presentation.ui.theme.ClimaDestinoTheme
import com.antoniocoronil.climadestino.presentation.ui.theme.Spacing

@Composable
fun DetailRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    DetailScreen(
        uiState = uiState,
        onBack = onBack,
        onRetry = viewModel::retry,
        onRetryWeather = viewModel::retryWeather,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    uiState: DetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onRetryWeather: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.detail_back),
                        )
                    }
                },
            )
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when (uiState) {
                DetailUiState.Loading -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                )
                DetailUiState.Error -> ErrorMessage(
                    text = stringResource(R.string.detail_error),
                    onRetry = onRetry,
                    modifier = Modifier.align(Alignment.Center),
                )
                is DetailUiState.Success -> DetailContent(
                    location = uiState.location,
                    weather = uiState.weather,
                    onRetryWeather = onRetryWeather,
                )
            }
        }
    }
}

@Composable
private fun DetailContent(
    location: LocationDetailUi,
    weather: WeatherUiState,
    onRetryWeather: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(Spacing.medium),
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.medium),
    ) {
        LocationHeader(location = location)
        WeatherCard(weather = weather, onRetry = onRetryWeather)
    }
}

@Composable
private fun LocationHeader(location: LocationDetailUi, modifier: Modifier = Modifier) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
        location.flag?.let { flag ->
            Text(
                text = flag,
                style = MaterialTheme.typography.displaySmall,
                modifier = Modifier.clearAndSetSemantics {},
            )
            Spacer(Modifier.width(Spacing.medium))
        }
        Column {
            Text(text = location.name, style = MaterialTheme.typography.headlineMedium)
            location.subtitle?.let { subtitle ->
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            location.population?.let { population ->
                Text(
                    text = stringResource(R.string.detail_population, population),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun WeatherCard(weather: WeatherUiState, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.medium),
        ) {
            when (weather) {
                WeatherUiState.Loading -> CircularProgressIndicator()
                WeatherUiState.Error -> ErrorMessage(
                    text = stringResource(R.string.detail_weather_unavailable),
                    onRetry = onRetry,
                )
                is WeatherUiState.Success -> WeatherDetails(weather = weather.weather)
            }
        }
    }
}

@Composable
private fun WeatherDetails(weather: WeatherUi, modifier: Modifier = Modifier) {
    Column(
        verticalArrangement = Arrangement.spacedBy(Spacing.small),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = weather.conditionEmoji,
                style = MaterialTheme.typography.displaySmall,
                modifier = Modifier.clearAndSetSemantics {},
            )
            Spacer(Modifier.width(Spacing.medium))
            Column {
                Text(
                    text = stringResource(R.string.detail_temperature_value, weather.temperature),
                    style = MaterialTheme.typography.displaySmall,
                )
                Text(
                    text = stringResource(weather.conditionLabel),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
        InfoRow(
            label = stringResource(R.string.detail_apparent_temperature),
            value = stringResource(R.string.detail_temperature_value, weather.apparentTemperature),
        )
        InfoRow(
            label = stringResource(R.string.detail_humidity),
            value = stringResource(R.string.detail_humidity_value, weather.humidity),
        )
        InfoRow(
            label = stringResource(R.string.detail_wind),
            value = stringResource(R.string.detail_wind_value, weather.windSpeed),
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String, modifier: Modifier = Modifier) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {},
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(text = value, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun ErrorMessage(text: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.padding(Spacing.large),
    ) {
        Text(text = text, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.height(Spacing.medium))
        Button(onClick = onRetry) {
            Text(stringResource(R.string.retry))
        }
    }
}

private val previewLocation = LocationDetailUi(
    name = "Cádiz",
    flag = "🇪🇸",
    subtitle = "Andalucía, España",
    population = "116.979",
)

private val previewWeather = WeatherUi(
    temperature = 18,
    apparentTemperature = 17,
    humidity = 72,
    windSpeed = 14,
    conditionLabel = R.string.weather_partly_cloudy,
    conditionEmoji = "⛅",
)

private class DetailUiStatePreviewProvider : PreviewParameterProvider<DetailUiState> {
    override val values = sequenceOf(
        DetailUiState.Loading,
        DetailUiState.Error,
        DetailUiState.Success(previewLocation, WeatherUiState.Loading),
        DetailUiState.Success(previewLocation, WeatherUiState.Success(previewWeather)),
        DetailUiState.Success(previewLocation, WeatherUiState.Error),
    )
}

@Preview(showBackground = true)
@Composable
private fun DetailScreenPreview(
    @PreviewParameter(DetailUiStatePreviewProvider::class) uiState: DetailUiState,
) {
    ClimaDestinoTheme {
        DetailScreen(uiState = uiState, onBack = {}, onRetry = {}, onRetryWeather = {})
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun DetailScreenWeatherPreview() {
    ClimaDestinoTheme {
        DetailScreen(
            uiState = DetailUiState.Success(previewLocation, WeatherUiState.Success(previewWeather)),
            onBack = {},
            onRetry = {},
            onRetryWeather = {},
        )
    }
}
