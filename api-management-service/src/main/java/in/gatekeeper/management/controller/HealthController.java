package in.gatekeeper.management.controller;

import in.gatekeeper.management.dto.HealthDto;
import in.gatekeeper.management.service.HealthService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/health")
public class HealthController {
    private final String serviceName;
    private final String serviceDescription;
    private final HealthService healthService;
    public HealthController(@Value("${info.app.name}") String serviceName,
                            @Value("${info.app.description}") String serviceDescription,
                            HealthService healthService){
        this.serviceName = serviceName;
        this.serviceDescription = serviceDescription;
        this.healthService = healthService;
    }

    @GetMapping
    public ResponseEntity<HealthDto> health() {
        String dbStatus = healthService.getHealth();
        return ResponseEntity.ok(new HealthDto(serviceName, serviceDescription, "UP", dbStatus));
    }
}