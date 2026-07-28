package com.medicinalplants.agents;

import com.medicinalplants.services.AgentResponseBridge;
import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;
import org.springframework.context.ApplicationContext;

public class UserAgent extends Agent {

    private AgentResponseBridge responseBridge;

    @Override
    protected void setup() {
        System.out.println("[UserAgent] Стартиран: " + getLocalName());

        Object[] args = getArguments();
        if (args != null && args.length > 0
                && args[0] instanceof ApplicationContext ctx) {
            responseBridge = ctx.getBean(AgentResponseBridge.class);
        }

        setEnabledO2ACommunication(true, 0);
        addBehaviour(new O2AReceiverBehaviour());
        addBehaviour(new RequestHandlerBehaviour());
    }

    private class O2AReceiverBehaviour extends CyclicBehaviour {
        @Override
        public void action() {
            ACLMessage msg = (ACLMessage) myAgent.getO2AObject();
            if (msg != null) {
                myAgent.send(msg);
            } else {
                block(100);
            }
        }
    }

    private class RequestHandlerBehaviour extends CyclicBehaviour {
        @Override
        public void action() {
            MessageTemplate mt = MessageTemplate.MatchPerformative(
                    ACLMessage.REQUEST);
            ACLMessage msg = myAgent.receive(mt);

            if (msg != null) {
                String content = msg.getContent();
                String conversationId = msg.getConversationId();
                System.out.println("[UserAgent] Получена заявка: " + content);

                String targetAgent;
                if (content.startsWith("SEARCH:")) {
                    targetAgent = "SearchAgent";
                } else if (content.startsWith("RECOMMEND:")) {
                    targetAgent = "RecommendationAgent";
                } else if (content.startsWith("ONTOLOGY:")) {
                    targetAgent = "OntologyAgent";
                } else {
                    if (responseBridge != null) {
                        responseBridge.completeRequest(conversationId,
                                "Непозната команда: " + content);
                    }
                    return;
                }

                ACLMessage fwd = new ACLMessage(ACLMessage.REQUEST);
                fwd.addReceiver(new AID(targetAgent, AID.ISLOCALNAME));
                fwd.setContent(content);
                fwd.setConversationId(conversationId);
                System.out.println("[UserAgent] Препратено към "
                        + targetAgent + ": " + content);
                myAgent.send(fwd);

                MessageTemplate replyTpl = MessageTemplate.and(
                        MessageTemplate.MatchConversationId(conversationId),
                        MessageTemplate.MatchPerformative(ACLMessage.INFORM));
                ACLMessage reply = myAgent.blockingReceive(replyTpl, 7000);

                String result = reply != null
                        ? reply.getContent()
                        : "Timeout — няма отговор от " + targetAgent;

                System.out.println("[UserAgent] Отговор: " + result);

                if (responseBridge != null) {
                    responseBridge.completeRequest(conversationId, result);
                }

            } else {
                block();
            }
        }
    }

    @Override
    protected void takeDown() {
        System.out.println("[UserAgent] Спрян.");
    }
}