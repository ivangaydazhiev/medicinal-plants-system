package com.medicinalplants.agents;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.medicinalplants.dto.PlantSearchResultDTO;
import com.medicinalplants.services.PlantSearchService;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;

import java.util.List;

public class SearchAgent extends Agent {

    private PlantSearchService plantSearchService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void setup() {
        System.out.println("[SearchAgent] Стартиран: " + getLocalName());
        plantSearchService = (PlantSearchService) getArguments()[0];
        addBehaviour(new SearchBehaviour());
    }

    private class SearchBehaviour extends CyclicBehaviour {

        @Override
        public void action() {
            MessageTemplate mt = MessageTemplate.MatchPerformative(ACLMessage.REQUEST);
            ACLMessage msg = myAgent.receive(mt);

            if (msg != null) {
                String content = msg.getContent();
                System.out.println("[SearchAgent] Получена заявка: " + content);

                String result = processSearch(content);

                ACLMessage reply = msg.createReply();
                reply.setPerformative(ACLMessage.INFORM);
                reply.setContent(result);
                System.out.println("[SearchAgent] Изпратен отговор.");
                myAgent.send(reply);
            } else {
                block();
            }
        }

        private String processSearch(String content) {
            String[] parts = content.split(":", 3);
            if (parts.length < 3) {
                return "ГРЕШКА: Невалиден формат.";
            }

            String type  = parts[1].toLowerCase();
            String value = parts[2];

            List<PlantSearchResultDTO> results = switch (type) {
                case "symptom"  -> plantSearchService.findBySymptom(value);
                case "disease"  -> plantSearchService.findByDisease(value);
                case "region"   -> plantSearchService.findByRegion(value);
                case "property" -> plantSearchService.findByProperty(value);
                case "conservation" -> plantSearchService.findByConservationStatus(value);
                case "toxic" -> plantSearchService.findToxicPlants();
                case "symptom_disease" -> {
                    String[] combo = value.split("\\|", -1);
                    String symptom = combo.length > 0 ? combo[0] : "";
                    String disease = combo.length > 1 ? combo[1] : "";
                    yield plantSearchService.findBySymptomAndDisease(symptom, disease);
                }
                default -> List.of();
            };

            try {
                return "RESULTS_JSON:" + objectMapper.writeValueAsString(results);
            } catch (Exception e) {
                return "ГРЕШКА: Неуспешно сериализиране на резултатите: " + e.getMessage();
            }
        }
    }

    @Override
    protected void takeDown() {
        System.out.println("[SearchAgent] Спрян.");
    }
}