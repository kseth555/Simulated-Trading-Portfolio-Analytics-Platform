package com.tradingsim.platform.newsai.client;

import com.tradingsim.platform.common.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;

@Component
public class GoogleNewsRssClient {

    private final RestTemplate restTemplate;
    private final String rssBaseUrl;
    private final int maxHeadlines;

    public GoogleNewsRssClient(RestTemplate restTemplate,
                               @Value("${app.news.rss-base-url:https://news.google.com/rss/search}") String rssBaseUrl,
                               @Value("${app.news.max-headlines:5}") int maxHeadlines) {
        this.restTemplate = restTemplate;
        this.rssBaseUrl = rssBaseUrl;
        this.maxHeadlines = maxHeadlines;
    }

    public List<String> fetchHeadlines(String symbol) {
        String query = symbol + " stock market";
        String url = UriComponentsBuilder.fromHttpUrl(rssBaseUrl)
                .queryParam("q", query)
                .queryParam("hl", "en-US")
                .queryParam("gl", "US")
                .queryParam("ceid", "US:en")
            .build()
            .encode()
                .toUriString();

        try {
            List<String> headlines = fetchAndParse(url);
            if (!headlines.isEmpty()) {
                return headlines;
            }

            String yahooRssUrl = UriComponentsBuilder.fromHttpUrl("https://feeds.finance.yahoo.com/rss/2.0/headline")
                    .queryParam("s", symbol)
                    .queryParam("region", "US")
                    .queryParam("lang", "en-US")
                    .build()
                    .encode()
                    .toUriString();

            List<String> yahooHeadlines = fetchAndParse(yahooRssUrl);
            if (!yahooHeadlines.isEmpty()) {
                return yahooHeadlines;
            }

            return List.of();
        } catch (ApiException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ApiException("Failed to fetch real-time news feeds");
        }
    }

    private List<String> fetchAndParse(String url) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set(HttpHeaders.USER_AGENT, "Mozilla/5.0 (Windows NT 10.0; Win64; x64)");
            headers.setAccept(List.of(MediaType.APPLICATION_XML, MediaType.TEXT_XML, MediaType.ALL));

            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    new HttpEntity<>(headers),
                    String.class
            );

            String xml = response.getBody();
            return parseRssTitles(xml);
        } catch (Exception ignored) {
            return List.of();
        }
    }

    private List<String> parseRssTitles(String xml) throws Exception {
        if (xml == null || xml.isBlank()) {
            return List.of();
        }

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        setFeatureIfSupported(factory, "http://xml.org/sax/features/external-general-entities", false);
        setFeatureIfSupported(factory, "http://xml.org/sax/features/external-parameter-entities", false);
        setFeatureIfSupported(factory, "http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
        factory.setExpandEntityReferences(false);

        Document doc = factory.newDocumentBuilder().parse(new InputSource(new StringReader(xml)));
        NodeList itemNodes = doc.getElementsByTagName("item");

        List<String> headlines = new ArrayList<>();
        for (int i = 0; i < itemNodes.getLength() && headlines.size() < maxHeadlines; i++) {
            NodeList children = itemNodes.item(i).getChildNodes();
            for (int j = 0; j < children.getLength(); j++) {
                if ("title".equalsIgnoreCase(children.item(j).getNodeName())) {
                    String title = children.item(j).getTextContent();
                    if (title != null && !title.isBlank()) {
                        headlines.add(title.trim());
                    }
                    break;
                }
            }
        }

        return headlines;
    }

    private void setFeatureIfSupported(DocumentBuilderFactory factory, String feature, boolean value) {
        try {
            factory.setFeature(feature, value);
        } catch (ParserConfigurationException ignored) {
        }
    }
}
