package com.ingredion.core.servlets;

import com.day.cq.dam.api.Asset;
import com.day.cq.search.QueryBuilder;
import com.ingredion.core.helpers.IngredientAssets;
import com.ingredion.core.services.asset.IngredionAssetManager;
import com.ingredion.core.services.product.ProductManager;
import com.ingredion.core.services.taxonomy.models.ProductSummary;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.request.RequestPathInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import javax.servlet.ServletOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class DocumentsDownloadServletTest {

    private DocumentsDownloadServlet servlet;
    private ProductManager productManager;
    private QueryBuilder queryBuilder;
    private IngredionAssetManager assetManager;

    @BeforeEach
    void setup() throws Exception {
        servlet = new DocumentsDownloadServlet();
        productManager = mock(ProductManager.class);
        queryBuilder = mock(QueryBuilder.class);
        assetManager = mock(IngredionAssetManager.class);

        setPrivateField(servlet, "productPageManager", productManager);
        setPrivateField(servlet, "queryBuilder", queryBuilder);
        setPrivateField(servlet, "assetManager", assetManager);
    }

    private void setPrivateField(Object target, String name, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        field.set(target, value);
    }

    @Test
    void testDoGet_AllDocumentsDownload() throws IOException, Exception {
        // Mocks for request, response, and ProductSummary
        SlingHttpServletRequest req = mock(SlingHttpServletRequest.class);
        SlingHttpServletResponse resp = mock(SlingHttpServletResponse.class);

        RequestPathInfo pathInfo = mock(RequestPathInfo.class);
        when(pathInfo.getSelectors()).thenReturn(new String[]{"us", "download"});
        when(req.getRequestPathInfo()).thenReturn(pathInfo);

        when(req.getParameter("productId")).thenReturn("999");
        when(req.getParameter("assetId")).thenReturn(null);
        when(req.getParameter("documentType")).thenReturn("all");

        ProductSummary productSummary = mock(ProductSummary.class);
        when(productManager.getProduct(anyString(), anyString(), eq(queryBuilder), eq(req))).thenReturn(productSummary);
        when(productSummary.getProductNumber()).thenReturn("P999");

        // Reflection: replace IngredientAssets instance with a mock inside the servlet
        Asset techAsset = mock(Asset.class);
        Asset sdsAsset = mock(Asset.class);

        IngredientAssets ingredientAssets = mock(IngredientAssets.class);
        when(ingredientAssets.getFileName(productSummary)).thenReturn("testfile");
        when(ingredientAssets.getTechnicalDocuments(any(), any(), anyInt(), anyList()))
                .thenReturn(Collections.singletonList(techAsset));
        when(ingredientAssets.getSdsDocuments(any(), any(), anyList()))
                .thenReturn(Collections.singletonList(sdsAsset));
        byte[] zipBytes = "mockedzip".getBytes();
        when(ingredientAssets.getOutputStream(anyList())).thenReturn(zipBytes);

        setPrivateField(servlet, "ingredientAssets", ingredientAssets);

        // Setup output stream
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        ServletOutputStream sos = new ServletOutputStream() {
            @Override
            public void write(int b) {
                outputStream.write(b);
            }
            @Override
            public boolean isReady() {
                return true;
            }
            @Override
            public void setWriteListener(javax.servlet.WriteListener writeListener) {
                // nothing
            }
        };
        when(resp.getOutputStream()).thenReturn(sos);

        // Call servlet
        servlet.doGet(req, resp);

        verify(resp).setContentType("application/zip");
        verify(resp).setHeader(eq("Content-Disposition"), contains("testfile.zip"));
        sos.flush();
        String result = outputStream.toString();
        assert(result.contains("mockedzip"));
    }
}