package edu.northeastern.cloudnativeapp.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

import java.io.IOException;
import java.util.UUID;

@Service
public class S3Service {

    private final S3Client s3Client;

    @Value("${aws.s3.bucket-name}")
    private String bucketName;

    public S3Service(S3Client s3Client) {
        this.s3Client = s3Client;
    }

    public String uploadFile(String courseId, MultipartFile file) throws IOException {
        String uniqueId = UUID.randomUUID().toString();
        String key = courseId + "/" + uniqueId + "/" + file.getOriginalFilename();

        // Fix 1: Read bytes ONCE into a variable
        // Calling file.getBytes() twice can cause issues with some MultipartFile
        // implementations where the stream is consumed after first read
        byte[] fileBytes = file.getBytes();

        s3Client.putObject(
                PutObjectRequest.builder()
                        .bucket(bucketName)
                        .key(key)
                        .contentType(file.getContentType())
                        // Fix 2: Add contentLength explicitly from actual bytes
                        // Without this, AWS SDK may throw SdkClientException
                        // or send incorrect Content-Length header causing upload failure
                        .contentLength((long) fileBytes.length)
                        .build(),
                RequestBody.fromBytes(fileBytes)
        );

        return key;
    }

    public void deleteFile(String key) {
        s3Client.deleteObject(
                DeleteObjectRequest.builder()
                        .bucket(bucketName)
                        .key(key)
                        .build()
        );
    }

    public String getFileUrl(String key) {
        return "https://" + bucketName + ".s3.amazonaws.com/" + key;
    }

    public String getBucketName() {
        return bucketName;
    }
}