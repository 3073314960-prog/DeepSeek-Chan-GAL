package io.github.deepseekchan.api;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.github.deepseekchan.model.ChatMessage;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * DeepSeek API 客户端。
 *
 * <p>基于 JDK 内置的 {@link HttpClient}，使用 Jackson 处理 JSON。支持：</p>
 * <ul>
 *   <li>{@link #sendMessage(List)} —— 非流式，返回完整回复</li>
 *   <li>{@link #streamMessage(List, Consumer)} —— 流式（SSE），逐 token 回调，优先使用</li>
 * </ul>
 *
 * <p>API Key 由构造参数传入（来源为环境变量或设置页，绝不明文写死）。
 * 本类不记录任何请求/响应日志，避免泄漏 API Key。</p>
 */
public final class DeepSeekClient {

    /** 默认 API 地址。 */
    public static final String DEFAULT_BASE_URL = "https://api.deepseek.com";

    /** 默认模型。 */
    public static final String DEFAULT_MODEL = "deepseek-chat";

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final String SSE_DATA_PREFIX = "data:";
    private static final String SSE_DONE = "[DONE]";

    private final HttpClient httpClient;
    private final String baseUrl;
    private final String model;
    private final String apiKey;

    /**
     * 使用默认地址与模型构造。
     *
     * @param apiKey DeepSeek API Key
     */
    public DeepSeekClient(String apiKey) {
        this(apiKey, DEFAULT_BASE_URL, DEFAULT_MODEL);
    }

    /**
     * 构造客户端。
     *
     * @param apiKey  DeepSeek API Key
     * @param baseUrl API 基础地址（如 {@code https://api.deepseek.com}）
     * @param model   模型名（如 {@code deepseek-chat}）
     */
    public DeepSeekClient(String apiKey, String baseUrl, String model) {
        this.apiKey = apiKey;
        this.baseUrl = stripTrailingSlash(baseUrl == null ? DEFAULT_BASE_URL : baseUrl);
        this.model = (model == null || model.isBlank()) ? DEFAULT_MODEL : model;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(15))
                .build();
    }

    /**
     * 非流式发送消息，返回完整回复内容。
     *
     * @param messages 对话历史（按时间顺序，最后一条为最新）
     * @return 助手回复正文
     * @throws DeepSeekException 网络错误、非 200 响应或解析失败时抛出
     */
    public String sendMessage(List<ChatMessage> messages) throws DeepSeekException {
        final HttpRequest request = buildRequest(messages, false);
        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new DeepSeekException(extractErrorMessage(response.body(), response.statusCode()));
            }
            return parseChatContent(response.body());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new DeepSeekException("请求被中断", e);
        } catch (IOException e) {
            throw new DeepSeekException("网络请求失败：" + e.getMessage(), e);
        }
    }

    /**
     * 流式发送消息，逐 token 回调。
     *
     * <p>返回的 {@link CompletableFuture} 在流正常结束时完成；发生错误时
     * 以异常完成。{@code onToken} 在 HttpClient 的工作线程中被调用，
     * 调用方如需更新 UI 需自行切回 JavaFX Application Thread。</p>
     *
     * @param messages 对话历史
     * @param onToken  每收到一个内容片段时的回调（可能为单个字/词）
     * @return 流结束或失败时完成的 Future
     */
    public CompletableFuture<Void> streamMessage(List<ChatMessage> messages, Consumer<String> onToken) {
        final HttpRequest request;
        try {
            request = buildRequest(messages, true);
        } catch (DeepSeekException e) {
            return CompletableFuture.failedFuture(e);
        }

        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofLines())
                .thenCompose(response -> {
                    Stream<String> lines = response.body();
                    if (response.statusCode() != 200) {
                        String body = lines.collect(Collectors.joining("\n"));
                        return CompletableFuture.failedFuture(
                                new DeepSeekException(extractErrorMessage(body, response.statusCode())));
                    }
                    try (lines) {
                        processStream(lines, onToken);
                        return CompletableFuture.completedFuture(null);
                    }
                });
    }

    /**
     * 构建 HTTP 请求（请求体为 OpenAI 兼容的 chat/completions 格式）。
     */
    private HttpRequest buildRequest(List<ChatMessage> messages, boolean stream) {
        try {
            ObjectNode body = MAPPER.createObjectNode();
            body.put("model", model);
            body.put("stream", stream);
            ArrayNode messagesNode = body.putArray("messages");
            for (ChatMessage message : messages) {
                ObjectNode messageNode = messagesNode.addObject();
                messageNode.put("role", message.getRole());
                messageNode.put("content", message.getContent());
            }
            return HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/chat/completions"))
                    .timeout(Duration.ofSeconds(120))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(MAPPER.writeValueAsString(body)))
                    .build();
        } catch (JsonProcessingException e) {
            throw new DeepSeekException("无法构建请求体", e);
        }
    }

    /**
     * 处理 SSE 流：逐行解析，提取内容 token 并回调。
     */
    private void processStream(Stream<String> lines, Consumer<String> onToken) {
        lines.forEach(line -> {
            String data = parseSseData(line);
            if (data == null || SSE_DONE.equals(data)) {
                return;
            }
            String token = parseStreamDelta(data);
            if (token != null && !token.isEmpty()) {
                onToken.accept(token);
            }
        });
    }

    // ==================== 可测试的静态解析方法（包内可见） ====================

    /**
     * 解析非流式响应，提取回复正文。
     *
     * @param json 响应 JSON
     * @return 回复正文
     */
    static String parseChatContent(String json) {
        try {
            JsonNode root = MAPPER.readTree(json);
            JsonNode choices = root.path("choices");
            if (choices.isArray() && !choices.isEmpty()) {
                return choices.get(0).path("message").path("content").asText("");
            }
            return "";
        } catch (JsonProcessingException e) {
            throw new DeepSeekException("解析回复失败", e);
        }
    }

    /**
     * 解析一条流式增量数据，提取内容片段。
     *
     * @param json 流式 chunk JSON
     * @return 内容片段；没有内容时为 {@code null}
     */
    static String parseStreamDelta(String json) {
        try {
            JsonNode root = MAPPER.readTree(json);
            JsonNode choices = root.path("choices");
            if (choices.isArray() && !choices.isEmpty()) {
                return choices.get(0).path("delta").path("content").asText(null);
            }
            return null;
        } catch (JsonProcessingException e) {
            return null;
        }
    }

    /**
     * 解析 SSE 行，返回 {@code data:} 后的内容。
     *
     * @param line SSE 中的一行
     * @return data 内容；非 data 行或空行为 {@code null}
     */
    static String parseSseData(String line) {
        if (line == null || !line.startsWith(SSE_DATA_PREFIX)) {
            return null;
        }
        String data = line.substring(SSE_DATA_PREFIX.length()).trim();
        return data.isEmpty() ? null : data;
    }

    /**
     * 从错误响应体提取错误信息；无法解析时回退为 HTTP 状态码。
     *
     * @param body       响应体
     * @param statusCode HTTP 状态码
     * @return 错误信息
     */
    static String extractErrorMessage(String body, int statusCode) {
        try {
            JsonNode root = MAPPER.readTree(body);
            String message = root.path("error").path("message").asText(null);
            if (message != null && !message.isBlank()) {
                return message;
            }
        } catch (JsonProcessingException ignored) {
            // 响应体不是 JSON，使用通用错误信息
        }
        return "HTTP " + statusCode;
    }

    private static String stripTrailingSlash(String url) {
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }
}
