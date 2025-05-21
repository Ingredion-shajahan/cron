package com.ingredion.core.services.taxonomy.models;
public class DocumentType extends AbstractTaxonomyListItem {
    private String displayName;
    private boolean publick;
    private boolean extranet;

    // Default constructor
    public DocumentType() {
        super();
    }

    // Full-args constructor (mimics @TupleConstructor with superclass fields and properties)
    public DocumentType(
            Integer id,
            String title,
            java.util.Calendar modified,
            Integer taxonomyId,
            String displayName,
            boolean publick,
            boolean extranet) {
        super();
        setId(id);
        setTitle(title);
        setModified(modified);
        setTaxonomyId(taxonomyId);
        this.displayName = displayName;
        this.publick = publick;
        this.extranet = extranet;
    }

    // Getters and setters
    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public boolean getPublick() {
        return publick;
    }

    public boolean isPublick() {
        return publick;
    }

    public void setPublick(boolean publick) {
        this.publick = publick;
    }

    public boolean getExtranet() {
        return extranet;
    }

    public boolean isExtranet() {
        return extranet;
    }

    public void setExtranet(boolean extranet) {
        this.extranet = extranet;
    }

    @Override
    public String toString() {
        // Mimic @ToString(includeSuperProperties=true, includes={"title", "displayName"})
        // Assume getTitle and getDisplayName are desired
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName()).append("{");
        sb.append("title=").append(getTitle());
        sb.append(", displayName=").append(displayName);
        sb.append("}");
        return sb.toString();
    }
}