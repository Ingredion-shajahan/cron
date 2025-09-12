package com.ingredion.core.schedulers;

import org.apache.sling.event.jobs.JobManager;
import org.apache.sling.event.jobs.ScheduledJobInfo;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Modified;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.metatype.annotations.Designate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@Component(service= ImporterJobScheduler.class, immediate = true,property = {"scheduler.runOn=LEADER",
        "scheduler.concurrent=false"})

@Designate(ocd = ImportSchedulerConfiguration.class)
public class ImporterJobScheduler {

    private static final Logger LOG = LoggerFactory.getLogger(ImporterJobScheduler.class);

    public static final String IMPORTER_JOB_TOPIC = "com/ingredion/importer/job";

    @Reference
    private JobManager jobManager;

    @Activate
    @Modified
    protected void activate(ImportSchedulerConfiguration config) {
        LOG.info("ImporterJobScheduler activated ");

        String cronExpr = config.scheduler_expression();

        LOG.info(" Cron experession is {} Is import enabled? {} Is import_technical_documents enabled? {} Is import_sds enabled {} Is import_force enabled? {} " ,cronExpr,config.import_enabled(),config.import_technical_documents(),config.import_sds(),config.import_force());
        Map<String, Object> props = new HashMap<>();
        props.put("import_enabled", config.import_enabled());
        props.put("import_technical_documents", config.import_technical_documents());
        props.put("import_sds", config.import_sds());
        props.put("import_force", config.import_force());
        props.put("import_replicate", config.import_replicate());
        props.put("import_products", config.import_products());

        LOG.info("Is Replication enabled? {} Is Import Force enabled? {} " ,config.import_replicate(), config.import_force());

        // Unschedule old jobs if any (using the same topic)
        Collection<ScheduledJobInfo> jobs = jobManager.getScheduledJobs(IMPORTER_JOB_TOPIC, 0, null);
        for (ScheduledJobInfo scheduledJobInfo : jobs) {
            scheduledJobInfo.unschedule();
        }

        // Schedule the job with cron
        jobManager.createJob(IMPORTER_JOB_TOPIC)
                .properties(props)
                .schedule()
                .cron(cronExpr)
                .add();

        LOG.info(" Importer Sling Job scheduled." );
    }
}
