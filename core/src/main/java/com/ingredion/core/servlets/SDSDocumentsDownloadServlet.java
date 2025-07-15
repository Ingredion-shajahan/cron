package com.ingredion.core.servlets;

import com.adobe.xfa.ut.StringUtils;
import com.day.cq.dam.api.Asset;
import com.day.cq.search.QueryBuilder;
import com.ingredion.core.services.product.ProductManager;
import com.ingredion.core.services.asset.IngredionAssetManager;
import com.ingredion.core.services.taxonomy.models.*;
import com.ingredion.core.util.IngredionConstants;
import org.apache.jackrabbit.vault.packaging.JcrPackage;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.HttpConstants;
import org.apache.sling.api.servlets.ServletResolverConstants;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.osgi.framework.Constants;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.Servlet;
import javax.servlet.ServletException;
import javax.servlet.ServletOutputStream;
import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Component(
        service = Servlet.class,
        property = {
            ServletResolverConstants.SLING_SERVLET_PATHS + IngredionConstants.EQUAL + SDSDocumentsDownloadServlet.PATH,
            ServletResolverConstants.SLING_SERVLET_METHODS + IngredionConstants.EQUAL + HttpConstants.METHOD_GET,
            ServletResolverConstants.SLING_SERVLET_SELECTORS + IngredionConstants.EQUAL + IngredionConstants.DOWNLOAD_SELECTOR,
            ServletResolverConstants.SLING_SERVLET_EXTENSIONS + IngredionConstants.EQUAL + IngredionConstants.ZIP_EXTENSION,
            Constants.SERVICE_DESCRIPTION + IngredionConstants.EQUAL + "Ingredient SDS Documents Download"
        }
)

public class SDSDocumentsDownloadServlet extends SlingSafeMethodsServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger log = LoggerFactory.getLogger(SDSDocumentsDownloadServlet.class);

    public static final String PATH = "/bin/ingredion-com/sdsAssets";
    @Reference
    private transient ProductManager productPageManager;
    @Reference
    private transient QueryBuilder queryBuilder;

    @Reference
    private transient IngredionAssetManager assetManager;

    @Override
    protected void doGet(final SlingHttpServletRequest req,
                         final SlingHttpServletResponse resp) throws ServletException, IOException {
        try {
            String[] selectors = req.getRequestPathInfo().getSelectors();
            Region region = null;
            if (selectors.length == 2 && "download".equals(selectors[1])) {
                String regionName = selectors[0];
                region = new Region(regionName,regionName,regionName);
            }
            String productId = req.getParameter("productId");
            List<String> assetIds =  new ArrayList<>();
            if (!productId.isEmpty() && Objects.nonNull(region)) {
                ProductSummary product = productPageManager.getProduct(Objects.requireNonNull(region.getName()), productId, queryBuilder, req );

                List<Asset> sdsDocumentAssets = getSdsDocumentAssets(product.getProductNumber(), assetIds);
                String fileName = getFileName(product);
                //ZIP up the AEM DAM Assets
                byte[] zip = getOutputStream(sdsDocumentAssets);
                ServletOutputStream sos = resp.getOutputStream();
                resp.setContentType(JcrPackage.MIME_TYPE);
                resp.setHeader("Content-Disposition", "attachment;filename=" + fileName + ".zip");
                // Write bytes to tmp file.
                sos.write(zip);
                sos.flush();
            }
        } catch (IOException e) {
            log.error("exception {}", e.getMessage());
        }
    }

    private List<Asset> getSdsDocumentAssets(String productNumber, List<String> assetIds) {
        List<Asset> sdsDocumentAssets = new ArrayList<>();
        if (!StringUtils.isEmpty(productNumber)) {
            sdsDocumentAssets = new ArrayList<>(assetManager.getSdsAssetList(productNumber, assetIds));
        }
        return sdsDocumentAssets;
    }

    public byte[] getOutputStream(List<Asset> technicalDocumentsList) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ZipOutputStream zos = new ZipOutputStream(baos);
        byte[] bytes = new byte[2048];
        try {
            if (technicalDocumentsList != null) {
                for (Asset techDocsAsset : technicalDocumentsList) {
                    InputStream is1 = techDocsAsset.getOriginal().getStream();
                    BufferedInputStream bis = new BufferedInputStream(is1);
                    ZipEntry entry = new ZipEntry(techDocsAsset.getName());
                    zos.putNextEntry(entry);
                    int bytesRead;
                    while ((bytesRead = bis.read(bytes)) != -1) {
                        zos.write(bytes, 0, bytesRead);
                    }
                    bis.close();
                    is1.close();
                }
            }

            zos.closeEntry();
            zos.flush();
            baos.flush();
            zos.close();
            baos.close();
        } catch (IOException e) {
            log.error("exception" + e.getMessage());
        }
        return baos.toByteArray();
    }

    private String getFileName(ProductSummary product) {
        return product.getName();
    }
}
