package kr.arescom.landing.core.config.web;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.core.io.ClassPathResource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Vue 화면 주소(/admin, /admin/main, /apply 등)를 직접 열거나 새로고침할 때 index.html을 돌려준다.
 *
 * Vue 빌드는 base './'(상대 경로)라서 /sound/admin/main 처럼 한 단계 깊은 주소에서 열면
 * JS·CSS를 /sound/admin/assets/ 에서 찾아 빈 화면이 된다.
 * 그래서 index.html을 줄 때 이 WAR의 경로로 <base href="/sound/">를 넣어
 * 어느 주소에서 열어도 /sound/assets/ 에서 찾게 한다. (프로젝트별 설정 불필요)
 *
 * - 점(.)이 들어간 주소(assets/x.js, favicon.ico 등)는 여기서 받지 않고 정적 파일로 처리된다.
 * - /api 로 시작하는 주소는 받지 않는다.
 * - 화면 주소는 3단계까지 받는다. (예: /admin/main/detail)
 */
@Controller
public class SpaForwardController {

    private static final String INDEX_PATH = "static/index.html";
    private static final Pattern HEAD_TAG = Pattern.compile("<head[^>]*>", Pattern.CASE_INSENSITIVE);

    @GetMapping({
        "/{p1:(?!api$)[^.]+}",
        "/{p1:(?!api$)[^.]+}/{p2:[^.]+}",
        "/{p1:(?!api$)[^.]+}/{p2:[^.]+}/{p3:[^.]+}"
    })
    public ResponseEntity<String> index(HttpServletRequest request) throws IOException {
        ClassPathResource resource = new ClassPathResource(INDEX_PATH);

        if (!resource.exists()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        String html;
        try (InputStream in = resource.getInputStream()) {
            html = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }

        return ResponseEntity.ok()
                .contentType(new MediaType(MediaType.TEXT_HTML, StandardCharsets.UTF_8))
                // 배포 후 바뀐 화면 파일을 바로 받도록 index.html은 캐시하지 않음
                .cacheControl(CacheControl.noCache())
                .body(injectBase(html, request.getContextPath()));
    }

    /** <head> 바로 뒤에 <base href="{WAR 경로}/"> 추가 (이미 있으면 그대로) */
    static String injectBase(String html, String contextPath) {
        if (html.contains("<base ")) {
            return html;
        }

        Matcher matcher = HEAD_TAG.matcher(html);
        if (!matcher.find()) {
            return html;
        }

        String baseTag = "\n    <base href=\"" + contextPath + "/\" />";
        return html.substring(0, matcher.end()) + baseTag + html.substring(matcher.end());
    }
}
