package kr.arescom.landing;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

// core: 공통 / advance: 사전등록 / onsite: 현장등록
@SpringBootApplication
@ConfigurationPropertiesScan
public class LandingApplication extends SpringBootServletInitializer {

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(LandingApplication.class);
    }

    public static void main(String[] args) {
        SpringApplication.run(LandingApplication.class, args);
    }
}