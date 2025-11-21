package org.example.atm.service.impl;

import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.time.Instant;
import java.util.Properties;
import org.example.atm.config.MailConfig;
import org.example.atm.model.Account;
import org.example.atm.service.OtpService;
import org.example.atm.util.MailTemplateBuilder;
import org.example.atm.util.OtpGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class OtpServiceImpl implements OtpService {
    private static final Logger log = LoggerFactory.getLogger(OtpServiceImpl.class);
    private final MailConfig mailConfig;

    public OtpServiceImpl(MailConfig mailConfig) {
        this.mailConfig = mailConfig;
    }

    @Override
    public String sendOtp(Account account) {
        String code = OtpGenerator.numericCode(6);
        String reference = OtpGenerator.reference();
        Properties props = mailConfig.smtpProperties();
        Session session = Session.getInstance(props);
        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(mailConfig.from()));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(account.getEmail()));
            message.setSubject("ATM OTP " + reference);
            message.setText(MailTemplateBuilder.otpBody(account.getUsername(), code));
            Transport transport = session.getTransport("smtp");
            transport.connect(mailConfig.username(), mailConfig.password());
            transport.sendMessage(message, message.getAllRecipients());
            transport.close();
            log.info("Sent OTP {} to {} at {}", reference, account.getEmail(), Instant.now());
        } catch (MessagingException e) {
            log.error("Failed to send OTP", e);
            throw new IllegalStateException("OTP delivery failed", e);
        }
        return code;
    }
}
