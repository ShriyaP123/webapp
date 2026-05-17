package edu.northeastern.cloudnativeapp.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class NetworkInterface {
    @JsonProperty("private_ip")
    private String privateIp;

    @JsonProperty("public_ip")
    private String publicIp;

    @JsonProperty("network")
    private String network;

    // Constructor, getters, setters

    public NetworkInterface(String privateIp, String publicIp, String network) {
        this.privateIp = privateIp;
        this.publicIp = publicIp;
        this.network = network;
    }

    public String getPrivateIp() {
        return privateIp;
    }

    public void setPrivateIp(String privateIp) {
        this.privateIp = privateIp;
    }

    public String getPublicIp() {
        return publicIp;
    }

    public void setPublicIp(String publicIp) {
        this.publicIp = publicIp;
    }

    public String getNetwork() {
        return network;
    }

    public void setNetwork(String network) {
        this.network = network;
    }
}
