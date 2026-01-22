package org.example.server;

import org.example.protocol.DHCPMessage;
import org.example.protocol.DHCPMessageType;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.*;

public class DHCPServer {

    private Queue<String> availableIps = new LinkedList<>();
    private Map<String, String> assignedIps = new HashMap<>();

    public DHCPServer() {
        availableIps.add("192.168.1.100");
        availableIps.add("192.168.1.101");
        availableIps.add("192.168.1.102");
        availableIps.add("192.168.1.103");
    }

    public void start() throws IOException {
        ServerSocket serverSocket = new ServerSocket(5000);
        System.out.println("DHCP Server iniciado en el puerto 5000...");

        while (true) {
            Socket clientSocket = serverSocket.accept();
            new Thread(() -> handleClient(clientSocket)).start();
        }
    }

    private void handleClient(Socket socket) {
        try (
                ObjectInputStream in = new ObjectInputStream(socket.getInputStream());
                ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream())
        ) {
            DHCPMessage discover = (DHCPMessage) in.readObject();

            String ip;
            if (assignedIps.containsKey(discover.getClientId())) {
                ip = assignedIps.get(discover.getClientId());
            } else if (!availableIps.isEmpty()) {
                ip = availableIps.poll();
                assignedIps.put(discover.getClientId(), ip);
            } else {
                socket.close();
                return;
            }

            DHCPMessage offer = new DHCPMessage(
                    DHCPMessageType.OFFER,
                    discover.getClientId(),
                    ip
            );
            out.writeObject(offer);

            DHCPMessage request = (DHCPMessage) in.readObject();

            DHCPMessage ack = new DHCPMessage(
                    DHCPMessageType.ACK,
                    request.getClientId(),
                    request.getIpAddress()
            );
            out.writeObject(ack);

            System.out.println("IP asignada a " + request.getClientId() + ": " + ip);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) throws IOException {
        new DHCPServer().start();
    }
}


