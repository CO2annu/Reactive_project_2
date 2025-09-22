package demo.service;

import java.math.BigDecimal;
import java.util.List;

import demo.config.UnifiedEvent;
import demo.model.Product;
import demo.web.PostDto;
import demo.web.ProductDetailsDto;
import demo.web.SupplierDto;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ProductService{
	Flux<Product> findAll();
	Mono<Product> findById(String Id);
	Mono<Product> create(Product product);
	Mono<Product> update(String id, Product product);
	Mono<Void> delete(String id);
	Flux<Product> search(String Keyword, BigDecimal minPrice, BigDecimal maxPrice, Integer minStock, Integer maxStock);
	Flux<UnifiedEvent> events();
	Mono<SupplierDto> fetchSupplierForProduct(String productId);
	Mono<PostDto> fetchPostOfSupplier(String productId);
	Mono<ProductDetailsDto> getProductDetails(String id);
	Flux<List<Product>> streamStockReport();
	Flux<Product> bulkInsert(Flux<Product> products);
}
