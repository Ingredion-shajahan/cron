package com.ingredion.core.services.taxonomy.services.interceptors;

import org.apache.http.HttpException;
import org.apache.http.HttpRequest;
import org.apache.http.protocol.HttpContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class LoggingRequestInterceptorTest {

    @Mock
    private HttpRequest request;

    @Mock
    private HttpContext context;

    @Captor
    private ArgumentCaptor<Object> attributeCaptor;

    @Captor
    private ArgumentCaptor<String> nameCaptor;

    private LoggingRequestInterceptor interceptor;

    @BeforeEach
    void setUp() {
        interceptor = new LoggingRequestInterceptor();
    }

    @Test
    void testProcess_SetsRequestStartTimeInContext() throws IOException, HttpException {
        // Setup - nothing to set up
        
        // Execute
        long beforeExecution = System.currentTimeMillis();
        interceptor.process(request, context);
        long afterExecution = System.currentTimeMillis();
        
        // Verify
        verify(context).setAttribute(nameCaptor.capture(), attributeCaptor.capture());
        
        // Verify the attribute name is "requestStart"
        String attributeName = nameCaptor.getValue();
        assertEquals("requestStart", attributeName);
        
        // Verify the attribute value is a timestamp between beforeExecution and afterExecution
        Object attributeValue = attributeCaptor.getValue();
        assertTrue(attributeValue instanceof Long);
        
        long timestamp = (Long) attributeValue;
        assertTrue(timestamp >= beforeExecution);
        assertTrue(timestamp <= afterExecution);
    }
}
