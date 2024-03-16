package io.codertown.support.configuration;

import io.codertown.support.configuration.handler.MyAuthenticationSuccessHandler;
import io.codertown.web.service.oauth2.CustomOAuth2UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Configuration
@EnableWebSecurity
//@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomOAuth2UserService customOauth2UserService;
    private final MyAuthenticationSuccessHandler oAuth2LoginSuccessHandler;

    @Autowired
    public SecurityConfig(@Lazy CustomOAuth2UserService customOauth2UserService, MyAuthenticationSuccessHandler oAuth2LoginSuccessHandler) {
        this.customOauth2UserService = customOauth2UserService;
        this.oAuth2LoginSuccessHandler = oAuth2LoginSuccessHandler;
    }

    private static void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response, AuthenticationException exception) {
        System.out.println("exception = " + exception);
        String message = "로그인 실패 ";

        if (exception instanceof BadCredentialsException) {
            message += "비밀번호를 확인";
        }
        if (exception instanceof InternalAuthenticationServiceException) {
            message += "아이디가 없다";
        }
        if (exception instanceof AccountExpiredException) {
            message += "계정 유효기간 만료";
        }
        if (exception instanceof LockedException) {
            message += "계정 잠김";
        }
        if (exception instanceof CredentialsExpiredException) {
            message += "비번 유효기간 종료";
        }
        if (exception instanceof DisabledException) {
            message += "휴면계정";
        }
        System.out.println("message = " + message);
    }

    @Bean
    public PasswordEncoder getPasswordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        // TODO Auto-generated method stub
        http.csrf().disable() // csrf기능 OFF
            .httpBasic().disable() // HttpBasicAuth 기반 로그인 기능 OFF
//            .authorizeHttpRequests() // 인가 정책 시작
//            .antMatchers("/**/*").permitAll() // 모든 경로 접근 허가
//		      .antMatchers("/login**", "/web-respirces/**", "/actuator/**").permitAll()
//		      .antMatchers("/admit/**").hasRole("ADMIN")
//		      .antMatchers("/user/**").hasRole("USER")
//            .anyRequest().authenticated(); //어떠한 요청에도 인증 허용
            .authorizeHttpRequests(auth -> auth.anyRequest().permitAll()); //어떤 요청이든 인가 허용

        /* OAuth2 설정 */
        http.oauth2Login()
            .userInfoEndpoint().userService(customOauth2UserService)
            .and()
            .failureHandler(SecurityConfig::onAuthenticationFailure) // OAuth2 로그인 실패시 처리할 핸들러를 지정해준다.
            .successHandler(oAuth2LoginSuccessHandler); // OAuth2 로그인 성공시 처리할 핸들러를 지정해준다.;


        http.sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS); //세션 제어 (JWT토큰 대체)
        return http.build();
    }
}