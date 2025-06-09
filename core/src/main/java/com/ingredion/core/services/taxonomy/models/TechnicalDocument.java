package com.ingredion.core.services.taxonomy.models;
import java.util.Calendar;
import java.util.List;

public class TechnicalDocument extends AbstractListItem {

    private DocumentType documentType;
    private boolean publick;
    private boolean extranet;
    private List<Product> products;
    private String url;
    private String languageCode;
    private String productNumber;

    public TechnicalDocument(
            Integer id,
            String title,
            Calendar modified,
            DocumentType documentType,
            boolean publick,
            boolean extranet,
            List<Product> products,
            String url,
            String languageCode,
            String productNumber
    ) {
        setId(id);
        setTitle(title);
        setModified(modified);
        this.documentType = documentType;
        this.publick = publick;
        this.extranet = extranet;
        this.products = products != null ? List.copyOf(products) : null;
        this.url = url;
        this.languageCode = languageCode;
        this.productNumber = productNumber;
    }

    public TechnicalDocument() {}


    public DocumentType getDocumentType() { return documentType; }
    public void setDocumentType(DocumentType documentType) { this.documentType = documentType; }

    public boolean isPublick() { return publick; }
    public void setPublick(boolean publick) { this.publick = publick; }

    public boolean isExtranet() { return extranet; }
    public void setExtranet(boolean extranet) { this.extranet = extranet; }

    public List<Product> getProducts() { return products != null ? List.copyOf(products) : null; }
    public void setProducts(List<Product> products) { this.products = products != null ? List.copyOf(products) : null; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public String getLanguageCode() { return languageCode; }
    public void setLanguageCode(String languageCode) { this.languageCode = languageCode; }

    public String getProductNumber() { return productNumber; }
    public void setProductNumber(String productNumber) { this.productNumber = productNumber; }


    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(getClass().getSimpleName()).append("{");
        sb.append("title=").append(getTitle());
        sb.append(", id=").append(getId());
        sb.append(", documentType=").append(documentType != null ? documentType.getTitle() : null);
        sb.append(", public=").append(publick);
        sb.append(", extranet=").append(extranet);
        sb.append(", products=").append(productTitles(products));
        sb.append(", url=").append(url);
        sb.append(", languageCode=").append(languageCode);
        sb.append(", productNumber=").append(productNumber);
        sb.append("}");
        return sb.toString();
    }

    private static String productTitles(List<Product> products) {
        if (products == null) return "null";
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < products.size(); i++) {
            Product p = products.get(i);
            sb.append(p != null ? p.getTitle() : "null");
            if (i < products.size() - 1) sb.append(", ");
        }
        sb.append("]");
        return sb.toString();
    }
}
