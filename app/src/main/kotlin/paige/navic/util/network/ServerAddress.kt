/*
 * Navic, a Subsonic music streaming app for Android
 * Copyright (c) 2026 paige
 * SPDX-License-Identifier: GPL-3.0-only
 */

package paige.navic.util.network

import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

/**
 * A normalized HTTP(S) address for a music server.
 *
 * A bare host may be entered by the user; in that case [parse] keeps the
 * scheme from [fallback] and, if no port was typed, the fallback port too.
 * This lets "192.168.1.10" mean "https://192.168.1.10:443" when the public
 * instance URL is HTTPS on 443, without forcing users to type the scheme.
 */
data class ServerAddress(
	val scheme: String,
	val host: String,
	val port: Int
) {
	val urlString: String
		get() = HttpUrl.Builder()
			.scheme(scheme)
			.host(host)
			.port(port)
			.build()
			.toString()
			.removeSuffix("/")

	companion object {
		fun parse(raw: String, fallback: ServerAddress? = null): ServerAddress? {
			val value = raw.trim()
			if (value.isBlank()) return null

			val candidate = if (value.contains("://")) {
				value
			} else {
				"${fallback?.scheme ?: "https"}://$value"
			}
			val url = candidate.toHttpUrlOrNull() ?: return null

			val authority = candidate.substringAfter("://").substringBefore('/')
			val explicitPort = authority.substringAfterLast(':', "").toIntOrNull() != null
			val port = if (explicitPort || fallback == null) url.port else fallback.port

			return ServerAddress(
				scheme = url.scheme,
				host = url.host,
				port = port
			)
		}
	}
}
