/*
 * Navic, a Subsonic music streaming app for Android
 * Copyright (c) 2026 paige
 * SPDX-License-Identifier: GPL-3.0-only
 */

package paige.navic.ui.util

import androidx.core.net.toUri
import java.net.InetAddress

object AddressUtil {
	fun isAddressLocal(address: String): Boolean {
		val inet = runCatching { InetAddress.getByName(address) }.getOrNull() ?: return false
		if (inet.isLoopbackAddress || inet.isSiteLocalAddress || inet.isLinkLocalAddress) {
			return true
		}
		// Java's isSiteLocalAddress does not recognize IPv6 unique local addresses (fc00::/7).
		val bytes = inet.address
		return bytes.size == 16 && (bytes[0].toInt() and 0xfe) == 0xfc
	}

	fun extractHostFromUri(uri: String): String? {
		val value = uri.trim()
		if (value.isBlank()) return null
		val withScheme = if (value.contains("://")) value else "https://$value"
		return withScheme.toUri().host
	}
}
