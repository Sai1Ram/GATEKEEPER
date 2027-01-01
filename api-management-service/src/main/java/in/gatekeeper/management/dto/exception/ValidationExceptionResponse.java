package in.gatekeeper.management.dto.exception;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.Map;

@Getter
@Builder
public class ValidationExceptionResponse {
    private LocalDateTime timestamp;
    private Integer statusCode;
    private String message;
    private String path;
    private String error;
    private Map<String, String> fieldErrors;
}
