package com.ingredion.core.servlets;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.jcr.RepositoryException;
import javax.jcr.Session;
import javax.servlet.Servlet;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletResponse;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.osgi.service.component.annotations.Component;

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

	@Override
	protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response)
			throws ServletException, IOException {

		response.setContentType("application/json");
		PrintWriter out = response.getWriter();

		// String path = request.getQueryString();

		Map<String, String> map = new HashMap<String, String>();

		map.put("path", "/content/dam/content-fragments/products/na");
		map.put("type", "dam:Asset");
		map.put("p.limit", "-1");
		
		ResourceResolver resolver = request.getResourceResolver();
		QueryBuilder builder = resolver.adaptTo(QueryBuilder.class);
		Session session = resolver.adaptTo(Session.class);

		if (builder == null || session == null) {
			response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			out.print("{\"error\": \"QueryBuilder or Session is null\"}");
			return;
		}

		Query query = builder.createQuery(PredicateGroup.create(map), session);
		SearchResult result = query.getResult();
		List<String> resourceList = new ArrayList<>();
		for (Hit hit : result.getHits()) {

			try {
				Resource resource = hit.getResource();
				String resourcepath = resource.getPath();
				resourceList.add(resourcepath);
			} catch (RepositoryException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

		}
		response.getWriter().write(resourceList.toString());
	}

}
