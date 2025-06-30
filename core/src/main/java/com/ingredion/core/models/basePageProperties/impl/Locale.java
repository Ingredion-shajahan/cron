package com.ingredion.core.models.basePageProperties.impl;

import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.day.cq.wcm.api.Page;
import com.day.cq.wcm.api.PageManager;
import com.google.common.collect.ImmutableList;
import com.ingredion.core.util.IngredionConstants;

public class Locale {
	private static final Logger log = LoggerFactory.getLogger(Locale.class);
	public static final String LOCALE_REQUEST_ATTRIBUTE_NAME = "ingredionLocaleObject";

	private static class RegionConstants {
		private static final String NORTH_AMERICA = "na";
		private static final String SOUTH_AMERICA = "sa";
		private static final String EUROPE_MIDDLE_EAST_AFRICA = "emea";
		private static final String ASIA_PACIFIC = "apac";

		private static final ImmutableList<String> REGION_CONSTANTS_LIST = ImmutableList.<String>builder()
				.add(NORTH_AMERICA)
				.add(SOUTH_AMERICA)
				.add(EUROPE_MIDDLE_EAST_AFRICA)
				.add(ASIA_PACIFIC)
				.build();
	}

	private static class CountryConstants {
		private static final String UNITED_STATES = "us";
		private static final String CANADA = "ca";
		private static final String MEXICO = "mx";
		private static final String BRAZIL = "br";
		private static final String ANDEAN_REGION = "co";
		private static final String SOUTHERN_CONE = "ar";
		private static final String PERU = "pe";
		private static final String UNITED_KINGDOM = "uk";
		private static final String FRANCE = "fr";
		private static final String GERMANY = "de";
		private static final String RUSSIA = "ru";
		private static final String APAC_REGION = "sg";
		private static final String ANZ = "au";
		private static final String CHINA = "cn";
		private static final String JAPAN = "jp";
		private static final String KOREA = "kr";
		private static final String KERR = "kerr";

		private static final ImmutableList<String> COUNTRY_CONSTANTS_LIST = ImmutableList.<String>builder()
				.add(UNITED_STATES)
				.add(CANADA)
				.add(MEXICO)
				.add(BRAZIL)
				.add(ANDEAN_REGION)
				.add(SOUTHERN_CONE)
				.add(PERU)
				.add(UNITED_KINGDOM)
				.add(FRANCE)
				.add(GERMANY)
				.add(RUSSIA)
				.add(APAC_REGION)
				.add(ANZ)
				.add(CHINA)
				.add(JAPAN)
				.add(KOREA)
				.add(KERR)
				.build();
	}

	private static class LanguageConstants {
		private static final String ENGLISH = "en";
		private static final String SPANISH = "es";
		private static final String FRENCH = "fr";
		private static final String PORTUGUESE = "pt";
		private static final String GERMAN = "de";
		private static final String RUSSIAN = "ru";
		private static final String SIMPLIFIED_CHINESE = "sc";
		private static final String JAPANESE = "ja";
		private static final String KOREAN = "ko";

		private static final ImmutableList<String> LANGUAGE_CONSTANTS_LIST = ImmutableList.<String>builder()
				.add(ENGLISH)
				.add(SPANISH)
				.add(FRENCH)
				.add(PORTUGUESE)
				.add(GERMAN)
				.add(RUSSIAN)
				.add(SIMPLIFIED_CHINESE)
				.add(JAPANESE)
				.add(KOREAN)
				.build();
	}

	private static class ProductCatalogRegionConstants {
		private static final String NORTH_AMERICA = "na";
		private static final String MEXICO = "es-mx";
		private static final String SOUTH_AMERICA = "sa";
		private static final String EUROPE_MIDDLE_EAST_AFRICA = "emea";
		private static final String ASIA_PACIFIC = "apac";
		private static final String KERR_SITE = "kerr";
	}

	private String region;
	private String country;
	private String language;
	private String siteRoot;
	private String homeContentNode;
	private String productCatalogRegion;
	private String ingredientRegionRoot;

	public Locale(String requestPath, ResourceResolver resourceResolver) {
		String[] pathParts = requestPath.split("/");
		String regionPart = StringUtils.EMPTY;
		String countryPart = StringUtils.EMPTY;
		String languagePart = StringUtils.EMPTY;
		try {
			if (requestPath.startsWith(IngredionConstants.INGREDIENT_PATH)
					&& pathParts.length > 4) {
				// Example: /content/ingredion-com/ingredients/na/advanta-gel-s-12140800
				regionPart = pathParts[4];
			} else if (pathParts.length > 4 && pathParts[4].equals("kerr")) {
				// Example: /content/ingredion-com/na/kerr/anything
				regionPart = pathParts[3];
				countryPart = pathParts[4];
			} else if (pathParts.length > 3) {
				// Example: /content/ingredion-com/na/en-us/anything
				regionPart = pathParts[3];
				if (pathParts.length > 4) {
					String[] countryLanguage = pathParts[4].split("-");
					if (countryLanguage.length > 1) {
						countryPart = countryLanguage[1];
						languagePart = countryLanguage[0];
					} else {
						languagePart = countryLanguage[0];
					}
				}
			}
		}
		catch (Exception ex) {
			log.error("Exception in Locale file :" +ex.getMessage());
		}
		init(regionPart, countryPart, languagePart, resourceResolver, pathParts);
	}

	public Locale(String region, String country, String language, ResourceResolver resourceResolver, String[] pathParts) {
		init(region, country, language, resourceResolver, pathParts);
	}

	private void init(String region, String country, String language, ResourceResolver resourceResolver, String[] pathParts) {
		if (RegionConstants.REGION_CONSTANTS_LIST.contains(region)) {
			this.region = region;
		} else {
			if (log.isDebugEnabled() && StringUtils.isNotBlank(region)) {
				log.debug("Region Code {} is invalid.", region);
			}
			this.region = StringUtils.EMPTY;
		}

		if (CountryConstants.COUNTRY_CONSTANTS_LIST.contains(country) || country.equals(CountryConstants.KERR)) {
			this.country = country;
		} else {
			if (log.isDebugEnabled() && StringUtils.isNotBlank(country)) {
				log.debug("Country Code {} is invalid.", country);
			}
			this.country = StringUtils.EMPTY;
		}

		if (LanguageConstants.LANGUAGE_CONSTANTS_LIST.contains(language)) {
			this.language = language;
		} else {
			if (log.isDebugEnabled() && StringUtils.isNotBlank(language)) {
				log.debug("Language Code {} is invalid.", language);
			}
			this.language = StringUtils.EMPTY;
		}

		if (StringUtils.isNotEmpty(this.region)
				&& StringUtils.isNotEmpty(this.language)
				&& StringUtils.isNotEmpty(this.country)) {
			siteRoot = IngredionConstants.CONTENT_INGREDION_COM_PATH
					+ IngredionConstants.SLASH + this.region
					+ IngredionConstants.SLASH + this.language
					+ IngredionConstants.DASH + this.country;

			ingredientRegionRoot = IngredionConstants.CONTENT_INGREDION_COM_PATH + IngredionConstants.SLASH
					+ this.region + IngredionConstants.SLASH
					+ this.language + IngredionConstants.DASH
					+ this.country + IngredionConstants.SLASH
					+ "ingredient" + IngredionConstants.SLASH;
		} else if (StringUtils.isNotEmpty(this.region)
				&& StringUtils.isEmpty(this.language)
				&& this.country.equals(CountryConstants.KERR) ){
			siteRoot = IngredionConstants.CONTENT_INGREDION_COM_PATH
					+ IngredionConstants.SLASH + this.region
					+ IngredionConstants.SLASH + this.country;

			ingredientRegionRoot = IngredionConstants.CONTENT_INGREDION_COM_PATH + IngredionConstants.SLASH
					+ this.region + IngredionConstants.SLASH
					+ this.country + IngredionConstants.SLASH
					+ "ingredient" + IngredionConstants.SLASH;

		} else {
			siteRoot = findHomePageNode(pathParts, resourceResolver);

			// default to North America - English - US
			ingredientRegionRoot = IngredionConstants.CONTENT_INGREDION_COM_PATH + IngredionConstants.SLASH
					+ RegionConstants.NORTH_AMERICA + IngredionConstants.SLASH
					+ LanguageConstants.ENGLISH + IngredionConstants.DASH
					+ CountryConstants.UNITED_STATES + IngredionConstants.SLASH
					+ "ingredient" + IngredionConstants.SLASH;
		}

		homeContentNode = siteRoot
				+ IngredionConstants.SLASH + IngredionConstants.JCR_CONTENT;

		Resource homeContentResource = resourceResolver.getResource(homeContentNode);
		if (null == homeContentResource) {
			homeContentNode = "";
		}

		productCatalogRegion = IngredionConstants.INGREDIENT_PATH + IngredionConstants.SLASH;
		if (StringUtils.equals(this.country, CountryConstants.MEXICO)) {
			productCatalogRegion += ProductCatalogRegionConstants.MEXICO;
		} else if (StringUtils.equals(this.country, CountryConstants.KERR)) {
			productCatalogRegion += ProductCatalogRegionConstants.KERR_SITE;
		} else if (StringUtils.equals(this.region, RegionConstants.NORTH_AMERICA)) {
			productCatalogRegion += ProductCatalogRegionConstants.NORTH_AMERICA;
		} else if (StringUtils.equals(this.region, RegionConstants.SOUTH_AMERICA)) {
			productCatalogRegion += ProductCatalogRegionConstants.SOUTH_AMERICA;
		} else if (StringUtils.equals(this.region, RegionConstants.EUROPE_MIDDLE_EAST_AFRICA)) {
			productCatalogRegion += ProductCatalogRegionConstants.EUROPE_MIDDLE_EAST_AFRICA;
		} else if (StringUtils.equals(this.region, RegionConstants.ASIA_PACIFIC)) {
			productCatalogRegion += ProductCatalogRegionConstants.ASIA_PACIFIC;
		} else {
			// default to North America
			productCatalogRegion += ProductCatalogRegionConstants.NORTH_AMERICA;
		}
	}

	private String findHomePageNode(String[] pathParts, ResourceResolver resourceResolver) {
		PageManager pageManager = resourceResolver.adaptTo(PageManager.class);
		String basePath = "";
		for (int i = 0; i < pathParts.length; i++) {
			basePath += pathParts[i] + IngredionConstants.SLASH;
			Page page = pageManager.getPage(basePath);
			if (null != page
					&& null != page.getTemplate()
					&& page.getTemplate().getPath().equals(IngredionConstants.TEMPLATE_HOMEPAGE)) {
				return page.getPath();
			}
		}
		return StringUtils.EMPTY;
	}

	public String getRegion() {
		return this.region;
	}

	public String getCountry() {
		return this.country;
	}

	public String getLanguage() {
		return this.language;
	}

	public String getSiteRoot() {
		return this.siteRoot;
	}

	public String getHomeContentNode() {
		return this.homeContentNode;
	}

	public String getProductCatalogRegion() {
		return this.productCatalogRegion;
	}

	public String getIngredientRegionRoot() {
		return this.ingredientRegionRoot;
	}
}
