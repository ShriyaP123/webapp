package edu.northeastern.cloudnativeapp.dto;

import edu.northeastern.cloudnativeapp.entity.SyllabusEntity;

import java.time.OffsetDateTime;

public class SyllabusResponse {
    private String id;
    private String course_id;
    private String file_name;
    private String s3_bucket_name;
    private String s3_object_key;
    private String content_type;
    private Long file_size;
    private String url;
    private OffsetDateTime date_created;
    private OffsetDateTime date_updated;

    public static SyllabusResponse from(SyllabusEntity s) {
        SyllabusResponse r = new SyllabusResponse();
        r.id = s.getId();
        r.course_id = s.getCourseId();
        r.file_name = s.getFileName();
        r.s3_bucket_name = s.getS3BucketName();
        r.s3_object_key = s.getS3ObjectKey();
        r.content_type = s.getContentType();
        r.file_size = s.getFileSize();
        r.url = s.getUrl();
        r.date_created = s.getDateCreated();
        r.date_updated = s.getDateUpdated();
        return r;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCourse_id() {
        return course_id;
    }

    public void setCourse_id(String course_id) {
        this.course_id = course_id;
    }

    public String getFile_name() {
        return file_name;
    }

    public void setFile_name(String file_name) {
        this.file_name = file_name;
    }

    public String getS3_bucket_name() {
        return s3_bucket_name;
    }

    public void setS3_bucket_name(String s3_bucket_name) {
        this.s3_bucket_name = s3_bucket_name;
    }

    public String getS3_object_key() {
        return s3_object_key;
    }

    public void setS3_object_key(String s3_object_key) {
        this.s3_object_key = s3_object_key;
    }

    public String getContent_type() {
        return content_type;
    }

    public void setContent_type(String content_type) {
        this.content_type = content_type;
    }

    public Long getFile_size() {
        return file_size;
    }

    public void setFile_size(Long file_size) {
        this.file_size = file_size;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public OffsetDateTime getDate_created() {
        return date_created;
    }

    public void setDate_created(OffsetDateTime date_created) {
        this.date_created = date_created;
    }

    public OffsetDateTime getDate_updated() {
        return date_updated;
    }

    public void setDate_updated(OffsetDateTime date_updated) {
        this.date_updated = date_updated;
    }
}
