package com.matai.formula.config;

import com.matai.sso.api.client.ApplicationClient;
import com.matai.sso.api.client.ErrorClient;
import com.matai.sso.api.client.OrganizationClient;
import com.matai.sso.api.client.UserClient;
import com.matai.sso.api.config.Config;
import com.matai.sso.api.filter.SsoDefaultTokenFilter;
import com.matai.sso.api.filter.SsoTokenFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/**
 * @author Matai
 */
@Configuration
@Import({UserClient.class, OrganizationClient.class, ApplicationClient.class, ErrorClient.class})
public class SsoConfig {

    public static final String HEADER_TOKEN = "Access-Token";
    @Value("${sso.server.domain:}")
    private String ssoServerDomain;
    @Value("${sso.service.key:}")
    private String serviceKey;
    @Value("${sso.service.secret:}")
    private String serviceSecret;

    @Bean
    public FilterRegistrationBean<SsoTokenFilter> ssoFilterRegistration() {
        //设置SSO地址
        Config.SSO_HOST = ssoServerDomain;
        //设置Service key
        Config.ACCESS_KEY = serviceKey;
        //设置Service secret
        Config.ACCESS_SECRET = serviceSecret;

        Config.EXCLUDE_PATHS.add("/api/v1/public/*");
        Config.EXCLUDE_PATHS.add("/openapi/v1/*");

        FilterRegistrationBean<SsoTokenFilter> registration = new FilterRegistrationBean<>();
        registration.setName("ssoFilter");
        registration.setOrder(1);
        //设置拦截url
        registration.addUrlPatterns(Config.FILTER_URL_PATTERN);
        registration.setFilter(new SsoDefaultTokenFilter());
        return registration;
    }
}
