package in.gatekeeper.management.service;

import lombok.RequiredArgsConstructor;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class HealthService {
    private final JdbcTemplate jdbcTemplate;
        private final Environment env;
    public String getHealth() {
        String dbStatus = "DOWN";
        try {
            Integer result = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            if (Integer.valueOf(1).equals(result)) {
                dbStatus = "UP";
            }
        } catch (Exception e) {
            System.out.println("Postgres sql health check failed " + e.getMessage());
        }
        return dbStatus;
    }
}
