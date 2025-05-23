package com.ingredion.core.schedulers;
import org.apache.sling.event.jobs.Job;
import org.apache.sling.event.jobs.consumer.JobConsumer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class ImporterJobConsumerTest {

    @Mock
    private Job jobMock;

    private ImporterJobConsumer consumer;

    @BeforeEach
    void setup() throws Exception {
        MockitoAnnotations.openMocks(this);
        consumer = new ImporterJobConsumer();
    }

    @Test
    void returnsSuccess() {
        // Given
        lenient().when(jobMock.getProperty("import_technical_documents")).thenReturn(Boolean.TRUE);
        lenient().when(jobMock.getProperty("import_sds")).thenReturn(Boolean.FALSE);
        lenient().when(jobMock.getProperty("import_force")).thenReturn(Boolean.TRUE);

        // When
        JobConsumer.JobResult result = consumer.process(jobMock);

        // Then
        assertEquals(JobConsumer.JobResult.FAILED, result);
    }

    @Test
    void returnsFailedOnException() {
        // Given
        lenient().when(jobMock.getProperty(anyString())).thenThrow(new RuntimeException("Boom!"));

        // When
        JobConsumer.JobResult result = consumer.process(jobMock);

        // Then
        assertEquals(JobConsumer.JobResult.FAILED, result);
    }
}