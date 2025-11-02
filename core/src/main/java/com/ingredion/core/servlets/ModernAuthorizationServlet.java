package com.ingredion.core.servlets;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import javax.servlet.Servlet;
import javax.servlet.ServletException;

import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.osgi.service.component.annotations.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component(service = Servlet.class, immediate = true, property = { "sling.servlet.paths=/bin/getAccessToken" })
public class ModernAuthorizationServlet extends SlingSafeMethodsServlet {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	static final Logger log = LoggerFactory.getLogger(ModernAuthorizationServlet.class);

	@Override
	protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response)
			throws ServletException, IOException {

		log.info("Inside the servlet");

		String clientId = "6d77bf06-a0a7-4a0c-883f-84b7e4281fc2@8d88c9c2-2058-486d-9cd4-2fc9010326bc";
		String clientSecret = "5OE8Q~uLOOsjgXFv.XoecsB-ngLdgIwts9OflcLw";
		String resource = "00000003-0000-0ff1-ce00-000000000000/ingredion.sharepoint.com@8d88c9c2-2058-486d-9cd4-2fc9010326bc";
		String tokenEndpoint = "https://accounts.accesscontrol.windows.net/8d88c9c2-2058-486d-9cd4-2fc9010326bc/tokens/OAuth/2";

		String body = "grant_type=client_credentials" + "&client_id=" + encode(clientId) + "&client_secret="
				+ encode(clientSecret) + "&resource=" + encode(resource);
		log.info("Body :{}", body);

		HttpPost post = new HttpPost(tokenEndpoint);
		post.setHeader("Content-Type", "application/x-www-form-urlencoded;charset=utf-8");
		post.setEntity(new StringEntity(body, StandardCharsets.UTF_8));

		int statusCode = 0;
		String responseBody = "";
		String accessToken1 = "";
		try (CloseableHttpClient client = HttpClients.createDefault();
				CloseableHttpResponse httpResponse = client.execute(post)) {

			log.info("Inside try block");
			statusCode = httpResponse.getStatusLine().getStatusCode();
			responseBody = EntityUtils.toString(httpResponse.getEntity(), StandardCharsets.UTF_8.toString());

			ObjectMapper mapper = new ObjectMapper();
			JsonNode jsonNode = mapper.readTree(responseBody);
			accessToken1 = jsonNode.get("access_token").asText();

			log.info("Response code : {}", statusCode);
			log.debug("Response Body : {}", responseBody);
			log.info("accessToken1 : {}", accessToken1);
		} catch (Exception e) {
			response.setStatus(500);
			response.getWriter().write("error message" + e.getMessage());
			log.error("Exception message :{}", e.getMessage());
			return;
		}
		response.setContentType("application/json");
		response.setCharacterEncoding("UTF-8");
		response.getWriter().write(responseBody + "\nAccess Token: " + accessToken1);
	}

	private String encode(String value) {
		try {
			return URLEncoder.encode(value, StandardCharsets.UTF_8.toString());
		} catch (Exception e) {
			return value;

		}

	}
}
