package io.github.twyora.douyinenhancer.utils

import android.content.res.AssetManager
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromStream

data class Region(val code: String, val name: String, val provinceName: String? = null) {
    val fullName: String
        get() = listOfNotNull(
            provinceName,
            name
        ).fold("") { result, part ->
            if (result.isEmpty() || !part.startsWith(result)) {
                result + part
            } else {
                result
            }
        }
}

class RegionResolver(private val assetManager: AssetManager, provincePath: String, cityPath: String) {
    @Serializable
    internal data class RegionDto(
        @SerialName("c") val code: String,
        @SerialName("n") val name: String,
        @SerialName("p") val provinceSegment: String? = null,
        @SerialName("y") val citySegment: String? = null
    )

    private val json by lazy {
        Json {
            ignoreUnknownKeys = true
        }
    }

    private val regions: Map<String, RegionDto> by lazy {
        buildMap {
            putAll(load(provincePath))
            putAll(load(cityPath))
        }
    }

    fun resolve(code: String): Region? {
        val dto = regions[code]

        return dto?.let {
            Region(
                code = it.code,
                name = it.name,
                provinceName = regions["${it.provinceSegment}0000"]?.name
            )
        }
    }

    @OptIn(ExperimentalSerializationApi::class)
    private fun load(fileName: String): Map<String, RegionDto> = assetManager.open(fileName).use { stream ->
        json.decodeFromStream<List<RegionDto>>(stream).associateBy {
            it.code
        }
    }

    companion object {
        @Volatile
        lateinit var default: RegionResolver
            private set

        fun init(assetManager: AssetManager, provincePath: String = "region/province.min.json", cityPath: String = "region/city.min.json") {
            default = RegionResolver(assetManager, provincePath, cityPath)
        }
    }
}
