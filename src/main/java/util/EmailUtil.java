package util;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.io.UnsupportedEncodingException;
import java.util.Properties;

public class EmailUtil {
    private static final String SENDER_EMAIL = getConfig("APP_MAIL_SENDER", "vle82393@gmail.com");
    private static final String SENDER_PASSWORD = getConfig("APP_MAIL_PASSWORD", "kany vwxp wcbp nvuy");
    private static final String DEMO_RECEIVER_EMAIL = getConfig("APP_MAIL_DEMO_RECEIVER", "evle82393@gmail.com");

    public static boolean sendHtmlEmail(String subject, String htmlContent) throws UnsupportedEncodingException {
        return sendHtmlEmail(DEMO_RECEIVER_EMAIL, subject, htmlContent);
    }

    public static boolean sendHtmlEmail(String recipientEmail, String subject, String htmlContent) throws UnsupportedEncodingException {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(SENDER_EMAIL, SENDER_PASSWORD);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(SENDER_EMAIL, "Hệ Thống Điểm Danh"));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(resolveTargetEmail(recipientEmail)));
            message.setSubject(subject);
            message.setContent(htmlContent, "text/html; charset=UTF-8");

            Transport.send(message);
            return true;
        } catch (MessagingException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean isDemoMode() {
        return Boolean.parseBoolean(getConfig("APP_MAIL_DEMO_MODE", "true"));
    }

    private static String resolveTargetEmail(String recipientEmail) {
        if (isDemoMode()) {
            return DEMO_RECEIVER_EMAIL;
        }
        return recipientEmail == null || recipientEmail.isBlank() ? DEMO_RECEIVER_EMAIL : recipientEmail.trim();
    }

    private static String getConfig(String envName, String defaultValue) {
        String value = System.getenv(envName);
        return value == null || value.isBlank() ? defaultValue : value.trim();
    }
}
