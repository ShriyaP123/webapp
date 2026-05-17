package edu.northeastern.cloudnativeapp.service;


import edu.northeastern.cloudnativeapp.dto.NetworkInterface;
import org.springframework.stereotype.Service;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

@Service
public class GCPMetaDataService {

    private static final String METADATA_URL = "http://metadata.google.internal/computeMetadata/v1";
    private static final int TIMEOUT_MS = 5000;

    private String getMetadata(String path) throws Exception {
        URL url = new URL(METADATA_URL + path);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(TIMEOUT_MS);
        conn.setReadTimeout(TIMEOUT_MS);
        conn.setRequestProperty("Metadata-Flavor", "Google");

        BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        StringBuilder response = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            response.append(line);
        }
        reader.close();
        conn.disconnect();

        return response.toString();
    }

    public String getInstanceId() throws Exception {
        return getMetadata("/instance/id");
    }

    public String getRegion() throws Exception {
        String zone = getMetadata("/instance/zone");
        // Extract zone from "projects/123456/zones/us-east1-b"
        return zone.substring(zone.lastIndexOf('/') + 1);
    }

    public String getMachineType() throws Exception {
        String machineType = getMetadata("/instance/machine-type");
        // Extract type from "projects/123456/machineTypes/e2-medium"
        return machineType.substring(machineType.lastIndexOf('/') + 1);
    }

    public List<NetworkInterface> getNetworkInterfaces() throws Exception {
        List<NetworkInterface> interfaces = new ArrayList<>();

        // Get number of interfaces
        String interfaceCount = getMetadata("/instance/network-interfaces/");
        String[] interfaceIndices = interfaceCount.split("\n");

        for (String index : interfaceIndices) {
            if (index.trim().isEmpty()) continue;

            String idx = index.replace("/", "");
            String privateIp = getMetadata("/instance/network-interfaces/" + idx + "/ip");
            String network = getMetadata("/instance/network-interfaces/" + idx + "/network");
            network = network.substring(network.lastIndexOf('/') + 1);

            String publicIp = null;
            try {
                publicIp = getMetadata("/instance/network-interfaces/" + idx + "/access-configs/0/external-ip");
            } catch (Exception e) {
                // No public IP assigned
            }

            interfaces.add(new NetworkInterface(privateIp, publicIp, network));
        }

        return interfaces;
    }
}
