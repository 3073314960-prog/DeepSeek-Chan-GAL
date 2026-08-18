package io.github.deepseekchan.api;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * {@link DeepSeekClient} 的 JSON 解析测试。
 *
 * <p>只测试解析逻辑（mock 响应），不发起任何真实网络请求、不消耗 DeepSeek API。</p>
 */
class DeepSeekClientTest {

    @Test
    void parseChatContentExtractsMessageContent() {
        String json = """
                {"id":"cmpl-1","object":"chat.completion","choices":[
                  {"index":0,"message":{"role":"assistant","content":"你好呀！"},"finish_reason":"stop"}
                ],"usage":{"prompt_tokens":9,"completion_tokens":4,"total_tokens":13}}
                """;
        assertEquals("你好呀！", DeepSeekClient.parseChatContent(json));
    }

    @Test
    void parseChatContentReturnsEmptyWhenNoChoices() {
        assertEquals("", DeepSeekClient.parseChatContent("{\"choices\":[]}"));
    }

    @Test
    void parseStreamDeltaExtractsToken() {
        String json = """
                {"id":"cmpl-1","choices":[{"index":0,"delta":{"content":"你"},"finish_reason":null}]}
                """;
        assertEquals("你", DeepSeekClient.parseStreamDelta(json));
    }

    @Test
    void parseStreamDeltaReturnsNullForFinishChunk() {
        // 结束帧：delta 中没有 content
        String json = """
                {"choices":[{"index":0,"delta":{},"finish_reason":"stop"}]}
                """;
        assertNull(DeepSeekClient.parseStreamDelta(json));
    }

    @Test
    void parseStreamDeltaReturnsNullForMalformedJson() {
        assertNull(DeepSeekClient.parseStreamDelta("not-json"));
    }

    @Test
    void parseSseDataHandlesDataAndNonDataLines() {
        assertEquals("{}", DeepSeekClient.parseSseData("data: {}"));
        assertEquals("[DONE]", DeepSeekClient.parseSseData("data: [DONE]"));
        assertEquals("{\"a\":1}", DeepSeekClient.parseSseData("data:{\"a\":1}"));
        assertNull(DeepSeekClient.parseSseData(": keep-alive"));
        assertNull(DeepSeekClient.parseSseData(""));
        assertNull(DeepSeekClient.parseSseData(null));
    }

    @Test
    void extractErrorMessageFromDeepSeekErrorBody() {
        String json = """
                {"error":{"message":"Insufficient Balance","type":"unknown_error","code":"unknown"}}
                """;
        assertEquals("Insufficient Balance", DeepSeekClient.extractErrorMessage(json, 402));
    }

    @Test
    void extractErrorMessageFallsBackToStatusCode() {
        assertEquals("HTTP 500", DeepSeekClient.extractErrorMessage("<html>oops</html>", 500));
    }
}
