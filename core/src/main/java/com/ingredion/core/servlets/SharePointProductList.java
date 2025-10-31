package com.ingredion.core.servlets;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;
import java.util.TimeZone;

import javax.jcr.RepositoryException;
import javax.jcr.Session;
import javax.servlet.Servlet;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletResponse;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ValueMap;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.json.JSONArray;
import org.json.JSONObject;
import org.osgi.service.component.annotations.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.day.cq.search.PredicateGroup;
import com.day.cq.search.Query;
import com.day.cq.search.QueryBuilder;
import com.day.cq.search.result.Hit;
import com.day.cq.search.result.SearchResult;

@Component(service = Servlet.class, immediate = true, property = { "sling.servlet.paths=/bin/productDataList" })
public class SharePointProductList extends SlingSafeMethodsServlet {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	static final Logger log = LoggerFactory.getLogger(ModernAuthorizationServlet.class);

	@Override
	protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response)
			throws ServletException, IOException {

		response.setContentType("application/json");

		//String folderpath = request.getParameter("path");
		String modificationdate = request.getParameter("modifiedDate");

		//log.info("Redion folder path: {}", folderpath);
		log.info("Date of modification: {}", modificationdate);
		Map<String, String> map = new HashMap<String, String>();

		map.put("path", "/content/dam/ingredion/technical-documents/na");
		map.put("type", "dam:Asset");

		map.put("p.limit", "-1");
		map.put("orderby", "@jcr:content/@jcr:lastModified");
		map.put("orderby.sort", "desc");

		ResourceResolver resolver = request.getResourceResolver();
		QueryBuilder builder = resolver.adaptTo(QueryBuilder.class);
		Session session = resolver.adaptTo(Session.class);

		if (builder == null || session == null) {
			log.info("Builder or Session is  missing");
			response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			return;
		}

		Query query = builder.createQuery(PredicateGroup.create(map), session);
		SearchResult result = query.getResult();
		log.debug("Search results : {}", result);
		JSONArray jsonArray = new JSONArray();
		// List<String> fragmntlist = new ArrayList<>();
		String modifiedDate = "";
		for (Hit hit : result.getHits()) {

			try {
				// fragmntlist.add(path);

				Resource resource = hit.getResource();
				String path = resource.getPath();
				String name = resource.getName();
				Resource jcrResource = resource.getChild("jcr:content");
				ValueMap jcrProperties = jcrResource.getValueMap();
				// String title = jcrProperties.get("jcr:title", String.class);

				
				Calendar date = jcrProperties.get("jcr:lastModified", Calendar.class);
				if (date != null) {
					SimpleDateFormat dateformat = new SimpleDateFormat("yyyy-MM-dd");
					dateformat.setTimeZone(TimeZone.getTimeZone("Asia/Kolkata"));

					modifiedDate = dateformat.format(date.getTime());
				}

				// LocalDate todaydate = LocalDate.now();
			    log.info("Modification date from parameter: {}",modificationdate);

				if (modificationdate != null && modificationdate.equals(modifiedDate)) {
					JSONObject obj = new JSONObject();

					obj.put("Path", path);
					obj.put("Name", name);
					// obj.put("Title", title);
					obj.put("ModifiedDate", modifiedDate);

					jsonArray.put(obj);
					log.debug("JSON Array :{}", jsonArray);
				}

			} catch (RepositoryException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

		}
		
		response.getWriter().write("modificationdate : "+ modificationdate+" modifiedDate : "+modifiedDate+" JSON Array :"+jsonArray);
	}

}
