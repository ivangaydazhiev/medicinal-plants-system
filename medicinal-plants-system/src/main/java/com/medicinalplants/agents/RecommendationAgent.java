package com.medicinalplants.agents;

import com.medicinalplants.dto.PlantSearchResultDTO;
import com.medicinalplants.services.PlantMetadataService;
import com.medicinalplants.services.PlantSearchService;
import com.medicinalplants.services.SearchHistoryService;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;
import com.medicinalplants.models.User;
import com.medicinalplants.repositories.UserRepository;

import java.util.ArrayList;
import java.util.List;

public class RecommendationAgent extends Agent {

    private PlantSearchService plantSearchService;
    private PlantMetadataService plantMetadataService;
    private SearchHistoryService searchHistoryService;

    private UserRepository userRepository;

    @Override
    protected void setup() {
        System.out.println("[RecommendationAgent] Стартиран: " + getLocalName());
        plantSearchService   = (PlantSearchService) getArguments()[0];
        plantMetadataService = (PlantMetadataService) getArguments()[1];
        searchHistoryService = (SearchHistoryService) getArguments()[2];
        userRepository = (UserRepository) getArguments()[3];
        addBehaviour(new RecommendBehaviour());
    }

    private class RecommendBehaviour extends CyclicBehaviour {

        @Override
        public void action() {
            MessageTemplate mt = MessageTemplate.MatchPerformative(ACLMessage.REQUEST);
            ACLMessage msg = myAgent.receive(mt);

            if (msg != null) {
                String content = msg.getContent();
                System.out.println("[RecommendationAgent] Получена заявка: " + content);

                String result = buildRecommendation(content);

                ACLMessage reply = msg.createReply();
                reply.setPerformative(ACLMessage.INFORM);
                reply.setContent(result);
                myAgent.send(reply);
                System.out.println("[RecommendationAgent] Изпратена препоръка.");
            } else {
                block();
            }
        }

        private String buildRecommendation(String content) {
            String[] parts = content.split(":", 3);

            if (parts.length < 3) {
                return "ГРЕШКА: Невалиден формат.";
            }

            String userIdStr = parts[1];
            String target = parts[2];

            User user = null;
            if (!"null".equals(userIdStr)) {
                try {
                    Long userId = Long.parseLong(userIdStr);
                    user = userRepository.findById(userId).orElse(null);
                } catch (NumberFormatException e) {
                    // невалиден/липсващ userId — третираме заявката като анонимна
                }
            }

            List<PlantSearchResultDTO> bySymptom = plantSearchService.findBySymptom(target);
            List<PlantSearchResultDTO> byDisease = plantSearchService.findByDisease(target);

            List<PlantSearchResultDTO> combined = new ArrayList<>(bySymptom);
            for (PlantSearchResultDTO p : byDisease) {
                boolean exists = combined.stream()
                        .anyMatch(c -> c.getName().equals(p.getName()));
                if (!exists) combined.add(p);
            }

            searchHistoryService.save("RECOMMEND", target, combined.size(), user); // user може да е null — FK е nullable

            if (combined.isEmpty()) {
                return "ПРЕПОРЪКА: Няма намерени растения за: " + target;
            }

            StringBuilder sb = new StringBuilder("ПРЕПОРЪКА:");
            sb.append("За '").append(target).append("' препоръчваме:\n");

            for (PlantSearchResultDTO plant : combined) {
                sb.append("• ").append(plant.getName());
                if (plant.getLatinName() != null && !plant.getLatinName().isEmpty()) {
                    sb.append(" (").append(plant.getLatinName()).append(")");
                }
                if (plant.getDosage() != null && !plant.getDosage().isEmpty()) {
                    sb.append(" — доза: ").append(plant.getDosage());
                }
                if (plant.getPreparations() != null && !plant.getPreparations().isEmpty()) {
                    sb.append(" — начин: ").append(String.join(", ", plant.getPreparations()));
                }
                sb.append("\n");
            }

            sb.append("\nВнимание: Консултирайте се с лекар преди употреба!");
            return sb.toString();
        }

    }

    @Override
    protected void takeDown() {
        System.out.println("[RecommendationAgent] Спрян.");
    }
}