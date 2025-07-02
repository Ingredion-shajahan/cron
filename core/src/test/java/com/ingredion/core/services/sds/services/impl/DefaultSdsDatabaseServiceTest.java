package com.ingredion.core.services.sds.services.impl;

import com.day.commons.datasource.poolservice.DataSourceNotFoundException;
import com.day.commons.datasource.poolservice.DataSourcePool;
import com.ingredion.core.services.sds.models.Sds;
import com.ingredion.core.services.sds.models.SdsLocale;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.sql.DataSource;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.util.Calendar;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DefaultSdsDatabaseServiceTest {

    @Mock
    private DataSourcePool dataSourcePool;

    @Mock
    private DataSource dataSource;

    @Mock
    private Connection connection;

    @Mock
    private PreparedStatement statement;

    @Mock
    private ResultSet resultSet;

    @InjectMocks
    private DefaultSdsDatabaseService databaseService;

    @BeforeEach
    void setUp() throws Exception {
        // Setup common mocks
        lenient().when(dataSourcePool.getDataSource(anyString())).thenReturn(dataSource);
        lenient().when(dataSource.getConnection()).thenReturn(connection);
        lenient().when(connection.prepareStatement(anyString())).thenReturn(statement);
        lenient().when(statement.executeQuery()).thenReturn(resultSet);
    }

    @Test
    void testActivate() throws SQLException, DataSourceNotFoundException {
        // Given
        SdsDatabaseConfiguration config = mock(SdsDatabaseConfiguration.class);
        lenient().when(config.datasource_name()).thenReturn("test-datasource");
        lenient().when(connection.isValid(anyInt())).thenReturn(true);

        // When
        databaseService.activate(config);

        // Then
        verify(dataSourcePool).getDataSource(DefaultSdsDatabaseService.DEFAULT_DATASOURCE_NAME);
        verify(connection).isValid(1000);
    }

    @Test
    void testActivate_DataSourceNotFound() throws SQLException, DataSourceNotFoundException {
        // Given
        SdsDatabaseConfiguration config = mock(SdsDatabaseConfiguration.class);
        lenient().when(config.datasource_name()).thenReturn("test-datasource");
        lenient().when(dataSourcePool.getDataSource(anyString())).thenThrow(new DataSourceNotFoundException("Test exception",500));

        // When
        databaseService.activate(config);

        // Then
        verify(dataSourcePool).getDataSource(DefaultSdsDatabaseService.DEFAULT_DATASOURCE_NAME);
        verify(connection, never()).isValid(anyInt());
    }

    @Test
    void testActivate_ConnectionError() throws SQLException, DataSourceNotFoundException {
        // Given
        SdsDatabaseConfiguration config = mock(SdsDatabaseConfiguration.class);
        lenient().when(config.datasource_name()).thenReturn("test-datasource");
        lenient().when(connection.isValid(anyInt())).thenThrow(new SQLException("Test exception"));

        // When
        databaseService.activate(config);

        // Then
        verify(dataSourcePool).getDataSource(DefaultSdsDatabaseService.DEFAULT_DATASOURCE_NAME);
        verify(connection).isValid(1000);
    }

    @Test
    void testDeactivate() {
        // When
        databaseService.deactivate();
        
        // Then - no exceptions should be thrown
    }

    @Test
    void testGetSdsLocales() throws SQLException {
        // Given
        lenient().when(resultSet.next()).thenReturn(true, true, false);
        lenient().when(resultSet.getString("fl_format")).thenReturn("NA", "EU");
        lenient().when(resultSet.getString("fl_language")).thenReturn("English", "French");
        lenient().when(resultSet.getString("fl_code")).thenReturn("en", "fr");

        // When
        List<SdsLocale> locales = databaseService.getSdsLocales();

        // Then
        assertNotNull(locales);
        assertEquals(2, locales.size());
        
        // Verify first locale
        SdsLocale locale1 = locales.get(0);
        assertEquals("NA", locale1.getRegion());
        assertEquals("English", locale1.getLanguage());
        assertEquals("en", locale1.getLanguageCode());
        
        // Verify second locale
        SdsLocale locale2 = locales.get(1);
        assertEquals("EU", locale2.getRegion());
        assertEquals("French", locale2.getLanguage());
        assertEquals("fr", locale2.getLanguageCode());
        
        // Verify SQL query
        verify(connection).prepareStatement("SELECT * FROM format_language");
    }

    @Test
    void testGetSdsLocales_SQLException() throws SQLException {
        // Given
        lenient().when(statement.executeQuery()).thenThrow(new SQLException("Test exception"));

        // When
        List<SdsLocale> locales = databaseService.getSdsLocales();

        // Then
        assertNotNull(locales);
        assertTrue(locales.isEmpty());
    }

    @Test
    void testGetSdsDocuments() throws SQLException {
        // Given
        Calendar calendar = Calendar.getInstance();
        Date sqlDate = new Date(calendar.getTimeInMillis());

        lenient().when(resultSet.next()).thenReturn(true, true, false);
        lenient().when(resultSet.getInt("MHID")).thenReturn(1, 2);
        lenient().when(resultSet.getString("MXXDSL")).thenReturn("PROD-001 ", "PROD-002 ");
        lenient().when(resultSet.getString("PRODUCTNAME")).thenReturn("Product One ", "Product Two ");
        lenient().when(resultSet.getString("HAZOXLANG")).thenReturn("en ", "fr ");
        lenient().when(resultSet.getDate("MHDOCUPDT")).thenReturn(sqlDate, sqlDate);

        // When
        List<Sds> documents = databaseService.getSdsDocuments();

        // Then
        assertNotNull(documents);
        assertEquals(2, documents.size());
        
        // Verify first document
        Sds doc1 = documents.get(0);
        assertEquals(1, doc1.getId());
        assertEquals("PROD-001", doc1.getProductNumber());
        assertEquals("Product One", doc1.getProductName());
        assertEquals("en", doc1.getLanguageCode());
        assertNotNull(doc1.getLastModified());
        
        // Verify second document
        Sds doc2 = documents.get(1);
        assertEquals(2, doc2.getId());
        assertEquals("PROD-002", doc2.getProductNumber());
        assertEquals("Product Two", doc2.getProductName());
        assertEquals("fr", doc2.getLanguageCode());
        assertNotNull(doc2.getLastModified());
        
        // Verify SQL query
        verify(connection).prepareStatement("SELECT MHID, MXXDSL, PRODUCTNAME, HAZOXLANG, MHDOCUPDT FROM v_msds INNER JOIN WEB_MSINX ON MXMHID = MHID WHERE MXXDNO = 3");
    }

    @Test
    void testGetSdsDocuments_SQLException() throws SQLException {
        // Given
        lenient().when(statement.executeQuery()).thenThrow(new SQLException("Test exception"));

        // When
        List<Sds> documents = databaseService.getSdsDocuments();

        // Then
        assertNotNull(documents);
        assertTrue(documents.isEmpty());
    }

    @Test
    void testGetSdsDocument() throws SQLException, IOException {
        // Given
        Integer id = 123;
        byte[] testData = "Test PDF Content".getBytes();
        ByteArrayInputStream binaryStream = new ByteArrayInputStream(testData);

        lenient().when(resultSet.next()).thenReturn(true, false);
        lenient().when(resultSet.getBinaryStream("MHTEXT")).thenReturn(binaryStream);

        // When
        InputStream result = databaseService.getSdsDocument(id);

        // Then
        assertNotNull(result);
        
        // Read the content to verify
        byte[] buffer = new byte[1024];
        int bytesRead = result.read(buffer);
        byte[] actualData = new byte[bytesRead];
        System.arraycopy(buffer, 0, actualData, 0, bytesRead);
        
        assertArrayEquals(testData, actualData);
        
        // Verify SQL query and parameters
        verify(connection).prepareStatement("SELECT MHTEXT FROM v_msds WHERE MHID = ?");
        verify(statement).setInt(1, id);
    }

    @Test
    void testGetSdsDocument_NoResults() throws SQLException {
        // Given
        Integer id = 123;
        when(resultSet.next()).thenReturn(false);

        // When
        InputStream result = databaseService.getSdsDocument(id);

        // Then
        assertNull(result);
        
        // Verify SQL query and parameters
        verify(connection).prepareStatement("SELECT MHTEXT FROM v_msds WHERE MHID = ?");
        verify(statement).setInt(1, id);
    }

    @Test
    void testGetSdsDocument_SQLException() throws SQLException {
        // Given
        Integer id = 123;
        when(statement.executeQuery()).thenThrow(new SQLException("Test exception"));

        // When
        InputStream result = databaseService.getSdsDocument(id);

        // Then
        assertNull(result);
    }

    @Test
    void testGetSdsDocument_IOException() throws SQLException, IOException {
        // Given
        Integer id = 123;
        InputStream mockStream = mock(InputStream.class);

        lenient().when(resultSet.next()).thenReturn(true, false);
        lenient().when(resultSet.getBinaryStream("MHTEXT")).thenReturn(mockStream);
        lenient().when(mockStream.read(any(byte[].class))).thenThrow(new IOException("Test exception"));

        // When
        InputStream result = databaseService.getSdsDocument(id);

        // Then
        assertNull(result);
    }
}
