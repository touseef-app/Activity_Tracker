package com.weatec.weatecportalv3.core.data.api

import com.google.gson.annotations.SerializedName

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

    private data class Options(
        val type: String = "jpeg",
        val quality: Int = 50,
        val encoding: String = "base64"
    )

    private data class GotoOptions(
        val timeout: Long = 60_000L,
        val waitUntil: String = "networkidle2"
    )
}