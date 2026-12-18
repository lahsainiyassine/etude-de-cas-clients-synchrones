package ma.sync.voiture;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.web.bind.annotation.*;

@EnableDiscoveryClient
@SpringBootApplication
@RestController
@RequestMapping("/api/cars")
public class ServiceVoitureApplication {
    public static void main(String[] args) {
        SpringApplication.run(ServiceVoitureApplication.class, args);
    }

    public record CarDto(Long id, String marque, String modele, Long clientId) {}

    @GetMapping("/byClient/{clientId}")
    public CarDto byClient(@PathVariable Long clientId) throws InterruptedException {
        Thread.sleep(20);
        return new CarDto(10L, "Toyota", "Yaris", clientId);
    }
}
