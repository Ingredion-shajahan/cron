
import com.ingredion.core.services.taxonomy.models.Product
import com.ingredion.core.services.taxonomy.models.ProductPage
import com.ingredion.core.services.taxonomy.models.Region


interface ProductPageManager {

    ProductPage getProductPage(Region region, Integer id)

    ProductPage getProductPage(Region region, Product product)

    List<ProductPage> getProductPages(Region region)

    ProductPage createProductPage(Region region, Product product)

    void updateProductPageProperties(ProductPage productPage, Product product)

    void deleteProductPage(Region region, Product product)

    /**
     * Persist all changes.
     */
    void commit()

    /**
     * Revert all pending changes.
     */
    void revert()
}