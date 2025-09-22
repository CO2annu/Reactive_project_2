//package demo.config;
//
//import java.math.BigDecimal;
//
//import org.springframework.boot.ApplicationArguments;
//import org.springframework.boot.ApplicationRunner;
//import org.springframework.stereotype.Component;
//
//import demo.model.Product;
//import demo.repository.ProductRepository;
//import reactor.core.publisher.Flux;
//
//@Component
//public class DatabaseInitializer implements ApplicationRunner{
//	private final ProductRepository repo;
//	public DatabaseInitializer(ProductRepository repo) {
//		this.repo = repo;
//	}
//	
//	@Override
//	public void run(ApplicationArguments args) throws Exception {
//		Flux<Product> init = Flux.just(
//				new Product(null, "Widget A", "Small widget", 100, new BigDecimal("12.99"), 1),
//				new Product(null, "Widget B", "Large widget", 20, new BigDecimal("29.99"), 2),
//				new Product(null, "Gadget", "Useful gadget", 0, new BigDecimal("199.99"), 3)
//		);
//		
//		repo.deleteAll()
//		.thenMany(repo.saveAll(init))
//		.thenMany(repo.findAll())
//		.subscribe();
//		
//	}
//}
