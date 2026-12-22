package isep.psoft.aisafe.infrastructure.security;

import isep.sidis.common.security.AuthorizationRules;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.stereotype.Component;

@Component
public class MaintenanceAuthorizationRules implements AuthorizationRules {

    private static final String TECH = "MAINTENANCE_TECHNICIAN";
    private static final String SUP = "MAINTENANCE_SUPERVISOR";
    private static final String ATCC = "ATCC";

    private static final String ADMIN = "ADMIN";
    private static final String ENGINEER = "MAINTENANCE_ENGINEER";
    private static final String PLANNER = "FLIGHT_PLANNER";
    private static final String AUDITOR = "AUDITOR";

    @Override
    public void configure(AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry auth) {
        auth

                .requestMatchers(HttpMethod.GET, "/actuator/prometheus").permitAll()
                .requestMatchers("/api/v3/admin/**").hasRole(ADMIN)
                .requestMatchers(HttpMethod.GET, "/api/v3/maintenance-windows/*")
                        .hasAnyRole(PLANNER, ENGINEER, ATCC, AUDITOR, ADMIN)
                .requestMatchers(HttpMethod.GET, "/api/v3/saga-commands", "/api/v3/saga-commands/*")
                        .hasAnyRole(AUDITOR, ENGINEER, ADMIN)

                .requestMatchers(HttpMethod.POST, "/api/maintenance-templates").hasAnyRole(TECH, ENGINEER, ADMIN)
                .requestMatchers(HttpMethod.GET, "/api/maintenance-templates", "/api/maintenance-templates/**")
                        .hasAnyRole(TECH, SUP, ATCC, ENGINEER, PLANNER, AUDITOR, ADMIN)

                .requestMatchers(HttpMethod.POST, "/api/maintenance-records").hasAnyRole(TECH, ENGINEER, ADMIN)
                .requestMatchers(HttpMethod.PATCH, "/api/maintenance-records/*/complete",
                        "/api/maintenance-records/*/component").hasAnyRole(TECH, ENGINEER, ADMIN)

                .requestMatchers(HttpMethod.GET, "/api/maintenance-records/statistics/**",
                        "/api/maintenance-records/reports/costs").hasAnyRole(ATCC, AUDITOR, ADMIN)
                .requestMatchers(HttpMethod.GET, "/api/maintenance-records/reports/turnaround",
                        "/api/maintenance-records/ongoing").hasAnyRole(SUP, ENGINEER, AUDITOR, ADMIN)

                .requestMatchers(HttpMethod.GET, "/api/maintenance-records/aircraft/**")
                        .hasAnyRole(TECH, SUP, ENGINEER, AUDITOR, ADMIN)
                .requestMatchers(HttpMethod.GET, "/api/maintenance-records")
                        .hasAnyRole(TECH, SUP, ENGINEER, AUDITOR, ADMIN)

                .requestMatchers(HttpMethod.GET, "/api/maintenance-records/*")
                        .hasAnyRole(TECH, SUP, ATCC, ENGINEER, AUDITOR, ADMIN)

                .requestMatchers(HttpMethod.GET, "/api/maintenance-alerts")
                        .hasAnyRole(ATCC, ENGINEER, PLANNER, AUDITOR, ADMIN);
    }
}
