package com.ingredion.core.servlets;

import com.ingredion.core.services.asset.IngredionAssetManager;
import com.ingredion.core.services.sds.models.SdsLocale;
import com.ingredion.core.services.sds.services.SdsLocaleService;
import com.ingredion.core.util.IngredionConstants;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.HttpConstants;
import org.apache.sling.api.servlets.ServletResolverConstants;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.Servlet;
import javax.servlet.ServletException;
import java.io.IOException;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Component(
    service = Servlet.class,
    property = {
            ServletResolverConstants.SLING_SERVLET_PATHS + IngredionConstants.EQUAL + ImporterSdsDocumentsServlet.PATH,
            ServletResolverConstants.SLING_SERVLET_METHODS + IngredionConstants.EQUAL + HttpConstants.METHOD_GET
    }
)
public class ImporterSdsDocumentsServlet extends AbstractJsonResponseServlet {

    private static final Logger LOG = LoggerFactory.getLogger(ImporterSdsDocumentsServlet.class);
    
    private static final long serialVersionUID = 1L;

    public static final String PATH = "/bin/importer/sds-documents";

    @Reference
    private IngredionAssetManager assetManager;

    @Reference
    private SdsLocaleService sdsLocaleService;

    @Override
    protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response) 
            throws ServletException, IOException {
        
        List<SdsLocale> sdsLocales = sdsLocaleService.getSdsLocales();
        LOG.debug("Retrieved {} SDS locales", sdsLocales.size());
        
        // Log all available locales for debugging
        if (LOG.isDebugEnabled()) {
            sdsLocales.forEach(locale -> 
                LOG.debug("Available locale: region={}, language={}, languageCode={}", 
                    locale.getRegion(), locale.getLanguage(), locale.getLanguageCode())
            );
        }
        
        List<Map<String, String>> data = assetManager.getSdsAssets().stream()
            .sorted(Comparator.comparing(sdsAsset -> sdsAsset.getSds().getProductName()))
            .map(sdsAsset -> {
                // Find the locale that matches the language code of the current SDS asset
                String assetLanguageCode = sdsAsset.getSds().getLanguageCode();
                LOG.debug("Looking for locale with language code: {}", assetLanguageCode);
                
                Optional<SdsLocale> localeOpt = sdsLocales.stream()
                    .filter(locale -> {
                        String localeLanguageCode = locale.getLanguageCode();
                        boolean matches = localeLanguageCode != null && assetLanguageCode != null && 
                                         localeLanguageCode.equalsIgnoreCase(assetLanguageCode);
                        if (matches) {
                            LOG.debug("Found matching locale: {} - {}", locale.getRegion(), locale.getLanguage());
                        }
                        return matches;
                    })
                    .findFirst();
                
                if (!localeOpt.isPresent()) {
                    LOG.debug("No matching locale found for language code: {}", assetLanguageCode);
                }
                
                Map<String, String> assetData = new HashMap<>();
                assetData.put("path", sdsAsset.getPath());
                assetData.put("productName", sdsAsset.getSds().getProductName());
                assetData.put("productNumber", sdsAsset.getSds().getProductNumber());
                assetData.put("region", localeOpt.map(SdsLocale::getRegion).orElse(""));
                assetData.put("language", localeOpt.map(SdsLocale::getLanguage).orElse(""));
                
                return assetData;
            })
            .collect(Collectors.toList());
        
        Map<String, List<Map<String, String>>> responseData = new HashMap<>();
        responseData.put("data", data);
        
        writeJsonResponse(response, responseData);
    }
}
