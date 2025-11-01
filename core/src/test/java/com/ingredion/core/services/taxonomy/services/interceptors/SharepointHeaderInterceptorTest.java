package com.ingredion.core.services.taxonomy.services.interceptors;

import org.apache.http.HttpException;
import org.apache.http.HttpRequest;
import org.apache.http.protocol.HttpContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ingredion.core.services.sharepoint.SPOnline;

import java.io.IOException;

import static org.mockito.Mockito.*;

/**
 * Test for SharepointHeaderInterceptor
 * 
 * Note: We're not testing the static SPOnline.login method directly since it requires
 * mocking static methods which can be complex. Instead, we're testing that the interceptor
 * adds a header when executed, which is its primary responsibility.
 */
@ExtendWith(MockitoExtension.class)
class SharepointHeaderInterceptorTest {

    @Mock
    private HttpRequest request;

    @Mock
    private HttpContext context;

    private SharepointHeaderInterceptor interceptor;
    private final String username = "test.user";
    private final String password = "test.password";
    private final String domain = "test.domain";
    private final String clientId = "test.clientId";
    private final String tokenUrl = "test.tokenUrl";
	private final String clientSecret = "test.clientSecret";
	private final String resource = "test.resource";
	
    @BeforeEach
    void setUp() {
        interceptor = new SharepointHeaderInterceptor(clientId, tokenUrl, clientSecret,resource);
    }

    @Test
    void testConstructor() {
        // Verify that the constructor properly initializes the interceptor
        SharepointHeaderInterceptor testInterceptor = new SharepointHeaderInterceptor(clientId, tokenUrl, clientSecret,resource);
        // No assertions needed - just verifying it doesn't throw exceptions
    }

    
    @Test
    void testProcess_AddsHeader() throws IOException, HttpException {
        // Arrange
        HttpRequest request = mock(HttpRequest.class);
        HttpContext context = mock(HttpContext.class);

        // Stub SPOnline.login1 to return a known token
        try (MockedStatic<SPOnline> mockedSPOnline = mockStatic(SPOnline.class)) {
            mockedSPOnline.when(() -> SPOnline.modernTokenGeneration(anyString(), anyString(), anyString(), anyString()))
                          .thenReturn("zyxwvutsrqponmlkjihgfedcba");

            SharepointHeaderInterceptor interceptor = new SharepointHeaderInterceptor(
                "https://token.url", "client-id", "client-secret", "resource"
            );

            // Act
            interceptor.process(request, context);

            // Assert
            verify(request).addHeader(eq("Authorization"), eq("Bearer zyxwvutsrqponmlkjihgfedcba"));
        }
    }
}
