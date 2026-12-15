package com.springboot2.common.utils.mail;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import java.io.File;

/**
 * @author hhuabin
 * @description
 * @date 2026-12-15 10:12
 */
@Service
public class MailService {

    @Autowired
    private JavaMailSender mailSender;

    /**
     * 从配置文件获取发件人邮箱
     */
    @Value("${spring.mail.username}")
    private String from;

    /**
     * 发送普通文本邮件
     * @param to 接收人
     * @param subject 标题
     * @param text 正文
     */
    public void sendSimpleEmail(String to, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);
        mailSender.send(message);
    }

    /**
     * 发送 HTML 邮件
     * @param to 接收人
     * @param subject 标题
     * @param content HTML 内容
     * @throws MessagingException
     */
    public void sendHtmlMail(String to, String subject, String content) throws MessagingException {

        // 创建 MIME 邮件
        MimeMessage message = mailSender.createMimeMessage();
        // 创建辅助对象
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom(from);
        helper.setTo(to);
        helper.setSubject(subject);

        // 第二个参数 true 表示邮件正文是 HTML
        helper.setText(content, true);

        mailSender.send(message);
    }

    /**
     * 发送带附件邮件
     * @param to 接收人
     * @param subject 标题
     * @param content HTML 内容
     * @param file File 文件附件
     * @throws MessagingException
     */
    public void sendAttachmentMail(String to, String subject, String content, File file) throws MessagingException {

        // 创建 MIME 邮件
        MimeMessage message = mailSender.createMimeMessage();
        // 开启 multipart 模式
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom(from);
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(content, true);

        // 添加附件
        helper.addAttachment(file.getName(), file);

        // 发送邮件
        mailSender.send(message);
    }

}
