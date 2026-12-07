package com.carlostcdev.ilicitanairlines.ui.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import com.mapbox.geojson.Point
import com.mapbox.maps.ViewAnnotationAnchor
import com.mapbox.maps.extension.compose.MapboxMap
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

@Composable
@Suppress("COMPOSE_APPLIER_CALL_MISMATCH")
fun GlobalMap(
    modifier: Modifier = Modifier
) {
    val origin = Point.fromLngLat(-0.558156, 38.282169)
    val destination = Point.fromLngLat(139.786958, 35.549678)

    val route = remember(origin, destination) {
        val distance = TurfMeasurement.distance(origin, destination, TurfConstants.UNIT_KILOMETERS)
        val bearing = TurfMeasurement.bearing(origin, destination)

        (0..100).map { index ->
            TurfMeasurement.destination(origin, distance * index / 100, bearing, TurfConstants.UNIT_KILOMETERS)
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
                        lightPreset = LightPresetValue.NIGHT
                        colorAdminBoundaries = ColorValue(Palette.primary)
                        showPlaceLabels = BooleanValue(false)
                        colorWater = ColorValue(Palette.black)
                    }
                }
            )
        },
        mapViewportState = rememberMapViewportState {
            setCameraOptions {
                center(Point.fromLngLat(-0.558, 38.282))
                zoom(1.0)
                pitch(0.0)
                bearing(0.0)
            }
        }
    ) {
        PolylineAnnotation(points = route) {
            lineColor = Palette.primary
            lineWidth = 3.0
        }
        ViewAnnotation(
            options = viewAnnotationOptions {
                geometry(origin)
                annotationAnchor {
                    anchor(ViewAnnotationAnchor.BOTTOM)
                }
                allowOverlap(true)
            }
        ) {
            Surface(
                shape = AppShapes.b5,
                color = Palette.primary
            ) {
                Text(
                    text = "ALC - Alicante",
                    color = Palette.white,
                    modifier = Modifier.padding(AppSpacing.p8)
                )
            }
        }
        ViewAnnotation(
            options = viewAnnotationOptions {
                geometry(destination)
                annotationAnchor {
                    anchor(ViewAnnotationAnchor.BOTTOM)
                }
                allowOverlap(true)
            }
        ) {
            Surface(
                shape = AppShapes.b5,
                color = Palette.primary
            ) {
                Text(
                    text = "HND - Tokio",
                    color = Palette.white,
                    modifier = Modifier.padding(AppSpacing.p8)
                )
            }
        }
    }
}