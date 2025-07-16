package com.ingredion.core.services.sds.services.impl;

import com.day.commons.datasource.poolservice.DataSourceNotFoundException;
import com.day.commons.datasource.poolservice.DataSourcePool;
import com.ingredion.core.services.sds.models.Sds;
import com.ingredion.core.services.sds.models.SdsLocale;
import com.ingredion.core.services.sds.services.SdsDatabaseService;
import org.osgi.service.component.annotations.*;
import org.osgi.service.metatype.annotations.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import javax.sql.DataSource;
import java.io.IOException;
import java.sql.*;
import java.io.InputStream;
import java.sql.Date;
import java.util.*;
@Component(service = SdsDatabaseService.class, immediate = true)
@Designate(ocd = SdsDatabaseConfiguration.class)

public class DefaultSdsDatabaseService implements SdsDatabaseService {

    private static final Logger LOG = LoggerFactory.getLogger(DefaultSdsDatabaseService.class);

    public static final String DEFAULT_DATASOURCE_NAME = "sds-database";

    @Reference
    private DataSourcePool dataSourcePool;

    private String datasourceName;

    private DataSource dataSource;


    @Activate
    @Modified
    protected void activate(SdsDatabaseConfiguration config) {
        LOG.info("*** inside DefaultSdsDatabaseService activated");
        this.datasourceName = config.datasource_name();
        LOG.info("------------- config datasource name {}----------- ",this.datasourceName);
        getDataSource();
    }

    private void getDataSource() {
        try {
            this.dataSource = (DataSource) dataSourcePool.getDataSource(DEFAULT_DATASOURCE_NAME);
            LOG.info("datasource is ======  {} ",this.dataSource);
            try (Connection connection = this.dataSource.getConnection()) {
               connection.isValid(1000);
               LOG.info("SDS database connection is valid for [{}]", datasourceName);
            }catch ( SQLException e) {
                LOG.error(" Error connecting to database ", datasourceName, e);
            }
        } catch (DataSourceNotFoundException  e) {
            LOG.error("DataSource [{}] not found in pool", datasourceName, e);
        }
    }

    @Deactivate
    protected void deactivate() {
        LOG.info("SDS Database Service deactivated.");
    }

    @Override
    public List<SdsLocale> getSdsLocales() {
        List<SdsLocale> locales = new ArrayList<>();
        String query = "SELECT * FROM format_language";
        try (Connection conn = this.dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                String region = rs.getString("fl_format");
                String language = rs.getString("fl_language");
                String languageCode = rs.getString("fl_code");
                locales.add(new SdsLocale(region, language, languageCode.trim()));
            }
        } catch (SQLException e) {
            LOG.error("Failed to query SDS locales: {}", e.getMessage(), e);
        }
        return locales;
    }

    @Override
    public List<Sds> getSdsDocuments() {
        List<Sds> docs = new ArrayList<>();
        String query = "SELECT MHID, MXXDSL, PRODUCTNAME, HAZOXLANG, MHDOCUPDT FROM v_msds INNER JOIN WEB_MSINX ON MXMHID = MHID WHERE MXXDNO = 3";
        LOG.info(" Database query is  {}",query);
        try (Connection conn = this.dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("MHID");
                String productNumber = rs.getString("MXXDSL").trim();
                String productName = rs.getString("PRODUCTNAME").trim();
                String languageCode = rs.getString("HAZOXLANG").trim();
                Calendar lastModified = Calendar.getInstance();
                Date sqlDate = rs.getDate("MHDOCUPDT");
                if (sqlDate != null) {
                    lastModified.setTime(sqlDate);
                }
                docs.add(new Sds(id, productNumber, productName, languageCode, lastModified));
            }
        } catch (SQLException e) {
            LOG.error("Failed to query SDS documents: {}", e.getMessage(), e);
        }
        return docs;
    }

    @Override
    public InputStream getSdsDocument(Integer id) {
        String query = "SELECT MHTEXT FROM v_msds WHERE MHID = ?";
        try (Connection conn = this.dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    InputStream originalStream = rs.getBinaryStream("MHTEXT");
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    byte[] buffer = new byte[1024];
                    int bytesRead;
                    while ((bytesRead = originalStream.read(buffer)) != -1) {
                        baos.write(buffer, 0, bytesRead);
                    }
                    originalStream.close();
                    byte[] byteArray = baos.toByteArray();
                    baos.close();
                    return new ByteArrayInputStream(byteArray);
                }
            }
        } catch (SQLException | IOException e) {
            LOG.error("Failed to fetch SDS document for id {}: {}", id, e.getMessage(), e);
        }
        return null;
    }
}
