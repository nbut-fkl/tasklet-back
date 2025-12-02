package com.fkl.tasklet.message.application.utils;

import com.alibaba.fastjson2.JSON;
import com.fkl.tasklet.common.entity.CurrentUser;
import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.message.domain.entity.MessageBind;
import com.fkl.tasklet.message.domain.entity.MessageExchange;
import com.fkl.tasklet.message.domain.entity.MessageQueue;
import com.fkl.tasklet.message.domain.httpRequest.CreateRabbitmqBindRequest;
import com.fkl.tasklet.message.domain.httpRequest.CreateRabbitmqExchangeRequest;
import com.fkl.tasklet.message.domain.httpRequest.CreateRabbitmqQueueRequest;
import com.fkl.tasklet.message.domain.httpResponse.GetRabbitMqExchangeResponse;
import com.fkl.tasklet.message.domain.httpResponse.GetRabbitMqQueueResponse;
import com.fkl.tasklet.message.domain.httpResponse.GetRabbitmqBindResponse;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Base64;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
public class RabbitMqHttpUtil {

    @Value("${spring.rabbitmq.host}")
    private String host;
    @Value("${spring.rabbitmq.http-port}")
    private String httpPort;
    @Value("${spring.rabbitmq.username}")
    private String username;
    @Value("${spring.rabbitmq.password}")
    private String password;
    @Value("${spring.rabbitmq.virtual-host}")
    private String vHost;

    public ResponseResult<GetRabbitMqExchangeResponse> getByExchangeName(String exchangeName) {
        String vHost = this.vHost;
        if (vHost.equals("/")) {
            vHost = "%2F";
        }
        String url = "http://" + host + ":" + httpPort + "/api/exchanges/" + vHost + "/" + exchangeName;

        String auth = Base64.getEncoder().encodeToString((username + ":" + password).getBytes());
        HttpRequest request = HttpRequest.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .uri(URI.create(url))
                .header("Authorization", "Basic " + auth)
                .GET()
                .build();

        HttpResponse<String> response = null;
        try {
            response = HttpClient.newHttpClient()
                    .send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        if (Objects.nonNull(response) && response.statusCode() == 200) {
            GetRabbitMqExchangeResponse data = JSON.parseObject(response.body(), GetRabbitMqExchangeResponse.class);
            if (StringUtils.isNotEmpty(data.getReason()) || StringUtils.isNotEmpty(data.getError())) {
                return ResponseResult.error(data.getReason());
            }
            String messageExchange = data.getArguments().get("messageExchange");
            if (StringUtils.isNotEmpty(messageExchange)) {
                data.setMessageExchange(JSON.parseObject(messageExchange, MessageExchange.class));
            }
            return ResponseResult.success(data);
        }
        return ResponseResult.error("请求失败");
    }

    public ResponseResult createExchange(CreateRabbitmqExchangeRequest data, String name) {
        String vHost = this.vHost;
        data.setVhost(vHost);
        data.setName(name);
        if (vHost.equals("/")) {
            vHost = "%2F";
        }
        String url = "http://" + host + ":" + httpPort + "/api/exchanges/" + vHost + "/" + name;
        String auth = Base64.getEncoder().encodeToString((username + ":" + password).getBytes());
        HttpRequest request = HttpRequest.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .uri(URI.create(url))
                .header("Authorization", "Basic " + auth)
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(JSON.toJSONString(data)))
                .build();
        HttpRequest.BodyPublisher bodyPublisher = request.bodyPublisher().get();
        System.out.println(bodyPublisher);
        try {
            HttpClient.newHttpClient()
                    .send(request, HttpResponse.BodyHandlers.discarding());
        } catch (Exception e) {

        }
        return ResponseResult.success();
    }

    public ResponseResult removeExchange(String exchangeName) {
        String vHost = this.vHost;
        if (vHost.equals("/")) {
            vHost = "%2F";
        }
        String url = "http://" + host + ":" + httpPort + "/api/exchanges/" + vHost + "/" + exchangeName;

        String auth = Base64.getEncoder().encodeToString((username + ":" + password).getBytes());
        HttpRequest request = HttpRequest.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .uri(URI.create(url))
                .header("Authorization", "Basic " + auth)
                .DELETE()
                .build();

        HttpResponse<String> response = null;
        try {
            response = HttpClient.newHttpClient()
                    .send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        if (Objects.nonNull(response) && response.statusCode() == 204) {
            return ResponseResult.success();
        }

        return ResponseResult.error("请求失败");
    }

    public ResponseResult<List<GetRabbitMqExchangeResponse>> getExchangeList() {
        String vHost = this.vHost;
        if (vHost.equals("/")) {
            vHost = "%2F";
        }
        String url = "http://" + host + ":" + httpPort + "/api/exchanges/" + vHost;

        String auth = Base64.getEncoder().encodeToString((username + ":" + password).getBytes());
        HttpRequest request = HttpRequest.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .uri(URI.create(url))
                .header("Authorization", "Basic " + auth)
                .GET()
                .build();

        HttpResponse<String> response = null;
        try {
            response = HttpClient.newHttpClient()
                    .send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        if (Objects.nonNull(response) && response.statusCode() == 200) {
            List<GetRabbitMqExchangeResponse> dataList = JSON.parseArray(response.body(), GetRabbitMqExchangeResponse.class);
            dataList.forEach(data -> {
                String messageExchange = data.getArguments().get("messageExchange");
                if (StringUtils.isNotEmpty(messageExchange)) {
                    data.setMessageExchange(JSON.parseObject(messageExchange, MessageExchange.class));
                }
            });
            dataList = dataList.stream().filter(x -> {
                return Objects.nonNull(x.getMessageExchange()) && Objects.equals(x.getMessageExchange().getOrgId(), CurrentUser.getOrganizationId());
            }).collect(Collectors.toList());
            return ResponseResult.success(dataList);
        }
        return ResponseResult.error("请求失败");
    }

    public ResponseResult<List<GetRabbitMqQueueResponse>> getQueueList() {
        String vHost = this.vHost;
        if (vHost.equals("/")) {
            vHost = "%2F";
        }
        String url = "http://" + host + ":" + httpPort + "/api/queues/" + vHost;

        String auth = Base64.getEncoder().encodeToString((username + ":" + password).getBytes());
        HttpRequest request = HttpRequest.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .uri(URI.create(url))
                .header("Authorization", "Basic " + auth)
                .GET()
                .build();

        HttpResponse<String> response = null;
        try {
            response = HttpClient.newHttpClient()
                    .send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        if (Objects.nonNull(response) && response.statusCode() == 200) {
            List<GetRabbitMqQueueResponse> dataList = JSON.parseArray(response.body(), GetRabbitMqQueueResponse.class);
            dataList.forEach(data -> {
                String messageQueue = data.getArguments().get("messageQueue");
                if (StringUtils.isNotEmpty(messageQueue)) {
                    data.setMessageQueue(JSON.parseObject(messageQueue, MessageQueue.class));
                }
            });
            dataList = dataList.stream().filter(x -> {
                return Objects.nonNull(x.getMessageQueue()) && Objects.equals(x.getMessageQueue().getOrgId(), CurrentUser.getOrganizationId());
            }).collect(Collectors.toList());
            return ResponseResult.success(dataList);
        }
        return ResponseResult.error("请求失败");
    }

    public ResponseResult<GetRabbitMqQueueResponse> getByQueueName(String queueName) {
        String vHost = this.vHost;
        if (vHost.equals("/")) {
            vHost = "%2F";
        }
        String url = "http://" + host + ":" + httpPort + "/api/queues/" + vHost + "/" + queueName;

        String auth = Base64.getEncoder().encodeToString((username + ":" + password).getBytes());
        HttpRequest request = HttpRequest.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .uri(URI.create(url))
                .header("Authorization", "Basic " + auth)
                .GET()
                .build();

        HttpResponse<String> response = null;
        try {
            response = HttpClient.newHttpClient()
                    .send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        if (Objects.nonNull(response) && response.statusCode() == 200) {
            GetRabbitMqQueueResponse data = JSON.parseObject(response.body(), GetRabbitMqQueueResponse.class);
            if (StringUtils.isNotEmpty(data.getReason()) || StringUtils.isNotEmpty(data.getError())) {
                return ResponseResult.error(data.getReason());
            }
            String messageQueue = data.getArguments().get("messageQueue");
            if (StringUtils.isNotEmpty(messageQueue)) {
                data.setMessageQueue(JSON.parseObject(messageQueue, MessageQueue.class));
            }
            return ResponseResult.success(data);
        }
        return ResponseResult.error("请求失败");
    }

    public ResponseResult createQueue(CreateRabbitmqQueueRequest data) {
        String vHost = this.vHost;
        data.setVhost(vHost);
        if (vHost.equals("/")) {
            vHost = "%2F";
        }
        String url = "http://" + host + ":" + httpPort + "/api/queues/" + vHost + "/" + data.getName();

        String auth = Base64.getEncoder().encodeToString((username + ":" + password).getBytes());
        HttpRequest request = HttpRequest.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .uri(URI.create(url))
                .header("Authorization", "Basic " + auth)
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(JSON.toJSONString(data)))
                .build();

        try {
            HttpClient.newHttpClient()
                    .send(request, HttpResponse.BodyHandlers.discarding());
        } catch (Exception e) {

        }

        return ResponseResult.success();
    }

    public ResponseResult removeQueue(String exchangeName) {
        String vHost = this.vHost;
        if (vHost.equals("/")) {
            vHost = "%2F";
        }
        String url = "http://" + host + ":" + httpPort + "/api/queues/" + vHost + "/" + exchangeName;

        String auth = Base64.getEncoder().encodeToString((username + ":" + password).getBytes());
        HttpRequest request = HttpRequest.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .uri(URI.create(url))
                .header("Authorization", "Basic " + auth)
                .DELETE()
                .build();

        HttpResponse<String> response = null;
        try {
            response = HttpClient.newHttpClient()
                    .send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        if (Objects.nonNull(response) && response.statusCode() == 204) {
            return ResponseResult.success();
        }

        return ResponseResult.error("请求失败");
    }

    public ResponseResult createBind(CreateRabbitmqBindRequest data) {
        data.setVhost(this.vHost);
        data.setDestination_type("q");
        String vHost = this.vHost;
        if (vHost.equals("/")) {
            vHost = "%2F";
        }
        String url = "http://" + host + ":" + httpPort + "/api/bindings/"
                + vHost + "/e/" + data.getSource() + "/q/" + data.getDestination();

        String auth = Base64.getEncoder().encodeToString((username + ":" + password).getBytes());
        HttpRequest request = HttpRequest.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .uri(URI.create(url))
                .header("Authorization", "Basic " + auth)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(JSON.toJSONString(data)))
                .build();
        HttpResponse<String> response = null;
        try {
            response = HttpClient.newHttpClient()
                    .send(request, HttpResponse.BodyHandlers.ofString());
        } catch (Exception e) {

        }

        return ResponseResult.success();
    }

    public ResponseResult<List<GetRabbitmqBindResponse>> getQueueBindList(String queueUniqueId) {
        String vHost = this.vHost;
        if (vHost.equals("/")) {
            vHost = "%2F";
        }
        String url = "http://" + host + ":" + httpPort + "/api/queues/" + vHost + "/" + queueUniqueId + "/bindings";

        String auth = Base64.getEncoder().encodeToString((username + ":" + password).getBytes());
        HttpRequest request = HttpRequest.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .uri(URI.create(url))
                .header("Authorization", "Basic " + auth)
                .GET()
                .build();

        HttpResponse<String> response = null;
        try {
            response = HttpClient.newHttpClient()
                    .send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        if (Objects.nonNull(response) && response.statusCode() == 200) {
            List<GetRabbitmqBindResponse> dataList = JSON.parseArray(response.body(), GetRabbitmqBindResponse.class);
            dataList.forEach(data -> {
                String messageBind = data.getArguments().get("messageBind");
                if (StringUtils.isNotEmpty(messageBind)) {
                    data.setMessageBind(JSON.parseObject(messageBind, MessageBind.class));
                }
            });
            dataList = dataList.stream().filter(x -> {
                return Objects.nonNull(x.getMessageBind());
            }).collect(Collectors.toList());
            return ResponseResult.success(dataList);
        }
        return ResponseResult.error("请求失败");
    }

    public ResponseResult removeBind(String exchangeUniqueId, String queueUniqueId, String propertiesKey) {
        String vHost = this.vHost;
        if (vHost.equals("/")) {
            vHost = "%2F";
        }
        String url = "http://" + host + ":" + httpPort + "/api/bindings/" + vHost + "/e/" + exchangeUniqueId + "/" + queueUniqueId + "/" + propertiesKey;

        String auth = Base64.getEncoder().encodeToString((username + ":" + password).getBytes());
        HttpRequest request = HttpRequest.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .uri(URI.create(url))
                .header("Authorization", "Basic " + auth)
                .DELETE()
                .build();

        HttpResponse<String> response = null;
        try {
            response = HttpClient.newHttpClient()
                    .send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        if (Objects.nonNull(response) && response.statusCode() == 204) {
            return ResponseResult.success();
        }

        return ResponseResult.error("请求失败");
    }

    public ResponseResult<List<GetRabbitmqBindResponse>> getExchangeBindList(String exchangeUniqueId) {
        String vHost = this.vHost;
        if (vHost.equals("/")) {
            vHost = "%2F";
        }
        String url = "http://" + host + ":" + httpPort + "/api/exchanges/" + vHost + "/" + exchangeUniqueId + "/bindings/source";

        String auth = Base64.getEncoder().encodeToString((username + ":" + password).getBytes());
        HttpRequest request = HttpRequest.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .uri(URI.create(url))
                .header("Authorization", "Basic " + auth)
                .GET()
                .build();

        HttpResponse<String> response = null;
        try {
            response = HttpClient.newHttpClient()
                    .send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        if (Objects.nonNull(response) && response.statusCode() == 200) {
            List<GetRabbitmqBindResponse> dataList = JSON.parseArray(response.body(), GetRabbitmqBindResponse.class);
            dataList.forEach(data -> {
                String messageBind = data.getArguments().get("messageBind");
                if (StringUtils.isNotEmpty(messageBind)) {
                    data.setMessageBind(JSON.parseObject(messageBind, MessageBind.class));
                }
            });
            dataList = dataList.stream().filter(x -> {
                return Objects.nonNull(x.getMessageBind());
            }).collect(Collectors.toList());
            return ResponseResult.success(dataList);
        }
        return ResponseResult.error("请求失败");
    }
}