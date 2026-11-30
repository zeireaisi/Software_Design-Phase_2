package org.example.service.api;
import org.example.model.Product;
/** Product operations required by other application services. */
public interface ProductCatalog { Product findById(String id); }
