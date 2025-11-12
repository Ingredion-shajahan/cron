package com.ingredion.core.services.enums;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class ImportStatusTest {

	@Test
	void testEnumValues() {
		ImportStatus[] status = ImportStatus.values();
		assertEquals(5, status.length);
	}
		
	@Test
	void testEnumValueOf() {
		ImportStatus status = ImportStatus.valueOf("CREATED");
		assertEquals(ImportStatus.CREATED, status);
	}


}
