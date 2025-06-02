package com.ingredion.core.services.notifications.impl;

import com.day.cq.mailer.MailService;
import com.ingredion.core.services.enums.ImportStatus;
import com.ingredion.core.services.notifications.ImporterNotificationService;
import com.ingredion.core.services.result.ImporterExecutionResult;
import org.apache.commons.lang3.CharEncoding;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.commons.mail.EmailException;
import org.apache.commons.mail.HtmlEmail;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Modified;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.annotations.ReferenceCardinality;
import org.osgi.service.metatype.annotations.Designate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Email notification service implementation for importer results.
 */
@Component(
        service = ImporterNotificationService.class,
        immediate = true
)
@Designate(ocd = EmailNotificationsConfig.class)
public class EmailNotificationService implements ImporterNotificationService {

    private static final Logger LOG = LoggerFactory.getLogger(EmailNotificationService.class);

    private static final String SUBJECT = "Ingredion AEM Importer Result";

    private static final String TEMPLATE_PATH_SUCCESS = "/email-success.template";

    private static final String TEMPLATE_PATH_FAILURE = "/email-failure.template";

    public static final String DEFAULT_EMAIL_FROM = "shipraj@adobe.com";




    @Reference(cardinality = ReferenceCardinality.OPTIONAL)
    private MailService mailService;

    private boolean emailEnabled;

    private String emailFrom;

    private Set<String> emailRecipients;

    @Override
    public void notify(ImporterExecutionResult result) {
        Map<String, Object> binding = new HashMap<>();
        binding.put("duration", result.getDuration());

        Map<String, Integer> statusCounts = new HashMap<>();
        for (ImportStatus status : ImportStatus.values()) {
            final ImportStatus statusFinal = status;
            long count = result.getResults().stream()
                    .filter(r -> r.getStatus() == statusFinal)
                    .count();
            statusCounts.put(status.name().toLowerCase().substring(0, 1).toUpperCase() +
                    status.name().toLowerCase().substring(1), (int) count);
        }
        binding.put("results", statusCounts);

        sendEmail(TEMPLATE_PATH_SUCCESS, binding);
    }

    @Override
    public void notify(Throwable throwable) {
        Map<String, Object> binding = new HashMap<>();
        binding.put("stackTrace", ExceptionUtils.getStackTrace(throwable));

        sendEmail(TEMPLATE_PATH_FAILURE, binding);
    }

    @Activate
    @Modified
    protected void activate(EmailNotificationsConfig config) {
        Map<String, Object> properties = new HashMap<>();
        properties.put("email.enabled", config.email_enabled());
        properties.put("email.from", config.email_from());
        properties.put("email.recipients", config.email_recipients());


        emailEnabled = config.email_enabled();
        emailFrom = config.email_from();
        emailRecipients = new HashSet<>(Arrays.asList(config.email_recipients()));

        LOG.info("Email notification service activated. Enabled: {}, From: {}, Recipients: {}",
                emailEnabled, emailFrom, emailRecipients);

        LOG.info("Email notification service activated. Enabled: {}, From: {}, Recipients: {}",
                emailEnabled, emailFrom, emailRecipients);
    }

    private void sendEmail(String templatePath, Map<String, Object> binding) {
        if (emailEnabled && mailService != null && !emailRecipients.isEmpty()) {
            try {
                HtmlEmail email = createEmail(templatePath, binding);

                for (String recipient : emailRecipients) {
                    email.addBcc(recipient);
                }

                LOG.info("Sending notification email, recipients = {}", emailRecipients);

                // Use a separate thread to send the email
                Thread emailThread = new Thread(() -> {
                    try {
                        mailService.send(email);
                    } catch (Exception e) {
                        LOG.error("Error sending email", e);
                    }
                });
                emailThread.setDaemon(true);
                emailThread.start();
            } catch (Exception e) {
                LOG.error("Error creating email", e);
            }
        }
    }

    private HtmlEmail createEmail(String templatePath, Map<String, Object> binding) throws EmailException {
        HtmlEmail email = new HtmlEmail();

        email.setFrom(emailFrom);
        email.setCharset(CharEncoding.UTF_8);
        email.setSubject(SUBJECT);

        String templateContent = loadTemplate(templatePath);
        String emailContent = processTemplate(templateContent, binding);

        email.setHtmlMsg(emailContent);

        return email;
    }

    private String loadTemplate(String templatePath) {
        try (InputStream is = getClass().getResourceAsStream(templatePath);
             BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
            return reader.lines().collect(Collectors.joining("\n"));
        } catch (IOException e) {
            LOG.error("Error loading template: {}", templatePath, e);
            return "";
        }
    }

    private String processTemplate(String template, Map<String, Object> binding) {
        String result = template;

        // Process simple variable replacements ${var}
        for (Map.Entry<String, Object> entry : binding.entrySet()) {
            result = result.replace("<%=" + entry.getKey() + " %>", String.valueOf(entry.getValue()));
        }
        Map<String, Integer> results = (Map<String, Integer>) binding.get("results");
        StringBuilder sb = new StringBuilder();
        // Process <% results.each { status, count -> %><p><%= status %>: <%= count %></p><% } %>
        if (binding.containsKey("results") && binding.get("results") instanceof Map) {


            for (Map.Entry<String, Integer> entry : results.entrySet()) {
                sb.append("<p>").append(entry.getKey()).append(": ").append(entry.getValue()).append("</p>");
            }

            result = result.replaceAll("<% results\\.each \\{ status, count -> %><p><%= status %>: <%= count %></p><% } %>",
                    sb.toString());
        }
           result =  result.replaceAll("<%= duration %>",binding.get("duration").toString());

        return result;
    }
}
