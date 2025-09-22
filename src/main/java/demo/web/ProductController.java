package demo.web;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import demo.config.UnifiedEvent;
import demo.model.Product;
import demo.service.ProductService;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/products")
public class ProductController {
	private final ProductService service;
	public ProductController(ProductService service) {
		this.service = service;
	}
	@GetMapping
	public Flux<Product> all(){
		return service.findAll();
	}
	@GetMapping("/{id}")
	public Mono<ResponseEntity<Product>> byId(@PathVariable String id){
		return service.findById(id)
				.map(ResponseEntity::ok)
				.defaultIfEmpty(ResponseEntity.notFound().build());
	} 
	@PostMapping
	public Mono<ResponseEntity<Product>> create(@RequestBody Product product){
		return service.create(product)
				.map(saved -> ResponseEntity.created(URI.create("/api/products/" + saved.getId())).body(saved));
	}
	@PutMapping("/{id}")
	public Mono<ResponseEntity<Product>> update(@PathVariable String id, @RequestBody Product product){
		return service.update(id, product)
				.map(ResponseEntity :: ok)
				.defaultIfEmpty(ResponseEntity.notFound().build());
	}
	@DeleteMapping("/{id}")
	public Mono<ResponseEntity<Void>> delete(@PathVariable String id){
		return service.delete(id)
				.then(Mono.just(ResponseEntity.noContent().<Void>build()))
				.defaultIfEmpty(ResponseEntity.notFound().build());
	}
	@GetMapping("/search")
	public Flux<Product> search(
			@RequestParam(required = false) String Keyword,
			@RequestParam(required = false) BigDecimal minPrice,
			@RequestParam(required = false) BigDecimal maxPrice,
			@RequestParam(required = false) Integer minStock,
			@RequestParam(required = false) Integer maxStock){
		return service.search(Keyword, minPrice, maxPrice, minStock, maxStock);
	}
	@GetMapping(value = "/events", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
	public Flux<ServerSentEvent<UnifiedEvent>> events() {
	    return service.events()
	        .map(ev -> ServerSentEvent.<UnifiedEvent>builder()
	            .event(ev.getType())
	            .data(ev)
	            .build());
	}

	@GetMapping("/{id}/supplier")
	public Mono<ResponseEntity<SupplierDto>> supplier(@PathVariable String id) {
		return service.fetchSupplierForProduct(id)
		.map(ResponseEntity::ok)
		.defaultIfEmpty(ResponseEntity.notFound().build());
		}
	
	@GetMapping("/{id}/posts")
	public Mono<ResponseEntity<PostDto>> postsOfSupplier(@PathVariable String id){
		return service.fetchPostOfSupplier(id)
				.map(ResponseEntity::ok)
				.defaultIfEmpty(ResponseEntity.notFound().build());
	}
	
	@GetMapping("/{id}/details")
	public Mono<ProductDetailsDto> getDetails(@PathVariable String id){
		return service.getProductDetails(id);
	}
	
	@GetMapping(value = "/reports/stock", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
	public Flux<List<Product>> reports(){
		return service.streamStockReport();
	}
	
	@PostMapping("/bulk")
	public Flux<Product> bulkInsert(@RequestBody Flux<Product> products) {
	    return service.bulkInsert(products);
	}
}
