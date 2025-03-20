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
import org.springframework.mail.javamail.MimeMessageHelper;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.io.IOException;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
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
    private String emailHtml;
    private String emailType;

    @BeforeEach
    void setupParams() {
        emailTemplate = "emailTemplate";
        to = "jane@doe.com";
        subject = "subject";
        model = Map.of("name", "John Doe");
        emailHtml = "<html><body><h1>Subject</h1></body></html>";
        emailType = "text/html; charset=utf-8";

        MimeMessage mimeMessage = mock(MimeMessage.class);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
        when(templateEngine.process(eq(emailTemplate), any(Context.class)))
                .thenReturn(emailHtml);
    }

    @Test
    public void genericEmailAttemptsToSend_validToAndFromCredentials_emailSendMethodRan() throws MessagingException {
        emailService.sendHtmlTemplateEmail(emailTemplate, to, subject, model);
        verify(mailSender, times(1)).send(any(MimeMessage.class));
    }

    @Test
    public void genericEmailAttemptsToSend_validToAndFromCredentials_emailSendsWithCorrectParameters() throws MessagingException {
        ArgumentCaptor<MimeMessage> emailCaptor = ArgumentCaptor.forClass(MimeMessage.class);
        ArgumentCaptor<Object> contentCaptor = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<String> helperCaptor = ArgumentCaptor.forClass(String.class);

        emailService.sendHtmlTemplateEmail(emailTemplate, to, subject, model);
        verify(mailSender).send(emailCaptor.capture());

        MimeMessage capturedEmail = emailCaptor.getValue();
        verify(capturedEmail).setContent(contentCaptor.capture(), helperCaptor.capture());

        assertEquals(subject, capturedEmail.getSubject());
        assertEquals(to, capturedEmail.getRecipients(MimeMessage.RecipientType.TO)[0].toString());
        assertEquals(emailHtml, contentCaptor.getValue());
        assertEquals(emailType, helperCaptor.getValue());
    }


}
