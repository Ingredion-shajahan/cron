package com.ingredion.core.services.taxonomy.models;

import java.util.Calendar;
import java.util.List;

public class SubApplication extends AbstractListItem {
    private List<Application> applications;

    public SubApplication() {
        super();
    }

    // All-args constructor (if needed, following @TupleConstructor)
    public SubApplication(Integer id, String title, Calendar modified, List<Application> applications) {
        super();
        setId(id);
        setTitle(title);
        setModified(modified);
        this.applications = applications != null ? List.copyOf(applications) : null;
    }

    public List<Application> getApplications() {
        return applications != null ? List.copyOf(applications) : null;
    }

    public void setApplications(List<Application> applications) {
        this.applications = applications != null ? List.copyOf(applications) : null;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(getClass().getSimpleName())
                .append("{title=").append(getTitle())
                .append(", applications=");
        if (applications != null && !applications.isEmpty()) {
            sb.append("[");
            for (int i = 0; i < applications.size(); i++) {
                Application app = applications.get(i);
                sb.append(app != null ? app.getTitle() : "null");
                if (i < applications.size() - 1) sb.append(", ");
            }
            sb.append("]");
        } else {
            sb.append("");
        }
        sb.append("}");
        return sb.toString();
    }
}
