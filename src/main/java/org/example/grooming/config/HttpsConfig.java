package org.example.grooming.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.catalina.connector.Connector;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Настройка HTTPS:
 *  1) обычный HTTP-порт (http.port) - только для редиректа на HTTPS;
 *  2) внутренний порт (internal.port), слушает только 127.0.0.1 - для вызовов RestClient внутри приложения;
 *  3) фильтр, который отправляет любой небезопасный запрос с внешнего порта на https://.
 */
@Configuration
public class HttpsConfig {

    @Value("${http.port}")
    private int httpPort;

    @Value("${internal.port}")
    private int internalPort;

    @Value("${app.domain}")
    private String domain;

    @Value("${app.https-public-port}")
    private int httpsPublicPort;

    @Bean
    public WebServerFactoryCustomizer<TomcatServletWebServerFactory> extraConnectors() {
        return factory -> {
            // публичный HTTP (для редиректа)
            Connector http = new Connector(TomcatServletWebServerFactory.DEFAULT_PROTOCOL);
            http.setScheme("http");
            http.setSecure(false);
            http.setPort(httpPort);
            http.setRedirectPort(httpsPublicPort);
            factory.addAdditionalTomcatConnectors(http);

            // внутренний HTTP только для localhost
            Connector internal = new Connector(TomcatServletWebServerFactory.DEFAULT_PROTOCOL);
            internal.setScheme("http");
            internal.setSecure(false);
            internal.setPort(internalPort);
            internal.setProperty("address", "127.0.0.1");
            factory.addAdditionalTomcatConnectors(internal);
        };
    }

    @Bean
    public FilterRegistrationBean<OncePerRequestFilter> httpsRedirectFilter() {
        OncePerRequestFilter filter = new OncePerRequestFilter() {
            @Override
            protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
                    throws ServletException, IOException {
                boolean internalCall = req.getLocalPort() == internalPort;
                if (!req.isSecure() && !internalCall) {
                    String port = httpsPublicPort == 443 ? "" : ":" + httpsPublicPort;
                    String query = req.getQueryString() == null ? "" : "?" + req.getQueryString();
                    res.setStatus(HttpServletResponse.SC_MOVED_PERMANENTLY);
                    res.setHeader("Location", "https://" + domain + port + req.getRequestURI() + query);
                    return;
                }
                chain.doFilter(req, res);
            }
        };
        FilterRegistrationBean<OncePerRequestFilter> reg = new FilterRegistrationBean<>(filter);
        reg.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return reg;
    }
}
