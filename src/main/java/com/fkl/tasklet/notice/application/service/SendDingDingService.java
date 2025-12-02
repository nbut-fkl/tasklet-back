package com.fkl.tasklet.notice.application.service;

import com.aliyun.auth.credentials.Credential;
import com.aliyun.auth.credentials.provider.StaticCredentialProvider;
import com.aliyun.sdk.service.dysmsapi20170525.AsyncClient;
import com.aliyun.sdk.service.dysmsapi20170525.models.SendSmsRequest;
import com.aliyun.sdk.service.dysmsapi20170525.models.SendSmsResponse;
import com.dingtalk.api.DefaultDingTalkClient;
import com.dingtalk.api.DingTalkClient;
import com.dingtalk.api.request.OapiRobotSendRequest;
import com.dingtalk.api.response.OapiRobotSendResponse;
import com.fkl.tasklet.notice.api.request.SendJobNoticeRequest;
import com.taobao.api.ApiException;
import darabonba.core.client.ClientOverrideConfiguration;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

/**
 * @author fkl
 * @since 2025/11/28 17:45
 */
@Service
@Slf4j
public class SendDingDingService {
    public Boolean sendJobNoticeDingDing(String secret, String token, SendJobNoticeRequest request) {
        try {
            Long timestamp = System.currentTimeMillis();
            String stringToSign = timestamp + "\n" + secret;
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes("UTF-8"), "HmacSHA256"));
            byte[] signData = mac.doFinal(stringToSign.getBytes("UTF-8"));
            String sign = URLEncoder.encode(new String(Base64.encodeBase64(signData)), "UTF-8");

            DingTalkClient client = new DefaultDingTalkClient("https://oapi.dingtalk.com/robot/send?sign=" + sign + "&timestamp=" + timestamp);
            OapiRobotSendRequest req = new OapiRobotSendRequest();
            OapiRobotSendRequest.Text text = new OapiRobotSendRequest.Text();

            req.setMsgtype("markdown");
            OapiRobotSendRequest.Markdown markdown = new OapiRobotSendRequest.Markdown();
            markdown.setTitle(request.getTitle());
            markdown.setText(
                    "## " + request.getTitle() + "\n\n" +
                            "> 行为: " + request.getBehaviorName() + "\n\n" +
                            "- 应用: " + request.getAppName() + "\n" +
                            "- 任务: " + request.getJobName() + "\n" +
                            "- 时间: " + request.getNoticeTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) + "\n\n" +
                            (request.getContent() != null ? request.getContent() + "\n\n" : "")
            );
            req.setMarkdown(markdown);

            OapiRobotSendResponse rsp = client.execute(req, token);
            log.info("钉钉发送结果：{}", rsp.getBody());
        } catch (ApiException e) {
            e.printStackTrace();
            return false;
        } catch (UnsupportedEncodingException e) {
           e.printStackTrace();
           return false;
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return false;
        } catch (InvalidKeyException e) {
            e.printStackTrace();
            return false;
        }

        return true;
    }
}
