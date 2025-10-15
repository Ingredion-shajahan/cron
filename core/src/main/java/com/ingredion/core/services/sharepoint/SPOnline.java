package com.ingredion.core.services.sharepoint;

import org.apache.commons.lang3.StringEscapeUtils;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class SPOnline {

    private static final Logger LOG = LoggerFactory.getLogger(SPOnline.class);

    public static String sharepointHost = "sharepoint.com";
    public static String stsUrl = "https://login.microsoftonline.com/extSTS.srf";

    private static Pair<String, String> storedToken;

    public static Pair<String, String> login(String username, String password, String domain) {
        username = StringEscapeUtils.escapeJava(username);
        password = StringEscapeUtils.escapeJava(password);

        Pair<String, String> result = null;
        String token;
        try {
            token = requestToken(domain, username, password);

        } catch (Exception e) {
            LOG.error("Error requesting SharePoint token: {}", e.getMessage(), e);
            return null;
        }
        if (token == null) {
            LOG.error("SharePoint login failed: token is null");
            return null;
        }
        try {
            storedToken = submitToken(domain, token);
            result = storedToken;
        } catch (IOException e) {
            LOG.error("Error submitting SharePoint token: {}", e.getMessage(), e);
        }
        return result;
    }

    private static String requestToken(String domain, String username, String password)
            throws XPathExpressionException, SAXException, ParserConfigurationException, IOException {

        String saml = generateSAML(domain, username, password);

        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost httpPost = new HttpPost(stsUrl);
            httpPost.setHeader("Content-Type", "text/xml; charset=utf-8");

            StringEntity entity = new StringEntity(saml);
            httpPost.setEntity(entity);

            HttpResponse response = httpClient.execute(httpPost);
            HttpEntity responseEntity = response.getEntity();

            if (responseEntity != null) {
                String result = EntityUtils.toString(responseEntity);
                String token = extractToken(result);
                if (token == null || token.isEmpty()) {
                    LOG.error("SharePoint login failed: No token extracted");
                }
                return token;
            } else {
                LOG.error("SharePoint login failed: Empty response");
                return null;
            }
        }
    }

    private static String generateSAML(String domain, String username, String password) {
        String reqXML =
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                        "<s:Envelope xmlns:s=\"http://www.w3.org/2003/05/soap-envelope\" xmlns:a=\"http://www.w3.org/2005/08/addressing\" xmlns:u=\"http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-utility-1.0.xsd\">\n" +
                        "   <s:Header>\n" +
                        "      <a:Action s:mustUnderstand=\"1\">http://schemas.xmlsoap.org/ws/2005/02/trust/RST/Issue</a:Action>\n" +
                        "      <a:ReplyTo>\n" +
                        "         <a:Address>http://www.w3.org/2005/08/addressing/anonymous</a:Address>\n" +
                        "      </a:ReplyTo>\n" +
                        "      <a:To s:mustUnderstand=\"1\">https://login.microsoftonline.com/extSTS.srf</a:To>\n" +
                        "      <o:Security xmlns:o=\"http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-secext-1.0.xsd\" s:mustUnderstand=\"1\">\n" +
                        "         <o:UsernameToken>\n" +
                        "            <o:Username>[[username]]</o:Username>\n" +
                        "            <o:Password>[[password]]</o:Password>\n" +
                        "         </o:UsernameToken>\n" +
                        "      </o:Security>\n" +
                        "   </s:Header>\n" +
                        "   <s:Body>\n" +
                        "      <t:RequestSecurityToken xmlns:t=\"http://schemas.xmlsoap.org/ws/2005/02/trust\">\n" +
                        "         <wsp:AppliesTo xmlns:wsp=\"http://schemas.xmlsoap.org/ws/2004/09/policy\">\n" +
                        "            <a:EndpointReference>\n" +
                        "               <a:Address>[[endpoint]]</a:Address>\n" +
                        "            </a:EndpointReference>\n" +
                        "         </wsp:AppliesTo>\n" +
                        "         <t:KeyType>http://schemas.xmlsoap.org/ws/2005/05/identity/NoProofKey</t:KeyType>\n" +
                        "         <t:RequestType>http://schemas.xmlsoap.org/ws/2005/02/trust/Issue</t:RequestType>\n" +
                        "         <t:TokenType>urn:oasis:names:tc:SAML:1.0:assertion</t:TokenType>\n" +
                        "      </t:RequestSecurityToken>\n" +
                        "   </s:Body>\n" +
                        "</s:Envelope>";

        String saml = reqXML.replace("[[username]]", username)
                .replace("[[password]]", password)
                .replace("[[endpoint]]", String.format("https://%s.%s/_forms/default.aspx?wa=wsignin1.0", domain, sharepointHost));
        return saml;
    }

    private static String extractToken(String result)
            throws SAXException, IOException, ParserConfigurationException, XPathExpressionException {

        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        DocumentBuilder db = dbf.newDocumentBuilder();
        Document document = db.parse(new InputSource(new StringReader(result)));
        XPath xp = XPathFactory.newInstance().newXPath();
        String token = xp.evaluate("//BinarySecurityToken/text()", document.getDocumentElement());
        return token;
    }

    private static Pair<String, String> submitToken(String domain, String token) throws IOException {
        String loginContextPath = "/_forms/default.aspx?wa=wsignin1.0";
        String url = String.format("https://%s.%s%s", domain, sharepointHost, loginContextPath);

        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost httpPost = new HttpPost(url);
            httpPost.setHeader("Accept", "application/x-www-form-urlencoded");

            StringEntity entity = new StringEntity(token);
            httpPost.setEntity(entity);

            HttpResponse response = httpClient.execute(httpPost);

            String rtFa = null;
            String fedAuth = null;

            // Extract cookies from response headers
            org.apache.http.Header[] headers = response.getHeaders("Set-Cookie");
            if (headers != null) {
                for (org.apache.http.Header header : headers) {
                    String cookie = header.getValue();
                    if (cookie.startsWith("rtFa=")) {
                        rtFa = "rtFa=" + cookie.substring(5, cookie.indexOf(';'));
                    } else if (cookie.startsWith("FedAuth=")) {
                        fedAuth = "FedAuth=" + cookie.substring(8, cookie.indexOf(';'));
                    }
                }
            }

            return ImmutablePair.of(rtFa, fedAuth);
        }
    }

    public static String oauthLogin(String tokenUrl, String clientId, String clientSecret, String resource) {
        tokenUrl = StringEscapeUtils.escapeJava(tokenUrl);
        clientId = StringEscapeUtils.escapeJava(clientId);
        clientSecret = StringEscapeUtils.escapeJava(clientSecret);
        resource = StringEscapeUtils.escapeJava(resource);

        String body = String.format("grant_type=client_credentials&amp;client_id=%s&amp;client_secret=%s&amp;resource=%s", URLEncoder.encode(clientId, StandardCharsets.UTF_8), URLEncoder.encode(clientSecret, StandardCharsets.UTF_8), URLEncoder.encode(resource, StandardCharsets.UTF_8));

        HttpURLConnection conn = null;
        String accessToken = null;

        try {
            conn = (HttpURLConnection) new URL(tokenUrl).openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded;charset=utf-8");
            conn.setDoOutput(true);

            try (OutputStream os = conn.getOutputStream()) {
                os.write(body.getBytes(StandardCharsets.UTF_8));
            }

            int responseCode = conn.getResponseCode();
            if (responseCode != HttpURLConnection.HTTP_OK) {
                LOG.error("OAuth connection failed: HTTP response code {}", responseCode);
                return null;
            }

            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }

            String json = response.toString();
            try {
                accessToken = json.split("\"access_token\":\"")[1].split("\"")[0];
            } catch (ArrayIndexOutOfBoundsException e) {
                LOG.error("Failed to parse access token from response: {}", json, e);
                return null;
            }

            //LOG.info("-- access token is: {}", accessToken);
        } catch (IOException e) {
            LOG.error("Error getting the token: {}", e.getMessage(), e);
            return null;
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }

        return accessToken;
    }
}
