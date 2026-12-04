package com.xier.powermesh.network

import java.net.URI

object ServerUrlValidator {

    fun isValid(url: String): Boolean {

        return try {

            val uri = URI(url.trim())

            val validScheme =
                uri.scheme == "http" ||
                        uri.scheme == "https"

            val validHost =
                !uri.host.isNullOrBlank()

            val validPort =
                uri.port == -1 ||
                        uri.port in 1..65535

            val validPath =
                uri.path.isNullOrEmpty() ||
                        uri.path == "/"

            validScheme &&
                    validHost &&
                    validPort &&
                    validPath &&
                    uri.userInfo == null &&
                    uri.query == null &&
                    uri.fragment == null

        } catch (e: Exception) {

            false
        }
    }
}