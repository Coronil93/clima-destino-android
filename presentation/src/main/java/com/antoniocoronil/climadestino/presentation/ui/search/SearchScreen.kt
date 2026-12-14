package com.antoniocoronil.climadestino.presentation.ui.search

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.antoniocoronil.climadestino.domain.usecase.location.SearchLocationsUseCase.Companion.MIN_QUERY_LENGTH
import com.antoniocoronil.climadestino.presentation.R
import com.antoniocoronil.climadestino.presentation.ui.theme.ClimaDestinoTheme
import com.antoniocoronil.climadestino.presentation.ui.theme.Spacing

@Composable
fun SearchRoute(
    onLocationClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val query by viewModel.query.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SearchScreen(
        query = query,
        uiState = uiState,
        onQueryChange = viewModel::onQueryChange,
        onRetry = viewModel::retry,
        onLocationClick = onLocationClick,
        modifier = modifier,
    )
}

@Composable
fun SearchScreen(
    query: String,
    uiState: SearchUiState,
    onQueryChange: (String) -> Unit,
    onRetry: () -> Unit,
    onLocationClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(modifier = modifier) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = Spacing.medium),
        ) {
            Text(
                text = stringResource(R.string.search_title),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(vertical = Spacing.medium),
            )
            SearchField(query = query, onQueryChange = onQueryChange)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                when (uiState) {
                    SearchUiState.EmptyQuery -> CenteredMessage(
                        text = stringResource(R.string.search_min_length, MIN_QUERY_LENGTH),
                        modifier = Modifier.align(Alignment.Center),
                    )
                    SearchUiState.Loading -> CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                    )
                    is SearchUiState.Success -> LocationList(
                        locations = uiState.locations,
                        onLocationClick = onLocationClick,
                    )
                    SearchUiState.NoResults -> CenteredMessage(
                        text = stringResource(R.string.search_no_results),
                        modifier = Modifier.align(Alignment.Center),
                    )
                    SearchUiState.Error -> ErrorMessage(
                        onRetry = onRetry,
                        modifier = Modifier.align(Alignment.Center),
                    )
                }
            }
            Text(
                text = stringResource(R.string.attribution),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(vertical = Spacing.small),
            )
        }
    }
}

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        label = { Text(stringResource(R.string.search_label)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { keyboardController?.hide() }),
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
private fun CenteredMessage(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = modifier.padding(Spacing.large),
    )
}

@Composable
private fun ErrorMessage(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.padding(Spacing.large),
    ) {
        Text(
            text = stringResource(R.string.search_error),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(Spacing.medium))
        Button(onClick = onRetry) {
            Text(stringResource(R.string.retry))
        }
    }
}

@Composable
private fun LocationList(
    locations: List<LocationUi>,
    onLocationClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(modifier = modifier.fillMaxSize()) {
        items(items = locations, key = { it.id }) { location ->
            LocationItem(location = location, onClick = { onLocationClick(location.id) })
            HorizontalDivider()
        }
    }
}

@Composable
private fun LocationItem(
    location: LocationUi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ListItem(
        headlineContent = {
            Text(text = location.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
        },
        supportingContent = location.subtitle?.let { subtitle ->
            { Text(text = subtitle, maxLines = 1, overflow = TextOverflow.Ellipsis) }
        },
        leadingContent = location.flag?.let { flag ->
            {
                Text(
                    text = flag,
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.clearAndSetSemantics {},
                )
            }
        },
        modifier = modifier.clickable(onClick = onClick),
    )
}

private val previewLocations = listOf(
    LocationUi(id = 1, name = "Madrid", flag = "🇪🇸", subtitle = "Comunidad de Madrid, España"),
    LocationUi(id = 2, name = "Madrid", flag = "🇺🇸", subtitle = "Iowa, Estados Unidos"),
    LocationUi(id = 3, name = "Madrid", flag = "🇨🇴", subtitle = "Cundinamarca, Colombia"),
)

private class SearchUiStatePreviewProvider : PreviewParameterProvider<SearchUiState> {
    override val values = sequenceOf(
        SearchUiState.EmptyQuery,
        SearchUiState.Loading,
        SearchUiState.Success(previewLocations),
        SearchUiState.NoResults,
        SearchUiState.Error,
    )
}

@Preview(showBackground = true)
@Composable
private fun SearchScreenPreview(
    @PreviewParameter(SearchUiStatePreviewProvider::class) uiState: SearchUiState,
) {
    ClimaDestinoTheme {
        SearchScreen(
            query = "madrid",
            uiState = uiState,
            onQueryChange = {},
            onRetry = {},
            onLocationClick = {},
        )
    }
}

@Preview(name = "Results · dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Results · font 200%", fontScale = 2f, showBackground = true)
@Composable
private fun SearchScreenResultsPreview() {
    ClimaDestinoTheme {
        SearchScreen(
            query = "madrid",
            uiState = SearchUiState.Success(previewLocations),
            onQueryChange = {},
            onRetry = {},
            onLocationClick = {},
        )
    }
}
