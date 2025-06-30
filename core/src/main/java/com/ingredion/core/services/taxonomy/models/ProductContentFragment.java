package com.ingredion.core.services.taxonomy.models;

import com.adobe.cq.dam.cfm.ContentFragment;
import org.apache.sling.api.resource.Resource;

public class ProductContentFragment {
        private Product product;
        private ContentFragment cf;

    public Resource getCfResource() {
        return cfResource;
    }

    public void setCfResource(Resource cfResource) {
        this.cfResource = cfResource;
    }

    private Resource cfResource;


        public ProductContentFragment() {}

        public ProductContentFragment(ContentFragment cf, Product product,Resource cfResource) {
            this.cf = cf;
            this.product = product;
            this.cfResource = cfResource;

        }


        public ContentFragment getCf() {
            return cf;
        }

        public void setPage(ContentFragment cf) {
            this.cf = cf;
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


        @Override
        public String toString() {
            return "ProductPage{" +
                    "cf=" + cf +
                    ", product=" + product +
                    '}';
        }
    }

