package com.medicinalplants.agents;

import com.medicinalplants.dto.PlantSearchResultDTO;
import com.medicinalplants.services.PlantMetadataService;
import com.medicinalplants.services.PlantSearchService;
import com.medicinalplants.services.SearchHistoryService;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;

import java.util.ArrayList;
import java.util.List;

public class RecommendationAgent extends Agent {

    private PlantSearchService plantSearchService;
    private PlantMetadataService plantMetadataService;
    private SearchHistoryService searchHistoryService;

    @Override
    protected void setup() {
        System.out.println("[RecommendationAgent] Стартиран: " + getLocalName());
        plantSearchService   = (PlantSearchService) getArguments()[0];
        plantMetadataService = (PlantMetadataService) getArguments()[1];
        searchHistoryService = (SearchHistoryService) getArguments()[2];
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

            String userIdStr = parts[1].trim();
            String target = parts[2].trim();

            Long userId = null;
            if (!userIdStr.equalsIgnoreCase("null") && !userIdStr.isBlank()) {
                try {
                    userId = Long.parseLong(userIdStr);
                } catch (NumberFormatException ignored) {

                }
            }

            List<String> allSymptoms = plantSearchService.getAllSymptoms();
            List<String> allDiseases = plantSearchService.getAllDiseases();

            boolean exactSymptom = allSymptoms.stream().anyMatch(s -> s.equalsIgnoreCase(target));
            boolean exactDisease = allDiseases.stream().anyMatch(d -> d.equalsIgnoreCase(target));

            List<PlantSearchResultDTO> combined = new ArrayList<>();
            List<String> recognizedTerms = new ArrayList<>();

            if (exactSymptom || exactDisease) {
                recognizedTerms.add(target);
                if (exactSymptom) mergeUnique(combined, plantSearchService.findBySymptom(target));
                if (exactDisease) mergeUnique(combined, plantSearchService.findByDisease(target));
            } else {
                List<String> foundSymptoms = plantSearchService.extractRecognizedSymptoms(target);
                List<String> foundDiseases = plantSearchService.extractRecognizedDiseases(target);

                recognizedTerms.addAll(foundSymptoms);
                recognizedTerms.addAll(foundDiseases);

                for (String s : foundSymptoms) mergeUnique(combined, plantSearchService.findBySymptom(s));
                for (String d : foundDiseases) mergeUnique(combined, plantSearchService.findByDisease(d));
            }

            searchHistoryService.save("RECOMMEND", target, combined.size(), userId);

            if (recognizedTerms.isEmpty()) {
                return "ПРЕПОРЪКА_НЕРАЗПОЗНАТО:Не разпознах познати симптоми или заболявания в текста. "
                        + "Опитайте с по-конкретни термини като кашлица, главоболие или безсъние.";
            }

            if (combined.isEmpty()) {
                return "ПРЕПОРЪКА_ПРАЗНО:" + String.join(", ", recognizedTerms);
            }

            StringBuilder sb = new StringBuilder("ПРЕПОРЪКА:");
            sb.append(String.join(",", recognizedTerms)).append(";;");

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

        private void mergeUnique(List<PlantSearchResultDTO> target, List<PlantSearchResultDTO> toAdd) {
            for (PlantSearchResultDTO p : toAdd) {
                boolean exists = target.stream().anyMatch(c -> c.getName().equals(p.getName()));
                if (!exists) target.add(p);
            }
        }
    }

    @Override
    protected void takeDown() {
        System.out.println("[RecommendationAgent] Спрян.");
    }
}