package com.ingredion.core.services.sharepoint;

import org.apache.commons.lang3.tuple.Pair;
import org.apache.http.HttpEntity;
import org.apache.http.StatusLine;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Test for SPOnline class
 * 
 * Note: This test doesn't use static mocking to avoid issues with mockito-core vs mockito-inline.
 * Instead, it tests the individual methods that can be tested without static mocking.
 */
@ExtendWith(MockitoExtension.class)
class SPOnlineTest {

    @Mock
    private CloseableHttpResponse httpResponse;

    @Mock
    private HttpEntity httpEntity;

    @Mock
    private StatusLine statusLine;

    private final String username = "test.user";
    private final String password = "test.password";
    private final String domain = "test.domain";

    @BeforeEach
    void setUp() {
        // Reset any static state
        SPOnline.sharepointHost = "sharepoint.com";
        SPOnline.stsUrl = "https://login.microsoftonline.com/extSTS.srf";
    }

    @Test
    void testGenerateSAML() throws Exception {
        // This is a simple test to verify the SAML generation logic
        // We can test this by using reflection to access the private method
        
        // Use reflection to access the private generateSAML method
        java.lang.reflect.Method generateSAMLMethod = SPOnline.class.getDeclaredMethod(
                "generateSAML", String.class, String.class, String.class);
        generateSAMLMethod.setAccessible(true);
        
        // Call the method
        String saml = (String) generateSAMLMethod.invoke(null, domain, username, password);
        
        // Verify the SAML contains the expected elements
        assertTrue(saml.contains("<o:Username>" + username + "</o:Username>"));
        assertTrue(saml.contains("<o:Password>" + password + "</o:Password>"));
        assertTrue(saml.contains("<a:Address>https://" + domain + "." + SPOnline.sharepointHost + "/_forms/default.aspx?wa=wsignin1.0</a:Address>"));
    }

    @Test
    void testExtractToken() throws Exception {
        // Create a sample token response
        String tokenResponse = "<?xml version=\"1.0\" encoding=\"utf-8\"?>" +
                "<S:Envelope xmlns:S=\"http://www.w3.org/2003/05/soap-envelope\">" +
                "<S:Body>" +
                "<wst:RequestSecurityTokenResponse xmlns:wst=\"http://schemas.xmlsoap.org/ws/2005/02/trust\">" +
                "<wst:RequestedSecurityToken>" +
                "<wsse:BinarySecurityToken xmlns:wsse=\"http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-secext-1.0.xsd\">" +
                "test-security-token" +
                "</wsse:BinarySecurityToken>" +
                "</wst:RequestedSecurityToken>" +
                "</wst:RequestSecurityTokenResponse>" +
                "</S:Body>" +
                "</S:Envelope>";

        // Use reflection to access the private extractToken method
        java.lang.reflect.Method extractTokenMethod = SPOnline.class.getDeclaredMethod(
                "extractToken", String.class);
        extractTokenMethod.setAccessible(true);
        
        // Call the method
        String token = (String) extractTokenMethod.invoke(null, tokenResponse);
        
        // Verify the token was extracted correctly
        assertEquals("test-security-token", token);
    }

    @Test
    void testExtractToken_EmptyResponse() throws Exception {
        // Create an empty token response
        String tokenResponse = "<?xml version=\"1.0\" encoding=\"utf-8\"?><empty/>";

        // Use reflection to access the private extractToken method
        java.lang.reflect.Method extractTokenMethod = SPOnline.class.getDeclaredMethod(
                "extractToken", String.class);
        extractTokenMethod.setAccessible(true);
        
        // Call the method
        String token = (String) extractTokenMethod.invoke(null, tokenResponse);
        
        // Verify the token is empty
        assertEquals("", token);
    }

    @Test
    void testLogin_NullResponse() {
        // This is a simple test to verify the login method handles null responses correctly
        // We can't mock the static HttpClients.createDefault() method, but we can test the null case
        
        // Call the method with invalid credentials to get a null response
        Pair<String, String> result = SPOnline.login("invalid", "invalid", "invalid");
        
        // Verify the result is null
        assertNull(result);
    }
}
