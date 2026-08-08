package com.medicinalplants.agents;

import com.medicinalplants.services.OntologyManipulationService;
import com.medicinalplants.services.PlantMetadataService;
import com.medicinalplants.services.PlantSearchService;
import com.medicinalplants.services.SearchHistoryService;
import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.core.Runtime;
import jade.wrapper.AgentContainer;
import jade.wrapper.AgentController;
import org.springframework.context.ApplicationContext;
import com.medicinalplants.repositories.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JadeConfig {

    private final PlantSearchService plantSearchService;
    private final PlantMetadataService plantMetadataService;
    private final OntologyManipulationService ontologyManipulationService;
    private final SearchHistoryService searchHistoryService;
    private final ApplicationContext applicationContext;
    private final UserRepository userRepository;

    public JadeConfig(PlantSearchService plantSearchService,
                      PlantMetadataService plantMetadataService,
                      OntologyManipulationService ontologyManipulationService,
                      SearchHistoryService searchHistoryService,
                      UserRepository userRepository,
                      ApplicationContext applicationContext) {
        this.plantSearchService = plantSearchService;
        this.plantMetadataService = plantMetadataService;
        this.ontologyManipulationService = ontologyManipulationService;
        this.searchHistoryService = searchHistoryService;
        this.userRepository = userRepository;
        this.applicationContext = applicationContext;
    }

    @Bean
    public AgentContainer agentContainer() throws Exception {
        Runtime rt = Runtime.instance();
        rt.setCloseVM(false);

        Profile profile = new ProfileImpl();
        profile.setParameter(Profile.MAIN, "true");
        profile.setParameter(Profile.GUI, "false");

        AgentContainer container = rt.createMainContainer(profile);

        AgentController searchAgent = container.createNewAgent(
                "SearchAgent",
                "com.medicinalplants.agents.SearchAgent",
                new Object[]{ plantSearchService });
        searchAgent.start();

        AgentController recommendationAgent = container.createNewAgent(
                "RecommendationAgent",
                "com.medicinalplants.agents.RecommendationAgent",
                new Object[]{
                        plantSearchService,
                        plantMetadataService,
                        searchHistoryService,
                        userRepository
                });
        recommendationAgent.start();

        AgentController ontologyAgent = container.createNewAgent(
                "OntologyAgent",
                "com.medicinalplants.agents.OntologyAgent",
                new Object[]{ ontologyManipulationService });
        ontologyAgent.start();

        AgentController userAgent = container.createNewAgent(
                "UserAgent",
                "com.medicinalplants.agents.UserAgent",
                new Object[]{ applicationContext });
        userAgent.start();

        return container;
    }
}