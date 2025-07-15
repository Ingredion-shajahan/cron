package com.ingredion.core.helpers.builders;

import java.util.List;

import com.ingredion.core.bean.AppliedFacets;

public class DocumentSearchBuilder {
	private String documentCategory;
	private String searchText;
	private String searchSortBy;
	private int pageNumber;
	private int pageSize;
	private String resourceSearchPath1;
	private String resourceSearchPath2;
	private List<AppliedFacets> appliedFacetsJsonList;
	private List<String> documentTypeList;

	public DocumentSearchBuilder(String documentCategory, String searchText, String searchSortBy, int pageNumber,
			int pageSize, String resourceSearchPath1, String resourceSearchPath2,
			List<AppliedFacets> appliedFacetsJsonList, List<String> documentTypeList) {
		super();
		this.documentCategory = documentCategory;
		this.searchText = searchText;
		this.searchSortBy = searchSortBy;
		this.pageNumber = pageNumber;
		this.pageSize = pageSize;
		this.resourceSearchPath1 = resourceSearchPath1;
		this.resourceSearchPath2 = resourceSearchPath2;
		this.appliedFacetsJsonList = List.copyOf(appliedFacetsJsonList);
		this.documentTypeList = List.copyOf(documentTypeList);
	}

	public String getDocumentCategory() {
		return documentCategory;
	}

	public void setDocumentCategory(String documentCategory) {
		this.documentCategory = documentCategory;
	}

	public String getSearchText() {
		return searchText;
	}

	public void setSearchText(String searchText) {
		this.searchText = searchText;
	}

	public String getSearchSortBy() {
		return searchSortBy;
	}

	public void setSearchSortBy(String searchSortBy) {
		this.searchSortBy = searchSortBy;
	}

	public int getPageNumber() {
		return pageNumber;
	}

	public void setPageNumber(int pageNumber) {
		this.pageNumber = pageNumber;
	}

	public int getPageSize() {
		return pageSize;
	}

	public void setPageSize(int pageSize) {
		this.pageSize = pageSize;
	}

	public String getResourceSearchPath1() {
		return resourceSearchPath1;
	}

	public void setResourceSearchPath1(String resourceSearchPath1) {
		this.resourceSearchPath1 = resourceSearchPath1;
	}

	public String getResourceSearchPath2() {
		return resourceSearchPath2;
	}

	public void setResourceSearchPath2(String resourceSearchPath2) {
		this.resourceSearchPath2 = resourceSearchPath2;
	}

	public List<AppliedFacets> getAppliedFacetsJsonList() {
		return List.copyOf(appliedFacetsJsonList);
	}

	public void setAppliedFacetsJsonList(List<AppliedFacets> appliedFacetsJsonList) {
		this.appliedFacetsJsonList = List.copyOf(appliedFacetsJsonList);
	}

	public List<String> getDocumentTypeList() {
		return List.copyOf(documentTypeList);
	}

	public void setDocumentTypeList(List<String> documentTypeList) {
		this.documentTypeList = List.copyOf(documentTypeList);
	}
}
