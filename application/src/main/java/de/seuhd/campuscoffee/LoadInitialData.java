package de.seuhd.campuscoffee;

import de.seuhd.campuscoffee.domain.model.Pos;
import de.seuhd.campuscoffee.domain.tests.TestFixtures;
import de.seuhd.campuscoffee.domain.ports.PosService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Component that loads initial data into the application when running in the "dev" profile.
 */
@Component
@RequiredArgsConstructor
@Slf4j
@Profile("dev")
class LoadInitialData implements InitializingBean {
    private static final Logger log = LoggerFactory.getLogger(LoadInitialData.class);

    private final PosService posService;

    LoadInitialData(PosService posService) {
        this.posService = posService;
    }

    @Override
    public void afterPropertiesSet() {
        log.info("Deleting existing data...");
        posService.clear();
        log.info("Loading initial data...");
        List<Pos> posList = TestFixtures.createPosFixtures(posService);
        log.info("Created {} POS.", posList.size());
        log.info("Initial data loaded successfully.");
    }
}