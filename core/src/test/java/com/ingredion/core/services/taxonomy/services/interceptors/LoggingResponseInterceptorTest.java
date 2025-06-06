package com.ingredion.core.services.taxonomy.services.interceptors;

import org.apache.http.HttpException;
import org.apache.http.HttpResponse;
import org.apache.http.ProtocolVersion;
import org.apache.http.StatusLine;
import org.apache.http.message.BasicStatusLine;
import org.apache.http.protocol.HttpContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoggingResponseInterceptorTest {

    @Mock
    private HttpResponse response;

    @Mock
    private HttpContext context;

    private LoggingResponseInterceptor interceptor;

    @BeforeEach
    void setUp() {
        interceptor = new LoggingResponseInterceptor();
    }

    @Test
    void testProcess_LogsResponseStatusAndElapsedTime() throws IOException, HttpException {
        // Setup
        long startTime = System.currentTimeMillis() - 1000; // 1 second ago
        StatusLine statusLine = new BasicStatusLine(new ProtocolVersion("HTTP", 1, 1), 200, "OK");
        
        when(context.getAttribute("requestStart")).thenReturn(startTime);
        when(response.getStatusLine()).thenReturn(statusLine);
        
        // Execute
        interceptor.process(response, context);
        
        // Verify - Since we're testing a logging method, there's not much to verify
        // other than that it doesn't throw an exception
        verify(context).getAttribute("requestStart");
        verify(response).getStatusLine();
    }

    @Test
    void testProcess_HandlesNullStartTime() throws IOException, HttpException {
        // Setup
        StatusLine statusLine = new BasicStatusLine(new ProtocolVersion("HTTP", 1, 1), 200, "OK");
        
        when(context.getAttribute("requestStart")).thenReturn(null);
        when(response.getStatusLine()).thenReturn(statusLine);
        
        // Execute
        interceptor.process(response, context);
        
        // Verify
        verify(context).getAttribute("requestStart");
        verify(response).getStatusLine();
    }

    @Test
    void testProcess_HandlesErrorStatus() throws IOException, HttpException {
        // Setup
        long startTime = System.currentTimeMillis() - 1000; // 1 second ago
        StatusLine statusLine = new BasicStatusLine(new ProtocolVersion("HTTP", 1, 1), 500, "Internal Server Error");
        
        when(context.getAttribute("requestStart")).thenReturn(startTime);
        when(response.getStatusLine()).thenReturn(statusLine);
        
        // Execute
        interceptor.process(response, context);
        
        // Verify
        verify(context).getAttribute("requestStart");
        verify(response).getStatusLine();
    }
}
