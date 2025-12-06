package com.backgomCowork.admin.config;


import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@Getter @Setter
@ConfigurationProperties(prefix = "app")
public class AppProperties {
    private Cors cors = new Cors();
    private Jwt jwt = new Jwt();

    @Getter
    @Setter
    public static class Cors {
        private String allowedOrigins;
    }

    @Getter @Setter
    public static class Jwt {
        private String issuer;
        private String secret;
        private Duration accessTtl;
        private Duration refreshTtl;
        private RefreshCookie refreshCookie = new RefreshCookie();

        @Getter @Setter
        public static class RefreshCookie {
            private String name;
            private String path;
            private String sameSite;
            private boolean secure;
        }
    }
}