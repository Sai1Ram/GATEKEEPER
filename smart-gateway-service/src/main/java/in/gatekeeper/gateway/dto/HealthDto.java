package in.gatekeeper.gateway.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class HealthDto {
    private String serviceName;
    private String serviceDescription;
    private String appStatus;
}
