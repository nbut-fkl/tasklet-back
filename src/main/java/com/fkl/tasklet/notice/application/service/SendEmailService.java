package com.fkl.tasklet.notice.application.service;

import com.fkl.tasklet.notice.api.request.SendJobNoticeRequest;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.util.HashMap;
import java.util.Map;

/**
 * @author fkl
 * @since 2025/11/28 13:42
 */
@Service
@Slf4j
public class SendEmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private TemplateEngine templateEngine;

    @Value("${spring.mail.username}")
    private String emailUsername;

    public Boolean sendJobNoticeEmail(String email, SendJobNoticeRequest request) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(email);
            helper.setSubject("tasklet定时任务通知【" + request.getTitle() + "】");
            helper.setFrom(emailUsername);

            Map<String, Object> vars = new HashMap<>();
            vars.put("appName", request.getAppName());
            vars.put("appAddress", request.getAppAddress());
            vars.put("executorUuid", request.getExecutorUuid());
            vars.put("behaviorName", request.getBehaviorName());
            vars.put("noticeTime", request.getNoticeTime()); // Thymeleaf 支持 LocalDateTime
            vars.put("orgCode", request.getOrgCode());
            vars.put("groupName", request.getGroupName());
            vars.put("projectName", request.getProjectName());
            vars.put("jobName", request.getJobName());
            vars.put("title", request.getTitle());
            vars.put("content", request.getContent());
            vars.put("level", request.getLevel()); // 0,1,2
            vars.put("levelType", request.getLevelType());

            // 渲染 Thymeleaf 模板
            Context context = new Context();
            context.setVariables(vars);
            String htmlContent = templateEngine.process("jobNotice.html", context);

            helper.setText(htmlContent, true); // true 表示是 HTML 邮件

            mailSender.send(message);
            log.info("发送邮件成功");
            return true;
        } catch (MessagingException e) {
            log.error("发送邮件失败", e);
            e.printStackTrace();
            return false;
        }
    }
}
