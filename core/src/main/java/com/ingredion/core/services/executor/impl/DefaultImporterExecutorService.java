package com.ingredion.core.services.executor.impl;

import com.ingredion.core.services.asset.IngredionAssetManager;
import com.ingredion.core.services.audit.ImporterAuditService;
import com.ingredion.core.services.executor.ImporterExecutorService;
import com.ingredion.core.services.options.ImporterOptions;
import com.ingredion.core.services.replication.ImporterReplicationService;
import com.ingredion.core.services.result.ImporterExecutionResult;
import com.ingredion.core.services.result.ImporterResult;
import com.ingredion.core.services.sds.services.SdsImporter;
import com.ingredion.core.services.technicaldocuments.TechnicalDocumentsImporter;
import com.ingredion.core.services.traits.ImporterLoggingTrait;
import com.ingredion.core.services.notifications.ImporterNotificationService;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


@Component(service = {ImporterExecutorService.class, ImporterLoggingTrait.class}, immediate = true)
public class DefaultImporterExecutorService implements ImporterExecutorService , ImporterLoggingTrait{
private static final Logger LOG = LoggerFactory.getLogger(DefaultImporterExecutorService.class);


   @Reference private SdsImporter sdsImporter;
   @Reference private ImporterAuditService auditService;
   @Reference private IngredionAssetManager assetManager;
   @Reference private TechnicalDocumentsImporter technicalDocumentsImporter;
   @Reference private ImporterNotificationService notificationService;
   @Reference private ImporterReplicationService replicationService;



    private  ExecutorService executorService = Executors.newSingleThreadExecutor();
    private volatile boolean active;
    private static int failureCount = 0;

    public void runImport(final ImporterOptions options) {
        CompletableFuture
                .supplyAsync(() -> {
                    LOG.info("runImport start ");
                    Instant start = Instant.now();
                    LOG.info("Import started");
                    setActive(true);

                    List<ImporterResult> results = getImporterResults(options);

                    long duration = Duration.between(start, Instant.now()).getSeconds();
                    LOG.info("---- import duration: {} seconds ", duration);

                    return new ImporterExecutionResult(logResults(results, duration), duration);
                }, executorService)
                .whenComplete((result, throwable) -> {
                    if (throwable != null) {
                        handleFailure(throwable, options);
                    } else if (result == null || result.getResults().isEmpty()) {
                        // Handle business logic "failure" for empty or null results
                        handleFailure(
                                new RuntimeException("Importer job completed but produced no results (empty or null)."),
                                options
                        );
                    } else {
                        handleSuccess(result);
                    }
                    setActive(false);
                });
    }

    private void handleSuccess(ImporterExecutionResult result) {
        LOG.info("Import success, creating audit record and sending notification");

        if (result != null && result.getResults() != null && !result.getResults().isEmpty()) {
            LOG.info("Importer returned {} results " , result.getResults().size());
                 auditService.createAuditRecord(result);
        } else {
            LOG.warn("Importer returned empty results.");
        }

         notificationService.notify(result);
    }

    private void handleFailure(Throwable throwable, ImporterOptions options) {
        failureCount++;

        if (failureCount <= 3) {
            LOG.error("Import failed ", throwable);
            String stackTrace = getStackTrace(throwable);


            if (stackTrace.contains("401 Unauthorized")
                    || stackTrace.contains("500 INTERNAL SERVER ERROR")
                    || stackTrace.contains("I/O error on GET request")) {
                try {
                    Thread.sleep(300_000); // 5 minutes
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                runImport(options); // Retry
                return;
            }
        }

        LOG.error("Import failure, creating audit record and sending notification", throwable);
         auditService.createAuditRecord(throwable);
         notificationService.notify(throwable);
        failureCount = 0;
    }
    private String getStackTrace(Throwable throwable) {
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        throwable.printStackTrace(pw);
        return sw.toString();
    }
    @Activate
    public void activate() {
        LOG.info("***** executorService activated *****");
        executorService = Executors.newSingleThreadExecutor();
    }

    @Deactivate
    public void deactivate() {

        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
        }
    }

    private List<ImporterResult> getImporterResults(ImporterOptions options) {
        List<ImporterResult> results = new ArrayList<>();

        if (Boolean.TRUE.equals(options.getSds())) {
            results.addAll(sdsImporter.importSdsLocales());
            results.addAll(sdsImporter.importSdsDocuments(options));
        }
        if (Boolean.TRUE.equals(options.getTechnicalDocuments())) {
            results.addAll(technicalDocumentsImporter.importTechnicalDocuments(options));
        }
        if (Boolean.TRUE.equals(options.isReplicate())) {
            // adding delay to ensure that asset workflows are started
            try {
                Thread.sleep(5000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }

            replicationService.replicate(results);
        }

        return results;
    }


    // Getters and setters
    public TechnicalDocumentsImporter getTechnicalDocumentsImporter() { return technicalDocumentsImporter; }
    public void setTechnicalDocumentsImporter(TechnicalDocumentsImporter technicalDocumentsImporter) { this.technicalDocumentsImporter = technicalDocumentsImporter; }
    public SdsImporter getSdsImporter() { return sdsImporter; }
    public void setSdsImporter(SdsImporter sdsImporter) { this.sdsImporter = sdsImporter; }
   public IngredionAssetManager getAssetManager() { return assetManager; }
    public void setAssetManager(IngredionAssetManager assetManager) { this.assetManager = assetManager; }
   // public ImporterAuditService getAuditService() { return auditService; }
   // public void setAuditService(ImporterAuditService auditService) { this.auditService = auditService; }
    //public ImporterNotificationService getNotificationService() { return notificationService; }
    //public void setNotificationService(ImporterNotificationService notificationService) { this.notificationService = notificationService; }
    public boolean getActive() { return active; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
