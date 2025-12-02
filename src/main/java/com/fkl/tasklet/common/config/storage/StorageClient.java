package com.fkl.tasklet.common.config.storage;

import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.List;

/**
 * 通用存储接口（支持本地、minio 等实现）
 *
 */
public interface StorageClient {
    /*
    * 获得前缀路径
    * */
    public String getBasisUrl();

    /*
    * 创建根文件夹,初始化的时候如果没有创建
    * */
    public void createRootDir(String dirName);

    /*
    * 文件夹是否存在
    * @name：local：文件夹名称  minio：桶名称
    * */
    public boolean isDirExist(String dirName);

    /*
    * 删除文件夹
    * */
    public void deleteDir(String dirName);

    /*
    * 判断文件是否存在
    * */
    public boolean isFileExist(String dirName,String fileName);

    /*
    * 获得文件流
    * */
    public InputStream getObject(String dirName, String fileName);

    /**
     * 使用MultipartFile进行文件上传
     *
     * @param dirName  文件夹名
     * @param file        文件名
     * @param objectName  对象名
     * @param contentType 类型
     * @return
     * @throws Exception
     */
    public void uploadFile(String dirName, MultipartFile file, String objectName, String contentType);

    /**
     * 上传本地文件
     *
     * @param dirName 文件夹名称
     * @param fileName 对象名称
     * @param localFileUrl   本地文件路径
     */
    public void uploadFile(String dirName, String fileName, String localFileUrl);

    /*
    * 通过Inputstream上传文件
    * */
    public void uploadFile(String dirName, String fileName, InputStream inputStream);

    /*
    * 通过远程地址下载我呢见
    * */
    public void downloadFile(String dirName, String fileName, String url);

    /*
    * 拷贝文件  src：目标
    * */
    public void copyFile(String dirName, String fileName, String srcDirName, String srcFileName);

    /*
    * 删除文件
    * */
    public void deleteFile(String dirName, String fileName);

    /*
    * 批量删除文件
    * */
    public void deleteFiles(String dirName, List<String> fileNames);
}
