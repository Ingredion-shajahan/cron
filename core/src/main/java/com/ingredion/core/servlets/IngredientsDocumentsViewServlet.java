package com.ingredion.core.servlets;

import com.day.cq.search.QueryBuilder;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.ingredion.core.bean.SdsDocumentView;
import com.ingredion.core.bean.TechnicalDocumentsView;
import com.ingredion.core.helpers.IngredientAssets;
import com.ingredion.core.services.asset.IngredionAssetManager;
import com.ingredion.core.services.product.ProductManager;
import com.ingredion.core.services.sds.services.SdsLocaleService;
import com.ingredion.core.services.taxonomy.models.Product;
import com.ingredion.core.services.taxonomy.models.ProductContentFragment;
import com.ingredion.core.services.taxonomy.models.Region;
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
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component(
        service = Servlet.class,
        property = {
                Constants.SERVICE_DESCRIPTION + "=Ingredient View Documents",
                ServletResolverConstants.SLING_SERVLET_METHODS + IngredionConstants.EQUAL + HttpConstants.METHOD_GET,
                ServletResolverConstants.SLING_SERVLET_SELECTORS + IngredionConstants.EQUAL  + IngredionConstants.VIEW_SELECTOR,
                ServletResolverConstants.SLING_SERVLET_PATHS + IngredionConstants.EQUAL + IngredientsDocumentsViewServlet.PATH,
                ServletResolverConstants.SLING_SERVLET_EXTENSIONS + IngredionConstants.EQUAL + IngredionConstants.JSON_EXTENSION
        }
)
public class IngredientsDocumentsViewServlet extends SlingSafeMethodsServlet {

    private static final long serialVersionUID = 1L;
    protected final Logger log = LoggerFactory.getLogger(this.getClass());
    public static final String PATH = "/bin/ingredion-com/documents";
    @Reference
    ProductManager productPageManager;

    @Reference
    IngredionAssetManager assetManager;

    @Reference
    SdsLocaleService sdsLocaleService;
    @Reference
    QueryBuilder queryBuilder;

    Product product;

    @Override
    protected void doGet(final SlingHttpServletRequest req,
                         final SlingHttpServletResponse resp) {
        try {
            String[] selectors = req.getRequestPathInfo().getSelectors();
            Region region = null;
            if (selectors.length == 2 && "view".equals(selectors[1])) {
                String regionName = selectors[0];
                region = new Region(regionName,regionName,regionName);
            }
            String productId = req.getParameter("productId");
            List<TechnicalDocumentsView> technicalDocumentAssetsViewList = new ArrayList<>();
            List<SdsDocumentView> sdsAssetsViewList = new ArrayList<>();
            if (!StringUtils.isEmpty(productId)) {
                int productIdInInt = Integer.parseInt(productId);
                List<ProductContentFragment> productPageList = productPageManager.getProductPages(region);
                product = productPageList.stream()
                        .filter(product -> product.getProduct().getId().equals(productIdInInt))
                        .findAny()
                        .orElse(null).getProduct();
                IngredientAssets ingredientAssets = new IngredientAssets();
                technicalDocumentAssetsViewList = ingredientAssets.getTechnicalDocumentAssetsViewList(assetManager, region, Integer.parseInt(productId));
                sdsAssetsViewList = ingredientAssets.getSdsAssetsViewList(assetManager, product.getProductNumber(), sdsLocaleService);
            }
            JsonObject documentsListJsonObject = new JsonObject();
            resp.setContentType("application/json");
            resp.setCharacterEncoding("UTF-8");
            GsonBuilder builder = new GsonBuilder();
            Gson gson = builder.create();
            if (technicalDocumentAssetsViewList.size() > 0) {
                documentsListJsonObject.add("technicalDocuments", gson.toJsonTree(technicalDocumentAssetsViewList));
            }
            if (sdsAssetsViewList.size() > 0) {
                documentsListJsonObject.add("sdsDocuments", gson.toJsonTree(sdsAssetsViewList));
            }
            resp.getWriter().write(documentsListJsonObject.toString());
        } catch (IOException e) {
            log.error("IOEException in DocumentsViewServlet");
        }
    }

}
