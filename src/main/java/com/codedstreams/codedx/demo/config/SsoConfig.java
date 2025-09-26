package com.codedstreams.codedx.demo.config;

import com.codedstreams.codedx.sso.sdk.CodedxSsoSdk;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class SsoConfig {

    @Bean(name = "customSsoConfig")
    @ConfigurationProperties(prefix = "codedx.sso")
    public com.codedstreams.codedx.sso.sdk.config.SsoConfig customSsoConfig() {
        return new com.codedstreams.codedx.sso.sdk.config.SsoConfig();
    }

    @Bean
    public CodedxSsoSdk ssoSdk(@Qualifier("customSsoConfig")
                               com.codedstreams.codedx.sso.sdk.config.SsoConfig config) {
        return CodedxSsoSdk.create(config);
    }

}
