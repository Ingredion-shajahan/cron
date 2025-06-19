package com.ingredion.core.helpers.builders;

import java.util.List;

import com.ingredion.core.bean.AppliedFacets;

public class ContentSearchBuilder {
	private List<String> filterTags1List;
	private List<String> filterTags2List;
	private List<String> filterTags3List;
	private String searchText;
	private String searchSortBy;
	private int pageNumber;
	private int pageSize;
	private String searchPath;
	List<AppliedFacets> appliedFacetsJsonList;

	public ContentSearchBuilder(List<String> filterTags1List, List<String> filterTags2List,
			List<String> filterTags3List, String searchText, String searchSortBy, int pageNumber, int pageSize,
			String searchPath, List<AppliedFacets> appliedFacetsJsonList) {
		this.filterTags1List = filterTags1List;
		this.filterTags2List = filterTags2List;
		this.filterTags3List = filterTags3List;
		this.searchText = searchText;
		this.searchSortBy = searchSortBy;
		this.pageNumber = pageNumber;
		this.pageSize = pageSize;
		this.searchPath = searchPath;
		this.appliedFacetsJsonList = appliedFacetsJsonList;
	}

	public List<String> getFilterTags1List() {
		return filterTags1List;
	}

	public void setFilterTags1List(List<String> filterTags1List) {
		this.filterTags1List = filterTags1List;
	}

	public List<String> getFilterTags2List() {
		return filterTags2List;
	}

	public void setFilterTags2List(List<String> filterTags2List) {
		this.filterTags2List = filterTags2List;
	}

	public List<String> getFilterTags3List() {
		return filterTags3List;
	}

	public void setFilterTags3List(List<String> filterTags3List) {
		this.filterTags3List = filterTags3List;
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

	public String getSearchPath() {
		return searchPath;
	}

	public void setSearchPath(String searchPath) {
		this.searchPath = searchPath;
	}

	public List<AppliedFacets> getAppliedFacetsJsonList() {
		return appliedFacetsJsonList;
	}

	public void setAppliedFacetsJsonList(List<AppliedFacets> appliedFacetsJsonList) {
		this.appliedFacetsJsonList = appliedFacetsJsonList;
	}
}
