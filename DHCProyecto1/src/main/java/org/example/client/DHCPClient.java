package org.example.client;


import org.example.protocol.DHCPMessage;
import org.example.protocol.DHCPMessageType;

import java.io.*;
import java.net.Socket;

public class DHCPClient {

    private String clientId;

    public DHCPClient(String clientId) {
        this.clientId = clientId;
    }

    public void requestIp() {
        try (
                Socket socket = new Socket("localhost", 5000);
                ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                ObjectInputStream in = new ObjectInputStream(socket.getInputStream())
        ) {
            DHCPMessage discover = new DHCPMessage(
                    DHCPMessageType.DISCOVER,
                    clientId,
                    null
            );
            out.writeObject(discover);

            DHCPMessage offer = (DHCPMessage) in.readObject();

            DHCPMessage request = new DHCPMessage(
                    DHCPMessageType.REQUEST,
                    clientId,
                    offer.getIpAddress()
            );
            out.writeObject(request);

            DHCPMessage ack = (DHCPMessage) in.readObject();

            System.out.println("Cliente " + clientId +
                    " recibió IP: " + ack.getIpAddress());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        new DHCPClient("CLIENT-" + System.currentTimeMillis()).requestIp();
    }
}

