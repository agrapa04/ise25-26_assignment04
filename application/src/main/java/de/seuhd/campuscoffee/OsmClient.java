// OsmClient.java
package de.seuhd.campuscoffee;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class OsmClient {
    private final RestTemplate rest;
    private final String nominatimUrl;

    public OsmClient(RestTemplate rest, @Value("${osm.nominatim.url:https://nominatim.openstreetmap.org/lookup}") String nominatimUrl) {
        this.rest = rest;
        this.nominatimUrl = nominatimUrl;
    }

    public OsmPlace lookupNode(long osmId) {
        String osmIdParam = "N" + osmId; // N = node for nominatim osm_ids
        String url = UriComponentsBuilder.fromHttpUrl(nominatimUrl)
                .queryParam("format", "json")
                .queryParam("osm_ids", osmIdParam)
                .toUriString();
        OsmPlace[] resp = rest.getForObject(url, OsmPlace[].class);
        if (resp == null || resp.length == 0) {
            throw new RuntimeException("OSM node not found: " + osmId);
        }
        return resp[0];
    }

    public static class OsmPlace {
        public String display_name;
        public String lat;
        public String lon;
        public java.util.Map<String, String> address;
    }
}
