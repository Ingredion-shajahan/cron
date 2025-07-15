package com.ingredion.core.servlets;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.distribution.DistributionResponse;
import org.apache.sling.distribution.Distributor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.servlet.ServletException;
import java.io.*;
import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class InvalidateCacheServletTest {

    private InvalidateCacheServlet servlet;
    private Distributor distributor;

    @BeforeEach
    void setUp() throws Exception {
        servlet = new InvalidateCacheServlet();
        distributor = mock(Distributor.class);
        setField(servlet, "distributor", distributor);
    }

    private void setField(Object target, String name, Object value) throws Exception {
        Class<?> clazz = target.getClass();
        while (clazz != null) {
            try {
                Field field = clazz.getDeclaredField(name);
                field.setAccessible(true);
                field.set(target, value);
                return;
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }

    @Test
    void testDoGet_DispatcherType_Success() throws Exception {
        SlingHttpServletRequest req = mock(SlingHttpServletRequest.class);
        SlingHttpServletResponse resp = mock(SlingHttpServletResponse.class);
        ResourceResolver resolver = mock(ResourceResolver.class);

        when(req.getParameter("path")).thenReturn("/content/ingredient");
        when(req.getParameter("type")).thenReturn("DISPATCHER");
        when(req.getResourceResolver()).thenReturn(resolver);

        StringWriter stringWriter = new StringWriter();
        PrintWriter writer = new PrintWriter(stringWriter);
        when(resp.getWriter()).thenReturn(writer);

        // Distributor response: success
        DistributionResponse distResp = mock(DistributionResponse.class);
        when(distResp.isSuccessful()).thenReturn(true);
        when(distResp.getMessage()).thenReturn("OK");
        when(distributor.distribute(any(), any(), any())).thenReturn(distResp);

        servlet.doGet(req, resp);

        writer.flush();
        String output = stringWriter.toString();
        assertTrue(
                output.contains("Success Dispatcher Cache cleared successfully for - /content/ingredient"),
                "Success message for dispatcher should be present"
        );
    }

    @Test
    void testDoGet_EmptyPath() throws Exception {
        SlingHttpServletRequest req = mock(SlingHttpServletRequest.class);
        SlingHttpServletResponse resp = mock(SlingHttpServletResponse.class);

        when(req.getParameter("path")).thenReturn("");
        when(req.getParameter("type")).thenReturn("CDN");

        StringWriter stringWriter = new StringWriter();
        PrintWriter writer = new PrintWriter(stringWriter);
        when(resp.getWriter()).thenReturn(writer);

        servlet.doGet(req, resp);

        writer.flush();
        String output = stringWriter.toString();
        assertTrue(
                output.contains("Empty Path, nothing to invalidate"),
                "Empty path message should be present"
        );
    }
}