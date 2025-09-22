package demo.config;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UnifiedEvent {
	private String type;
	private Object payload;
}
