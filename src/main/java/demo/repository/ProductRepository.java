package demo.repository;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

import demo.model.Product;
import reactor.core.publisher.Flux;

public interface ProductRepository  extends ReactiveMongoRepository<Product, String>{

	Flux<Product> findByNameContainingIgnoreCase(String name);
	Flux<Product> findByStockLessThan(int threshold);
	//Flux<Product> findByStockGreater(int threshold);
}
