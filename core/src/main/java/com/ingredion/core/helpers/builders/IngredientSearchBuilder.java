package com.ingredion.core.helpers.builders;

import java.util.List;

import com.ingredion.core.bean.AppliedFacets;

public class IngredientSearchBuilder {
	private String searchText;
	private String searchSortBy;
	private int pageNumber;
	private int pageSize;
	private String ingredientSearchPath;
	private List<String> applicationIdList;
	private List<AppliedFacets> appliedFacetsJsonList;
	private List<String> subApplicationIdList;
	private List<String> productTypeList;

	public IngredientSearchBuilder(String searchText, String searchSortBy, int pageNumber, int pageSize,
			String ingredientSearchPath, List<String> applicationIdList, List<AppliedFacets> appliedFacetsJsonList,
			List<String> subApplicationIdList, List<String> productTypeList) {
		this.searchText = searchText;
		this.searchSortBy = searchSortBy;
		this.pageNumber = pageNumber;
		this.pageSize = pageSize;
		this.ingredientSearchPath = ingredientSearchPath;
		this.applicationIdList = List.copyOf(applicationIdList);
		this.appliedFacetsJsonList = List.copyOf(appliedFacetsJsonList);
		this.subApplicationIdList = List.copyOf(subApplicationIdList);
		this.productTypeList = List.copyOf(productTypeList);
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

	public String getIngredientSearchPath() {
		return ingredientSearchPath;
	}

	public void setIngredientSearchPath(String ingredientSearchPath) {
		this.ingredientSearchPath = ingredientSearchPath;
	}

	public List<String> getApplicationIdList() {
		return List.copyOf(applicationIdList);
	}

	public void setApplicationIdList(List<String> applicationIdList) {
		this.applicationIdList = List.copyOf(applicationIdList);
	}

	public List<AppliedFacets> getAppliedFacetsJsonList() {
		return List.copyOf(appliedFacetsJsonList);
	}

	public void setAppliedFacetsJsonList(List<AppliedFacets> appliedFacetsJsonList) {
		this.appliedFacetsJsonList = List.copyOf(appliedFacetsJsonList);
	}

	public List<String> getSubApplicationIdList() {
		return List.copyOf(subApplicationIdList);
	}

	public void setSubApplicationIdList(List<String> subApplicationIdList) {
		this.subApplicationIdList = List.copyOf(subApplicationIdList);
	}

	public List<String> getProductTypeList() {
		return List.copyOf(productTypeList);
	}

	public void setProductTypeList(List<String> productTypeList) {
		this.productTypeList = List.copyOf(productTypeList);
	}
}
