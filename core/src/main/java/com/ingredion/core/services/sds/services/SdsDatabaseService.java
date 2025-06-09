package com.ingredion.core.services.sds.services;

import com.ingredion.core.services.sds.models.Sds;
import com.ingredion.core.services.sds.models.SdsLocale;

import java.io.InputStream;
import java.util.List;

/**
 * Service interface for consuming SDS documents from Ingredion SQL database.
 */
public interface SdsDatabaseService  {
    /**
     * Get the list of SDS locales from the database.
     *
     * @return list of locales with language, region, and language codes
     */
    public abstract List<SdsLocale> getSdsLocales();

    /**
     * Get all of the SDS items from the database.
     *
     * @return list of SDS
     */
    public abstract List<Sds> getSdsDocuments();

    /**
     * Get the SDS document stream for the given ID.
     *
     * @param id SDS database ID
     * @return SDS document input stream
     */
    public abstract InputStream getSdsDocument(Integer id);
}
