package com.ingredion.core.services.result;

import com.day.cq.wcm.api.Page;
import com.ingredion.core.services.enums.ImportStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ImporterResultTest {

    @Mock
    private Page page;

    @Test
    void testConstructorAndGetters() {
        // Given
        String path = "/content/test/path";
        String title = "Test Title";
        ImportStatus status = ImportStatus.CREATED;

        // When
        ImporterResult result = new ImporterResult(path, title, status);

        // Then
        assertEquals(path, result.getPath());
        assertEquals(title, result.getTitle());
        assertEquals(status, result.getStatus());
    }

    @Test
    void testFromPage() {
        // Given
        String path = "/content/test/page";
        String title = "Test Page";
        ImportStatus status = ImportStatus.UPDATED;

        when(page.getPath()).thenReturn(path);
        when(page.getTitle()).thenReturn(title);

        // When
        ImporterResult result = ImporterResult.fromPage(page, status);

        // Then
        assertEquals(path, result.getPath());
        assertEquals(title, result.getTitle());
        assertEquals(status, result.getStatus());
    }

    @Test
    void testFromPageWithNullPage() {
        // Given
        ImportStatus status = ImportStatus.FAILED;

        // When
        ImporterResult result = ImporterResult.fromPage(null, status);

        // Then
        assertNull(result.getPath());
        assertNull(result.getTitle());
        assertEquals(status, result.getStatus());
    }

    @Test
    void testFromPageWithException() {
        // Given
        ImportStatus status = ImportStatus.FAILED;
        when(page.getPath()).thenThrow(new RuntimeException("Test exception"));

        // When
        ImporterResult result = ImporterResult.fromPage(page, status);

        // Then
        assertNull(result.getPath());
        assertNull(result.getTitle());
        assertEquals(status, result.getStatus());
    }

    @Test
    void testFromMap() {
        // Given
        Map<String, String> map = new HashMap<>();
        map.put("path", "/content/test/map");
        map.put("title", "Test Map");
        map.put("status", ImportStatus.CREATED.name());

        // When
        ImporterResult result = ImporterResult.fromMap(map);

        // Then
        assertEquals("/content/test/map", result.getPath());
        assertEquals("Test Map", result.getTitle());
        assertEquals(ImportStatus.CREATED, result.getStatus());
    }

    @Test
    void testFromMapWithNullMap() {
        // When
        ImporterResult result = ImporterResult.fromMap(null);

        // Then
        assertNull(result.getPath());
        assertNull(result.getTitle());
        assertNull(result.getStatus());
    }

    @Test
    void testFromMapWithInvalidStatus() {
        // Given
        Map<String, String> map = new HashMap<>();
        map.put("path", "/content/test/map");
        map.put("title", "Test Map");
        map.put("status", "INVALID_STATUS");

        // When
        ImporterResult result = ImporterResult.fromMap(map);

        // Then
        assertEquals("/content/test/map", result.getPath());
        assertEquals("Test Map", result.getTitle());
        assertNull(result.getStatus());
    }

    @Test
    void testFromMapWithMissingFields() {
        // Given
        Map<String, String> map = new HashMap<>();
        map.put("path", "/content/test/map");
        // title is missing
        map.put("status", ImportStatus.UPDATED.name());

        // When
        ImporterResult result = ImporterResult.fromMap(map);

        // Then
        assertEquals("/content/test/map", result.getPath());
        assertNull(result.getTitle());
        assertEquals(ImportStatus.UPDATED, result.getStatus());
    }
    
    @Test
    void testFromMapWithIllegalArgumentException() {
        // Given
        Map<String, String> mapThatThrowsException = new Map<String, String>() {
            @Override
            public int size() {
                return 0;
            }

            @Override
            public boolean isEmpty() {
                return false;
            }

            @Override
            public boolean containsKey(Object key) {
                throw new IllegalArgumentException("Test IllegalArgumentException");
            }

            @Override
            public boolean containsValue(Object value) {
                return false;
            }

            @Override
            public String get(Object key) {
                return null;
            }

            @Override
            public String put(String key, String value) {
                return null;
            }

            @Override
            public String remove(Object key) {
                return null;
            }

            @Override
            public void putAll(Map<? extends String, ? extends String> m) {
            }

            @Override
            public void clear() {
            }

            @Override
            public Set<String> keySet() {
                return null;
            }

            @Override
            public Collection<String> values() {
                return null;
            }

            @Override
            public Set<Entry<String, String>> entrySet() {
                return null;
            }
        };

        // When
        ImporterResult result = ImporterResult.fromMap(mapThatThrowsException);

        // Then
        assertNull(result.getPath());
        assertNull(result.getTitle());
        assertNull(result.getStatus());
    }
    
    @Test
    void testFromMapWithRuntimeException() {
        // Given
        Map<String, String> mapThatThrowsException = new Map<String, String>() {
            @Override
            public int size() {
                return 0;
            }

            @Override
            public boolean isEmpty() {
                return false;
            }

            @Override
            public boolean containsKey(Object key) {
                throw new RuntimeException("Test RuntimeException");
            }

            @Override
            public boolean containsValue(Object value) {
                return false;
            }

            @Override
            public String get(Object key) {
                return null;
            }

            @Override
            public String put(String key, String value) {
                return null;
            }

            @Override
            public String remove(Object key) {
                return null;
            }

            @Override
            public void putAll(Map<? extends String, ? extends String> m) {
            }

            @Override
            public void clear() {
            }

            @Override
            public Set<String> keySet() {
                return null;
            }

            @Override
            public Collection<String> values() {
                return null;
            }

            @Override
            public Set<Entry<String, String>> entrySet() {
                return null;
            }
        };

        // When
        ImporterResult result = ImporterResult.fromMap(mapThatThrowsException);

        // Then
        assertNull(result.getPath());
        assertNull(result.getTitle());
        assertNull(result.getStatus());
    }
    
    void testFromMapWithGenericException() {
        // Given
        Map<String, String> mapThatThrowsException = new Map<String, String>() {
            @Override
            public int size() {
                return 0;
            }

            @Override
            public boolean isEmpty() {
                return false;
            }

            @Override
            public boolean containsKey(Object key) {
                throw new Error("Test Error"); // This is not a RuntimeException or IllegalArgumentException
            }

            @Override
            public boolean containsValue(Object value) {
                return false;
            }

            @Override
            public String get(Object key) {
                return null;
            }

            @Override
            public String put(String key, String value) {
                return null;
            }

            @Override
            public String remove(Object key) {
                return null;
            }

            @Override
            public void putAll(Map<? extends String, ? extends String> m) {
            }

            @Override
            public void clear() {
            }

            @Override
            public Set<String> keySet() {
                return null;
            }

            @Override
            public Collection<String> values() {
                return null;
            }

            @Override
            public Set<Entry<String, String>> entrySet() {
                return null;
            }
        };

        // When
        ImporterResult result = ImporterResult.fromMap(mapThatThrowsException);

        // Then
        assertNull(result.getPath());
        assertNull(result.getTitle());
        assertNull(result.getStatus());
    }

    @Test
    void testToList() {
        // Given
        String path = "/content/test/path";
        String title = "Test Title";
        ImportStatus status = ImportStatus.CREATED;
        ImporterResult result = new ImporterResult(path, title, status);

        // When
        List<String> list = result.toList();

        // Then
        assertEquals(3, list.size());
        assertEquals("path:/content/test/path", list.get(0));
        assertEquals("title:Test Title", list.get(1));
        assertEquals("status:CREATED", list.get(2));
    }

    @Test
    void testToString() {
        // Given
        String path = "/content/test/path";
        String title = "Test Title";
        ImportStatus status = ImportStatus.CREATED;
        ImporterResult result = new ImporterResult(path, title, status);

        // When
        String toString = result.toString();

        // Then
        assertTrue(toString.contains(path));
        assertTrue(toString.contains(title));
        assertTrue(toString.contains(status.name()));
    }

    @Test
    void testToStringWithNullStatus() {
        // Given
        String path = "/content/test/path";
        String title = "Test Title";
        ImporterResult result = new ImporterResult(path, title, null);

        // When
        String toString = result.toString();

        // Then
        assertTrue(toString.contains(path));
        assertTrue(toString.contains(title));
        assertTrue(toString.contains("null"));
    }
}
