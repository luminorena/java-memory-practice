package training.login;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.authentication.ott.InMemoryOneTimeTokenService;
import org.springframework.security.authentication.ott.OneTimeTokenService;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.util.Assert;

@Configuration(proxyBeanMethods = false)
class LoginSecurity {
    @Bean
    DaoAuthenticationProvider passwords(@Value("${workshop.password}") String password) {
        Assert.hasText(password, "Задайте непустой WORKSHOP_PASSWORD");
        var encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
        var host = User.withUsername("host").password(encoder.encode(password)).roles("HOST").build();
        var provider = new DaoAuthenticationProvider(new InMemoryUserDetailsManager(host));
        provider.setPasswordEncoder(encoder);
        return provider;
    }

    @Bean
    OneTimeTokenService invitations() {
        return new InMemoryOneTimeTokenService();
    }

    @Bean
    ProviderManager providerManager(List<AuthenticationProvider> providers) {
        return new ProviderManager(providers);
    }

    @Bean
    SecurityFilterChain security(HttpSecurity http, ProviderManager manager) throws Exception {
        http.authenticationManager(manager)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/csrf").permitAll()
                        .requestMatchers("/invitations").hasRole("HOST")
                        .requestMatchers("/me").authenticated()
                        .anyRequest().denyAll())
                .formLogin(form -> form.defaultSuccessUrl("/me", true).permitAll());
        return http.build();
    }
}
