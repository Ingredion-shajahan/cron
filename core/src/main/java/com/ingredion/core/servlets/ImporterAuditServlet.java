package com.ingredion.core.servlets;

import com.ingredion.core.services.audit.ImporterAuditRecord;
import com.ingredion.core.services.audit.ImporterAuditService;
import com.ingredion.core.services.constants.IngredionImporterConstants;
import com.ingredion.core.util.IngredionConstants;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.HttpConstants;
import org.apache.sling.api.servlets.ServletResolverConstants;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import javax.servlet.ServletException;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Servlet for accessing importer audit records.
 */
@Component(
    service = javax.servlet.Servlet.class,
    property = {
            ServletResolverConstants.SLING_SERVLET_METHODS + IngredionConstants.EQUAL + HttpConstants.METHOD_GET,
            ServletResolverConstants.SLING_SERVLET_PATHS + IngredionConstants.EQUAL + ImporterAuditServlet.PATH
    }
)
public class ImporterAuditServlet extends AbstractJsonResponseServlet {

    private static final String PARAMETER_START_DATE = "startDate";
    private static final String PARAMETER_END_DATE = "endDate";
    private static final String DATE_FORMAT = "yyyy-MM-dd";
    public static final String PATH = "/bin/importer/audit";

    @Reference
    private ImporterAuditService auditService;

    @Override
    protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response) 
            throws ServletException, IOException {
        String suffix = request.getRequestPathInfo().getSuffix();

        Object data;

        if (suffix != null && !suffix.isEmpty()) {
            // Check if the suffix points to a specific record or a date folder
            if (suffix.endsWith("/record")) {
                // This is a date folder with multiple records
                List<ImporterAuditRecord> records = auditService.getAuditRecords();
                List<Map<String, Object>> resultMaps = new ArrayList<>();

                // Filter records that belong to this date folder
                for (ImporterAuditRecord record : records) {
                    if (record.getPath() != null && record.getPath().startsWith(suffix)) {
                        // Add all results from this record
                        if (record.getResults() != null) {
                            for (int i = 0; i < record.getResults().size(); i++) {
                                resultMaps.add(record.getResults().get(i).toMap());
                            }
                        }
                    }
                }

                data = resultMaps;
            } else {
                // This is a specific record
                ImporterAuditRecord auditRecord = auditService.getAuditRecord(suffix);

                List<Map<String, Object>> resultMaps = new ArrayList<>();
                if (auditRecord != null && auditRecord.getResults() != null) {
                    for (int i = 0; i < auditRecord.getResults().size(); i++) {
                        resultMaps.add(auditRecord.getResults().get(i).toMap());
                    }
                }

                data = resultMaps;
            }
        } else {
            List<ImporterAuditRecord> auditRecords = getAuditRecords(request);

            List<Map<String, Object>> recordMaps = new ArrayList<>();
            for (ImporterAuditRecord record : auditRecords) {
                String href = IngredionImporterConstants.PATH_IMPORTER + ".audit" + record.getPath();

                Map<String, Object> map = new HashMap<>();
                if (record.getDate() != null) {
                    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss z");
                    map.put("date", dateFormat.format(record.getDate().getTime()));
                } else {
                    map.put("date", "");
                }

                map.put("duration", ((record.getDuration() != null ? record.getDuration() : 0L) + "s"));
                map.put("href", href);
                map.put("count", record.getCount());
                map.put("success", record.getExceptionStackTrace() == null || record.getExceptionStackTrace().isEmpty());
                map.put("exceptionStackTrace", record.getExceptionStackTrace());

                recordMaps.add(map);
            }

            data = recordMaps;
        }

        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put("data", data);
        writeJsonResponse(response, responseMap);
    }

    private List<ImporterAuditRecord> getAuditRecords(SlingHttpServletRequest request) {
        String startDateParameter = request.getParameter(PARAMETER_START_DATE);
        String endDateParameter = request.getParameter(PARAMETER_END_DATE);

        List<ImporterAuditRecord> auditRecords;

        if (startDateParameter == null || endDateParameter == null) {
            auditRecords = auditService.getAuditRecords();
        } else {
            try {
                SimpleDateFormat dateFormat = new SimpleDateFormat(DATE_FORMAT);
                Date startDate = dateFormat.parse(startDateParameter);
                Date endDate = dateFormat.parse(endDateParameter);

                Calendar startCalendar = Calendar.getInstance();
                startCalendar.setTime(startDate);

                Calendar endCalendar = Calendar.getInstance();
                endCalendar.setTime(endDate);

                auditRecords = auditService.getAuditRecords(startCalendar, endCalendar);
            } catch (ParseException e) {
                auditRecords = auditService.getAuditRecords();
            }
        }

        // Sort records by date in descending order
        auditRecords.sort((a, b) -> {
            if (a.getDate() == null && b.getDate() == null) {
                return 0;
            } else if (a.getDate() == null) {
                return 1;
            } else if (b.getDate() == null) {
                return -1;
            }
            return b.getDate().compareTo(a.getDate());
        });
        
        return auditRecords;
    }
}
