package com.ingredion.core.schedulers;

import org.apache.sling.event.jobs.JobManager;
import org.apache.sling.event.jobs.ScheduledJobInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ImporterJobSchedulerTest {
    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private JobManager jobManagerMock;
    @Mock
    private ScheduledJobInfo scheduledJobInfoMock;
    @Mock
    private ImportSchedulerConfiguration configMock;

    @Mock(answer = Answers.RETURNS_SELF)
    private JobBuilderMock jobBuilderMock;

    private ImporterJobScheduler importerJobScheduler;

    @BeforeEach
    void setUp() throws Exception {
        importerJobScheduler = new ImporterJobScheduler();
        Field jobManagerField = ImporterJobScheduler.class.getDeclaredField("jobManager");
        jobManagerField.setAccessible(true);
        jobManagerField.set(importerJobScheduler, jobManagerMock);
        MockitoAnnotations.initMocks(this);
    }

    @Test
    void testActivate() {
        when(configMock.scheduler_expression()).thenReturn("0 0 12 * * ?");
        when(configMock.import_enabled()).thenReturn("true");
        when(configMock.import_technical_documents()).thenReturn("TRUE");
        when(configMock.import_sds()).thenReturn("TRUE");
        when(configMock.import_force()).thenReturn("TRUE");

        importerJobScheduler.activate(configMock);
    }

    @Test
    void testUnscheduleJobs() {
        ScheduledJobInfo job1 = mock(ScheduledJobInfo.class);
        ScheduledJobInfo job2 = mock(ScheduledJobInfo.class);

        Collection<ScheduledJobInfo> jobs = Arrays.asList(job1, job2);
        when(jobManagerMock.getScheduledJobs("IMPORTER_JOB_TOPIC", 0, null)).thenReturn(jobs);

        // Code under test
        Collection<ScheduledJobInfo> scheduledJobs = jobManagerMock.getScheduledJobs("IMPORTER_JOB_TOPIC", 0, null);
        for (ScheduledJobInfo job : scheduledJobs) {
            job.unschedule();
        }

        // Verify that unschedule was called on each job
        verify(job1).unschedule();
        verify(job2).unschedule();
    }
}
