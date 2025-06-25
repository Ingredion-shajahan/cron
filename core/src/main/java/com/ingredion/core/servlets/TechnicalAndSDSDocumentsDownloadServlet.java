package com.ingredion.core.servlets;

import com.day.cq.wcm.api.Page;
import com.day.cq.wcm.api.PageManager;
import com.ingredion.core.services.product.ProductManager;
import com.ingredion.core.services.product.ProductPageManager;
import com.ingredion.core.services.region.RegionPageService;
import com.ingredion.core.util.IngredionConstants;
import com.ingredion.core.services.asset.IngredionAssetManager;
import com.ingredion.core.services.taxonomy.models.*;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.servlets.HttpConstants;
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
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Component(
        service = Servlet.class,
        property = {
                Constants.SERVICE_DESCRIPTION + "=Ingredient Technical Documents Download",
                "sling.servlet.methods=" + HttpConstants.METHOD_GET,
                "sling.servlet.paths=/bin/techDoc",
                "sling.servlet.selectors=download",
                "sling.servlet.extensions=zip"
        }
)
public class TechnicalAndSDSDocumentsDownloadServlet extends SlingSafeMethodsServlet {
    private static final long serialVersionUID = 1L;
    protected final Logger log = LoggerFactory.getLogger(this.getClass());

   @Reference
   ProductManager productPageManager;

    @Reference
    IngredionAssetManager assetManager;

    Product product;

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
            final Resource resource = req.getResource();
            PageManager pageManager = resource.getResourceResolver().adaptTo(PageManager.class);
            Page currentPage = pageManager.getContainingPage(resource);
            List<TechnicalDocumentAsset> technicalDocumentAssets = null;
            List<SdsAsset> sdsDocumentAssets = null;
            String productId = req.getParameter("productId");
            if (productId == null) {
                productId = currentPage.getProperties().get(IngredionConstants.PROPERTY_ID).toString();
            }
            if (!productId.isEmpty()) {
                int productIdInInt = Integer.parseInt(productId);
                List<ProductContentFragment> productPageList = productPageManager.getProductPages(region);
                product = productPageList.stream()
                        .filter(product -> product.getProduct().getId().equals(productIdInInt))
                        .findAny()
                        .orElse(null).getProduct();

                technicalDocumentAssets = getTechnicalDocumentAssets(region, product);
                sdsDocumentAssets = getSdsDocumentAssets(product);
                String fileName = getFileName(product);
                //ZIP up the AEM DAM Assets
                byte[] zip = getOutputStream(technicalDocumentAssets, sdsDocumentAssets);
                ServletOutputStream sos = resp.getOutputStream();
                resp.setContentType("application/zip");
                resp.setHeader("Content-Disposition", "attachment;filename=" + fileName + ".zip");
                // Write bytes to tmp file.
                sos.write(zip);
                sos.flush();
            }
        } catch (IOException e) {
            log.error("exception" + e.getMessage());
        }
    }

    private List<TechnicalDocumentAsset> getTechnicalDocumentAssets(Region region, Product product) {
        List<TechnicalDocumentAsset> technicalDocumentAssets = new ArrayList<TechnicalDocumentAsset>();
        if (region != null && product != null) {
            technicalDocumentAssets = assetManager.getTechnicalDocumentAssets(region, product);
        }
        return technicalDocumentAssets;
    }

    private List<SdsAsset> getSdsDocumentAssets(Product product) {
        List<SdsAsset> sdsDocumentAssets = new ArrayList<SdsAsset>();
        if (product != null) {
            sdsDocumentAssets = assetManager.getSdsAssets(product).stream().collect(Collectors.toList());
        }
        return sdsDocumentAssets;
    }

    private byte[] getOutputStream(List<TechnicalDocumentAsset> technicalDocumentsList, List<SdsAsset> sdsDocumentsList) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ZipOutputStream zos = new ZipOutputStream(baos);
        byte bytes[] = new byte[2048];
        try {
            for (TechnicalDocumentAsset techDocsAsset : technicalDocumentsList) {
                InputStream is1 = (InputStream) techDocsAsset.getAsset().getOriginal().getStream();
                BufferedInputStream bis = new BufferedInputStream(is1);
                ZipEntry entry = new ZipEntry(techDocsAsset.getName());
                zos.putNextEntry(entry);
                techDocsAsset.getAsset().getOriginal().getStream();
                int bytesRead;
                while ((bytesRead = bis.read(bytes)) != -1) {
                    zos.write(bytes, 0, bytesRead);
                }
                bis.close();
                is1.close();
            }
            for (SdsAsset sdsAsset : sdsDocumentsList) {
                InputStream is1 = (InputStream) sdsAsset.getAsset().getOriginal().getStream();
                BufferedInputStream bis = new BufferedInputStream(is1);
                ZipEntry entry = new ZipEntry(sdsAsset.getName());
                zos.putNextEntry(entry);
                int bytesRead;
                while ((bytesRead = bis.read(bytes)) != -1) {
                    zos.write(bytes, 0, bytesRead);
                }
                bis.close();
                is1.close();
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

    private String getFileName(Product product) {
        return product.getTitle();

    }
}
