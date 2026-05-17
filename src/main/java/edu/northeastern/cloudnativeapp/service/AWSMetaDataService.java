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
public class AWSMetaDataService {

    private static final String METADATA_URL = "http://169.254.169.254/latest/meta-data";
    private static final int TIMEOUT_MS = 5000;
    private String token = null;

    private String getToken() throws Exception {
        if (token != null) return token;

        URL url = new URL("http://169.254.169.254/latest/api/token");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("PUT");
        conn.setConnectTimeout(TIMEOUT_MS);
        conn.setReadTimeout(TIMEOUT_MS);
        conn.setRequestProperty("X-aws-ec2-metadata-token-ttl-seconds", "21600");

        BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        token = reader.readLine();
        reader.close();
        conn.disconnect();

        return token;
    }

    private String getMetadata(String path) throws Exception {
        URL url = new URL(METADATA_URL + path);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(TIMEOUT_MS);
        conn.setReadTimeout(TIMEOUT_MS);

        try {
            String sessionToken = getToken();
            conn.setRequestProperty("X-aws-ec2-metadata-token", sessionToken);
        } catch (Exception e) {
            // Fallback to IMDSv1
        }

        BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        StringBuilder response = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            response.append(line).append("\n");
        }
        reader.close();
        conn.disconnect();

        return response.toString().trim();
    }

    public String getInstanceId() throws Exception {
        return getMetadata("/instance-id");
    }

    public String getRegion() throws Exception {
        return getMetadata("/placement/availability-zone");
    }

    public String getMachineType() throws Exception {
        return getMetadata("/instance-type");
    }

    public List<NetworkInterface> getNetworkInterfaces() throws Exception {
        List<NetworkInterface> interfaces = new ArrayList<>();

        String macs = getMetadata("/network/interfaces/macs/");
        String[] macAddresses = macs.split("\n");

        for (String mac : macAddresses) {
            if (mac.trim().isEmpty()) continue;

            String privateIp = getMetadata("/network/interfaces/macs/" + mac + "local-ipv4s");
            String vpcId = getMetadata("/network/interfaces/macs/" + mac + "vpc-id");

            String publicIp = null;
            try {
                publicIp = getMetadata("/network/interfaces/macs/" + mac + "public-ipv4s");
            } catch (Exception e) {
                // No public IP
            }

            interfaces.add(new NetworkInterface(privateIp, publicIp, vpcId));
        }

        return interfaces;
    }
}
