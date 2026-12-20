package com.example.data

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import java.io.File
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class CapturedLocation(
  val address: String,
  val latitude: Double?,
  val longitude: Double?,
  val isFallbackArea: Boolean = false,
)

object MediaAndLocationHelper {
  suspend fun copyImageToInternalStorage(context: Context, sourceUri: Uri): String? =
    withContext(Dispatchers.IO) {
      runCatching {
          val evidenceDir = File(context.filesDir, "evidence").apply { mkdirs() }
          val targetFile = File(evidenceDir, "img_${UUID.randomUUID()}.jpg")
          context.contentResolver.openInputStream(sourceUri)?.use { input ->
            targetFile.outputStream().use { output -> input.copyTo(output) }
          } ?: return@runCatching null
          Uri.fromFile(targetFile).toString()
        }
        .getOrNull()
    }

  @SuppressLint("MissingPermission")
  suspend fun readCurrentCoarseLocation(context: Context): CapturedLocation =
    withContext(Dispatchers.IO) {
      val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
      val location: Location? =
        runCatching {
            val providers = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER)
            providers
              .mapNotNull { provider ->
                if (lm?.isProviderEnabled(provider) == true) lm.getLastKnownLocation(provider)
                else null
              }
              .maxByOrNull { it.time }
          }
          .getOrNull()

      if (location != null) {
        val addressText =
          runCatching {
              @Suppress("DEPRECATION")
              val geocoder = Geocoder(context, Locale.getDefault())
              @Suppress("DEPRECATION")
              val list = geocoder.getFromLocation(location.latitude, location.longitude, 1)
              val first = list?.firstOrNull()
              listOfNotNull(first?.subLocality, first?.locality, first?.adminArea)
                .filter { it.isNotBlank() }
                .distinct()
                .joinToString(", ")
                .ifBlank {
                  "Lat %.4f, Lng %.4f (Sivakasi Region)"
                    .format(Locale.US, location.latitude, location.longitude)
                }
            }
            .getOrElse {
              "Lat %.4f, Lng %.4f".format(Locale.US, location.latitude, location.longitude)
            }
        CapturedLocation(
          address = addressText,
          latitude = location.latitude,
          longitude = location.longitude,
          isFallbackArea = false,
        )
      } else {
        // Emulator/indoor fallback when no GPS fix is cached yet
        CapturedLocation(
          address = "Anna Nagar, Sivakasi",
          latitude = 9.4533,
          longitude = 77.7988,
          isFallbackArea = true,
        )
      }
    }
}
