package com.carlostcdev.ilicitanairlines.ui.screens.booking.search.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.remote.airport.dto.response.AirportResponse
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import com.mapbox.geojson.Point
import com.mapbox.maps.ViewAnnotationAnchor
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.MapboxMapComposable
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import com.mapbox.maps.extension.compose.annotation.ViewAnnotation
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
import kotlin.math.roundToInt

@Suppress("COMPOSE_APPLIER_CALL_MISMATCH")
@Composable
fun GlobalMap(
    origin: AirportResponse,
    destination: AirportResponse,
    aircraftProgress: Float?,
    modifier: Modifier = Modifier
) {
    val originPoint = remember(origin.latitude, origin.longitude) {
        origin.toFlightStatusPoint()
    }
    val destinationPoint = remember(destination.latitude, destination.longitude) {
        destination.toFlightStatusPoint()
    }
    val route = remember(originPoint, destinationPoint) {
        if (originPoint != null && destinationPoint != null) {
            calculateFlightRoute(originPoint, destinationPoint)
        } else emptyList()
    }
    val aircraftPoint = remember(route, aircraftProgress) {
        aircraftProgress?.let { route.getFlightPosition(it) }
    }

    val mapViewportState = rememberMapViewportState {
        setCameraOptions {
            center(Point.fromLngLat(8.0, 24.0))
            zoom(1.15)
            pitch(0.0)
            bearing(0.0)
        }
    }

    MapboxMap(
        modifier = modifier,
        scaleBar = {},
        logo = {},
        attribution = {},
        compass = {},
        style = {
            MapboxStandardStyle(
                standardStyleState = rememberStandardStyleState {
                    configurationsState.apply {
                        lightPreset = LightPresetValue.DUSK
                        theme = ThemeValue.DEFAULT
                        colorWater = ColorValue(androidx.compose.ui.graphics.Color(0xFF2057B6))
                        colorLand = ColorValue(androidx.compose.ui.graphics.Color(0xFF57658E))
                        colorGreenspace = ColorValue(androidx.compose.ui.graphics.Color(0xFF195F78))
                        colorAdminBoundaries = ColorValue(androidx.compose.ui.graphics.Color(0xFF94A6B3))
                        colorPlaceLabels = ColorValue(androidx.compose.ui.graphics.Color(0xFFF0F5FA))
                        colorRoads = ColorValue(androidx.compose.ui.graphics.Color(0xFF485B68))
                        colorMotorways = ColorValue(androidx.compose.ui.graphics.Color(0xFF657D8A))
                        colorTrunks = ColorValue(androidx.compose.ui.graphics.Color(0xFF566F7C))
                        colorBuildings = ColorValue(androidx.compose.ui.graphics.Color(0xFF3D4958))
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
            PolylineAnnotationGroup(
                annotations = listOf(
                    PolylineAnnotationOptions().withPoints(route)
                )
            ) {
                lineColor = Palette.primary
                lineWidth = 3.0
                lineOpacity = 1.0
                lineEmissiveStrength = 1.0
            }
        }

        if (originPoint != null && destinationPoint != null) {
            CircleAnnotationGroup(
                annotations = listOf(
                    CircleAnnotationOptions().withPoint(originPoint),
                    CircleAnnotationOptions().withPoint(destinationPoint)
                )
            ) {
                circleRadius = 5.0
                circleColor = Palette.primary
                circleStrokeColor = Palette.white
                circleStrokeWidth = 1.5
                circleEmissiveStrength = 1.0
            }

            AirportCodeMarker(origin.iataCode, originPoint)
            AirportCodeMarker(destination.iataCode, destinationPoint)
        }

        aircraftPoint?.let {
            AircraftMapMarker(it)
        }
    }
}

@Suppress("COMPOSE_APPLIER_CALL_MISMATCH")
@Composable
@MapboxMapComposable
private fun AirportCodeMarker(
    code: String,
    point: Point
) {
    ViewAnnotation(
        options = viewAnnotationOptions {
            geometry(point)
            annotationAnchor { anchor(ViewAnnotationAnchor.BOTTOM) }
            allowOverlap(true)
        }
    ) {
        Surface(
            shape = AppShapes.b5,
            color = Palette.black,
            shadowElevation = AppSpacing.p4
        ) {
            Text(
                text = code,
                modifier = Modifier.padding(
                    horizontal = AppSpacing.p8,
                    vertical = AppSpacing.p4
                ),
                color = Palette.white,
                fontSize = AppTextSizes.t12,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Suppress("COMPOSE_APPLIER_CALL_MISMATCH")
@Composable
@MapboxMapComposable
private fun AircraftMapMarker(point: Point) {
    ViewAnnotation(
        options = viewAnnotationOptions {
            geometry(point)
            allowOverlap(true)
        }
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Palette.white),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_aircraft),
                contentDescription = null,
                tint = Palette.primary,
                modifier = Modifier.size(AppDimensions.ic30)
            )
        }
    }
}

private fun AirportResponse.toFlightStatusPoint(): Point? {
    val latitude = latitude ?: return null
    val longitude = longitude ?: return null
    return Point.fromLngLat(longitude, latitude)
}

private fun calculateFlightRoute(
    origin: Point,
    destination: Point,
    segments: Int = 120
): List<Point> {
    val distance = TurfMeasurement.distance(
        origin,
        destination,
        TurfConstants.UNIT_KILOMETERS
    )
    val bearing = TurfMeasurement.bearing(origin, destination)

    return (0..segments).map { index ->
        TurfMeasurement.destination(
            origin,
            distance * index / segments,
            bearing,
            TurfConstants.UNIT_KILOMETERS
        )
    }
}

private fun List<Point>.getFlightPosition(progress: Float): Point? {
    if (isEmpty()) return null
    return this[(progress.coerceIn(0f, 1f) * lastIndex).roundToInt()]
}