package com.medicinalplants.agents;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.medicinalplants.dto.PlantAddRequestDTO;
import com.medicinalplants.services.OntologyManipulationService;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;

public class OntologyAgent extends Agent {

    private OntologyManipulationService ontologyManipulationService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void setup() {
        System.out.println("[OntologyAgent] Стартиран: " + getLocalName());
        ontologyManipulationService =
                (OntologyManipulationService) getArguments()[0];
        addBehaviour(new OntologyBehaviour());
    }

    private class OntologyBehaviour extends CyclicBehaviour {

        @Override
        public void action() {
            MessageTemplate mt = MessageTemplate.MatchPerformative(
                    ACLMessage.REQUEST);
            ACLMessage msg = myAgent.receive(mt);

            if (msg != null) {
                String content = msg.getContent();
                System.out.println("[OntologyAgent] Получена заявка: "
                        + content);

                String result = processRequest(content);

                ACLMessage reply = msg.createReply();
                reply.setPerformative(ACLMessage.INFORM);
                reply.setContent(result);
                myAgent.send(reply);
            } else {
                block();
            }
        }

        private String processRequest(String content) {
            String[] parts = content.split(":", 3);
            if (parts.length < 3) {
                return "ГРЕШКА: Невалиден формат.";
            }

            String operation = parts[1].toUpperCase();
            String data      = parts[2];

            return switch (operation) {
                case "ADD"    -> handleAdd(data);
                case "DELETE" -> ontologyManipulationService.deletePlant(data);
                default       -> "ГРЕШКА: Непозната операция: " + operation;
            };
        }

        private String handleAdd(String json) {
            try {
                PlantAddRequestDTO request =
                        objectMapper.readValue(json, PlantAddRequestDTO.class);
                return ontologyManipulationService.addPlant(request);
            } catch (Exception e) {
                return "ГРЕШКА: Невалиден JSON: " + e.getMessage();
            }
        }
    }

    @Override
    protected void takeDown() {
        System.out.println("[OntologyAgent] Спрян.");
    }
}