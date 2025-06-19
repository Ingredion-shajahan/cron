package com.ingredion.core.servlets;

import com.day.cq.i18n.I18n;
import com.day.cq.wcm.api.Page;
import com.day.cq.wcm.api.PageManager;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.ingredion.core.bean.SdsDocumentView;
import com.ingredion.core.bean.TechnicalDocumentsView;
import com.ingredion.core.helpers.IngredientAssets;
import com.ingredion.core.services.region.RegionPageService;
import com.ingredion.core.util.IngredionConstants;
import com.ingredion.core.services.asset.IngredionAssetManager;
import com.ingredion.core.services.product.ProductPageManager;
import com.ingredion.core.services.sds.services.SdsLocaleService;
import com.ingredion.core.services.taxonomy.models.Product;
import com.ingredion.core.services.taxonomy.models.ProductPage;
import com.ingredion.core.services.taxonomy.models.Region;
import org.apache.commons.lang3.StringUtils;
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
import java.io.IOException;
import java.util.*;

@Component(service = Servlet.class,
        property = {Constants.SERVICE_DESCRIPTION + "=Ingredient View Documents",
                "sling.servlet.methods=" + HttpConstants.METHOD_GET,
                "sling.servlet.selectors=" + "view",
                "sling.servlet.resourceTypes=" + IngredionConstants.RESOURCE_TYPE_INGREDIENT_FINDER,
                "sling.servlet.resourceTypes=" + IngredionConstants.RESOURCE_TYPE_PRODUCT_DETAIL_PAGE,
                "sling.servlet.resourceTypes=" + IngredionConstants.RESOURCE_TYPE_SEARCH_RESULTS,
                "sling.servlet.extensions=" + "json"}

)
public class IngredientsDocumentsViewServlet extends SlingSafeMethodsServlet {

    private static final long serialVersionUID = 1L;
    protected final Logger log = LoggerFactory.getLogger(this.getClass());
    @Reference
    RegionPageService regionPageService;

    @Reference
    ProductPageManager productPageManager;

    @Reference
    IngredionAssetManager assetManager;

    @Reference
    SdsLocaleService sdsLocaleService;

    Product product;

    IngredientAssets ingredientAssets = new IngredientAssets();

    @Override
    protected void doGet(final SlingHttpServletRequest req,
                         final SlingHttpServletResponse resp) {
        try {
            final Resource resource = req.getResource();
            Region region = regionPageService.getRegion(req);
            PageManager pageManager = resource.getResourceResolver().adaptTo(PageManager.class);
            Page currentPage = pageManager.getContainingPage(resource);
            String productId = req.getParameter("productId");
            Locale pageLang = currentPage.getLanguage(false);
            ResourceBundle resourceBundle = req.getResourceBundle(pageLang);
            I18n i18n = new I18n(resourceBundle);
            List<TechnicalDocumentsView> technicalDocumentAssetsViewList = new ArrayList<>();
            List<SdsDocumentView> sdsAssetsViewList = new ArrayList<>();
            if (!StringUtils.isEmpty(productId)) {
                int productIdInInt = Integer.parseInt(productId);
                List<ProductPage> productPageList = productPageManager.getProductPages(region);
                product = productPageList.stream()
                        .filter(product -> product.getProduct().getId().equals(productIdInInt))
                        .findAny()
                        .orElse(null).getProduct();
                IngredientAssets ingredientAssets = new IngredientAssets();
                technicalDocumentAssetsViewList = ingredientAssets.getTechnicalDocumentAssetsViewList(assetManager, region, product);
                sdsAssetsViewList = ingredientAssets.getSdsAssetsViewList(assetManager, product, sdsLocaleService);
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
            JsonElement jsonElement = gson.toJsonTree(getDocumentsDictionary(i18n));
            documentsListJsonObject.add("dictionary", jsonElement);
            resp.getWriter().write(documentsListJsonObject.toString());
        } catch (IOException e) {
            log.error("IOEException in DocumentsViewServlet");
        }
    }

    private Map<String, String> getDocumentsDictionary(I18n i18n) {
        Map<String, String> dictionary = new HashMap<>();
        dictionary.put("technicalDocuments", i18n.get("Technical Documents"));
        dictionary.put("selectAll", i18n.get("Select All"));
        dictionary.put("documentType", i18n.get("Document Type"));
        dictionary.put("format", i18n.get("format"));
        dictionary.put("size", i18n.get("size"));
        dictionary.put("sdsDocuments", i18n.get("Sds Documents"));
        dictionary.put("region", i18n.get("Region"));
        dictionary.put("language", i18n.get("Language"));
        dictionary.put("viewMore", i18n.get("View More"));
        dictionary.put("view", i18n.get("View"));
        dictionary.put("downloadDocuments", i18n.get("Download Documents"));
        return dictionary;
    }

}
