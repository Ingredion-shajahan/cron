package com.ingredion.core.services.taxonomy.models;
import com.day.cq.wcm.api.Page;

public class ProductPage {
    private Page page;
    private Product product;

    public ProductPage() {}

    // Constructor matching Groovy's @TupleConstructor
    public ProductPage(Page page, Product product) {
        this.page = page;
        this.product = product;
    }

    public Page getPage() {
        return page;
    }

    public void setPage(Page page) {
        this.page = page;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }


    public boolean isPublick() {
        return product != null && product.isPublick();
    }

    public String getBrand() {
        return product != null ? product.getBrand() : null;
    }

    // Add similar delegations for any Product method you wish to expose...

    // toString()
    @Override
    public String toString() {
        return "ProductPage{" +
                "page=" + page +
                ", product=" + product +
                '}';
    }
}