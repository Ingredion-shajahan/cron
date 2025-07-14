package com.ingredion.core.workflow;

import com.adobe.granite.workflow.WorkflowException;
import com.adobe.granite.workflow.WorkflowSession;
import com.adobe.granite.workflow.exec.WorkItem;
import com.adobe.granite.workflow.metadata.MetaDataMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BaseArgumentsProcessTest {

    @Mock
    private WorkItem workItem;

    @Mock
    private WorkflowSession workflowSession;

    @Mock
    private MetaDataMap metaDataMap;

    private TestProcess testProcess;

    static class TestProcess extends BaseArgumentsProcess {
        Map<String, String> capturedArgs = null;

        @Override
        protected void execute(WorkItem item, WorkflowSession session, Map<String, String> args) {
            // Save args so we can assert in our test
            this.capturedArgs = args;
        }
    }

    @BeforeEach
    void setUp() {
        testProcess = new TestProcess();
    }

    @Test
    void testExecute_WithArguments() throws WorkflowException {
        // Setup
        when(metaDataMap.containsKey("PROCESS_ARGS")).thenReturn(true);
        when(metaDataMap.get("PROCESS_ARGS", "string")).thenReturn("foo=bar");

        // Execute
        testProcess.execute(workItem, workflowSession, metaDataMap);

        // Verify
        assertNotNull(testProcess.capturedArgs);
        assertEquals(1, testProcess.capturedArgs.size());
        assertEquals("bar", testProcess.capturedArgs.get("foo"));
    }

    @Test
    void testExecute_EmptyArguments() throws WorkflowException {
        // Setup
        when(metaDataMap.containsKey("PROCESS_ARGS")).thenReturn(true);
        when(metaDataMap.get("PROCESS_ARGS", "string")).thenReturn("");

        // Execute
        testProcess.execute(workItem, workflowSession, metaDataMap);

        // Verify
        assertNotNull(testProcess.capturedArgs);
        assertTrue(testProcess.capturedArgs.isEmpty());
    }

    @Test
    void testExecute_ArgumentWithoutValue_IsIgnored() throws WorkflowException {
        // Setup
        when(metaDataMap.containsKey("PROCESS_ARGS")).thenReturn(true);
        when(metaDataMap.get("PROCESS_ARGS", "string")).thenReturn("foo=,bar,someKey=someVal");

        // Execute
        testProcess.execute(workItem, workflowSession, metaDataMap);

        // Verify
        assertNotNull(testProcess.capturedArgs);
        assertEquals(1, testProcess.capturedArgs.size());
        assertNull(testProcess.capturedArgs.get("bar"));
    }

    @Test
    void testExecute_NoProcessArgsKey() throws WorkflowException {
        // Setup
        when(metaDataMap.containsKey("PROCESS_ARGS")).thenReturn(false);

        // Execute
        testProcess.execute(workItem, workflowSession, metaDataMap);

        // Verify
        assertNotNull(testProcess.capturedArgs);
        assertTrue(testProcess.capturedArgs.isEmpty());
    }
}
