package demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientCongfig {
	@Bean("webClient")
	public WebClient webClient() {
		return WebClient.builder().baseUrl("https://jsonplaceholder.typicode.com").build();
	}
	@Bean("currencyClient")
	public WebClient currencyClient(WebClient.Builder builder) {
		return builder.baseUrl("https://api.exchangerate.host").build();
	}
	@Bean("shippingClient")
	public WebClient shippingClient(WebClient.Builder builder) {
		return builder.baseUrl("https://postman-echo.com").build();
	}
}
