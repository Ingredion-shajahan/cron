package com.ingredion.core.helpers;

import java.util.Locale;

public final class MimeUtils {

	private MimeUtils() {
	}

	public static String mimeSubType(String mimeType) {

		if (mimeType == null || mimeType.isBlank()) {
			return "";
		}

		String typeOnly = mimeType.split(";")[0].trim();

		int slash = typeOnly.indexOf('/');
		if (slash < 0 || slash == typeOnly.length() - 1) {
			return "";
		}
		return typeOnly.substring(slash + 1).trim().toUpperCase(Locale.ROOT);

	}

}
