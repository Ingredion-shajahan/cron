package com.ingredion.core.services.taxonomy.models;

import com.day.cq.dam.api.*;
import com.ingredion.core.services.sds.models.Sds;

import com.day.cq.dam.api.Asset;
import org.apache.jackrabbit.api.security.user.User;
import org.apache.sling.api.resource.Resource;

import javax.jcr.Binary;
import javax.jcr.RepositoryException;
import java.io.InputStream;
import java.util.*;

public class SdsAsset implements DocumentAsset {
    private Asset asset;
    private Sds sds;

    public SdsAsset(Asset asset, Sds sds) {
        this.asset = asset;
        this.sds = sds;
    }

    public SdsAsset() {}

    public Asset getAsset() {
        return asset;
    }
    public void setAsset(Asset asset) {
        this.asset = asset;
    }
    public Sds getSds() {
        return sds;
    }
    public void setSds(Sds sds) {
        this.sds = sds;
    }

    // DocumentAsset contract
    @Override
    public Integer getId() {
        return sds != null ? sds.getId() : null;
    }

    // Asset interface methods (sample, add more as appropriate for your Asset interface)
    @Override
    public String getName() {
        return asset != null ? asset.getName() : null;
    }

    @Override
    public String getPath() {
        return asset != null ? asset.getPath() : null;
    }

    @Override
    public String getMimeType() {
        return asset != null ? asset.getMimeType() : null;
    }

    @Override
    public Rendition addRendition(String s, InputStream inputStream, String s1) {
        return null;
    }

    @Override
    public Rendition addRendition(String s, InputStream inputStream, Map<String, Object> map) {
        return null;
    }

    @Override
    public Rendition addRendition(String s, Binary binary, String s1) {
        return null;
    }

    @Override
    public Rendition addRendition(String s, Binary binary, Map<String, Object> map) {
        return null;
    }

    @Override
    public Rendition setRendition(String s, Binary binary, String s1) {
        return null;
    }

    @Override
    public Asset addSubAsset(String s, String s1, InputStream inputStream) {
        return null;
    }

    @Override
    public Collection<Asset> getSubAssets() {
        return List.of();
    }

    @Override
    public void removeRendition(String s) {

    }

    @Override
    public void setBatchMode(boolean b) {

    }

    @Override
    public boolean isBatchMode() {
        return false;
    }

    @Override
    public String getMetadataValueFromJcr(String s) {
        return "";
    }

    @Override
    public String getID() {
        return "";
    }

    @Override
    public void initAssetState() throws RepositoryException {

    }

    @Override
    public Object getMetadata(String name) {
        return asset != null ? asset.getMetadata(name) : null;
    }

    @Override
    public <AdapterType> AdapterType adaptTo(Class<AdapterType> type) {
        return asset != null ? asset.adaptTo(type) : null;
    }

    @Override
    public String getMetadataValue(String name) {
        return asset != null ? asset.getMetadataValue(name) : null;
    }

    @Override
    public long getLastModified() {
        return asset != null ? asset.getLastModified() : null;
    }

    @Override
    public Rendition getRendition(String s) {
        return null;
    }

    @Override
    public Rendition getImagePreviewRendition() {
        return null;
    }

    @Override
    public Rendition getOriginal() {
        return null;
    }

    @Override
    public Rendition getCurrentOriginal() {
        return null;
    }

    @Override
    public boolean isSubAsset() {
        return false;
    }

    @Override
    public Map<String, Object> getMetadata() {
        return Map.of();
    }

    @Override
    public Resource setRendition(String s, InputStream inputStream, String s1) {
        return null;
    }

    @Override
    public void setCurrentOriginal(String s) {

    }

    @Override
    public Revision createRevision(String s, String s1) throws Exception {
        return null;
    }

    @Override
    public Revision createRevision(String s, String s1, User user) throws Exception {
        return null;
    }

    @Override
    public List<Rendition> getRenditions() {
        return List.of();
    }

    @Override
    public Iterator<Rendition> listRenditions() {
        return null;
    }

    @Override
    public Rendition getRendition(RenditionPicker renditionPicker) {
        return null;
    }

    @Override
    public String getModifier() {
        return "";
    }

    @Override
    public Asset restore(String s) throws Exception {
        return null;
    }

    @Override
    public Collection<Revision> getRevisions(Calendar calendar) throws Exception {
        return List.of();
    }

    // ...Add all remaining Asset methods as required for full compatibility

    @Override
    public String toString() {
        return "SdsAsset{" +
                "asset=" + asset +
                ", sds=" + sds +
                '}';
    }
}