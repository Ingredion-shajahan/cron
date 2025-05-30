package com.ingredion.core.services.taxonomy.models;
import java.util.List;

public class Attribute extends AbstractListItem {

    private List<SubApplication> subApplications;

    public Attribute() {
        super();
    }

    public Attribute(Integer id, String title, java.util.Calendar modified, List<SubApplication> subApplications) {
        setId(id);
        setTitle(title);
        setModified(modified);
        this.subApplications = subApplications != null ? List.copyOf(subApplications) : null;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(getClass().getSimpleName())
                .append("{id=").append(getId())
                .append(", title=").append(getTitle())
                .append(", modified=").append(getModified())
                .append(", subApplications=");

        if (subApplications != null && !subApplications.isEmpty()) {
            sb.append("[");
            for (int i = 0; i < subApplications.size(); i++) {
                SubApplication sa = subApplications.get(i);
                sb.append(sa != null ? sa.getTitle() : "null");
                if (i != subApplications.size() - 1) sb.append(", ");
            }
            sb.append("]");
        } else {
            sb.append("null");
        }
        sb.append("}");

        return sb.toString();
    }

    public List<SubApplication> getSubApplications() {
        return subApplications != null ? List.copyOf(subApplications) : null;
    }

    public void setSubApplications(List<SubApplication> subApplications) {
        this.subApplications = subApplications != null ? List.copyOf(subApplications) : null;
    }
}
