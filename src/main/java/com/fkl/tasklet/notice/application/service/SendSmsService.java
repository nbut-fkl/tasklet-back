package com.fkl.tasklet.notice.application.service;

import com.aliyun.auth.credentials.Credential;
import com.aliyun.auth.credentials.provider.StaticCredentialProvider;
import com.aliyun.sdk.service.dysmsapi20170525.AsyncClient;
import com.aliyun.sdk.service.dysmsapi20170525.models.SendSmsRequest;
import com.aliyun.sdk.service.dysmsapi20170525.models.SendSmsResponse;
import com.fkl.tasklet.notice.api.request.SendJobNoticeRequest;
import darabonba.core.client.ClientOverrideConfiguration;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

/**
 * @author fkl
 * @since 2025/11/28 17:45
 */
@Service
@Slf4j
public class SendSmsService {
    public Boolean sendJobNoticeSms(String phone, SendJobNoticeRequest noticeRequest) {
        StaticCredentialProvider provider = StaticCredentialProvider.create(Credential.builder()
                .accessKeyId("LTAI5tJqEZqmio2awqNffqKW")
                .accessKeySecret("naJCrSiHwhoR3WT0Teh9swLN6pot0Z")
                .build());

        AsyncClient client = AsyncClient.builder()
                .region("cn-hangzhou")
                .credentialsProvider(provider)
                .overrideConfiguration(
                        ClientOverrideConfiguration.create()
                                .setEndpointOverride("dysmsapi.aliyuncs.com")
                )
                .build();

        SendSmsRequest sendSmsRequest = SendSmsRequest.builder()
                .templateCode("SMS_268555298")
                .templateParam("{\"code\":\"1234\"}")
                .signName("冯凯隆提提醒您验证码为")
                .phoneNumbers("13065829738")
                .build();

        CompletableFuture<SendSmsResponse> response = client.sendSms(sendSmsRequest);

        try {
            SendSmsResponse resp = response.get();
            log.info("发送短信结果：{}", resp);
        } catch (InterruptedException e) {
            e.printStackTrace();
            return false;
        } catch (ExecutionException e) {
            e.printStackTrace();
            return false;
        }

        client.close();
        return true;
    }
}
