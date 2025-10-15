package com.example.gps_practice1

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import com.example.gps_practice1.ui.theme.Gps_practice1Theme
import com.google.android.gms.location.*

class MainActivity : ComponentActivity() {
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var locationCallback: LocationCallback? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        setContent {
            Gps_practice1Theme {
                LocationScreen(fusedLocationClient)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        locationCallback?.let {
            fusedLocationClient.removeLocationUpdates(it)
        }
    }
}

@Composable
fun LocationScreen(fusedLocationClient: FusedLocationProviderClient) {
    var locationText by remember { mutableStateOf("位置情報を取得中…") }
    var hasPermission by remember { mutableStateOf(false) }

    val context = androidx.compose.ui.platform.LocalContext.current

    // パーミッション要求ランチャー
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasPermission = isGranted
    }

    // 起動時に権限チェック
    LaunchedEffect(Unit) {
        val granted = ActivityCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (granted) {
            hasPermission = true
        } else {
            launcher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    // 権限が付与されたら位置更新を開始
    LaunchedEffect(hasPermission) {
        if (hasPermission) {
            startLocationUpdates(fusedLocationClient) { loc ->
                locationText = "緯度: ${loc.latitude}, 経度: ${loc.longitude}"
            }
        } else {
            locationText = "位置情報の権限がありません"
        }
    }

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Text(
            text = locationText,
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
        )
    }
}

@SuppressLint("MissingPermission")
fun startLocationUpdates(
    fusedLocationClient: FusedLocationProviderClient,
    onLocation: (Location) -> Unit
) {
    val request = LocationRequest.Builder(
        Priority.PRIORITY_HIGH_ACCURACY, 2000L // 2秒ごとに更新
    ).build()

    val callback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            for (loc in result.locations) {
                onLocation(loc)
            }
        }
    }

    fusedLocationClient.requestLocationUpdates(request, callback, null)
}
