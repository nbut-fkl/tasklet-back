package com.fkl.tasklet.common.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fkl.tasklet.common.response.ResponseResult;
import okhttp3.*;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

public class ExecutorHttpUtil {

    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    private static final ObjectMapper mapper = new ObjectMapper();

    private static final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build();

    /**
     * GET 请求：支持 URL 查询参数
     *
     * @param url    请求地址，如：https://example.com/api
     * @param params 查询参数 map
     * @return 响应字符串
     */
    public static ResponseResult get(String url, Map<String, String> params) throws IOException {
        HttpUrl.Builder urlBuilder = HttpUrl.parse(url).newBuilder();

        if (params != null) {
            for (Map.Entry<String, String> entry : params.entrySet()) {
                urlBuilder.addQueryParameter(entry.getKey(), entry.getValue());
            }
        }

        Request request = new Request.Builder()
                .url(urlBuilder.build())
                .get()
                .build();

        try (Response response = client.newCall(request).execute()) {
            assertResponseBody(response);
            return com.alibaba.fastjson2.JSON.parseObject(response.body().string(), ResponseResult.class);
        }
    }

    /**
     * POST 请求：发送 JSON body，并支持 URL 参数
     *
     * @param url    请求地址
     * @param params URL 查询参数（可为 null）
     * @param body   请求体对象（会序列化为 JSON）
     * @return 响应字符串
     */
    public static ResponseResult post(String url, Map<String, String> params, Object body, Map<String, Object> extraFields) throws IOException {
        HttpUrl.Builder urlBuilder = HttpUrl.parse(url).newBuilder();

        // 添加 URL 查询参数
        if (params != null) {
            for (Map.Entry<String, String> entry : params.entrySet()) {
                urlBuilder.addQueryParameter(entry.getKey(), entry.getValue());
            }
        }

        // 序列化 body 为 JSON
        String json = serializeWithExtraFields(body, extraFields);

        RequestBody requestBody = RequestBody.create(json, JSON);

        Request request = new Request.Builder()
                .url(urlBuilder.build())
                .post(requestBody)
                .build();

        try (Response response = client.newCall(request).execute()) {
            assertResponseBody(response);
            return com.alibaba.fastjson2.JSON.parseObject(response.body().string(), ResponseResult.class);
        }
    }

    /**
     * POST 异步 请求：发送 JSON body，并支持 URL 参数
     *
     * @param url    请求地址
     * @param params URL 查询参数（可为 null）
     * @param body   请求体对象（会序列化为 JSON）
     * @return 响应字符串
     */
    public static void postAsync(String url, Map<String, String> params, Object body, Map<String, Object> extraFields, Callback callback) {
        HttpUrl.Builder urlBuilder = HttpUrl.parse(url).newBuilder();

        if (params != null) {
            for (Map.Entry<String, String> entry : params.entrySet()) {
                urlBuilder.addQueryParameter(entry.getKey(), entry.getValue());
            }
        }

        String json = serializeWithExtraFields(body, extraFields);

        RequestBody requestBody = RequestBody.create(json, JSON);
        Request request = new Request.Builder()
                .url(urlBuilder.build())
                .post(requestBody)
                .build();
        if (Objects.isNull(callback)) {
            callback = new Callback() {
                @Override
                public void onFailure(@NotNull Call call, @NotNull IOException e) {

                }

                @Override
                public void onResponse(@NotNull Call call, @NotNull Response response) throws IOException {

                }
            };
        }
        client.newCall(request).enqueue(callback);
    }

    /**
     * 验证响应是否成功
     */
    private static void assertResponseBody(Response response) throws IOException {
        if (!response.isSuccessful()) {
            throw new IOException("HTTP " + response.code() + " " + response.message());
        }
        if (response.body() == null) {
            throw new IOException("Response body is null");
        }
    }


    private static String serializeWithExtraFields(Object body, Map<String, Object> extraFields) {
        ObjectMapper mapper = new ObjectMapper(); // 建议注入或复用

        try {
            Map<String, Object> finalMap = new HashMap<>();

            // 1. 如果 body 不为 null，先转成 Map
            if (body != null) {
                if (body instanceof Map) {
                    // 已经是 Map，直接复制
                    finalMap.putAll((Map<String, Object>) body);
                } else {
                    // 是 POJO，用 ObjectMapper 转为 Map
                    Map<String, Object> bodyAsMap = mapper.convertValue(body, Map.class);
                    finalMap.putAll(bodyAsMap);
                }
            }

            // 2. 合并额外字段（extraFields 中的 key 会覆盖 body 中同名字段）
            if (extraFields != null) {
                finalMap.putAll(extraFields);
            }

            // 3. 序列化最终 Map
            return mapper.writeValueAsString(finalMap);

        } catch (IllegalArgumentException e) {
            throw e; // 透传已有异常
        } catch (Exception e) {
            throw new IllegalArgumentException("无法将对象序列化为 JSON", e);
        }
    }

}