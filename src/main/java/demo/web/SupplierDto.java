package demo.web;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class SupplierDto {
	private Integer id;
	private String name;
	private String username;
	private String email;
	
}
