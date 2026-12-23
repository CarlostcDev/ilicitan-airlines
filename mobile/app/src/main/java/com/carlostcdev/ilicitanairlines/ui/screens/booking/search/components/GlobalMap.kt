package com.carlostcdev.ilicitanairlines.ui.screens.booking.search.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.remote.airport.dto.response.AirportResponse
import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.response.GlobalFlightDestinationResponse
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import com.mapbox.bindgen.Value
import com.mapbox.common.MapboxCommonSettings
import com.mapbox.common.SettingsServiceFactory
import com.mapbox.common.SettingsServiceStorageType
import com.mapbox.geojson.Point
import com.mapbox.maps.ViewAnnotationAnchor
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.MapboxMapComposable
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import com.mapbox.maps.extension.compose.annotation.ViewAnnotation
import com.mapbox.maps.extension.compose.annotation.generated.CircleAnnotation
import com.mapbox.maps.extension.compose.annotation.generated.CircleAnnotationGroup
import com.mapbox.maps.extension.compose.annotation.generated.PolylineAnnotationGroup
import com.mapbox.maps.extension.compose.style.BooleanValue
import com.mapbox.maps.extension.compose.style.ColorValue
import com.mapbox.maps.extension.compose.style.standard.LightPresetValue
import com.mapbox.maps.extension.compose.style.standard.MapboxStandardStyle
import com.mapbox.maps.extension.compose.style.standard.ThemeValue
import com.mapbox.maps.extension.compose.style.standard.rememberStandardStyleState
import com.mapbox.maps.plugin.annotation.generated.CircleAnnotationOptions
import com.mapbox.maps.plugin.annotation.generated.PolylineAnnotationOptions
import com.mapbox.maps.viewannotation.annotationAnchor
import com.mapbox.maps.viewannotation.geometry
import com.mapbox.maps.viewannotation.viewAnnotationOptions
import com.mapbox.turf.TurfConstants
import com.mapbox.turf.TurfMeasurement

@Suppress("COMPOSE_APPLIER_CALL_MISMATCH")
@Composable
fun GlobalMap(
    origin: AirportResponse?,
    destinations: List<GlobalFlightDestinationResponse>,
    selectedDestination: AirportResponse?,
    onDestinationSelected: (AirportResponse) -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(Unit) {
        SettingsServiceFactory.getInstance(SettingsServiceStorageType.PERSISTENT)
            .set(MapboxCommonSettings.LANGUAGE, Value("es"))
    }

    val originPoint = origin?.toPoint()
    val selectedDestinationPoint = selectedDestination?.toPoint()
    val route = remember(originPoint, selectedDestinationPoint) {
        if (originPoint != null && selectedDestinationPoint != null) calculateRoute(originPoint, selectedDestinationPoint)
        else emptyList()
    }
    val mapViewportState = rememberMapViewportState {
        setCameraOptions {
            center(Point.fromLngLat(8.0, 24.0))
            zoom(1.15)
            pitch(0.0)
            bearing(0.0)
        }
    }
    LaunchedEffect(originPoint) {
        if (originPoint != null) {
            mapViewportState.setCameraOptions {
                center(originPoint)
                zoom(2.1)
                pitch(0.0)
                bearing(0.0)
            }
        }
    }

    MapboxMap(
        modifier = modifier.fillMaxSize(),
        scaleBar = {}, logo = {}, attribution = {}, compass = {},
        style = {
            MapboxStandardStyle(
                standardStyleState = rememberStandardStyleState {
                    configurationsState.apply {
                        lightPreset = LightPresetValue.DUSK
                        theme = ThemeValue.DEFAULT

                        colorWater = ColorValue(Color(0xFF2057B6))
                        colorLand = ColorValue(Color(0xFF57658E))
                        colorGreenspace = ColorValue(Color(0xFF195F78))
                        colorAdminBoundaries = ColorValue(Color(0xFF94A6B3))
                        colorPlaceLabels = ColorValue(Color(0xFFF0F5FA))
                        colorRoads = ColorValue(Color(0xFF485B68))
                        colorMotorways = ColorValue(Color(0xFF657D8A))
                        colorTrunks = ColorValue(Color(0xFF566F7C))
                        colorBuildings = ColorValue(Color(0xFF3D4958))

                        showPlaceLabels = BooleanValue(true)
                        showAdminBoundaries = BooleanValue(true)
                        showPointOfInterestLabels = BooleanValue(false)
                        showRoadLabels = BooleanValue(false)
                        showTransitLabels = BooleanValue(false)
                        showPedestrianRoads = BooleanValue(false)
                        showLandmarkIcons = BooleanValue(false)
                        showLandmarkIconLabels = BooleanValue(false)
                        show3dObjects = BooleanValue(false)
                        showIndoor = BooleanValue(false)
                    }
                }
            )
        },
        mapViewportState = mapViewportState
    ) {
        if (route.isNotEmpty()) {
            PolylineAnnotationGroup(annotations = listOf(PolylineAnnotationOptions().withPoints(route))) {
                lineColor = Palette.secondary
                lineWidth = 2.5
                lineOpacity = 1.0
                lineDasharray = listOf(3.0, 2.0)
                lineEmissiveStrength = 1.0
            }
        }
        if (originPoint != null) {
            CircleAnnotationGroup(annotations = listOf(CircleAnnotationOptions().withPoint(originPoint))) {
                circleRadius = 4.0
                circleColor = Palette.primary
                circleEmissiveStrength = 1.0
            }
        }
        destinations.forEach { destination ->
            key(destination.airportResponse.id) {
                destination.airportResponse.toPoint()?.let { point ->
                    CircleAnnotation(point = point) {
                        circleRadius = 4.0
                        circleColor = Color(0xFF2D8CFF)
                        circleStrokeColor = Color(0xFFA9D2FF)
                        circleStrokeWidth = 1.0
                    }
                    AirportPriceMarker(
                        airportResponse = destination.airportResponse,
                        point = point,
                        price = stringResource(R.string.price, destination.cheapestPrice),
                        isSelected = selectedDestination?.id == destination.airportResponse.id,
                        onClick = { onDestinationSelected(destination.airportResponse) }
                    )
                }
            }
        }
    }
}

@Suppress("COMPOSE_APPLIER_CALL_MISMATCH")
@Composable
@MapboxMapComposable
private fun AirportPriceMarker(
    airportResponse: AirportResponse,
    point: Point,
    price: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    ViewAnnotation(
        options = viewAnnotationOptions {
            geometry(point)
            annotationAnchor { anchor(ViewAnnotationAnchor.BOTTOM) }
            allowOverlap(true)
        }
    ) {
        Surface(
            modifier = Modifier.clickable(onClick = onClick),
            shape = AppShapes.b10,
            color = if (isSelected) Palette.dark else Palette.black,
            shadowElevation = AppSpacing.p4
        ) {
            Column(
                modifier = Modifier.padding(AppSpacing.p4),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.p2),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = airportResponse.cityName,
                    color = Palette.white,
                    fontSize = AppTextSizes.t6,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
                Text(
                    text = price,
                    color = Palette.success,
                    fontSize = AppTextSizes.t8,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    ViewAnnotation(
        options = viewAnnotationOptions {
            geometry(point)
            annotationAnchor { anchor(ViewAnnotationAnchor.TOP) }
            allowOverlap(true)
        }
    ) {
        Box(
            modifier = Modifier
                .size(AppSpacing.p16)
                .clip(CircleShape)
                .background(Palette.primary),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_flight_takeoff),
                contentDescription = null,
                tint = Palette.white,
                modifier = Modifier.size(AppSpacing.p10)
            )
        }
    }
}

private fun AirportResponse.toPoint(): Point? {
    val lat = latitude ?: return null
    val lng = longitude ?: return null
    return Point.fromLngLat(lng, lat)
}

private fun calculateRoute(
    origin: Point,
    destination: Point,
    segments: Int = 120
): List<Point> {
    val distance = TurfMeasurement.distance(origin, destination, TurfConstants.UNIT_KILOMETERS)
    val bearing = TurfMeasurement.bearing(origin, destination)
    return (0..segments).map { index -> TurfMeasurement.destination(origin, distance * index / segments, bearing, TurfConstants.UNIT_KILOMETERS) }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 800)
@Composable
private fun GlobalMapPreview() {
    val origin = AirportResponse(
        id = 2, iataCode = "ALC", cityName = "Alicante", airportName = "Alicante-Elche Airport",
        countryName = "Spain", cityBannerUrl = "", latitude = 38.2822, longitude = -0.5582
    )
    val destination = AirportResponse(
        id = 21, iataCode = "MIA", cityName = "Miami", airportName = "Miami International Airport",
        countryName = "United States", cityBannerUrl = "", latitude = 25.7959, longitude = -80.2870
    )
    IlicitanAirlinesTheme {
        GlobalMap(
            origin = origin,
            destinations = listOf(
                GlobalFlightDestinationResponse(
                    airportResponse = destination,
                    cheapestPrice = 434.99
                )
            ),
            selectedDestination = destination,
            onDestinationSelected = {}
        )
    }
}