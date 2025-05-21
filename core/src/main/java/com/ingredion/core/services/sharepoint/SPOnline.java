package com.ingredion.core.services.sharepoint;

import org.apache.commons.lang3.tuple.ImmutablePair;
import org.apache.commons.lang3.tuple.Pair;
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
import java.net.*;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringEscapeUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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
        String sts = stsUrl;
        URL url = new URL(sts);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();

        connection.setDoOutput(true);
        connection.setDoInput(true);
        connection.setRequestMethod("POST");
        connection.addRequestProperty("Content-Type", "text/xml; charset=utf-8");

        try (OutputStream out = connection.getOutputStream();
             Writer writer = new OutputStreamWriter(out)) {
            writer.write(saml);
            writer.flush();
        }

        StringBuilder sb = new StringBuilder();
        try (InputStream inpStream = connection.getInputStream()) {
            int c;
            while ((c = inpStream.read()) != -1) {
                sb.append((char) c);
            }
        }

        String result = sb.toString();
        String token = extractToken(result);
        if (token == null || token.isEmpty()) {
            LOG.error("SharePoint login failed: No token extracted");
        }
        return token;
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
        CookieHandler.setDefault(null);
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setDoOutput(true);
        connection.setDoInput(true);
        connection.setRequestMethod("POST");
        connection.addRequestProperty("Accept", "application/x-www-form-urlencoded");
        connection.setInstanceFollowRedirects(false);

        try (OutputStream out = connection.getOutputStream();
             Writer writer = new OutputStreamWriter(out)) {
            writer.write(token);
            writer.flush();
        }

        String rtFa = null;
        String fedAuth = null;
        Map<String, List<String>> headerFields = connection.getHeaderFields();
        List<String> cookiesHeader = headerFields.get("Set-Cookie");
        if (cookiesHeader != null) {
            for (String cookie : cookiesHeader) {
                List<HttpCookie> parsedCookies = HttpCookie.parse(cookie);
                if (!parsedCookies.isEmpty()) {
                    HttpCookie httpCookie = parsedCookies.get(0);
                    if (cookie.startsWith("rtFa=")) {
                        rtFa = "rtFa=" + httpCookie.getValue();
                    } else if (cookie.startsWith("FedAuth=")) {
                        fedAuth = "FedAuth=" + httpCookie.getValue();
                    }
                }
            }
        }
        return ImmutablePair.of(rtFa, fedAuth);
    }
}
