package demo.web;

import demo.model.Product;
import lombok.Data;
@Data
public class ProductDetailsDto {
	private Product product;
	private SupplierDto supplier;
	private Double priceInEur;
	private String estimatedDelivery;
	
}
