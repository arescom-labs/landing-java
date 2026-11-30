package kr.arescom.landing.core.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotNull;

/**
 * 랜딩 설정 (application.yml 의 landing.*)
 *
 * eventId : 이 WAR가 사용하는 행사 ID (TB_EVENT_MANAGE.EVENT_ID)
 */
@Validated
@ConfigurationProperties(prefix = "landing")
public record LandingProperties(
        @NotNull Integer eventId
) {
}
