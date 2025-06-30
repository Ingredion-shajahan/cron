package com.ingredion.core.helpers.builders;

import com.google.gson.JsonObject;

public class EventSearchBuilder {
	private String year;
	private String filter1;
	private String filter2;
	private String searchText;
	private String searchSortBy;
	private int pageNumber;
	private int pageSize;
	private String eventSearchPath;
	private JsonObject facetsJsonObject;

	public EventSearchBuilder(String year, String filter1, String filter2, String searchText, String searchSortBy,
			int pageNumber, int pageSize, String eventSearchPath, JsonObject facetsJsonObject) {
		this.year = year;
		this.filter1 = filter1;
		this.filter2 = filter2;
		this.searchText = searchText;
		this.searchSortBy = searchSortBy;
		this.pageNumber = pageNumber;
		this.pageSize = pageSize;
		this.eventSearchPath = eventSearchPath;
		this.facetsJsonObject = facetsJsonObject;
	}

	public String getYear() {
		return year;
	}

	public void setYear(String year) {
		this.year = year;
	}

	public String getFilter1() {
		return filter1;
	}

	public void setFilter1(String filter1) {
		this.filter1 = filter1;
	}

	public String getFilter2() {
		return filter2;
	}

	public void setFilter2(String filter2) {
		this.filter2 = filter2;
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

	public String getEventSearchPath() {
		return eventSearchPath;
	}

	public void setEventSearchPath(String eventSearchPath) {
		this.eventSearchPath = eventSearchPath;
	}

	public JsonObject getFacetsJsonObject() {
		return facetsJsonObject;
	}

	public void setFacetsJsonObject(JsonObject facetsJsonObject) {
		this.facetsJsonObject = facetsJsonObject;
	}
}
