package de.seuhd.campuscoffee.data.impl;

import de.seuhd.campuscoffee.OsmClient;
import de.seuhd.campuscoffee.domain.exceptions.OsmNodeMissingFieldsException;
import de.seuhd.campuscoffee.domain.exceptions.OsmNodeNotFoundException;
import de.seuhd.campuscoffee.domain.model.OsmNode;
import de.seuhd.campuscoffee.domain.ports.OsmDataService;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Map;

/**
 * OSM import service.
 */
@Service
@Slf4j
class OsmDataServiceImpl implements OsmDataService {
    private static final Logger log = LoggerFactory.getLogger(OsmDataServiceImpl.class);

    private final OsmClient osmClient;

    public OsmDataServiceImpl(OsmClient osmClient) {
        this.osmClient = osmClient;
    }

    @Override
    public @NonNull OsmNode fetchNode(@NonNull Long nodeId) throws OsmNodeNotFoundException {
        log.warn("Using stub OSM import service - returning hardcoded data for node {}", nodeId);
        log.info("Fetching OSM node {}", nodeId);
        OsmClient.OsmPlace place;
        try {
            place = osmClient.lookupNode(nodeId);
        } catch (RuntimeException e) {
            throw new OsmNodeNotFoundException(nodeId);
        }

        if (place == null) {
            throw new OsmNodeNotFoundException(nodeId);
        }

        Map<String, String> address = place.address != null ? place.address : Collections.emptyMap();

        Double lat = null;
        Double lon = null;
        try {
            if (place.lat != null) lat = Double.valueOf(place.lat);
            if (place.lon != null) lon = Double.valueOf(place.lon);
        } catch (NumberFormatException ignored) {
        }

        // To verify that the name or the address exists
        boolean hasDisplayName = place.display_name != null && !place.display_name.isBlank();
        boolean hasAddress = !address.isEmpty();
        if (!hasDisplayName && !hasAddress) {
            throw new OsmNodeMissingFieldsException(nodeId);
        }

        // domain construction of OsmNode
        // public existing constructor corresponding :
        // OsmNode(Long nodeId, String displayName, Double lat, Double lon, Map<String,String> address)
        return new OsmNode(nodeId, place.display_name, lat, lon, address);
    }
}
