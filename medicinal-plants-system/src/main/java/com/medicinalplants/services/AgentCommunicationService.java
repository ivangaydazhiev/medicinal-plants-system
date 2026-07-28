package com.medicinalplants.services;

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

    public AgentCommunicationService(AgentContainer agentContainer,
                                     AgentResponseBridge responseBridge) {
        this.agentContainer = agentContainer;
        this.responseBridge = responseBridge;
    }

    public String sendOntologyAddRequest(String name, String latinName,
                                         String familyName, String description, String bloomingPeriod,
                                         String dosage, String imageUrl) {
        String content = "ONTOLOGY:ADD:"
                + safe(name) + "|" + safe(latinName) + "|"
                + safe(familyName) + "|" + safe(description) + "|"
                + safe(bloomingPeriod) + "|" + safe(dosage) + "|"
                + safe(imageUrl);
        return sendToUserAgent(content);
    }

    private String safe(String s) {
        return s != null ? s.trim() : "";
    }

    public String sendOntologyDeleteRequest(String name) {
        return sendToUserAgent("ONTOLOGY:DELETE:" + name);
    }

    public String sendSearchRequest(String type, String value) {
        return sendToUserAgent("SEARCH:" + type + ":" + value);
    }

    public String sendRecommendRequest(String symptom) {
        return sendToUserAgent("RECOMMEND:" + symptom);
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