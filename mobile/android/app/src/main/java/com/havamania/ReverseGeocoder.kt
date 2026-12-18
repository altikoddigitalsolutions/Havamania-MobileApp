package com.havamania

import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.os.Build
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.Request
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume

/**
 * Koordinatı okunabilir yer adına çeviren sarmalayıcı (Aşama 3).
 *
 * Önce Android [Geocoder] denenir (ek izin gerektirmez). Emülatörde / geocoder backend'i
 * olmayan cihazlarda bu null döndüğü için, key gerektirmeyen ağ tabanlı reverse-geocode
 * (BigDataCloud) yedeği devreye girer. İkisi de başarısızsa null döner.
 */
class ReverseGeocoder(private val context: Context) {

    suspend fun placeName(point: GeoPoint): String? {
        return resolvePlaceNameFallback(
            local = { fetchAddresses(point)?.firstOrNull()?.toReadableName() },
            fallback = { networkPlaceName(point) }
        )
    }

    /** Ağ tabanlı yedek reverse-geocode (BigDataCloud, ücretsiz, key gerektirmez). */
    private suspend fun networkPlaceName(point: GeoPoint): String? {
        val url = "https://api.bigdatacloud.net/data/reverse-geocode-client" +
            "?latitude=${point.latitude}&longitude=${point.longitude}&localityLanguage=tr"
        return readNetworkPlaceName(PlaceNameNetwork.client.newCall(Request.Builder().url(url).build()))
    }
    private suspend fun fetchAddresses(point: GeoPoint): List<Address>? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return LegacyGeocoderWork.lookup {
                if (!Geocoder.isPresent()) null
                else {
                    val geocoder = Geocoder(context, Locale("tr"))
                    @Suppress("DEPRECATION")
                    geocoder.getFromLocation(point.latitude, point.longitude, 1)
                }
            }
        }
        return withContext(Dispatchers.IO) {
            try {
                val geocoder = Geocoder(context, Locale("tr"))
                suspendCancellableCoroutine<List<Address>?> { cont ->
                    val completed = AtomicBoolean(false)
                    fun finish(result: List<Address>?) {
                        if (completed.compareAndSet(false, true) && cont.isActive) cont.resume(result)
                    }
                    geocoder.getFromLocation(point.latitude, point.longitude, 1, object : Geocoder.GeocodeListener {
                        override fun onGeocode(addresses: MutableList<Address>) { finish(addresses) }
                        override fun onError(errorMessage: String?) { finish(null) }
                    })
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                null
            }
        }
    }

    /** Şehir/ilçe önceliğiyle en anlamlı adı seç. */
    private fun Address.toReadableName(): String? =
        firstReadablePlaceName(subAdminArea, locality, adminArea, featureName)
}
