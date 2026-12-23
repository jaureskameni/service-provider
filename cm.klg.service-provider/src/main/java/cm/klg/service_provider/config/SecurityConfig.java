package cm.klg.service_provider.config;

import static cm.klg.service_provider.utils.Constants.REGEX_UUID_WITH_DELIMITER;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

  private static final String SERVICE_PROVIDER_ID_PATH =
      "/service-providers/{serviceProviderId:%s}".formatted(REGEX_UUID_WITH_DELIMITER);
  private static final String SERVICE_PROVIDER_REQUEST_ID_PATH =
      "/service-provider/{serviceProviderId:%s}/request".formatted(REGEX_UUID_WITH_DELIMITER);

  private final KeycloakJwtConverter keycloakJwtConverter;

  @Bean
  @Order(0)
  public SecurityFilterChain publicEndpoints(HttpSecurity http) throws Exception {
    return http.securityMatcher(
            "/service-catalog",
            "/service-providers/search",
            SERVICE_PROVIDER_ID_PATH + "/public",
            SERVICE_PROVIDER_ID_PATH + "/portfolio",
            SERVICE_PROVIDER_ID_PATH + "/services")
        .csrf(AbstractHttpConfigurer::disable)
        .authorizeHttpRequests(
            auth ->
                auth.requestMatchers(
                        HttpMethod.GET,
                        "/service-catalog",
                        "/service-providers/search",
                        SERVICE_PROVIDER_ID_PATH + "/public",
                        SERVICE_PROVIDER_ID_PATH + "/portfolio",
                        SERVICE_PROVIDER_ID_PATH + "/services")
                    .permitAll()
                    .anyRequest()
                    .denyAll())
        .oauth2ResourceServer(
            oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(keycloakJwtConverter)))
        .sessionManagement(
            session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .build();
  }

  @Bean
  @Order(1)
  public SecurityFilterChain protectedEndpoints(HttpSecurity http) throws Exception {
    return http.csrf(AbstractHttpConfigurer::disable)
        .authorizeHttpRequests(
            auth ->
                auth.requestMatchers(HttpMethod.POST, "/me/service-provider/request")
                    .authenticated()
                    .requestMatchers(
                        HttpMethod.GET,
                        "/me/service-provider/request",
                        "/me/service-provider/application-status",
                        "/me/service-provider/profile")
                    .authenticated()
                    .requestMatchers(
                        HttpMethod.PUT,
                        "/me/service-provider/request",
                        "/me/service-provider/profile-image")
                    .authenticated()
                    .requestMatchers(HttpMethod.POST, "/service-providers/services")
                    .authenticated()
                    .requestMatchers(HttpMethod.POST, "/service-providers/portfolio")
                    .authenticated()
                    .requestMatchers(HttpMethod.GET, "/service-providers/portfolio")
                    .authenticated()
                    .requestMatchers(HttpMethod.PUT, "/service-providers/portfolio/*")
                    .authenticated()
                    .requestMatchers(HttpMethod.DELETE, "/service-providers/portfolio/*")
                    .authenticated()
                    .requestMatchers(HttpMethod.GET, "/service-providers/services")
                    .authenticated()
                    .requestMatchers(HttpMethod.DELETE, "/service-providers/services/*")
                    .authenticated()
                    .requestMatchers(HttpMethod.GET, "/me/favorites/service-providers")
                    .authenticated()
                    .requestMatchers(HttpMethod.POST, "/me/favorites/service-providers/*")
                    .authenticated()
                    .requestMatchers(HttpMethod.DELETE, "/me/favorites/service-providers/*")
                    .authenticated()
                    .requestMatchers(HttpMethod.GET, "/service-providers")
                    .hasAuthority(Scopes.SERVICE_PROVIDER_READ_ALL)
                    .requestMatchers(
                        HttpMethod.GET,
                        "/service-providers/count/**",
                        "/service-providers/request/count/**",
                        "/service-providers/profile-image-review/count/**",
                        "/service-providers/portfolio-items/count/**",
                        "/service-providers/favorites/count/**")
                    .hasAuthority(Scopes.SERVICE_PROVIDER_READ_ALL)
                    .requestMatchers(HttpMethod.GET, "/service-providers/request")
                    .hasAuthority(Scopes.SERVICE_PROVIDER_READ_ALL)
                    .requestMatchers(
                        HttpMethod.GET,
                        "/service-providers/request/count",
                        "/service-providers/profile-image-reviews/count")
                    .hasAuthority(Scopes.SERVICE_PROVIDER_READ_ALL)
                    .requestMatchers(HttpMethod.GET, SERVICE_PROVIDER_REQUEST_ID_PATH)
                    .hasAuthority(Scopes.SERVICE_PROVIDER_READ)
                    .requestMatchers(HttpMethod.GET, "/service-providers/profile-image-reviews")
                    .hasAuthority(Scopes.SERVICE_PROVIDER_READ_ALL)
                    .requestMatchers(HttpMethod.GET, SERVICE_PROVIDER_ID_PATH)
                    .hasAuthority(Scopes.SERVICE_PROVIDER_READ_ALL)
                    .requestMatchers(
                        HttpMethod.GET, SERVICE_PROVIDER_ID_PATH + "/profile-image-review")
                    .hasAuthority(Scopes.SERVICE_PROVIDER_READ_ALL)
                    .requestMatchers(HttpMethod.PUT, SERVICE_PROVIDER_REQUEST_ID_PATH + "/approve")
                    .hasAuthority(Scopes.SERVICE_PROVIDER_APPROVE)
                    .requestMatchers(HttpMethod.PUT, SERVICE_PROVIDER_REQUEST_ID_PATH + "/reject")
                    .hasAuthority(Scopes.SERVICE_PROVIDER_REJECT)
                    .requestMatchers(HttpMethod.PUT, SERVICE_PROVIDER_ID_PATH + "/ban")
                    .hasAuthority(Scopes.SERVICE_PROVIDER_BAN)
                    .requestMatchers(HttpMethod.PUT, SERVICE_PROVIDER_ID_PATH + "/unban")
                    .hasAuthority(Scopes.SERVICE_PROVIDER_UNBAN)
                    .requestMatchers(
                        HttpMethod.PUT, SERVICE_PROVIDER_ID_PATH + "/profile-image/approve")
                    .hasAuthority(Scopes.SERVICE_PROVIDER_APPROVE)
                    .requestMatchers(
                        HttpMethod.PUT, SERVICE_PROVIDER_ID_PATH + "/profile-image/reject")
                    .hasAuthority(Scopes.SERVICE_PROVIDER_REJECT)
                    .anyRequest()
                    .denyAll())
        .oauth2ResourceServer(
            oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(keycloakJwtConverter)))
        .sessionManagement(
            session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .build();
  }
}
