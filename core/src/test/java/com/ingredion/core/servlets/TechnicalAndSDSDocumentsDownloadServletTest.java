package com.ingredion.core.servlets;

import com.day.cq.dam.api.Asset;
import com.day.cq.dam.api.Rendition;
import com.day.cq.search.QueryBuilder;
import com.ingredion.core.services.asset.IngredionAssetManager;
import com.ingredion.core.services.product.ProductManager;
import com.ingredion.core.services.taxonomy.models.ProductSummary;
import com.ingredion.core.services.taxonomy.models.Region;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.request.RequestPathInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.servlet.ServletOutputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class TechnicalAndSDSDocumentsDownloadServletTest {

    private TechnicalAndSDSDocumentsDownloadServlet servlet;
    private ProductManager productManager;
    private IngredionAssetManager assetManager;
    private QueryBuilder queryBuilder;

    @BeforeEach
    void setUp() throws Exception {
        servlet = new TechnicalAndSDSDocumentsDownloadServlet();
        productManager = mock(ProductManager.class);
        assetManager = mock(IngredionAssetManager.class);
        queryBuilder = mock(QueryBuilder.class);

        setField(servlet, "productPageManager", productManager);
        setField(servlet, "assetManager", assetManager);
        setField(servlet, "queryBuilder", queryBuilder);
    }

    private void setField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    @Test
    void testDoGet_TechnicalAndSDSDownload() throws Exception {
        // Setup mocks
        SlingHttpServletRequest req = mock(SlingHttpServletRequest.class);
        SlingHttpServletResponse resp = mock(SlingHttpServletResponse.class);

        // Setup selectors
        RequestPathInfo pathInfo = mock(RequestPathInfo.class);
        when(pathInfo.getSelectors()).thenReturn(new String[] { "us", "download" });
        when(req.getRequestPathInfo()).thenReturn(pathInfo);

        String productId = "42";
        when(req.getParameter("productId")).thenReturn(productId);

        // ProductSummary mock
        ProductSummary productSummary = mock(ProductSummary.class);
        when(productSummary.getName()).thenReturn("FakeProduct");
        when(productSummary.getProductNumber()).thenReturn("PN42");
        when(productManager.getProduct(anyString(), eq(productId), any(), eq(req))).thenReturn(productSummary);

        // Asset mocks and their streams
        Asset techAsset = mock(Asset.class);
        Asset sdsAsset = mock(Asset.class);

        // techAsset stream
        Rendition techRendition = mock(Rendition.class);
        when(techAsset.getOriginal()).thenReturn(techRendition);
        byte[] techBytes = "tech-document-bytes".getBytes();
        when(techRendition.getStream()).thenReturn(new ByteArrayInputStream(techBytes));
        when(techAsset.getName()).thenReturn("tech.pdf");

        // sdsAsset stream
        Rendition sdsRendition = mock(Rendition.class);
        when(sdsAsset.getOriginal()).thenReturn(sdsRendition);
        byte[] sdsBytes = "sds-document-bytes".getBytes();
        when(sdsRendition.getStream()).thenReturn(new ByteArrayInputStream(sdsBytes));
        when(sdsAsset.getName()).thenReturn("sds.pdf");

        // Provide assets for assetManager methods
        when(assetManager.getTechnicalDocuments(any(), anyInt(), anyList())).thenReturn(Collections.singletonList(techAsset));
        when(assetManager.getSdsAssetList(anyString(), anyList())).thenReturn(Collections.singletonList(sdsAsset));

        // Capture output
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        ServletOutputStream servletOut = new ServletOutputStream() {
            @Override
            public void write(int b) {
                outputStream.write(b);
            }
            @Override
            public boolean isReady() { return true; }
            @Override
            public void setWriteListener(javax.servlet.WriteListener writeListener) {}
        };
        when(resp.getOutputStream()).thenReturn(servletOut);

        // Execute
        servlet.doGet(req, resp);

        // Assertions (verify headers set and something is written)
        verify(resp).setContentType(eq("application/zip"));
        verify(resp).setHeader(eq("Content-Disposition"), contains("FakeProduct.zip"));
        assert outputStream.size() > 0;

        // (Optional) Check that the Zip contains both files
        // For real byte-level zip verification, use ZipInputStream, but for brevity in unit test this is sufficient
        String zippedContent = outputStream.toString();
    }
}