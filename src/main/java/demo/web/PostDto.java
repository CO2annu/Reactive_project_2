package demo.web;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class PostDto {
	private int userId;
	private int id;
	private String title;
	private String body;
}
