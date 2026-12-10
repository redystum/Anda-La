package com.redystum.andala.ui.screens.exploreScreen.components

import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Point
import android.graphics.PointF
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.view.doOnLayout
import com.redystum.andala.R
import com.redystum.andala.data.Pousada
import com.redystum.andala.data.remote.LatLngDto
import com.redystum.andala.ui.components.MapLegInfo
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Overlay
import org.osmdroid.views.overlay.Polyline
import org.osmdroid.views.overlay.infowindow.InfoWindow
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.sqrt

@Composable
fun MapComponent(
    screen: Int = 0,
    pousadas: List<Pousada> = listOf(),
    highlightPousada: List<Pousada> = listOf(),
    selectedPousadas: List<Pousada>,
    routePath: List<LatLngDto> = emptyList(),
    routePaths: List<List<LatLngDto>> = emptyList(),
    routeColors: List<Color> = emptyList(),
    legInfos: List<MapLegInfo> = emptyList(),
    onPousadaSelected: (Pousada) -> Unit
) {
    val markerCache = remember { mutableMapOf<Pousada, Marker>() }
    val lastFittedPaths = remember { arrayOfNulls<List<List<LatLngDto>>>(1) }
    val defaultRouteColor = MaterialTheme.colorScheme.primary.toArgb()
    val density = LocalDensity.current.density

    // One polyline per trip, so every selected leg is visible at once.
    val paths = routePaths.ifEmpty { listOf(routePath) }

    var selectedLegIndex by remember { mutableStateOf<Int?>(null) }
    // Kept in a holder so the MapEventsOverlay created once can always call the
    // latest tap handler (with the current paths).
    val tapHandler = remember { arrayOfNulls<(MapView, GeoPoint) -> Boolean>(1) }

    tapHandler[0] = { mapView, tap ->
        val index = findLegAt(mapView, tap, paths, 26f * density)
        selectedLegIndex = index
        index != null
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                val mapView = MapView(ctx).apply {
                    setTileSource(TileSourceFactory.MAPNIK)
                    setMultiTouchControls(true)
                    zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)

                    // Centered around Portugal
                    controller.setZoom(7.5)
                    controller.setCenter(GeoPoint(39.5, -8.0))
                }

                // Added before the markers/polylines so it is the last overlay to
                // receive a tap: markers and the lines get the first chance.
                mapView.overlays.add(
                    MapEventsOverlay(object : MapEventsReceiver {
                        override fun singleTapConfirmedHelper(p: GeoPoint): Boolean =
                            tapHandler[0]?.invoke(mapView, p) ?: false

                        override fun longPressHelper(p: GeoPoint): Boolean = false
                    })
                )

                mapView
            },
            onRelease = { mapView ->
                mapView.onDetach()
            },
            update = { mapView ->


                if (markerCache.isEmpty()) {
                    for (p in pousadas) {
                        val coords = GeoPoint(p.coordinates.first, p.coordinates.second)

                        val customInfoWindow = CustomMarkerInfoWindow(
                            mapView = mapView,
                            pousada = p,
                            isPSelected = selectedPousadas.contains(p),
                            screen = screen
                        ) { clickedPousada ->
                            onPousadaSelected(clickedPousada)
                        }
                        val marker = Marker(mapView).apply {
                            position = coords
                            title = p.name
                            snippet = p.location
                            icon = ContextCompat.getDrawable(mapView.context, R.drawable.hotel)
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                            infoWindow = customInfoWindow

                            setOnMarkerClickListener { clickedMarker, map ->
                                InfoWindow.closeAllInfoWindowsOn(map)
                                if (clickedMarker.isInfoWindowOpen) {
                                    clickedMarker.closeInfoWindow()
                                } else {
                                    map.controller.animateTo(clickedMarker.position)
                                    clickedMarker.showInfoWindow()
                                }
                                true
                            }
                        }
                        mapView.overlays.add(marker)
                        markerCache[p] = marker
                    }

                }

                for ((p, marker) in markerCache) {
                    var drawable = ContextCompat.getDrawable(mapView.context, R.drawable.hotel)
                    marker.closeInfoWindow()

                    if (highlightPousada.contains(p) && selectedPousadas.contains(p)) {
                        drawable = ContextCompat.getDrawable(
                            mapView.context,
                            R.drawable.hotel_selected_highlight
                        )
                    } else if (selectedPousadas.contains(p)) {
                        drawable =
                            ContextCompat.getDrawable(mapView.context, R.drawable.hotel_selected)
                    } else if (highlightPousada.contains(p)) {
                        drawable =
                            ContextCompat.getDrawable(mapView.context, R.drawable.hotel_highlight)

                        marker.showInfoWindow()
                    }

                    marker.icon = drawable
                }


                mapView.overlays.removeAll { it is Polyline || it is RouteArrowsOverlay }

                val mapDensity = mapView.context.resources.displayMetrics.density
                val casingWidth = 8f * mapDensity
                val lineWidth = 4.5f * mapDensity
                val selectedLineWidth = 6f * mapDensity
                val dashOn = 16f * mapDensity
                val dashOff = 11f * mapDensity
                val casingColor = android.graphics.Color.argb(215, 255, 255, 255)

                // First pass: a soft white casing under every trip, so the dashed
                // lines stay readable over the map labels and roads.
//                paths.forEach { path ->
//                    if (path.size > 1) {
//                        mapView.overlays.add(
//                            Polyline(mapView, true).apply {
//                                setPoints(path.map { GeoPoint(it.latitude, it.longitude) })
//                                outlinePaint.color = casingColor
//                                outlinePaint.strokeWidth = casingWidth
//                                outlinePaint.strokeCap = android.graphics.Paint.Cap.ROUND
//                                outlinePaint.strokeJoin = android.graphics.Paint.Join.ROUND
//                                setOnClickListener { _, _, _ -> false }
//                            }
//                        )
//                    }
//                }

                // Second pass: the dashed, coloured line of each trip.
                paths.forEachIndexed { index, path ->
                    if (path.size > 1) {
                        val color = routeColors.getOrNull(index)?.toArgb() ?: defaultRouteColor
                        val isSelected = selectedLegIndex == index
                        mapView.overlays.add(
                            Polyline(mapView, true).apply {
                                setPoints(path.map { GeoPoint(it.latitude, it.longitude) })
                                outlinePaint.color = color
                                outlinePaint.strokeWidth =
                                    if (isSelected) selectedLineWidth else lineWidth
                                outlinePaint.strokeCap = android.graphics.Paint.Cap.ROUND
                                outlinePaint.strokeJoin = android.graphics.Paint.Join.ROUND
                                outlinePaint.pathEffect =
                                    DashPathEffect(floatArrayOf(dashOn, dashOff), 0f)
                                setOnClickListener { _, _, _ -> false }
                            }
                        )
                    }
                }

                // Direction chevrons drawn on top of the lines, so the travel
                // direction is clear without following the route in the list.
                val arrowPaths = paths.mapIndexedNotNull { index, path ->
                    if (path.size > 1) {
                        path to (routeColors.getOrNull(index)?.toArgb() ?: defaultRouteColor)
                    } else {
                        null
                    }
                }
                if (arrowPaths.isNotEmpty()) {
                    mapView.overlays.add(
                        RouteArrowsOverlay(
                            routes = arrowPaths,
                            density = mapDensity
                        )
                    )
                }

                // Keep every selected trip in view, and refit only when a route changes.
                val visiblePaths = paths.filter { it.size > 1 }
                if (visiblePaths.isNotEmpty() && lastFittedPaths[0] != visiblePaths) {
                    val points = visiblePaths.flatten()
                    val north = points.maxOf { it.latitude }
                    val south = points.minOf { it.latitude }
                    val east = points.maxOf { it.longitude }
                    val west = points.minOf { it.longitude }

                    // zoomToBoundingBox can spin forever when the map has not been
                    // measured yet (width/height are 0) or when the box is a single
                    // point. Wait for a real layout and always pass a box with a
                    // minimum span and a padding that fits the view.
                    mapView.doOnLayout {
                        if (lastFittedPaths[0] == visiblePaths) return@doOnLayout

                        val width = mapView.width
                        val height = mapView.height
                        if (width <= 0 || height <= 0) return@doOnLayout

                        lastFittedPaths[0] = visiblePaths
                        val centerLat = (north + south) / 2.0
                        val centerLon = (east + west) / 2.0
                        val halfLat = ((north - south) / 2.0).coerceAtLeast(0.0005)
                        val halfLon = ((east - west) / 2.0).coerceAtLeast(0.0005)
                        val padding = minOf(80, width / 4, height / 4)

                        mapView.zoomToBoundingBox(
                            BoundingBox(
                                centerLat + halfLat,
                                centerLon + halfLon,
                                centerLat - halfLat,
                                centerLon - halfLon
                            ),
                            true,
                            padding
                        )
                    }
                }

                mapView.invalidate()
            }
        )

        val legInfo = selectedLegIndex?.let { legInfos.getOrNull(it) }
        if (legInfo != null) {
            LegInfoPopup(
                info = legInfo,
                onClose = { selectedLegIndex = null },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 8.dp, start = 76.dp, end = 16.dp)
            )
        }
    }
}

/**
 * Draws small chevrons along every route so the direction of travel is obvious.
 *
 * Arrows are placed at a fixed on-screen spacing and follow the line angle, so
 * they look consistent at any zoom level. A light halo keeps them readable over
 * map labels and roads.
 */
private class RouteArrowsOverlay(
    private val routes: List<Pair<List<LatLngDto>, Int>>,
    private val density: Float
) : Overlay() {

    private val arrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = android.graphics.Color.argb(230, 255, 255, 255)
    }
    private val arrowPath = Path()
    private val projected = Point()

    override fun draw(canvas: Canvas, mapView: MapView, shadow: Boolean) {
        if (shadow) return
        val projection = mapView.projection ?: return

        val spacing = 80f * density
        val length = 9f * density
        val halfWidth = 6f * density

        routes.forEach { (path, color) ->
            if (path.size < 2) return@forEach

            val points = ArrayList<PointF>(path.size)
            for (point in path) {
                projection.toPixels(GeoPoint(point.latitude, point.longitude), projected)
                points.add(PointF(projected.x.toFloat(), projected.y.toFloat()))
            }

            var travelled = 0f
            var nextArrowAt = spacing / 2f

            for (i in 1 until points.size) {
                val start = points[i - 1]
                val end = points[i]
                val dx = end.x - start.x
                val dy = end.y - start.y
                val segmentLength = hypot(dx, dy)
                if (segmentLength < 1f) continue

                while (nextArrowAt <= travelled + segmentLength) {
                    val t = (nextArrowAt - travelled) / segmentLength
                    drawArrow(
                        canvas,
                        start.x + dx * t,
                        start.y + dy * t,
                        atan2(dy, dx),
                        length,
                        halfWidth,
                        color
                    )
                    nextArrowAt += spacing
                }

                travelled += segmentLength
            }
        }
    }

    private fun drawArrow(
        canvas: Canvas,
        x: Float,
        y: Float,
        angle: Float,
        length: Float,
        halfWidth: Float,
        color: Int
    ) {
        canvas.save()
        canvas.translate(x, y)
        canvas.rotate(Math.toDegrees(angle.toDouble()).toFloat())

        buildArrow(length * 1.45f, halfWidth * 1.45f)
        canvas.drawPath(arrowPath, haloPaint)

        buildArrow(length, halfWidth)
        arrowPaint.color = color
        canvas.drawPath(arrowPath, arrowPaint)

        canvas.restore()
    }

    /** Chevron pointing towards +x, with a notch at the back. */
    private fun buildArrow(length: Float, halfWidth: Float) {
        arrowPath.reset()
        arrowPath.moveTo(length, 0f)
        arrowPath.lineTo(-length, -halfWidth)
        arrowPath.lineTo(-length * 0.4f, 0f)
        arrowPath.lineTo(-length, halfWidth)
        arrowPath.close()
    }
}

/**
 * Distance, in pixels, from [tap] to the closest trip line. Returns the index of
 * the closest line when it is within [tolerancePx], otherwise null.
 */
private fun findLegAt(
    mapView: MapView,
    tap: GeoPoint,
    paths: List<List<LatLngDto>>,
    tolerancePx: Float
): Int? {
    val projection = mapView.projection ?: return null
    val tapPoint = Point()
    projection.toPixels(tap, tapPoint)

    var bestIndex: Int? = null
    var bestDistance = tolerancePx

    val start = Point()
    val end = Point()

    paths.forEachIndexed { index, path ->
        if (path.size < 2) return@forEachIndexed

        projection.toPixels(GeoPoint(path[0].latitude, path[0].longitude), start)
        for (i in 1 until path.size) {
            projection.toPixels(GeoPoint(path[i].latitude, path[i].longitude), end)
            val distance = distanceToSegment(
                tapPoint.x.toFloat(),
                tapPoint.y.toFloat(),
                start.x.toFloat(),
                start.y.toFloat(),
                end.x.toFloat(),
                end.y.toFloat()
            )
            if (distance < bestDistance) {
                bestDistance = distance
                bestIndex = index
            }
            start.set(end.x, end.y)
        }
    }

    return bestIndex
}

private fun distanceToSegment(
    px: Float,
    py: Float,
    x1: Float,
    y1: Float,
    x2: Float,
    y2: Float
): Float {
    val dx = x2 - x1
    val dy = y2 - y1
    val lengthSquared = dx * dx + dy * dy
    val t = if (lengthSquared == 0f) {
        0f
    } else {
        (((px - x1) * dx + (py - y1) * dy) / lengthSquared).coerceIn(0f, 1f)
    }
    val offsetX = px - (x1 + t * dx)
    val offsetY = py - (y1 + t * dy)
    return sqrt(offsetX * offsetX + offsetY * offsetY)
}

@Composable
private fun LegInfoPopup(
    info: MapLegInfo,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.widthIn(max = 420.dp),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, info.color.copy(alpha = 0.45f)),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(info.color, CircleShape)
                )
                Text(
                    text = info.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 8.dp)
                )
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.size(26.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Fechar",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }

            if (info.transport.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                color = info.color.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = info.transport,
                            style = MaterialTheme.typography.labelSmall,
                            color = info.color,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (!info.operator.isNullOrBlank()) {
                        Text(
                            text = info.operator,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
            ) {
                Text(
                    text = info.departureTime ?: "—",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "→",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
                Text(
                    text = info.arrivalTime ?: "—",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.weight(1f))
                val duration = info.durationMinutes
                if (duration != null && duration > 0) {
                    Text(
                        text = formatDuration(duration),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = info.color
                    )
                }
            }
        }
    }
}

private fun formatDuration(minutes: Int): String {
    val hours = minutes / 60
    val remainingMinutes = minutes % 60
    return when {
        hours == 0 -> "${remainingMinutes}min"
        remainingMinutes == 0 -> "${hours}h"
        else -> "${hours}h${remainingMinutes.toString().padStart(2, '0')}"
    }
}
