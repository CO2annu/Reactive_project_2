package demo.model;

import demo.web.PostDto;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PostEvent {
	String type;
	PostDto PostDto;
}
