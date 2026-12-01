package com.nuvio.tv.core.image

import android.os.Build
import coil3.Extras
import coil3.intercept.Interceptor
import coil3.request.ImageResult
import coil3.request.allowHardware

class HardwareBitmapSettingInterceptor(
    private val enabled: () -> Boolean
) : Interceptor {

    override suspend fun intercept(chain: Interceptor.Chain): ImageResult {
        // Android 8.0 vendor graphics stacks can fail native hardware bitmap allocation.
        // Override even explicit per-request opt-ins on this API level.
        if (Build.VERSION.SDK_INT == Build.VERSION_CODES.O) {
            return chain.withRequest(chain.request.newBuilder().allowHardware(false).build()).proceed()
        }
        if (!enabled() || chain.request.extras[Extras.Key.allowHardware] != null) return chain.proceed()
        return chain.withRequest(chain.request.newBuilder().allowHardware(true).build()).proceed()
    }
}
