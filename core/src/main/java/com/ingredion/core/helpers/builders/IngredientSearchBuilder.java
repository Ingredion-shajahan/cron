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
		this.applicationIdList = applicationIdList;
		this.appliedFacetsJsonList = appliedFacetsJsonList;
		this.subApplicationIdList = subApplicationIdList;
		this.productTypeList = productTypeList;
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
		return applicationIdList;
	}

	public void setApplicationIdList(List<String> applicationIdList) {
		this.applicationIdList = applicationIdList;
	}

	public List<AppliedFacets> getAppliedFacetsJsonList() {
		return appliedFacetsJsonList;
	}

	public void setAppliedFacetsJsonList(List<AppliedFacets> appliedFacetsJsonList) {
		this.appliedFacetsJsonList = appliedFacetsJsonList;
	}

	public List<String> getSubApplicationIdList() {
		return subApplicationIdList;
	}

	public void setSubApplicationIdList(List<String> subApplicationIdList) {
		this.subApplicationIdList = subApplicationIdList;
	}

	public List<String> getProductTypeList() {
		return productTypeList;
	}

	public void setProductTypeList(List<String> productTypeList) {
		this.productTypeList = productTypeList;
	}
}
