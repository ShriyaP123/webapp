package edu.northeastern.cloudnativeapp.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.PublishRequest;
import software.amazon.awssdk.services.sns.model.PublishResponse;

@Service
public class SnsService {

    private static final Logger log = LoggerFactory.getLogger(SnsService.class);

    private final SnsClient snsClient;

    @Value("${SNS_TOPIC_ARN:#{null}}")
    private String snsTopicArn;

    public SnsService(SnsClient snsClient) {
        this.snsClient = snsClient;
    }

    public void publishUserCreated(String email, String token) {
        if (snsTopicArn == null || snsTopicArn.isBlank()) {
            log.warn("SNS_TOPIC_ARN not set — skipping SNS publish for {}", email);
            return;
        }

        // Build JSON message — Lambda will parse this
        String message = String.format(
                "{\"email\":\"%s\",\"token\":\"%s\"}", email, token
        );

        try {
            PublishRequest req = PublishRequest.builder()
                    .topicArn(snsTopicArn)
                    .message(message)
                    .subject("UserCreated")
                    .build();

            PublishResponse res = snsClient.publish(req);
            log.info("SNS message published for {} — messageId: {}", email, res.messageId());

        } catch (Exception e) {
            log.error("Failed to publish SNS message for {}: {}", email, e.getMessage(), e);
        }
    }
}