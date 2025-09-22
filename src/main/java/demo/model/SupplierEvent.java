package demo.model;

import demo.web.SupplierDto;
import lombok.AllArgsConstructor;
import lombok.Data;
@Data
@AllArgsConstructor
public class SupplierEvent {
    private String type; 
    private SupplierDto supplier;
}


