package demo.model;

import demo.web.ProductDetailsDto;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DetailsEvent {
	private String type;
	private ProductDetailsDto productdetailsDto;
}
