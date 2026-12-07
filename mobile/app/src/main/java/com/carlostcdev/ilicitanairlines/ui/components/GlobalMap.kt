package com.carlostcdev.ilicitanairlines.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.carlostcdev.ilicitanairlines.model.Airport
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import com.mapbox.geojson.Point
import com.mapbox.maps.ViewAnnotationAnchor
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.MapboxMapComposable
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import com.mapbox.maps.extension.compose.annotation.ViewAnnotation
import com.mapbox.maps.extension.compose.annotation.generated.PolylineAnnotation
import com.mapbox.maps.extension.compose.style.BooleanValue
import com.mapbox.maps.extension.compose.style.ColorValue
import com.mapbox.maps.extension.compose.style.standard.LightPresetValue
import com.mapbox.maps.extension.compose.style.standard.MapboxStandardStyle
import com.mapbox.maps.extension.compose.style.standard.rememberStandardStyleState
import com.mapbox.maps.viewannotation.annotationAnchor
import com.mapbox.maps.viewannotation.geometry
import com.mapbox.maps.viewannotation.viewAnnotationOptions
import com.mapbox.turf.TurfConstants
import com.mapbox.turf.TurfMeasurement

@Suppress("COMPOSE_APPLIER_CALL_MISMATCH")
@Composable
fun GlobalMap(
    origin: Airport?,
    destinations: List<Airport>,
    selectedDestination: Airport?,
    onDestinationSelected: (Airport) -> Unit,
    modifier: Modifier = Modifier
) {
    val originPoint = origin?.toPoint()
    val destinationPoint = selectedDestination?.toPoint()

    val route = remember(originPoint, destinationPoint) {
        if (originPoint != null && destinationPoint != null) {
            calculateRoute(originPoint, destinationPoint)
        } else emptyList()
    }

    val mapViewportState = rememberMapViewportState {
        setCameraOptions {
            center(Point.fromLngLat(-0.558156, 38.282169))
            zoom(1.0)
            pitch(0.0)
            bearing(0.0)
        }
    }

    LaunchedEffect(originPoint) {
        if (originPoint != null) {
            mapViewportState.setCameraOptions {
                center(originPoint)
                zoom(1.0)
                pitch(0.0)
                bearing(0.0)
            }
        }
    }

    MapboxMap(
        modifier = modifier.fillMaxSize(),
        scaleBar = {},
        logo = {},
        attribution = {},
        style = {
            MapboxStandardStyle(
                standardStyleState = rememberStandardStyleState {
                    configurationsState.apply {
                        lightPreset = LightPresetValue.DAY
                        colorAdminBoundaries = ColorValue(Palette.primary)
                        showPlaceLabels = BooleanValue(false)
                    }
                }
            )
        },
        mapViewportState = mapViewportState
    ) {
        if (route.isNotEmpty()) {
            PolylineAnnotation(points = route) {
                lineColor = Palette.primary
                lineWidth = 3.0
            }
        }

        if (origin != null && originPoint != null) {
            AirportMarker(
                airport = origin,
                point = originPoint,
                isSelected = true
            )
        }

        destinations.forEach { airport ->
            key(airport.id) {
                airport.toPoint()?.let { point ->
                    AirportMarker(
                        airport = airport,
                        point = point,
                        isSelected = selectedDestination?.id == airport.id,
                        onClick = { onDestinationSelected(airport) }
                    )
                }
            }
        }
    }
}

@Suppress("COMPOSE_APPLIER_CALL_MISMATCH")
@Composable
@MapboxMapComposable
private fun AirportMarker(
    airport: Airport,
    point: Point,
    isSelected: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    ViewAnnotation(
        options = viewAnnotationOptions {
            geometry(point)
            annotationAnchor {
                anchor(ViewAnnotationAnchor.BOTTOM)
            }
            allowOverlap(true)
        }
    ) {
        Surface(
            shape = AppShapes.b5,
            color = if (isSelected) Palette.primary else Palette.white,
            modifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
        ) {
            Text(
                text = "${airport.iataCode} - ${airport.cityName}",
                color = if (isSelected) Palette.white else Palette.black,
                modifier = Modifier.padding(AppSpacing.p8)
            )
        }
    }
}

private fun Airport.toPoint(): Point? {
    val latitude = latitude ?: return null
    val longitude = longitude ?: return null
    return Point.fromLngLat(longitude, latitude)
}

private fun calculateRoute(
    origin: Point,
    destination: Point,
    segments: Int = 100
): List<Point> {
    val distance = TurfMeasurement.distance(origin, destination, TurfConstants.UNIT_KILOMETERS)
    val bearing = TurfMeasurement.bearing(origin, destination)

    return (0..segments).map { index ->
        TurfMeasurement.destination(origin, distance * index / segments, bearing, TurfConstants.UNIT_KILOMETERS)
    }
}