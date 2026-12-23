package com.vincenthzr.locationspoofer.ui.screen

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amap.api.maps.AMapException
import com.amap.api.services.core.PoiItem
import com.amap.api.services.poisearch.PoiResult
import com.amap.api.services.poisearch.PoiSearch
import com.baidu.mapapi.search.poi.OnGetPoiSearchResultListener
import com.baidu.mapapi.search.poi.PoiCitySearchOption
import com.baidu.mapapi.search.poi.PoiDetailResult
import com.baidu.mapapi.search.poi.PoiDetailSearchResult
import com.baidu.mapapi.search.poi.PoiIndoorResult
import com.vincenthzr.locationspoofer.data.model.MapEngine
import com.vincenthzr.locationspoofer.data.model.extensions.activeEngine
import com.vincenthzr.locationspoofer.ui.R
import com.vincenthzr.locationspoofer.ui.theme.AccentBlue

@Composable
fun HomeSearchBar(
    query: String,
    searchMode: com.vincenthzr.locationspoofer.data.model.SearchMode,
    onSearchModeChange: (com.vincenthzr.locationspoofer.data.model.SearchMode) -> Unit,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onFocus: () -> Unit = {},
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
) {
    Box(
        modifier = modifier
            .height(52.dp)
            .shadow(
                elevation = 6.dp,
                shape = RoundedCornerShape(26.dp),
                ambientColor = Color.Black.copy(alpha = 0.05f),
                spotColor = Color.Black.copy(alpha = 0.1f),
            )
            .background(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(26.dp),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            androidx.compose.foundation.text.BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                textStyle = androidx.compose.ui.text.TextStyle(
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium,
                ),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(start = 20.dp, end = 8.dp)
                    .then(
                        focusRequester?.let { Modifier.focusRequester(it) } ?: Modifier,
                    )
                    .onFocusChanged { if (it.isFocused) onFocus() },
                decorationBox = { innerTextField ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.weight(1f)) {
                            if (query.isEmpty()) {
                                Text(
                                    stringResource(R.string.search_place_building_coord_hint),
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                                    fontWeight = FontWeight.Normal,
                                )
                            }
                            innerTextField()
                        }
                    }
                },
            )

            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.size(36.dp),
                ) {
                    Icon(
                        Icons.Rounded.Close,
                        null,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    )
                }
                Spacer(Modifier.width(4.dp))
            }

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(AccentBlue)
                    .clickable { onSearch() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Rounded.Search,
                    stringResource(R.string.search),
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

private var cachedPlacesClient: com.google.android.libraries.places.api.net.PlacesClient? = null

// POI搜索
fun performPoiSearch(
    context: Context,
    mapEngine: MapEngine,
    keyword: String,
    isDomestic: Boolean = true,
    amapApiKey: String = "",
    baiduApiKey: String = "",
    googleApiKey: String = "",
    onResult: (List<AppPoiItem>) -> Unit,
) {
    val activeEngine = mapEngine.activeEngine(
        isDomesticEnvironment = isDomestic,
        amapApiKey = amapApiKey,
        baiduApiKey = baiduApiKey,
        googleApiKey = googleApiKey,
    )

    when (activeEngine) {
        MapEngine.AMAP -> {
            try {
                val query = PoiSearch.Query(keyword, "", "")
                query.pageSize = 10
                query.pageNum = 0
                val search = PoiSearch(context, query)
                search.setOnPoiSearchListener(object : PoiSearch.OnPoiSearchListener {
                    override fun onPoiSearched(
                        result: PoiResult?,
                        rCode: Int,
                    ) {
                        if (rCode == 1000 && result != null) {
                            onResult(
                                result.pois?.map {
                                    AppPoiItem(
                                        it.title ?: "",
                                        it.snippet ?: "",
                                        it.latLonPoint.latitude,
                                        it.latLonPoint.longitude,
                                    )
                                } ?: emptyList(),
                            )
                        } else {
                            if (rCode == 10003 || rCode == 10012 || rCode == 10013 || rCode == 10014 || rCode == 1800 || rCode == 18000) {
                                Toast.makeText(
                                    context,
                                    context.getString(R.string.amap_search_failed_quota),
                                    Toast.LENGTH_LONG,
                                ).show()
                            } else if (rCode != 1000) {
                                Toast.makeText(
                                    context,
                                    context.getString(R.string.amap_search_failed_code_format, rCode),
                                    Toast.LENGTH_SHORT,
                                ).show()
                            }
                            onResult(emptyList())
                        }
                    }

                    override fun onPoiItemSearched(item: PoiItem?, rCode: Int) {}
                })
                search.searchPOIAsyn()
            } catch (e: Exception) {
                e.printStackTrace()
                val msg = e.message ?: ""
                if (e is AMapException || msg.contains(
                        "limit",
                        ignoreCase = true,
                    ) || msg.contains("额度")
                ) {
                    Toast.makeText(
                        context,
                        context.getString(R.string.amap_search_exception_format, msg),
                        Toast.LENGTH_LONG,
                    ).show()
                }
                onResult(emptyList())
            }
        }

        MapEngine.BAIDU -> {
            try {
                val mPoiSearch = com.baidu.mapapi.search.poi.PoiSearch.newInstance()
                mPoiSearch.setOnGetPoiSearchResultListener(object :
                    OnGetPoiSearchResultListener {
                    override fun onGetPoiResult(result: com.baidu.mapapi.search.poi.PoiResult?) {
                        if (result == null || result.error != com.baidu.mapapi.search.core.SearchResult.ERRORNO.NO_ERROR) {
                            onResult(emptyList())
                            mPoiSearch.destroy()
                            return
                        }
                        val items = result.allPoi?.map {
                            AppPoiItem(
                                it.name ?: "",
                                it.address ?: "",
                                it.location.latitude,
                                it.location.longitude,
                            )
                        } ?: emptyList()
                        onResult(items)
                        mPoiSearch.destroy()
                    }

                    override fun onGetPoiDetailResult(p0: PoiDetailResult?) {}
                    override fun onGetPoiDetailResult(p0: PoiDetailSearchResult?) {}
                    override fun onGetPoiIndoorResult(p0: PoiIndoorResult?) {}
                })
                val option = PoiCitySearchOption()
                    .city("全国")
                    .keyword(keyword)
                    .pageNum(0)
                    .pageCapacity(20)
                mPoiSearch.searchInCity(option)
            } catch (e: Exception) {
                e.printStackTrace()
                onResult(emptyList())
            }
        }

        else -> {
            try {
                if (googleApiKey.isBlank()) {
                    Toast.makeText(context, context.getString(R.string.google_key_required_hint), Toast.LENGTH_LONG).show()
                    onResult(emptyList())
                    return
                }
                if (!com.google.android.libraries.places.api.Places.isInitialized()) {
                    com.google.android.libraries.places.api.Places.initialize(context.applicationContext, googleApiKey)
                }
                val placesClient = cachedPlacesClient ?: com.google.android.libraries.places.api.Places.createClient(context.applicationContext).also { cachedPlacesClient = it }
                val sessionToken = com.google.android.libraries.places.api.model.AutocompleteSessionToken.newInstance()
                val worldBounds = com.google.android.libraries.places.api.model.RectangularBounds.newInstance(
                    com.google.android.gms.maps.model.LatLng(-90.0, -180.0),
                    com.google.android.gms.maps.model.LatLng(90.0, 180.0),
                )
                val autocompleteRequest = com.google.android.libraries.places.api.net.FindAutocompletePredictionsRequest.builder()
                    .setQuery(keyword)
                    .setLocationBias(worldBounds)
                    .setSessionToken(sessionToken)
                    .build()

                placesClient.findAutocompletePredictions(autocompleteRequest)
                    .addOnSuccessListener { autocompleteResponse ->
                        val predictions = autocompleteResponse.autocompletePredictions
                        if (predictions.isEmpty()) {
                            Toast.makeText(context, context.getString(R.string.no_search_results), Toast.LENGTH_SHORT).show()
                            onResult(emptyList())
                            return@addOnSuccessListener
                        }
                        val fetchFields = listOf(
                            com.google.android.libraries.places.api.model.Place.Field.ID,
                            com.google.android.libraries.places.api.model.Place.Field.NAME,
                            com.google.android.libraries.places.api.model.Place.Field.LAT_LNG,
                            com.google.android.libraries.places.api.model.Place.Field.ADDRESS,
                        )
                        val resultList = mutableListOf<AppPoiItem>()
                        val topPredictions = predictions.take(5)
                        var completedCount = 0
                        topPredictions.forEach { prediction ->
                            val fetchRequest = com.google.android.libraries.places.api.net.FetchPlaceRequest.newInstance(prediction.placeId, fetchFields)
                            placesClient.fetchPlace(fetchRequest)
                                .addOnSuccessListener { fetchResponse ->
                                    val place = fetchResponse.place
                                    val latLng = place.latLng
                                    if (latLng != null) {
                                        resultList.add(
                                            AppPoiItem(
                                                title = place.name ?: prediction.getPrimaryText(null).toString(),
                                                snippet = place.address ?: prediction.getSecondaryText(null).toString(),
                                                lat = latLng.latitude,
                                                lng = latLng.longitude,
                                            ),
                                        )
                                    }
                                }
                                .addOnCompleteListener {
                                    completedCount++
                                    if (completedCount == topPredictions.size) {
                                        onResult(resultList)
                                    }
                                }
                        }
                    }
                    .addOnFailureListener { exception ->
                        Toast.makeText(context, "Google Search Error: ${exception.message}", Toast.LENGTH_LONG).show()
                        onResult(emptyList())
                    }
            } catch (e: Exception) {
                Toast.makeText(context, "Google Search Catch Error: ${e.message}", Toast.LENGTH_LONG).show()
                onResult(emptyList())
            }
        }
    }
}
