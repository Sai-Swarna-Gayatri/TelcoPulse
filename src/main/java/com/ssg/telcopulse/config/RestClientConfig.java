package com.ssg.telcopulse.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration 
public class RestClientConfig {

    @Bean
    public RestClient restClient(@Value("${twilio.account-sid}") String accountSid, @Value("${twilio.auth-token}")String authToken)
    {
        return RestClient.builder()
                         .baseUrl("https://verify.twilio.com/v2")
                         .defaultHeaders(headers -> headers.setBasicAuth(accountSid,authToken))
                         .build();
    }

}
