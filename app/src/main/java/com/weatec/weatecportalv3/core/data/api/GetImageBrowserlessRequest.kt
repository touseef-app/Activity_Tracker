package com.weatec.weatecportalv3.core.data.api

import com.google.gson.annotations.SerializedName
import com.weatec.weatecportalv3.core.data.api.GetImageBrowserlessRequest.GotoOptions
import com.weatec.weatecportalv3.core.data.api.GetImageBrowserlessRequest.Options
import kotlinx.serialization.Serializable

@Serializable
class GetImageBrowserlessRequest private constructor(
    @SerializedName("url")
    val url: String,
    @SerializedName("options")
    private val options: Options,
    @SerializedName("gotoOptions")
    private val gotoOptions: GotoOptions
) {

    companion object {
        fun create(url: String): GetImageBrowserlessRequest {
            return GetImageBrowserlessRequest(
                url = url,
                options = Options(),
                gotoOptions = GotoOptions()
            )
        }
    }
    @Serializable
    private data class Options(
        val type: String = "jpeg",
        val quality: Int = 50,
        val encoding: String = "base64"
    )
    @Serializable
    private data class GotoOptions(
        val timeout: Long = 60_000L,
        val waitUntil: String = "networkidle2"
    )
}

@Serializable
class GetScrapeDataBrowserlessRequest private constructor (
    @SerializedName("url")
    val url: String,
    @SerializedName("elements")
    val elements: List<ScrapeElement>
) {

    companion object {
        fun create(url: String): GetScrapeDataBrowserlessRequest {
            return GetScrapeDataBrowserlessRequest(
                url = url,
                elements = listOf(
                    ScrapeElement(selector = "title"),
                    ScrapeElement(selector = "meta[name='description']"),
                )
            )
        }
    }
    @Serializable
    data class ScrapeElement(
        val selector: String,
        val properties: List<String>? = null
    )
}
@Serializable
data class ScrapeResponse(
    val data: List<ScrapedData>,
    val debug: Debug
)
@Serializable
data class ScrapedData(
    val selector: String,
    val results: List<ScrapeResult>
)
@Serializable
data class ScrapeResult(
    val html: String?,
    val text: String?,
    val width: Int,
    val height: Int,
    val top: Int,
    val left: Int,
    val attributes: List<Attribute>
)
@Serializable
data class Attribute(
    val name: String,
    val value: String
)
@Serializable
data class Debug(
    val html: String?,
    val screenshot: String?,
    val cookies: String?,
    val console: List<String>,
    val network: Network
)
@Serializable
data class Network(
    val outbound: List<String>,
    val inbound: List<String>
)
