package nz.ac.canterbury.seng302.homehelper.integration;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import nz.ac.canterbury.seng302.homehelper.service.EmailService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;


@SpringBootTest
public class EmailServiceIntegrationTests {

    @MockBean
    private JavaMailSender mailSender;

    @MockBean
    private SpringTemplateEngine templateEngine;

    @Autowired
    private EmailService emailService;

    private String emailTemplate;
    private String to;
    private String subject;
    private Map<String, Object> model;
    private MimeMessage mimeMessage;

    @BeforeEach
    void setupParams() {
        emailTemplate = "emailTemplate";
        to = "jane@doe.com";
        subject = "subject";
        model = Map.of("name", "John Doe");

        MimeMessage mimeMessage = mock(MimeMessage.class);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
        when(templateEngine.process(eq(emailTemplate), any(Context.class)))
                .thenReturn("<html><body><h1>Subject</h1></body></html>");

    }

    @Test
    public void genericEmailAttemptsToSend_validToAndFromCredentials_emailSends() throws MessagingException {
        emailService.sendHtmlTemplateEmail(emailTemplate, to, subject, model);
        verify(mailSender, times(1)).send(any(MimeMessage.class));
    }


}
