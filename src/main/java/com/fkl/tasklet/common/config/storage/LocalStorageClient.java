package com.fkl.tasklet.common.config.storage;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.*;
import java.util.List;

@Component
@ConditionalOnProperty(name = "tasklet.storage-type", havingValue = "local")
@Slf4j
public class LocalStorageClient implements StorageClient {

    @Value("${storage.dirName:tasklet}")
    private String localRootPath;

    @Value("${storage.resourceUrl}")
    private String resourceUrl;

    private Path rootPath;

    @PostConstruct
    public void init() {
        this.rootPath = Paths.get(localRootPath).toAbsolutePath().normalize();
        createRootDirIfNotExists();
    }

    private void createRootDirIfNotExists() {
        if (!Files.exists(rootPath)) {
            try {
                Files.createDirectories(rootPath);
            } catch (IOException e) {
                log.error("Failed to create root directory: {}", rootPath, e);
                throw new RuntimeException("LocalStorageClient root directory creation failed", e);
            }
        }
    }

    @Override
    public String getBasisUrl() {
        return resourceUrl;
    }

    @Override
    public void createRootDir(String dirName) {
        Path dirPath = resolveDirPath(dirName);
        if (!Files.exists(dirPath)) {
            try {
                Files.createDirectories(dirPath);
            } catch (IOException e) {
                log.error("Failed to create directory: {}", dirPath, e);
                throw new RuntimeException("Directory creation failed: " + dirName, e);
            }
        }
    }

    @Override
    public boolean isDirExist(String dirName) {
        Path dirPath = resolveDirPath(dirName);
        return Files.exists(dirPath) && Files.isDirectory(dirPath);
    }

    @Override
    public void deleteDir(String dirName) {
        Path dirPath = resolveDirPath(dirName);
        if (Files.exists(dirPath)) {
            try {
                // 递归删除目录
                Files.walk(dirPath)
                        .sorted((a, b) -> -a.compareTo(b)) // 先删子文件/目录
                        .forEach(path -> {
                            try {
                                Files.delete(path);
                            } catch (IOException e) {
                                log.warn("Failed to delete file/directory: {}", path, e);
                            }
                        });
            } catch (IOException e) {
                log.error("Error walking directory for deletion: {}", dirPath, e);
                throw new RuntimeException("Failed to delete directory: " + dirName, e);
            }
        }
    }

    @Override
    public boolean isFileExist(String dirName, String fileName) {
        Path filePath = resolveFilePath(dirName, fileName);
        return Files.exists(filePath) && Files.isRegularFile(filePath);
    }

    @Override
    public InputStream getObject(String dirName, String fileName) {
        Path filePath = resolveFilePath(dirName, fileName);
        if (!isFileExist(dirName, fileName)) {
            return null;
        }
        try {
            return Files.newInputStream(filePath);
        } catch (IOException e) {
            log.error("Failed to open input stream for file: {}", filePath, e);
            return null;
        }
    }

    @Override
    public void uploadFile(String dirName, MultipartFile file, String fileName, String contentType) {
        createRootDir(dirName);
        Path filePath = resolveFilePath(dirName, fileName);
        try {
            file.transferTo(filePath.toFile());
        } catch (IOException e) {
            log.error("Failed to upload file: {}", filePath, e);
            throw new RuntimeException("File upload failed", e);
        }
    }

    @Override
    public void uploadFile(String dirName, String fileName, String localFileUrl) {
        Path srcPath = Paths.get(localFileUrl);
        if (!Files.exists(srcPath)) {
            throw new IllegalArgumentException("Source file does not exist: " + localFileUrl);
        }
        createRootDir(dirName);
        Path destPath = resolveFilePath(dirName, fileName);
        try {
            Files.copy(srcPath, destPath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            log.error("Failed to copy local file", e);
            throw new RuntimeException("Local file copy failed", e);
        }
    }

    @Override
    public void uploadFile(String dirName, String fileName, InputStream inputStream) {
        createRootDir(dirName);
        Path filePath = resolveFilePath(dirName, fileName);
        try {
            Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            log.error("Failed to write InputStream to file: {}", filePath, e);
            throw new RuntimeException("InputStream upload failed", e);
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
        } catch (Exception e) {
            throw new RuntimeException(e.getLocalizedMessage());
        }
    }

    @Override
    public void copyFile(String dirName, String fileName, String srcDirName, String srcFileName) {
        Path srcPath = resolveFilePath(srcDirName, srcFileName);
        Path destPath = resolveFilePath(dirName, fileName);
        createRootDir(dirName);
        try {
            Files.copy(srcPath, destPath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            log.error("Failed to copy file", e);
            throw new RuntimeException("File copy failed", e);
        }
    }

    @Override
    public void deleteFile(String dirName, String fileName) {
        Path filePath = resolveFilePath(dirName, fileName);
        if (Files.exists(filePath)) {
            try {
                Files.delete(filePath);
                log.debug("Deleted file: {}", filePath);
            } catch (IOException e) {
                log.error("Failed to delete file: {}", filePath, e);
                throw new RuntimeException("File deletion failed", e);
            }
        }
    }

    @Override
    public void deleteFiles(String dirName, List<String> fileNames) {
        for (String fileName : fileNames) {
            deleteFile(dirName, fileName);
        }
    }

    // --- Helper Methods ---

    private Path resolveDirPath(String dirName) {
        if (dirName == null || dirName.trim().isEmpty()) {
            return rootPath;
        }
        return Paths.get(dirName).toAbsolutePath().normalize();
    }

    private Path resolveFilePath(String dirName, String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            throw new IllegalArgumentException("File name cannot be null or empty");
        }
        Path dirPath = resolveDirPath(dirName);
        return dirPath.resolve(fileName).normalize();
    }
}