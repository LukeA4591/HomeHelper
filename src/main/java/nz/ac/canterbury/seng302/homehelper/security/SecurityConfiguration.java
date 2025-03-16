package nz.ac.canterbury.seng302.homehelper.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

/**
 * Custom Security Config
 * NOTE: this code was (mostly) directly taken from the Spring Security Handout on LEARN
 */

@Configuration
@EnableWebSecurity
@ComponentScan("com.baeldung.security")
public class SecurityConfiguration {

    private static final AntPathRequestMatcher[] PASSTHROUGH_URLS = new AntPathRequestMatcher[] {AntPathRequestMatcher.antMatcher("/h2/**"),
            AntPathRequestMatcher.antMatcher("/webjars/**"), AntPathRequestMatcher.antMatcher("/css/**"),
            AntPathRequestMatcher.antMatcher("/javascript/**"), AntPathRequestMatcher.antMatcher("**/images/**"),
            AntPathRequestMatcher.antMatcher("/images/**")};

    private static final String[] ALLOWED_URLS = new String[]{"/", "/home", "/register", "/login", "/demo", "/logout", "do_login"};

    /**
     * Custom Auth Provider {@link CustomAuthenticationProvider}
     */
    @Autowired
    private CustomAuthenticationProvider authProvider;

    /**
     * Create an Authentication Manager with our {@link CustomAuthenticationProvider}
     * @param http http security configuration object from Spring
     * @return a new authentication manager
     * @throws Exception if the AuthenticationManager cannot be built
     */
    @Bean
    public AuthenticationManager authManager(HttpSecurity http) throws Exception{
        AuthenticationManagerBuilder authenticationManagerBuilder = http.getSharedObject(AuthenticationManagerBuilder.class);
        authenticationManagerBuilder.authenticationProvider(authProvider);
        return authenticationManagerBuilder.build();
    }

    /**
     * Determines if a request is authorized to access certain pages
     * @param http http security config object from Spring (beaned in)
     * @return Custom SecurityFilterChain
     * @throws Exception if the SecurityFilterChain cannot be built
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        // A lot of this code was from Morgan English
        // Allow h2 console through security
        http.authorizeHttpRequests(auth -> auth.requestMatchers(PASSTHROUGH_URLS).permitAll())
                .headers(headers -> headers.frameOptions(Customizer.withDefaults()).disable())
                .csrf(csrf -> csrf.ignoringRequestMatchers(PASSTHROUGH_URLS))

                // Allow "/", "/register", and "/login" to anyone (permitAll)
                .authorizeHttpRequests(request -> request.requestMatchers(ALLOWED_URLS).permitAll()
                        // Any other request requires authentication
                        .anyRequest()
                        .authenticated())

                // Define logging in, a POST "/login" endpoint now exists under the hood after login redirect to user page
                .formLogin(formLogin -> formLogin
                        .loginPage("/login")
                        // The /security_login and failureUrl changes were GPT'd
                        // This basically prevents Spring from intercepting login requests
                        .loginProcessingUrl("/login")
                        .defaultSuccessUrl("/userPage", true)
                        .failureUrl("/login?error=true"))

                // Define logging out, a POST "/logout" endpoint now exists under the hood, redirect to "/login", invalidate
                // session and remove cookies
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID"));

        return http.build();
    }
}
