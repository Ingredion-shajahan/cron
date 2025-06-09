package com.ingredion.core.servlets;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import com.ingredion.core.services.asset.IngredionAssetManager;
import com.ingredion.core.services.sds.services.SdsLocaleService;
import com.ingredion.core.services.taxonomy.models.SdsAsset;
import com.ingredion.core.services.sds.models.SdsLocale;

import javax.servlet.Servlet;
import javax.servlet.ServletException;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Servlet that provides SDS documents data
 */
@Component(
    service = Servlet.class,
    property = {
        "sling.servlet.paths=/bin/importer/sds-documents",
        "sling.servlet.methods=GET"
    }
)

public class ImporterSdsDocumentsServlet extends AbstractJsonResponseServlet {

    @Reference
    private IngredionAssetManager assetManager;

    @Reference
    private SdsLocaleService sdsLocaleService;

    @Override
    protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response) throws IOException {
        List<SdsLocale> sdsLocales = sdsLocaleService.getSdsLocales();

        List<Map<String, String>> data = assetManager.getSdsAssets().stream()
            .sorted((a, b) -> a.getSds().getProductName().compareTo(b.getSds().getProductName()))
            .map(sds -> {
                SdsLocale locale = sdsLocales.stream()
                    .filter(l -> l.getLanguageCode().equals(sds.getSds().getLanguageCode()))
                    .findFirst()
                    .orElse(null);

                Map<String, String> item = new HashMap<>();
                item.put("path", sds.getPath());
                item.put("productName", sds.getSds().getProductName());
                item.put("productNumber", sds.getSds().getProductNumber());
                item.put("region", locale != null ? locale.getRegion() : "");
                item.put("language", locale != null ? locale.getLanguage() : "");
                
                return item;
            })
            .collect(java.util.stream.Collectors.toList());

        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put("data", data);

        try {
            writeJsonResponse(response, responseMap);
        } catch (ServletException e) {
            throw new RuntimeException(e);
        }
    }
}
