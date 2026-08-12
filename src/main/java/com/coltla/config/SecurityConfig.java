package com.coltla.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.builders.WebSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

@Configuration
@EnableWebSecurity
public class SecurityConfig extends WebSecurityConfigurerAdapter {

  @Override
  public void configure(WebSecurity web) throws Exception {
    // Use antMatchers instead of requestMatchers for Spring Security 5.x
    web.ignoring().antMatchers("/webjars/**", "/css/**", "/js/**");
  }

  @Override
  protected void configure(HttpSecurity http) throws Exception {
    // @formatter:off
		http
			.authorizeRequests(a -> a
      .antMatchers("/", "/css/**", "/js/**", "/webjars/**").permitAll()
			.anyRequest().authenticated()
			)
			.exceptionHandling(e -> e
				.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
			)
			.csrf(c -> c
				.csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
			)
			.logout(l -> l
				.logoutSuccessUrl("/").permitAll()
			)
        .oauth2Login(o -> o
        // Force Spring to redirect directly back to your root controller mapping
        .defaultSuccessUrl("/", true));
		// @formatter:on
  }
}