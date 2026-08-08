package com.medicinalplants.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.medicinalplants.dto.PlantAddRequestDTO;
import jade.core.AID;
import jade.lang.acl.ACLMessage;
import jade.wrapper.AgentContainer;
import jade.wrapper.AgentController;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Service
public class AgentCommunicationService {

    private final AgentContainer agentContainer;
    private final AgentResponseBridge responseBridge;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public AgentCommunicationService(AgentContainer agentContainer,
                                     AgentResponseBridge responseBridge) {
        this.agentContainer = agentContainer;
        this.responseBridge = responseBridge;
    }

    public String sendOntologyAddRequest(PlantAddRequestDTO request) {
        try {
            String json = objectMapper.writeValueAsString(request);
            return sendToUserAgent("ONTOLOGY:ADD:" + json);
        } catch (Exception e) {
            return "ГРЕШКА: Неуспешно сериализиране на заявката: " + e.getMessage();
        }
    }

    public String sendOntologyDeleteRequest(String name) {
        return sendToUserAgent("ONTOLOGY:DELETE:" + name);
    }

    public String sendSearchRequest(String type, String value) {
        return sendToUserAgent("SEARCH:" + type + ":" + value);
    }

    public String sendRecommendRequest(String symptom, Long userId) {
        return sendToUserAgent( "RECOMMEND:" + userId + ":" + symptom );
    }

    private String sendToUserAgent(String content) {
        try {
            String conversationId = UUID.randomUUID().toString();
            CompletableFuture<String> future = responseBridge.register(conversationId);

            AgentController userAgentCtrl = agentContainer.getAgent("UserAgent");
            ACLMessage msg = new ACLMessage(ACLMessage.REQUEST);
            msg.addReceiver(new AID("UserAgent", AID.ISLOCALNAME));
            msg.setContent(content);
            msg.setConversationId(conversationId);
            userAgentCtrl.putO2AObject(msg, AgentController.ASYNC);

            return future.get();
        } catch (Exception e) {
            return "Грешка: " + e.getMessage();
        }
    }
}