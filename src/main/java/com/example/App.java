package com.example;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import com.corundumstudio.socketio.Configuration;
import com.corundumstudio.socketio.SocketIOClient;
import com.corundumstudio.socketio.SocketIOServer;
import com.corundumstudio.socketio.listener.ConnectListener;
import com.google.gson.Gson;

/**
 * Hello world!
 */
public class App {

    final static List<Offer> offers = new ArrayList<>();
    final static ConcurrentHashMap<String, SocketIOClient> connectedSockets = new ConcurrentHashMap<>();

    final static Gson gson = new Gson();

    public static void main(String[] args) {
        System.out.println("Hello World!");

        Configuration config = new Configuration();
        config.setHostname("localhost");
        config.setPort(9191);

        SocketIOServer server = new SocketIOServer(config);
        server.addConnectListener(new ConnectListener() {
            @Override
            public void onConnect(SocketIOClient client) {
                System.out.printf("Client connected from %s\n", client.getRemoteAddress());
                
                String username = client.getHandshakeData().getSingleUrlParam("username");
                String password = client.getHandshakeData().getSingleUrlParam("password");

                connectedSockets.put(username, client);

                if (offers.isEmpty() == false) {
                    client.sendEvent("available-offers", offers);
                }
            }
        });

        server.addEventListener("new-offer", String.class, (client, data, request) -> {
            String username = client.getHandshakeData().getSingleUrlParam("username");
            System.out.println("Receiving new offer " + username);
            Offer offer = new Offer();
            offer.setOffererUsername(username);
            offer.setOffer(data);
            offers.add(offer);

            // broadcast event
            Offer sendOffer = offers.get(offers.size() - 1);
            String offerJson = gson.toJson(sendOffer);
            // connectedSockets.entrySet().stream().filter((entry) -> entry.getKey().contains(username) == false).forEach((entry) -> {
            //     server.getClient(entry.getValue().getSessionId()).sendEvent("new-offer-awaiting", offerJson);
            // });
            client.getNamespace().getBroadcastOperations().sendEvent("new-offer-awaiting", offerJson);
        });

        server.addEventListener("new-ice-candidates", String.class, (client, message, request) -> {
            NewIceCandidate nic = gson.fromJson(message, NewIceCandidate.class);
            if (nic.isDidIOffer()) {

                Offer foundOffer = null;
                System.out.println("offerer username: " + nic.getIceUsername());
                for (Offer o : offers) {
                    System.out.println("offer o: " + o.getOffererUsername());
                    if (o.getOffererUsername().contains(nic.getIceUsername())) {
                        foundOffer = o;
                        break;
                    }
                }

                if (foundOffer != null) {
                    foundOffer.getOffererIceCandidates().add(nic.getIceCandidate());
                                        System.out.println("Receiving new ice candidates11222");

                    if (foundOffer.getAnswererUsername() != null) {
                                            System.out.println("Receiving new ice candidates11");
                        SocketIOClient socketSendTo = connectedSockets.get(foundOffer.getAnswererUsername());
                        if (socketSendTo != null) {
                            server.getClient(socketSendTo.getSessionId()).sendEvent("receive-ice-candidates", nic.getIceCandidate());
                        }
                                            System.out.println("Receiving new ice candidates11222333");
                    }

                    System.out.println("Received ice candidate from offerer ");
                }

            } else {
                Offer foundOffer = null;
                for (Offer o : offers) {
                    if (o.getAnswererUsername().equals(nic.getIceUsername())) {
                        foundOffer = o;
                        break;
                    }
                }
                SocketIOClient socketSendTo = connectedSockets.get(foundOffer.getOffererUsername());
                if (socketSendTo != null) {
                    server.getClient(socketSendTo.getSessionId()).sendEvent("receive-ice-candidates", nic.getIceCandidate());
                }
            }
        });

        server.addEventListener("push-answerer-offer", String.class, (client, message, request) -> {
            System.out.println("Receiving push from answerer " + message);
            String username = client.getHandshakeData().getSingleUrlParam("username");
            System.out.println("Receiving push from answerer 111");
            Offer offer = gson.fromJson(message, Offer.class);
            System.out.println("Receiving push from answerer 222");
            SocketIOClient socketToAnswer = connectedSockets.get(offer.getOffererUsername());
            System.out.println("Receiving push from answerer 333");
            if (socketToAnswer == null) {
                System.out.println("socketToAnswer is null");
                return;
            }

            UUID socketIdToAnswer = socketToAnswer.getSessionId();

            Offer offerToUpdate = null;
            System.out.println("socketToAnswer offererName " + offer.getOffererUsername());
            for (Offer o : offers) {
                System.out.println("socketToAnswer ooo offererName " + o.getOffererUsername());
                if (o.getOffererUsername().equals(offer.getOffererUsername())) {
                    offerToUpdate = o;
                    break;
                }
            }

            if (offerToUpdate == null) {
                System.out.println("socketToAnswer is null offer null");
                return;
            }

            System.out.println("Pushing ice candidates");
            request.sendAckData(offerToUpdate.getOffererIceCandidates());
            offerToUpdate.setAnswererUsername(username);
            offerToUpdate.setAnswerer(offer.getAnswerer());
            server.getClient(socketIdToAnswer).sendEvent("answer-response", offerToUpdate);

        });

        server.addEventListener("die", String.class, (client, message, request) -> {
           System.out.println("Dying...");
           server.stop(); 
           System.exit(-1);
        });

        server.start();

    }
}
