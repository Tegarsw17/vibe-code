package com.panendurian.ui

import kotlinx.serialization.Serializable

@Serializable
object RutePanen

@Serializable
object RutePohon

/** [panenId] 0 = data baru. [pohonId] 0 = belum memilih pohon. */
@Serializable
data class RuteFormPanen(val panenId: Long = 0, val pohonId: Long = 0)

/** [pohonId] 0 = pohon baru. */
@Serializable
data class RuteFormPohon(val pohonId: Long = 0)

@Serializable
data class RuteDetailPohon(val pohonId: Long)
