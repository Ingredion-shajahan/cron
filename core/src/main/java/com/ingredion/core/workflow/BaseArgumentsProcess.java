package com.ingredion.core.workflow;

import com.adobe.granite.workflow.WorkflowException;
import com.adobe.granite.workflow.WorkflowSession;
import com.adobe.granite.workflow.exec.WorkItem;
import com.adobe.granite.workflow.exec.WorkflowProcess;
import com.adobe.granite.workflow.metadata.MetaDataMap;

import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;

/**
 * Abstract class providing common functionality for workflow processes that 
 * accept arguments as a comma-separated string in the process metadata map.
 * <p>
 * This class extracts and parses the arguments into a map of key-value pairs 
 * which can then be used by concrete workflow processes.
 * </p>
 */
public abstract class BaseArgumentsProcess implements WorkflowProcess {

    /**
     * The key used in the workflow metadata map to retrieve the process arguments.
     */
    private static final String PROCESS_ARGS = "PROCESS_ARGS";

    /**
     * Builds a map of arguments from the provided metadata map.
     * <p>
     * The arguments are expected to be in the format: key1=value1,key2=value2,...
     * This method splits the string on commas, trims the values, and maps them to a key-value map.
     * </p>
     *
     * @param args the metadata map containing the arguments string
     * @return a map of argument names to their corresponding values
     */
    private Map<String, String> buildArguments(MetaDataMap args) {
        if (args.containsKey(PROCESS_ARGS)) {
            String argumentsString = args.get(PROCESS_ARGS, "string");
            String[] arguments = StringUtils.split(argumentsString, ",");
            return Arrays.stream(arguments)
                    .map(String::trim)
                    .map(s -> s.split("="))
                    .filter(s -> s.length > 1)
                    .collect(Collectors.toMap(s -> s[0], s -> s[1]));
        }
        return Collections.emptyMap();
    }

    /**
     * Executes the workflow process.
     * <p>
     * This method is called by the workflow engine and is responsible for invoking
     * the concrete implementation of the process's logic by calling the abstract 
     * {@link #execute(WorkItem, WorkflowSession, Map)} method.
     * </p>
     *
     * @param item the current work item in the workflow
     * @param session the workflow session providing access to AEM's workflow engine
     * @param args the metadata map containing process arguments
     * @throws WorkflowException if the workflow process fails during execution
     */
    @Override
    public void execute(WorkItem item, WorkflowSession session, MetaDataMap args)
            throws WorkflowException {
        execute(item, session, buildArguments(args));
    }

    /**
     * Concrete workflow processes should implement this method to define the specific 
     * behavior for handling the given work item and arguments.
     *
     * @param item the current work item in the workflow
     * @param session the workflow session providing access to AEM's workflow engine
     * @param args the map of arguments for the process
     */
    protected abstract void execute(WorkItem item, WorkflowSession session,
            Map<String, String> args);
}
