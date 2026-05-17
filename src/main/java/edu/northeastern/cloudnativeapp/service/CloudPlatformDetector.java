package edu.northeastern.cloudnativeapp.service;

import org.springframework.stereotype.Service;
import java.net.HttpURLConnection;
import java.net.URL;

@Service
public class CloudPlatformDetector {

    private static final int TIMEOUT_MS = 2000; // 2 second timeout
    private String detectedPlatform = null;

    public String detectPlatform() {
        // Cache the detection result
        if (detectedPlatform != null) {
            return detectedPlatform;
        }

        // Try GCP first
        if (isGCP()) {
            detectedPlatform = "gcp";
            return detectedPlatform;
        }

        // Try AWS
        if (isAWS()) {
            detectedPlatform = "aws";
            return detectedPlatform;
        }

        // No supported platform detected
        detectedPlatform = "none";
        return detectedPlatform;
    }

    private boolean isGCP() {
        try {
            URL url = new URL("http://metadata.google.internal/computeMetadata/v1/");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(TIMEOUT_MS);
            conn.setReadTimeout(TIMEOUT_MS);
            conn.setRequestProperty("Metadata-Flavor", "Google");

            int responseCode = conn.getResponseCode();
            conn.disconnect();
            return responseCode == 200;
        } catch (Exception e) {
            return false;
        }
    }

    private boolean isAWS() {
        try {
            // Try IMDSv2 token-based approach
            URL tokenUrl = new URL("http://169.254.169.254/latest/api/token");
            HttpURLConnection tokenConn = (HttpURLConnection) tokenUrl.openConnection();
            tokenConn.setRequestMethod("PUT");
            tokenConn.setConnectTimeout(TIMEOUT_MS);
            tokenConn.setReadTimeout(TIMEOUT_MS);
            tokenConn.setRequestProperty("X-aws-ec2-metadata-token-ttl-seconds", "21600");

            int tokenResponse = tokenConn.getResponseCode();
            tokenConn.disconnect();

            if (tokenResponse == 200) {
                return true;
            }

            // Fallback to IMDSv1
            URL url = new URL("http://169.254.169.254/latest/meta-data/");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(TIMEOUT_MS);
            conn.setReadTimeout(TIMEOUT_MS);

            int responseCode = conn.getResponseCode();
            conn.disconnect();
            return responseCode == 200;
        } catch (Exception e) {
            return false;
        }
    }
}
