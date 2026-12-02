package com.clawmes.source

import android.media.MediaDrm
import java.util.UUID

private val WIDEVINE_UUID = UUID.fromString("edef8ba9-79d6-4ace-a3c8-27dcd51d21ed")

@OptIn(ExperimentalStdlibApi::class)
fun widevineDeviceId(): String = MediaDrm(WIDEVINE_UUID).use { drm ->
    val id = drm.getPropertyByteArray(MediaDrm.PROPERTY_DEVICE_UNIQUE_ID).toHexString()
    "$id\nSecurity level ${drm.getPropertyString("securityLevel")}"
}
