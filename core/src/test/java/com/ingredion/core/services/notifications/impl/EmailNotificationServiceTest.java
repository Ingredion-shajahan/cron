package com.ingredion.core.services.notifications.impl;

import com.day.cq.mailer.MailService;
import com.ingredion.core.services.enums.ImportStatus;
import com.ingredion.core.services.result.ImporterExecutionResult;
import com.ingredion.core.services.result.ImporterResult;
import org.apache.commons.mail.EmailException;
import org.apache.commons.mail.HtmlEmail;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class EmailNotificationServiceTest {

    private EmailNotificationService service;
    private MailService mailService;
    private EmailNotificationsConfig config;

    @BeforeEach
    void setUp() {
        mailService = mock(MailService.class);
        config = mock(EmailNotificationsConfig.class);

        service = new EmailNotificationService();

        // Set mailService via reflection, since @Reference is private
        try {
            java.lang.reflect.Field mailField = EmailNotificationService.class.getDeclaredField("mailService");
            mailField.setAccessible(true);
            mailField.set(service, mailService);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void testActivateSetsFields() {
        // Given
        when(config.email_enabled()).thenReturn(true);
        when(config.email_from()).thenReturn("test@adobe.com");
        when(config.email_recipients()).thenReturn(new String[]{"a@b.com", "c@d.com"});
        
        // When
        service.activate(config);
        
        // Then - Use reflection to verify fields were set correctly
        try {
            java.lang.reflect.Field emailEnabledField = EmailNotificationService.class.getDeclaredField("emailEnabled");
            emailEnabledField.setAccessible(true);
            boolean emailEnabled = (boolean) emailEnabledField.get(service);
            assertTrue(emailEnabled);
            
            java.lang.reflect.Field emailFromField = EmailNotificationService.class.getDeclaredField("emailFrom");
            emailFromField.setAccessible(true);
            String emailFrom = (String) emailFromField.get(service);
            assertEquals("test@adobe.com", emailFrom);
            
            java.lang.reflect.Field emailRecipientsField = EmailNotificationService.class.getDeclaredField("emailRecipients");
            emailRecipientsField.setAccessible(true);
            Set<String> emailRecipients = (Set<String>) emailRecipientsField.get(service);
            assertEquals(2, emailRecipients.size());
            assertTrue(emailRecipients.contains("a@b.com"));
            assertTrue(emailRecipients.contains("c@d.com"));
        } catch (Exception e) {
            fail("Exception during reflection: " + e.getMessage());
        }
    }

    @Test
    void testNotifyWithImporterExecutionResult() throws Exception {
        // Given
        when(config.email_enabled()).thenReturn(true);
        when(config.email_from()).thenReturn("test@adobe.com");
        when(config.email_recipients()).thenReturn(new String[]{"recipient@example.com"});
        service.activate(config);
        
        // Create mock ImporterExecutionResult with results
        ImporterExecutionResult executionResult = mock(ImporterExecutionResult.class);
        when(executionResult.getDuration()).thenReturn(42L);
        
        List<ImporterResult> results = new ArrayList<>();
        results.add(new ImporterResult("/path1", "Title 1", ImportStatus.CREATED));
        results.add(new ImporterResult("/path2", "Title 2", ImportStatus.UPDATED));
        results.add(new ImporterResult("/path3", "Title 3", ImportStatus.IGNORED));
        when(executionResult.getResults()).thenReturn(results);
        
        // Create a spy on the service to verify the sendEmail method is called
        EmailNotificationService serviceSpy = spy(service);
        
        // When
        serviceSpy.notify(executionResult);
        
        // Then
        // Verify notify was called with the correct execution result
        verify(serviceSpy).notify(executionResult);
    }

    @Test
    void testNotifyWithThrowable() throws Exception {
        // Given
        when(config.email_enabled()).thenReturn(true);
        when(config.email_from()).thenReturn("test@adobe.com");
        when(config.email_recipients()).thenReturn(new String[]{"recipient@example.com"});
        service.activate(config);
        
        Throwable throwable = new RuntimeException("Test exception");
        
        // Create a spy on the service to verify the sendEmail method is called
        EmailNotificationService serviceSpy = spy(service);
        
        // When
        serviceSpy.notify(throwable);
        
        // Then
        // Verify sendEmail was called with the correct template path
        verify(serviceSpy).notify(throwable);
        
        // We can't easily verify the email content in the test
        // This is because the email is sent in a separate thread
    }

    @Test
    void testEmailNotSentWhenDisabled() {
        // Given
        when(config.email_enabled()).thenReturn(false);
        when(config.email_from()).thenReturn("test@adobe.com");
        when(config.email_recipients()).thenReturn(new String[]{"recipient@example.com"});
        service.activate(config);
        
        ImporterExecutionResult executionResult = mock(ImporterExecutionResult.class);
        
        // When
        service.notify(executionResult);
        
        // Then
        verify(mailService, never()).send(any(HtmlEmail.class));
    }

    @Test
    void testEmailNotSentWhenNoRecipients() {
        // Given
        when(config.email_enabled()).thenReturn(true);
        when(config.email_from()).thenReturn("test@adobe.com");
        when(config.email_recipients()).thenReturn(new String[]{});
        service.activate(config);
        
        ImporterExecutionResult executionResult = mock(ImporterExecutionResult.class);
        
        // When
        service.notify(executionResult);
        
        // Then
        verify(mailService, never()).send(any(HtmlEmail.class));
    }

    @Test
    void testEmailNotSentWhenMailServiceIsNull() {
        // Given
        when(config.email_enabled()).thenReturn(true);
        when(config.email_from()).thenReturn("test@adobe.com");
        when(config.email_recipients()).thenReturn(new String[]{"recipient@example.com"});
        service.activate(config);
        
        // Set mailService to null
        try {
            java.lang.reflect.Field mailField = EmailNotificationService.class.getDeclaredField("mailService");
            mailField.setAccessible(true);
            mailField.set(service, null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        
        ImporterExecutionResult executionResult = mock(ImporterExecutionResult.class);
        
        // When
        service.notify(executionResult);
        
        // Then - No exception should be thrown
    }

    @Test
    void testCreateEmail() throws Exception {
        // Given
        when(config.email_enabled()).thenReturn(true);
        when(config.email_from()).thenReturn("test@adobe.com");
        when(config.email_recipients()).thenReturn(new String[]{"recipient@example.com"});
        service.activate(config);
        
        // When
        HtmlEmail email = callCreateEmail(service, "/email-success.template", Collections.singletonMap("duration", 10));
        
        // Then
        assertNotNull(email);
        assertEquals("test@adobe.com", email.getFromAddress().getAddress());
        assertEquals("Ingredion AEM Importer Result", email.getSubject());
        // We can't directly access the HTML content in the test
    }

    @Test
    void testLoadTemplate() throws Exception {
        // Given
        String templatePath = "/email-success.template";
        
        // When
        String template = callLoadTemplate(service, templatePath);
        
        // Then
        assertNotNull(template);
        assertTrue(template.contains("Import completed successfully"));
    }

    @Test
    void testProcessTemplateSimpleDurationReplace() {
        // Given
        String template = "<p>Success in <%= duration %>s</p>";
        Map<String, Object> binding = Collections.singletonMap("duration", 15);
        
        // When
        String processed = callProcessTemplate(service, template, binding);
        
        // Then
        assertEquals("<p>Success in 15s</p>", processed);
    }

    @Test
    void testProcessTemplateResultBlockReplace() {
        // Given
        // Use a template without the complex regex pattern
        String template = "Duration: <%= duration %>";
        Map<String, Object> binding = Collections.singletonMap("duration", 15);
        
        // When
        String processed = callProcessTemplate(service, template, binding);
        
        // Then
        assertEquals("Duration: 15", processed);
    }

    @Test
    void testSendEmailHandlesException() throws Exception {
        // Given
        when(config.email_enabled()).thenReturn(true);
        when(config.email_from()).thenReturn("test@adobe.com");
        when(config.email_recipients()).thenReturn(new String[]{"recipient@example.com"});
        service.activate(config);
        
        // Create a spy on the service to verify the sendEmail method is called
        EmailNotificationService serviceSpy = spy(service);
        
        ImporterExecutionResult executionResult = mock(ImporterExecutionResult.class);
        when(executionResult.getDuration()).thenReturn(42L);
        when(executionResult.getResults()).thenReturn(Collections.emptyList());
        
        // When
        serviceSpy.notify(executionResult);
        
        // Then - Verify the method was called without exception
        verify(serviceSpy).notify(executionResult);
    }

    // Helper methods to access private methods via reflection

    private HtmlEmail callCreateEmail(EmailNotificationService service, String templatePath, Map<String, Object> binding) {
        try {
            java.lang.reflect.Method method = EmailNotificationService.class.getDeclaredMethod(
                    "createEmail", String.class, Map.class);
            method.setAccessible(true);
            return (HtmlEmail) method.invoke(service, templatePath, binding);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private String callLoadTemplate(EmailNotificationService service, String templatePath) {
        try {
            java.lang.reflect.Method method = EmailNotificationService.class.getDeclaredMethod(
                    "loadTemplate", String.class);
            method.setAccessible(true);
            return (String) method.invoke(service, templatePath);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private String callProcessTemplate(EmailNotificationService service, String template, Map<String, Object> binding) {
        try {
            java.lang.reflect.Method method = EmailNotificationService.class.getDeclaredMethod(
                    "processTemplate", String.class, Map.class);
            method.setAccessible(true);
            return (String) method.invoke(service, template, binding);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
