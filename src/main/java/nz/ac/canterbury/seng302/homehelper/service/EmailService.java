package nz.ac.canterbury.seng302.homehelper.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.mail.javamail.JavaMailSender;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.util.Map;
import java.util.concurrent.CompletableFuture;


/**
 * Service class for general emails, defined by the @link{Service} annotation.
 */
@Service
public class EmailService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    // Gets From email from application.properties
    @Value("${spring.mail.username}")
    private String fromEmail;

    private final JavaMailSender mailSender;

    private final SpringTemplateEngine templateEngine;

    /**
     * Constructs a {@code EmailService}
     * @param mailSender the Spring Mail object that handles email sending
     * @param templateEngine the Spring object that handles connecting variables to a html template for use in an email
     */
    @Autowired
    public EmailService(JavaMailSender mailSender, SpringTemplateEngine templateEngine) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
    }

    /**
     * Sends a Html email using a template for styling
     * @param emailTemplate The template the email uses
     * @param to The email the message is sent to
     * @param subject The subject of the email
     * @param model The mapping of the variables from the service to the template
     */
    @Async
    public CompletableFuture<Void> sendHtmlTemplateEmail(String emailTemplate, String to, String subject, Map<String, Object> model) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(new InternetAddress(fromEmail));
            helper.setTo(to);
            helper.setSubject(subject);

            // Sets variables from service to the html template (e.g. verification code)
            Context context = new Context();
            context.setVariables(model);
            String htmlBody = templateEngine.process(emailTemplate, context);
            helper.setText(htmlBody, true);

            mailSender.send(message);
            logger.info("Sent email to {}", to);
            return CompletableFuture.completedFuture(null);
        } catch (MessagingException exception) {
            logger.error("Failed to send email to {}", to, exception);
            return CompletableFuture.failedFuture(exception);
        }
    }
}