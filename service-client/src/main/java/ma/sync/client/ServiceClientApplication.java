package ma.sync.client;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Bean;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

@EnableDiscoveryClient
@EnableFeignClients
@SpringBootApplication
public class ServiceClientApplication {
    public static void main(String[] args) {
        SpringApplication.run(ServiceClientApplication.class, args);
    }

    @Bean
    @LoadBalanced
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Bean
    @LoadBalanced
    public WebClient.Builder webClientBuilder() {
        return WebClient.builder();
    }

    public record CarDto(Long id, String marque, String modele, Long clientId) {}

    @FeignClient(name = "SERVICE-VOITURE")
    public interface VoitureFeignClient {
        @GetMapping("/api/cars/byClient/{id}")
        CarDto getCarByClient(@PathVariable("id") Long id);
    }

    @RestController
    @RequestMapping("/api/clients")
    public static class SyncComparisonController {
        private final RestTemplate restTemplate;
        private final VoitureFeignClient feignClient;
        private final WebClient.Builder webClientBuilder;

        public SyncComparisonController(RestTemplate restTemplate,
                                        VoitureFeignClient feignClient,
                                        WebClient.Builder webClientBuilder) {
            this.restTemplate = restTemplate;
            this.feignClient = feignClient;
            this.webClientBuilder = webClientBuilder;
        }

        @GetMapping("/{id}/car/rest")
        public CarDto viaRestTemplate(@PathVariable Long id) {
            return restTemplate.getForObject("http://SERVICE-VOITURE/api/cars/byClient/" + id, CarDto.class);
        }

        @GetMapping("/{id}/car/feign")
        public CarDto viaFeign(@PathVariable Long id) {
            return feignClient.getCarByClient(id);
        }

        @GetMapping("/{id}/car/webclient")
        public CarDto viaWebClient(@PathVariable Long id) {
            return webClientBuilder.build()
                    .get()
                    .uri("http://SERVICE-VOITURE/api/cars/byClient/" + id)
                    .retrieve()
                    .bodyToMono(CarDto.class)
                    .block();
        }
    }
}
