package io.codertown.support.configuration.handler;

import io.codertown.support.jwt.JwtTokenProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Component
public class MyAuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final OAuth2AuthorizedClientService authorizedClientService;
    private final JwtTokenProvider jwtTokenProvider;

    public MyAuthenticationSuccessHandler(
            OAuth2AuthorizedClientService authorizedClientService,
            @Lazy JwtTokenProvider jwtTokenProvider) {
        this.authorizedClientService = authorizedClientService;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        String email = oAuth2User.getAttribute("email");
        String provider = oAuth2User.getAttribute("provider");


        OAuth2AuthenticationToken oauthToken = (OAuth2AuthenticationToken) authentication;
        OAuth2AuthorizedClient authorizedClient = authorizedClientService.loadAuthorizedClient(
                oauthToken.getAuthorizedClientRegistrationId(), oauthToken.getName());
        OAuth2AccessToken oAuth2AccessToken = authorizedClient.getAccessToken();
        String oAuth2TokenValue = oAuth2AccessToken.getTokenValue(); // Kakao 액세스토큰
        HttpSession session = request.getSession();
        session.setAttribute("kakao_access_token", oAuth2TokenValue);

        // CustomOAuth2UserService에서 셋팅한 로그인한 회원 존재 여부를 가져온다.
        boolean isExist = oAuth2User.getAttribute("exist");
        // OAuth2User로 부터 Role을 얻어온다.
        List<String> role = oAuth2User.getAuthorities().stream()
                .map(String::valueOf)
                .peek(System.out::println)
                .collect(Collectors.toList());

        /* 회원 가입 여부 확인 (Social 여부에 일반으로 등록되지 않은 조건) */
        if (isExist) {
            // 회원이 존재하면 jwt token 발행을 시작한다.
            String accessToken = jwtTokenProvider.createToken(email, role);
            String refreshToken = jwtTokenProvider.refreshToken(email, role);

            log.info("accessToken = {}", accessToken);

            // accessToken을 쿼리스트링에 담는 url을 만들어준다.
            String targetUrl = UriComponentsBuilder.fromUriString("/social-signin-redirect")
                    .queryParam("message", "OAuth2.0 signin")
                    .queryParam("email", email)
                    .queryParam("accessToken", accessToken)
                    .queryParam("refreshToken", refreshToken)
                    .build()
                    .encode(StandardCharsets.UTF_8)
                    .toUriString();

            // 로그인 확인 페이지로 리다이렉트 시킨다.
            getRedirectStrategy().sendRedirect(request, response, targetUrl);
        } else {
            /* 가입된 계정이 없을 경우 */
            // 소셜 회원가입 요청시 인증된 이메일인지 확인하기 위해 세션에 저장한다.
            session.setAttribute("social_signup_email", email);
            session.setAttribute("social_signup_provider", provider);
            String targetUrl = UriComponentsBuilder.fromUriString("/social-signup-redirect")
                    .queryParam("message", "OAuth2.0 signup")
                    .queryParam("email", email)
                    .queryParam("provider", provider)
                    .build()
                    .encode(StandardCharsets.UTF_8)
                    .toUriString();
            // 회원가입 페이지로 리다이렉트 시킨다.
            getRedirectStrategy().sendRedirect(request, response, targetUrl);
        }
    }

}