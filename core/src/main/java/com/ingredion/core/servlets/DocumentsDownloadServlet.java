package com.ingredion.core.servlets;

import com.ingredion.core.helpers.IngredientAssets;
import com.ingredion.core.services.product.ProductManager;
import com.ingredion.core.services.asset.IngredionAssetManager;
import com.ingredion.core.services.taxonomy.models.*;
import com.ingredion.core.services.taxonomy.models.Product;
import com.ingredion.core.util.IngredionConstants;
import org.apache.commons.lang3.StringUtils;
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
import javax.servlet.ServletOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component(service = Servlet.class,
        property = {
            Constants.SERVICE_DESCRIPTION + "=Ingredient Documents Download",
            ServletResolverConstants.SLING_SERVLET_METHODS + IngredionConstants.EQUAL + HttpConstants.METHOD_GET,
            ServletResolverConstants.SLING_SERVLET_PATHS + IngredionConstants.EQUAL + DocumentsDownloadServlet.PATH,
            ServletResolverConstants.SLING_SERVLET_SELECTORS + IngredionConstants.EQUAL + IngredionConstants.DOWNLOAD_SELECTOR,
            ServletResolverConstants.SLING_SERVLET_EXTENSIONS + IngredionConstants.EQUAL + IngredionConstants.ZIP_EXTENSION
        }

)
public class DocumentsDownloadServlet extends SlingSafeMethodsServlet {
    private static final long serialVersionUID = 1L;
    protected final Logger log = LoggerFactory.getLogger(this.getClass());

    public static final String PATH = "/bin/ingredion-com/documents-download";

    @Reference
    ProductManager productPageManager;

    @Reference
    IngredionAssetManager assetManager;

    Product product;

    IngredientAssets ingredientAssets = new IngredientAssets();

    @Override
    protected void doGet(final SlingHttpServletRequest req,
                         final SlingHttpServletResponse resp){
        try {
            String[] selectors = req.getRequestPathInfo().getSelectors();
            Region region = null;
            if (selectors.length == 2 && "download".equals(selectors[1])) {
                String regionName = selectors[0];
                region = new Region(regionName,regionName,regionName);
            }
            byte[] zip=null;
            String fileName="";
            String productId = req.getParameter("productId");
            String assetsId = req.getParameter("assetId");
            String documentType=req.getParameter("documentType");
            List<String> assetsList = new ArrayList<String>();

            if (!StringUtils.isEmpty(assetsId)) {
                String[] temp = assetsId.split(",");
                for (String s : temp) {
                    assetsList.add(s);
                }
            }
            if (!StringUtils.isEmpty(productId)){
                int productIdInInt = Integer.parseInt(productId);
                List<ProductContentFragment> productPageList = productPageManager.getProductPages(region);
                product = productPageList.stream()
                        .filter(product -> product.getProduct().getId().equals(productIdInInt))
                        .findAny()
                        .orElse(null).getProduct();
                fileName = ingredientAssets.getFileName(product);
            }
            if (product!=null && assetsList.size() == 0 && documentType.equalsIgnoreCase("all")) {
                //download combined list of technical and SDS document
                List<TechnicalDocumentAsset> technicalDocumentAssets = new ArrayList<>();
                List<SdsAsset> sdsDocumentAssets = new ArrayList<>();
                technicalDocumentAssets = ingredientAssets.getTechnicalDocumentAssets(assetManager,region, product);
                sdsDocumentAssets = ingredientAssets.getSdsDocumentAssets(assetManager, product);
                zip = ingredientAssets.getOutputStream(technicalDocumentAssets,sdsDocumentAssets);
            } else if(product!=null && assetsList.size()>0 && documentType.equalsIgnoreCase("technical")) {
                // download technical documents
                List<TechnicalDocumentAsset> technicalDocumentAssets = new ArrayList<>();
                technicalDocumentAssets = ingredientAssets.getSelectedTechnicalDocumentAssets(assetManager,assetsList,region, product);
                zip = ingredientAssets.getOutputStream(technicalDocumentAssets,null);
            }
            else if(product!=null && assetsList.size()>0 && documentType.equalsIgnoreCase("sds")) {
                //download SDS documents
                List<SdsAsset> sdsDocumentAssets = new ArrayList<>();
                sdsDocumentAssets = ingredientAssets.getSelectedSdsDocumentAssets(assetManager,assetsList, product);
                zip = ingredientAssets.getOutputStream(null,sdsDocumentAssets);
            }
            //ZIP up the AEM DAM Assets
            ServletOutputStream sos = resp.getOutputStream();
            resp.setContentType("application/zip");
            resp.setHeader("Content-Disposition", "attachment;filename=" + fileName + ".zip");
            // Write bytes to tmp file.
            if(zip!=null){
                sos.write(zip);
            }
            sos.flush();
        } catch (IOException e) {
            log.error("exception" + e.getMessage());
        }
    }

}
