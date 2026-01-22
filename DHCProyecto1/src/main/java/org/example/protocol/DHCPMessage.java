package org.example.protocol;


import java.io.Serializable;

public class DHCPMessage implements Serializable {

    private DHCPMessageType type;
    private String clientId;
    private String ipAddress;

    public DHCPMessage(DHCPMessageType type, String clientId, String ipAddress) {
        this.type = type;
        this.clientId = clientId;
        this.ipAddress = ipAddress;
    }

    public DHCPMessageType getType() {
        return type;
    }

    public String getClientId() {
        return clientId;
    }

    public String getIpAddress() {
        return ipAddress;
    }
}