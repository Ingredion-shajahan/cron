package com.ingredion.core.helpers;

import com.google.common.net.MediaType;
import com.ingredion.core.bean.SdsDocumentView;
import com.ingredion.core.bean.TechnicalDocumentsView;
import com.ingredion.core.services.asset.IngredionAssetManager;
import com.ingredion.core.services.sds.models.SdsLocale;
import com.ingredion.core.services.sds.services.SdsLocaleService;
import com.ingredion.core.services.taxonomy.models.Product;
import com.ingredion.core.services.taxonomy.models.Region;
import com.ingredion.core.services.taxonomy.models.SdsAsset;
import com.ingredion.core.services.taxonomy.models.TechnicalDocumentAsset;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Collections;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class IngredientAssets {

    protected final Logger log = LoggerFactory.getLogger(this.getClass());

    public List<TechnicalDocumentAsset> getTechnicalDocumentAssets(IngredionAssetManager assetManager, Region region, Product product) {
        List<TechnicalDocumentAsset> technicalDocumentAssets = new ArrayList<TechnicalDocumentAsset>();
        if (region != null && product != null) {
            try {
                technicalDocumentAssets = assetManager.getTechnicalDocumentAssets(region, product).stream()
                        .filter(asset -> asset.getTechnicalDocument().getDocumentType() != null && asset.getTechnicalDocument().getDocumentType().isPublick()).collect(Collectors.toList());
            } catch (Exception e) {
                /*
                 * Do nothing. There is a known issue with DefaultIngredionAssetManager
                 * and how it's handling some poorly imported documents.
                 * 
                 * Surrounding this call with a try/catch to handle IllegalStateExceptions
                 * more gracefully
                */ 
                if (log.isWarnEnabled()) {
                    log.warn(e.getLocalizedMessage(), e);
                }
            }
        }
        return technicalDocumentAssets;
    }

    public List<TechnicalDocumentAsset> getSelectedTechnicalDocumentAssets(IngredionAssetManager assetManager, List<String> assetIds, Region region, Product product) {
        List<TechnicalDocumentAsset> selectedTechnicalDocumentAssets = new ArrayList<TechnicalDocumentAsset>();
        List<TechnicalDocumentAsset> technicalDocumentAssets = getTechnicalDocumentAssets(assetManager, region, product);
        if (assetIds != null) {
            if (region != null && product != null) {
                for (String asset : assetIds) {
                    TechnicalDocumentAsset techDocs = technicalDocumentAssets.stream().filter(p -> p.getTechnicalDocument().getId().toString().equals(asset)).findFirst().orElse(null);
                    selectedTechnicalDocumentAssets.add(techDocs);
                }
            }
        }
        return selectedTechnicalDocumentAssets;
    }

    public List<SdsAsset> getSdsDocumentAssets(IngredionAssetManager assetManager, Product product) {
        List<SdsAsset> sdsDocumentAssets = new ArrayList<SdsAsset>();
        if (product != null) {
            try {
                sdsDocumentAssets = assetManager.getSdsAssets(product).stream().collect(Collectors.toList());
            } catch (Exception e) {
                /*
                 * Do nothing. There is a known issue with DefaultIngredionAssetManager
                 * and how it's handling some poorly imported documents.
                 * 
                 * Surrounding this call with a try/catch to handle IllegalStateExceptions
                 * more gracefully
                */ 
                if (log.isWarnEnabled()) {
                    log.warn(e.getLocalizedMessage(), e);
                }
            }
        }
        return sdsDocumentAssets;
    }

    public List<SdsAsset> getSelectedSdsDocumentAssets(IngredionAssetManager assetManager, List<String> assetIds, Product product) {
        List<SdsAsset> sdsSelectedDocumentAssets = new ArrayList<SdsAsset>();
        List<SdsAsset> sdsDocumentAssets = getSdsDocumentAssets(assetManager, product);
        if (assetIds != null) {
            if (product != null) {
                for (String asset : assetIds) {
                    SdsAsset sdsAsset = sdsDocumentAssets.stream().filter(p -> p.getId().toString().equals(asset)).findFirst().orElse(null);
                    sdsSelectedDocumentAssets.add(sdsAsset);
                }
            }
        }
        return sdsSelectedDocumentAssets;
    }


   /* public byte[] getOutputStream(List<TechnicalDocumentAsset> technicalDocumentsList,List<SdsAsset> sdsDocumentsList ) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ZipOutputStream zos = new ZipOutputStream(baos);
        byte bytes[] = new byte[2048];
        try {
            for (TechnicalDocumentAsset techDocsAsset : technicalDocumentsList) {
                InputStream is1 = (InputStream) techDocsAsset.getOriginal().getStream();
                BufferedInputStream bis = new BufferedInputStream(is1);
                ZipEntry entry = new ZipEntry(techDocsAsset.getName());
                zos.putNextEntry(entry);
                techDocsAsset.getOriginal().getStream();
                int bytesRead;
                while ((bytesRead = bis.read(bytes)) != -1) {
                    zos.write(bytes, 0, bytesRead);
                }
                zos.closeEntry();
                bis.close();
                is1.close();
            }
            zos.flush();
            baos.flush();
            zos.close();
            baos.close();
        } catch (IOException e) {
            log.error("exception" + e.getMessage());
        }
        return baos.toByteArray();
    }*/

    public byte[] getOutputStream(List<TechnicalDocumentAsset> technicalDocumentsList, List<SdsAsset> sdsDocumentsList) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ZipOutputStream zos = new ZipOutputStream(baos);
        byte[] bytes = new byte[2048];
        try {
            if (technicalDocumentsList != null) {
                for (TechnicalDocumentAsset techDocsAsset : technicalDocumentsList) {
                    InputStream is1 = techDocsAsset.getAsset().getOriginal().getStream();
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
            }
            if (sdsDocumentsList != null) {
                for (SdsAsset sdsAsset : sdsDocumentsList) {
                    InputStream is1 = sdsAsset.getAsset().getOriginal().getStream();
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

    public String getFileName(Product product) {
        return product.getTitle();
    }

    public List<TechnicalDocumentsView> getTechnicalDocumentAssetsViewList(IngredionAssetManager assetManager, Region region, Product product) {
        List<TechnicalDocumentsView> technicalDocumentAssetsViewList = new ArrayList<>();
        if (region != null && product != null) {
            try {
                List<TechnicalDocumentAsset> technicalDocumentAssets = assetManager.getTechnicalDocumentAssets(region, product).stream()
                        .filter(asset -> asset.getTechnicalDocument().getDocumentType() != null && asset.getTechnicalDocument().getDocumentType().isPublick()).collect(Collectors.toList());
                for (TechnicalDocumentAsset asset : technicalDocumentAssets) {
                    TechnicalDocumentsView technicalDocumentsView = new TechnicalDocumentsView();
                    technicalDocumentsView.setDocumentType(asset.getTechnicalDocument().getDocumentType().getDisplayName());
                    String assetFormat = !StringUtils.isEmpty(asset.getMimeType()) ? MediaType.parse(asset.getMimeType()).subtype().toUpperCase() : "";
                    technicalDocumentsView.setFormat(assetFormat);
                    technicalDocumentsView.setSize(FileUtils.byteCountToDisplaySize(asset.getAsset().getOriginal().getSize()));
                    technicalDocumentsView.setPath(asset.getPath());
                    technicalDocumentsView.setId(asset.getMetadataValue("ingredion:id"));
                    technicalDocumentAssetsViewList.add(technicalDocumentsView);
                    Collections.sort(technicalDocumentAssetsViewList, new TechnicalDocumentsViewComparator());
                }
            } catch (Exception e) {
                /*
                 * Do nothing. There is a known issue with DefaultIngredionAssetManager
                 * and how it's handling some poorly imported documents.
                 * 
                 * Surrounding this call with a try/catch to handle IllegalStateExceptions
                 * more gracefully
                */ 
                if (log.isWarnEnabled()) {
                    log.warn(e.getLocalizedMessage(), e);
                }
            }
        }
        return technicalDocumentAssetsViewList;
    }

    public List<SdsDocumentView> getSdsAssetsViewList(IngredionAssetManager assetManager, Product product, SdsLocaleService sdsLocaleService) {
        List<SdsDocumentView> sdsAssetsViewList = new ArrayList<>();
        List<SdsLocale> sdsLocaleList = sdsLocaleService.getSdsLocales();
        if (product != null) {
            try {
                List<SdsAsset> sdsAssets = assetManager.getSdsAssets(product);
                for (SdsAsset asset : sdsAssets) {
                    SdsDocumentView sdsDocumentView = new SdsDocumentView();
                    SdsLocale sdsLocale = sdsLocaleList.stream().filter(locale -> locale.getLanguageCode().
                            equalsIgnoreCase(asset.getSds().getLanguageCode())).findAny().orElse(null);
                    sdsDocumentView.setLocale(sdsLocale);
                    sdsDocumentView.setId(asset.getId().toString());
                    sdsDocumentView.setSize(FileUtils.byteCountToDisplaySize(asset.getAsset().getOriginal().getSize()));
                    sdsDocumentView.setPath(asset.getPath());
                    sdsAssetsViewList.add(sdsDocumentView);
                }
            } catch (Exception e) {
                /*
                 * Do nothing. There is a known issue with DefaultIngredionAssetManager
                 * and how it's handling some poorly imported documents.
                 * 
                 * Surrounding this call with a try/catch to handle IllegalStateExceptions
                 * more gracefully
                */ 
                if (log.isWarnEnabled()) {
                    log.warn(e.getLocalizedMessage(), e);
                }
            }
        }
        return sdsAssetsViewList;
    }
}
