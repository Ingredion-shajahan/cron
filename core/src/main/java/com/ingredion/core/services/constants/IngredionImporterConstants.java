package com.ingredion.core.services.constants;

import com.ingredion.core.services.product.impl.ProductManagerImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class IngredionImporterConstants  {

    public static final String PRODUCT_NAME = "productName";
    public static final String DESCRIPTION_OVERRIDE = "descriptionOverride";
    public static final String DESCRIPTION = "description";
    public static final String PRODUCT_ID = "productId";
    public static final String PRODUCT_TYPE = "productType";
    public static final String HEADING = "heading";
    public static final String SOLVESFOR = "solvesfor";
    public static final String RESOURCE_LINKS = "resourceLinks";
    public static final String ID = "id";
    public static final String PROPERTY = "property";
    public static final String APPLICATION_IDS = "applicationIds";
    public static final String SUB_APPLICATION_IDS = "subApplicationIds";
    public static final String PRODUCT_FAMILY = "productFamily";
    
    private IngredionImporterConstants() {

    }

    public static final String LOCALES_PATH = "/var/ingredion/locales";
    public static final String DEFAULT_REGION_NAME = "na";
    public static final String DEFAULT_REGION_TITLE = "North America";
    public static final String NON_VALID_CHARS = "[/:*\\[\\]|]";
    public static final String NON_VALID_CHARS_BPA_REPORT = "[/:*\\[\\]|#%{}?&]";
    public static final String DATE_FORMAT = "yyyy-MM-dd'T'HH:mm:ss'Z'";
    public static final String PATH_DAM = "/content/dam/ingredion";
    public static final String PATH_SDS = PATH_DAM + "/sds-documents";
    public static final String PATH_TECHNICAL_DOCUMENTS = PATH_DAM + "/technical-documents";
    public static final String PATH_IMPORTER = "/var/ingredion-com/importer";
    public static final String PATH_TAXONOMY = "/var/ingredion/taxonomy";
    public static final String PATH_METADATA = "jcr:content/metadata";
    public static final String NAMESPACE_PREFIX = "ingredion";
    public static final String NAMESPACE_URI = "http://www.ingredion.com/aem/ns/1.0";
    public static final String PROPERTY_ID = "ingredion:id";
    public static final String PROPERTY_DISPLAY_NAME = "ingredion:displayName";
    public static final String PROPERTY_PUBLIC = "ingredion:public";
    public static final String PROPERTY_EXTRANET = "ingredion:extranet";
    public static final String PROPERTY_APPLICATION_IDS = "ingredion:applicationIds";
    public static final String PROPERTY_SUBAPPLICATION_IDS = "ingredion:subApplicationIds";
    public static final String PROPERTY_ATTRIBUTE_IDS = "ingredion:attributeIds";
    public static final String PROPERTY_BRAND = "ingredion:brand";
    public static final String PROPERTY_EXTERNAL_URL = "ingredion:externalUrl";
    public static final String PROPERTY_DESCRIPTION = "ingredion:description";
    public static final String PROPERTY_DOC_CATEGORY = "ingredion:documentCategory";
    public static final String PROPERTY_PRODUCTFAMILY = "ingredion:productFamily";
    public static final String PROPERTY_PRODUCTTYPE = "ingredion:productType";
    public static final String PROPERTY_COUNTRY = "ingredion:country";
    public static final String PROPERTY_GROWTHPLATFORM = "ingredion:growthPlatform";
    public static final String PROPERTY_LANGUAGE_CODE = "ingredion:languageCode";
    public static final String PROPERTY_PRODUCT_NAME = "ingredion:productName";
    public static final String PROPERTY_PRODUCT_NUMBER = "ingredion:productNumber";
    public static final String PROPERTY_DOCUMENT_TYPE_ID = "ingredion:documentTypeId";
    public static final String PROPERTY_PRODUCT_IDS = "ingredion:productIds";
    public static final String PROPERTY_LAST_MODIFIED = "ingredion:lastModified";
    public static final String PROPERTY_RESULTS = "ingredion:results";
    public static final String PROPERTY_EXCEPTION_STACK_TRACE = "ingredion:exceptionStackTrace";
    public static final String PROPERTY_DURATION = "ingredion:duration";
    public static final String PATH_AUDIT_RECORD = "/record";

    public static final String APPLICATIONS_CFM_PATH = "/conf/ingredion/pdp/settings/dam/cfm/models/applications";
    public static final String SUB_APPLICATIONS_CFM_PATH = "/conf/ingredion/pdp/settings/dam/cfm/models/subapplications";
    public static final String ATTRIBUTES_CFM_PATH = "/conf/ingredion/pdp/settings/dam/cfm/models/attributes";
    public static final String DOCTYPE_CFM_PATH = "/conf/ingredion/pdp/settings/dam/cfm/models/document-types";
    public static final String PRODUCTS_CFM_PATH = "/conf/ingredion/pdp/settings/dam/cfm/models/products";
    public static final  String CF_PARENT_FOLDER = "/content/dam/content-fragments/";
    public static final String CONTENT_FRAGMENTS_APPLICATIONS = "/content/dam/content-fragments/applications/";
    public static final String CONTENT_FRAGMENTS_ATTRIBUTES = "/content/dam/content-fragments/attributes/";
    public static final String CONTENT_FRAGMENTS_SUB_APPLICATIONS = "/content/dam/content-fragments/sub-applications/";
    public static final String CONTENT_FRAGMENTS_DOCUMENT_TYPE = "/content/dam/content-fragments/document-type/";
    public static final String CONTENT_FRAGMENTS_PRODUCTS = "/content/dam/content-fragments/products/";

}
