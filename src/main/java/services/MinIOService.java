package services;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.amazonaws.services.s3.model.S3Object;

import javax.inject.Inject;
import java.io.ByteArrayInputStream;
import java.net.URL;
import java.util.Date;
import java.util.UUID;

public class MinIOService {
    private static final String BUCKET = "imports";

    @Inject
    private AmazonS3 s3;

    public String upload(byte[] data, String originalName) {
        String key = UUID.randomUUID() + "_" + originalName;

        ByteArrayInputStream bais = new ByteArrayInputStream(data);
        ObjectMetadata meta = new ObjectMetadata();
        meta.setContentLength(data.length);

        s3.putObject(BUCKET, key, bais, meta);
        return key;
    }

    public void delete(String key) {
        s3.deleteObject(BUCKET, key);
    }

    public URL generateDownloadUrl(String key) {
        Date expiration = new Date();
        expiration.setTime(expiration.getTime() + 3600_000);
        return s3.generatePresignedUrl(BUCKET, key, expiration);
    }

    public S3Object getObject(String key) {
        return s3.getObject(BUCKET, key);
    }
}
