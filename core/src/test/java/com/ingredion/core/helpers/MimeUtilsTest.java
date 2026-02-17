package com.ingredion.core.helpers;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.mockito.Mock;


class MimeUtilsTest {
	
	@Mock
    private MimeUtils mimeUtils;


	@Test
	void test() {
		String mimetype = "application/json";
		String actual = "JSON";
		String expected = MimeUtils.mimeSubType(mimetype);
		assertEquals(actual, expected);
	}

}
