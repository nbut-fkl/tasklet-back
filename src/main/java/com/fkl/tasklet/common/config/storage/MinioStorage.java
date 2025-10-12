package com.fkl.tasklet.common.config.storage;

import io.minio.*;
import io.minio.messages.DeleteObject;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.LinkedList;
import java.util.List;

@Configuration
@ConditionalOnProperty(name = "tasklet.storage-type", havingValue = "minio")
@Slf4j
public class MinioStorage implements Storage {

    private static MinioClient minioClient;

    public static String endpoint;
    private static String bucketName;
    private static String accessKey;
    private static String secretKey;
    private static final String SEPARATOR = "/";

    public MinioStorage() {
    }

    public MinioStorage(String endpoint, String accessKey, String secretKey, String bucketName) {
        MinioStorage.endpoint = endpoint;
        MinioStorage.accessKey = accessKey;
        MinioStorage.secretKey = secretKey;
        MinioStorage.bucketName = bucketName;
        createMinioClient();
    }

    public void createMinioClient() {
        try {
            if (null == minioClient) {
                log.info("开始创建 MinioClient...");
                minioClient = MinioClient
                        .builder()
                        .endpoint(endpoint)
                        .credentials(accessKey, secretKey)
                        .build();
                createRootDir(bucketName);
                log.info("创建完毕 MinioClient...");
            }
        } catch (Exception e) {
            log.error("MinIO服务器异常：{}", e);
        }
    }

    @Override
    public String getBasisUrl() {
        return endpoint + SEPARATOR + bucketName + SEPARATOR;
    }

    @Override
    public void createRootDir(String dirName) {
        if (!isDirExist(dirName)) {
            try {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(dirName).build());
            } catch (Exception e) {
                throw new RuntimeException(e.getLocalizedMessage());
            }
        }
    }

    @Override
    public boolean isDirExist(String dirName) {
        try {
            return minioClient.bucketExists(BucketExistsArgs.builder().bucket(dirName).build());
        } catch (Exception e) {
            throw new RuntimeException(e.getLocalizedMessage());
        }
    }

    @Override
    public void deleteDir(String dirName) {
        try {
            minioClient.removeBucket(RemoveBucketArgs.builder().bucket(dirName).build());
        } catch (Exception e) {
            throw new RuntimeException(e.getLocalizedMessage());
        }
    }

    @Override
    public boolean isFileExist(String dirName, String fileName) {
        boolean exist = true;
        try {
            minioClient.statObject(StatObjectArgs.builder().bucket(dirName).object(fileName).build());
        } catch (Exception e) {
            exist = false;
        }
        return exist;
    }

    @Override
    public InputStream getObject(String dirName, String fileName) {
        try {
            return minioClient.getObject(GetObjectArgs.builder().bucket(dirName).object(fileName).build());
        } catch (Exception e) {
            throw new RuntimeException(e.getLocalizedMessage());
        }
    }

    @Override
    public void uploadFile(String dirName, MultipartFile file, String fileName, String contentType) {
        try {
            InputStream inputStream = file.getInputStream();
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(dirName)
                            .object(fileName)
                            .contentType(contentType)
                            .stream(inputStream, inputStream.available(), -1)
                            .build());
        } catch (Exception e) {
            throw new RuntimeException(e.getLocalizedMessage());
        }
    }

    @Override
    public void uploadFile(String dirName, String fileName, String localFileUrl) {
        try {
            minioClient.uploadObject(
                    UploadObjectArgs.builder()
                            .bucket(dirName)
                            .object(fileName)
                            .filename(localFileUrl)
                            .build());
        } catch (Exception e) {
            throw new RuntimeException(e.getLocalizedMessage());
        }
    }

    @Override
    public void uploadFile(String dirName, String fileName, InputStream inputStream) {
        try {
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(dirName)
                            .object(fileName)
                            .stream(inputStream, inputStream.available(), -1)
                            .build());
        } catch (Exception e) {
            throw new RuntimeException(e.getLocalizedMessage());
        }
    }

    @Override
    public void downloadFile(String dirName, String fileName, String url) {
        try {
            OkHttpClient client = new OkHttpClient();
            Request request = new Request.Builder()
                    .url(url)
                    .build();

            Response response = client.newCall(request).execute();
            InputStream inputStream = response.body().byteStream();
            uploadFile(dirName, fileName, inputStream);
        }catch (Exception e){
            throw new RuntimeException(e.getLocalizedMessage());
        }
    }

    @Override
    public void copyFile(String dirName, String fileName, String srcDirName, String srcFileName) {
        try {
            minioClient.copyObject(
                    CopyObjectArgs.builder()
                            .source(CopySource.builder().bucket(dirName).object(fileName).build())
                            .bucket(srcDirName)
                            .object(srcFileName)
                            .build());
        }catch (Exception e){
            throw new RuntimeException(e.getLocalizedMessage());
        }
    }

    @Override
    public void deleteFile(String dirName, String fileName) {
        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(dirName)
                            .object(fileName)
                            .build());
        }catch (Exception e){
            throw new RuntimeException(e.getLocalizedMessage());
        }
    }

    @Override
    public void deleteFiles(String dirName, List<String> fileNames) {
        List<DeleteObject> objects = new LinkedList<>();
        fileNames.forEach(s -> {
            objects.add(new DeleteObject(s));
            try {
                deleteFile(dirName, s);
            } catch (Exception e) {
                log.error("批量删除失败！error:{}", e);
            }
        });
    }
}
