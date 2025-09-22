package demo.model;

import java.math.BigDecimal;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;

@Document
@Data
@AllArgsConstructor
public class Product {
	@Id
	private String id;
	private String name;
	private String description;
	private int stock;
	private BigDecimal price;
	private Integer supplierId;
}
