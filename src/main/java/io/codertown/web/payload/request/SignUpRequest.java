package io.codertown.web.payload.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * *****************************************************<p>
 * 패키지:io.codertown.user<p>
 * 파일 : SignUpRequest.java<p>
 * 프로그램 설명 : 회원 가입 요청시 폼데이터를 넘겨받아 엔티티와 매핑하는 DTO 클래스<p>
 * 연관테이블 : user<p>
 * 담당 : 유재혁<p>
 * *****************************************************<p>
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class SignUpRequest {
    private String email;
    private String password;
    private String nickname;
    private String profileUrl;
    private Character gender;
    private String role;
    private String social; // 소셜 회원가입 제공자 (kakao, google, naver) - 일반 회원가입은 null

    public void setNickname(String email) {
        this.nickname = email; //중복이 아니면 그대로 저장
    }

}
