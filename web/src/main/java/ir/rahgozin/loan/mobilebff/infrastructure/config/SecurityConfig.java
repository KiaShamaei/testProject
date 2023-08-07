package ir.rahgozin.loan.mobilebff.infrastructure.config;

import ir.rahgozin.common.tokenmanager.AbstractJWTFilter;
import ir.rahgozin.common.tokenmanager.AppUserService;
import ir.rahgozin.common.tokenmanager.JWTAuthorizationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurerAdapter;

@RequiredArgsConstructor
@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class SecurityConfig extends WebSecurityConfigurerAdapter {
    private final AppUserService appUserService;
//    private final LoanAppUserService loanAppUserService;

    @Bean
    public AbstractJWTFilter jwtFilter() {
        return new JWTAuthorizationFilter(appUserService);
    }

    @Override
    public void configure(HttpSecurity http) throws Exception {
//        SecurityUtils.setSystemAppUser(loanAppUserService.getAppUserByUsername("SYSTEM").orElseThrow().toAppUser());
        http
                .cors().and().csrf().disable()
                .authorizeRequests()
                /*SELF*/
                .antMatchers("/api/v1/self/**")
                .access("@authorizationService.isClientCIF()")
                /*PANEL*/
                .antMatchers("/api/v1/panel/**")
                .access("@authorizationService.isPanelSupport()")
                /*tashilkar*///todo: add security configs for token
                .antMatchers("tp/api/**")
                .permitAll()
                /**/
                .antMatchers("/v2/api-docs", "/swagger-resources/configuration/ui", "/swagger-resources",
                        "/swagger-ui/**", "/swagger-resources/configuration/security", "/swagger-ui.html", "/webjars/**")
                .permitAll()
                .antMatchers("/health/**").permitAll()
                .antMatchers("/heapdump").permitAll()
                .antMatchers("/prometheus").permitAll()
                .and()
                .authorizeRequests()
                .anyRequest()
                .authenticated()
                .and()
                .addFilterBefore(jwtFilter(), BasicAuthenticationFilter.class)
                // this disables session creation on Spring Security
                .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS);
    }

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurerAdapter() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**")
                        .allowedMethods("HEAD", "GET", "PUT", "POST", "DELETE", "PATCH");
            }
        };
    }
}