package com.ssg.telcopulse.integration.twilio;

import org.springframework.util.MultiValueMap;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import lombok.extern.slf4j.Slf4j;

@Slf4j 
@Service
public class TwilioOtpService {

    private final RestClient restClient;

    @Value("${twilio.verify-service-sid}")
    private String serviceSid;

       public TwilioOtpService(RestClient restClient) {
        this.restClient = restClient;
    }

    public String sendOtp(String msisdn)
    {
        MultiValueMap<String,String> request = new LinkedMultiValueMap<>();
        request.add("To", msisdn);
        request.add("Channel","sms");

        log.info("Sending OTP request to Twilio with msisdn {} " ,msisdn);
        TwilioOtpResponse response = restClient.post()
                                        .uri("/Services/{sid}/Verifications",serviceSid)
                                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                                        .body(request)
                                        .retrieve()
                                        .body(TwilioOtpResponse.class);
              
        log.debug("Response from Twilio OTP Service " , response.status());                               
        return response.status();
                                    
    }

    public String verifyOtp(String msisdn,String otp)
    {
        MultiValueMap<String,String> request = new LinkedMultiValueMap<>();
        request.add("To", msisdn);
        request.add("Code",otp);

        log.info("Sending OTP verification request to Twilio with msisdn {} " ,msisdn);

        TwilioOtpResponse response = restClient.post()
                                    .uri("/Services/{sid}/VerificationCheck",serviceSid)
                                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                                    .body(request)
                                    .retrieve()
                                    .body(TwilioOtpResponse.class);

        log.debug("Response from Twilio OTP Verification Service " , response.status()); 
        return response.status();
    }

}
