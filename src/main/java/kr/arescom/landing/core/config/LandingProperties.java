package kr.arescom.landing.core.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

/**
 * 랜딩 설정 (landing.*)
 *
 * 운영 WAR: 화면 빌드(landing-vue project.ts)가 만든 landing-project.yml 값 사용
 * 로컬 개발: application.yml 의 로컬 값 사용
 *
 * eventId : 이 WAR가 사용하는 행사 ID (TB_EVENT_MANAGE.EVENT_ID)
 *           사전등록은 필수, 현장등록은 비어 있으면 사용 중(USE_AT='Y')인 행사
 * dbName  : 접속 DB 이름 (datasource URL 의 ${landing.db-name})
 */
@Validated
@ConfigurationProperties(prefix = "landing")
public record LandingProperties(
        @Positive Integer eventId,
        @NotBlank @Pattern(regexp = "^[A-Za-z0-9_]+$") String dbName
) {

    /** 사전등록·관리자용: 행사 ID가 없으면 바로 실패 (project.ts eventId 누락) */
    public Integer requireEventId() {
        if (eventId == null) {
            throw new IllegalStateException("행사 ID(landing.event-id)가 설정되지 않았습니다. project.ts의 eventId를 확인하세요.");
        }
        return eventId;
    }
}
