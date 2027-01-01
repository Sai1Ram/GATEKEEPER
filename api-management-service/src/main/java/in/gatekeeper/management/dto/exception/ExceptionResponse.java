package in.gatekeeper.management.dto.exception;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class ExceptionResponse {
    private LocalDateTime timestamp;
    private Integer statusCode;
    private String message;
    private String path;
    private String error;
}
