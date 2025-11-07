package com.bt.intentfilter

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.layout.Arrangement.Center
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MapViewActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val data = intent?.data
        var lat: Double? = null
        var lon: Double? = null
        var zoom: Int? = null
        var orginalGeo = data?.toString()

        if( data != null && data.scheme == "geo") {
            val coordUri = data.schemeSpecificPart // e.g. "47.6,-122.3?z=11"
            val parts = coordUri.split("?")
            val latLon = parts[0].split(",")
            lat = latLon[0].toDouble()
            lon = latLon[1].toDouble()

            if (parts.size > 1) {
                val zoomPart = parts[1]
                val zoomParts = zoomPart.split("=")
                zoom = zoomParts[1].toInt()
            }
        }

        //        fun openGoogleMaps(geoLocation: Uri) {
//            val intent = Intent(Intent.ACTION_VIEW).apply {
//                data = geoLocation
//            }
//            if (intent.resolveActivity(packageManager) != null) {
//                startActivity(intent)
//            }
//        }

        fun openGoogleMaps() {
            val base = if (lat != null && lon != null) {
                val z = zoom?.let { "&z=$it" } ?: ""
                "geo:${lat},${lon}$z" } else
                    orginalGeo ?: return

            val uri = Uri.parse(base)
            val mapIntent = Intent(Intent.ACTION_VIEW, uri).apply {
                setPackage("com.google.android.apps.maps")
            }

            try {
                startActivity(mapIntent)
            } catch (e: Exception) {
                mapIntent.setPackage(null)
                try {
                    startActivity(mapIntent)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    Column(modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                        verticalArrangement = Center,
                        horizontalAlignment = CenterHorizontally
                        ) {
                        Text(
                            text = "MapViewActivity",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            text = "Lat: ${lat ?: '?'}, Lon: ${lon ?: '?'}," +
                                    "Zoom: ${zoom ?: "(default)"}",
                            modifier = Modifier.padding(8.dp)
                        )

                        Button(
                            onClick = { openGoogleMaps() },
                            modifier = Modifier.padding(8.dp)
                        ) {
                            Text("Open Google Maps")
                        }

                        LaunchedEffect(Unit) { openGoogleMaps() }
                    }
                }
            }
        }
    }
}