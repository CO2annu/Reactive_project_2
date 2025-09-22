package demo.service;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.fasterxml.jackson.databind.JsonNode;

import demo.config.UnifiedEvent;
import demo.model.DetailsEvent;
import demo.model.PostEvent;
import demo.model.Product;
import demo.model.ProductEvent;
import demo.model.SupplierEvent;
import demo.repository.ProductRepository;
import demo.web.PostDto;
import demo.web.ProductDetailsDto;
import demo.web.SupplierDto;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;


@Service
public class ProductServiceImpl implements ProductService{
	private final ProductRepository ProductRepo;
	private final WebClient webclient;
	private final WebClient currencyClient;
	private final WebClient shippingClient;
	private final Sinks.Many<ProductEvent> sink;
	private final Sinks.Many<PostEvent> sinkpost;
	private final Sinks.Many<SupplierEvent> supplierSink;
	private final Sinks.Many<DetailsEvent> detailsSink;
	private final ReactiveMongoTemplate template;

	public ProductServiceImpl(ProductRepository productRepo, @Qualifier("webClient") WebClient webclient, ReactiveMongoTemplate template,@Qualifier("currencyClient") WebClient currencyClient, @Qualifier("shippingClient")WebClient shippingClient) {
		this.ProductRepo = productRepo;
		this.webclient = webclient;
		this.sink = Sinks.many().multicast().onBackpressureBuffer();
		this.sinkpost = Sinks.many().multicast().onBackpressureBuffer();
		this.supplierSink = Sinks.many().multicast().onBackpressureBuffer();
		this.template = template;
		this.currencyClient = currencyClient;
		this.shippingClient = shippingClient;
		this.detailsSink = Sinks.many().multicast().onBackpressureBuffer();
	}

	public Flux<Product> findAll() {
		return ProductRepo.findAll();
	}

	public Mono<Product> findById(String Id) {
		return ProductRepo.findById(Id);
	}

	public Mono<Product> create(Product product) {
		return ProductRepo.save(product).doOnNext(saved -> sink.tryEmitNext(new ProductEvent("CREATED", saved)));
	}

	public Mono<Product> update(String id, Product product) {
		return ProductRepo.findById(id).flatMap(existing -> {
			existing.setName(product.getName());
			existing.setDescription(product.getDescription());
			existing.setPrice(product.getPrice());
			existing.setStock(product.getStock());
			existing.setSupplierId(product.getSupplierId());
			return ProductRepo.save(existing);
		})
				.doOnNext(saved -> sink.tryEmitNext(new ProductEvent("UPDATED", saved)));
	}

	public Mono<Void> delete(String id) {
		return ProductRepo.findById(id)
		.flatMap(product -> ProductRepo.delete(product)
				.doOnSuccess(v -> sink.tryEmitNext(new ProductEvent("DELETED", product)))
				);
	}

	public Flux<Product> search(String Keyword, BigDecimal minPrice, BigDecimal maxPrice, Integer minStock, Integer maxStock) {
		Criteria criteria = new Criteria();
		 List<Criteria> filters = new ArrayList<>();
		    if (Keyword != null) {
		        filters.add(new Criteria().orOperator(
		                Criteria.where("name").regex(Keyword, "i"),
		                Criteria.where("description").regex(Keyword, "i")
		        ));
		    }
		    if (minPrice != null) filters.add(Criteria.where("price").gte(minPrice));
		    if (maxPrice != null) filters.add(Criteria.where("price").lte(maxPrice));
		    if (minStock != null) filters.add(Criteria.where("stock").gte(minStock));
		    if (maxStock != null) filters.add(Criteria.where("stock").lte(maxStock));

		    if (!filters.isEmpty()) {
		        criteria = new Criteria().andOperator(filters.toArray(new Criteria[0]));
		    }

		    Query query = new Query(criteria);
		    return template.find(query, Product.class);
	}

	public Flux<UnifiedEvent> events() {
			Flux<UnifiedEvent> productEvents = sink.asFlux()
		        .map(ev -> new UnifiedEvent("product." + ev.getType().toLowerCase(), ev));

		    Flux<UnifiedEvent> supplierEvents = supplierSink.asFlux()
		        .map(ev -> new UnifiedEvent("supplier." + ev.getType().toLowerCase(), ev));

		    Flux<UnifiedEvent> postEvents = sinkpost.asFlux()
		        .map(ev -> new UnifiedEvent("post." + ev.getType().toLowerCase(), ev));
		    Flux<UnifiedEvent> detailsEvent = detailsSink.asFlux()
		    		.map(ev -> new UnifiedEvent("details." + ev.getType().toLowerCase(), ev));
		    return Flux.merge(productEvents, supplierEvents, postEvents, detailsEvent);
	}

	public Mono<SupplierDto> fetchSupplierForProduct(String productId) {
		return ProductRepo.findById(productId)
				.flatMap(product -> {
					Integer supplierId = product.getSupplierId();
					if(supplierId == null) return Mono.empty();
					return webclient.get()
							.uri("/users/{id}", supplierId)
							.retrieve()
							.bodyToMono(SupplierDto.class)
							.doOnNext(supplier -> supplierSink.tryEmitNext(new SupplierEvent("FETCHED", supplier)));
				});
	}

	
	public Mono<PostDto> fetchPostOfSupplier(String productId) {
		return ProductRepo.findById(productId)
				.flatMap(product -> {
					Integer supplierId = product.getSupplierId();
					if(supplierId == null) return Mono.empty();
					return webclient.get()
							.uri("posts/{id}", supplierId)
							.retrieve()
							.bodyToMono(PostDto.class)
							.doOnNext(post -> sinkpost.tryEmitNext(new PostEvent("FETCHED", post)));
				});
	}
	public Mono<ProductDetailsDto> getProductDetails(String id){
		Mono<Product> productMono = ProductRepo.findById(id);
		Mono<SupplierDto> supplierMono = productMono.flatMap(p ->
			webclient.get()
			.uri("/users/{id}", p.getSupplierId())
			.retrieve()
			.bodyToMono(SupplierDto.class)
		);
			
		Mono<Double> currencyMono = productMono.flatMap(p ->
	    currencyClient.get()
	        .uri("/v6/a2e86f79d189ac53a9d60278/latest/USD")
	        .retrieve()
	        .bodyToMono(JsonNode.class)
	        .map(json -> {
	            JsonNode rates = json.get("conversion_rates");
	            JsonNode eurRate = rates != null ? rates.get("EUR") : null;
	            return eurRate != null ? eurRate.asDouble() * p.getPrice().doubleValue() : p.getPrice().doubleValue();
	        })
	    );
		 Mono<String> shippingMono = shippingClient.get()
		            .uri("/delay/2") // still mocked for now
		            .retrieve()
		            .bodyToMono(String.class)
		            .map(res -> "Estimated delivery: 3-5 business days");
		 
		 return Mono.zip(productMono, supplierMono, currencyMono, shippingMono)
				 .map(tuple ->{
					 ProductDetailsDto dto = new ProductDetailsDto();
					 dto.setProduct(tuple.getT1());
					 dto.setSupplier(tuple.getT2());
					 dto.setPriceInEur(tuple.getT3());
					 dto.setEstimatedDelivery(tuple.getT4());
					 return dto;
				 })
				 .doOnNext(details -> detailsSink.tryEmitNext(new DetailsEvent("FETCHED", details)));
		 
	}
	public Flux<List<Product>> streamStockReport(){
		return Flux.interval(Duration.ofSeconds(10))
				.flatMap(tick -> ProductRepo.findAll().collectList())
				.doOnNext(product -> sink.tryEmitNext(new ProductEvent("CURRENT_SENARIO", null)));
	}
	public Flux<Product> bulkInsert(Flux<Product> products) {
	    return ProductRepo.saveAll(products);
	}

}
