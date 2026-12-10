package cn.xuqiudong.basic.framework.util.web;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.ResourceHttpMessageConverter;
import org.springframework.mock.http.MockHttpOutputMessage;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 文件响应头、资源延迟读取和 Spring 消息转换器的流关闭行为测试。
 *
 * @author Vic.xu
 * @since 2026-11-19
 */
@Tag("manual")
class ResponseUtilTest {

    /** 验证中文文件名、媒体类型推断及未知类型回退。 */
    @Test
    void resolvesHeaders() {
        ResponseEntity<Resource> response = ResponseUtil.download(
                new ByteArrayInputStream(new byte[0]), "导出.xlsx");
        assertEquals("导出.xlsx", response.getHeaders().getContentDisposition().getFilename());
        assertEquals("attachment", response.getHeaders().getContentDisposition().getType());
        assertEquals(MediaType.parseMediaType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"),
                response.getHeaders().getContentType());
        assertEquals(MediaType.APPLICATION_OCTET_STREAM, ResponseUtil.getMediaType("unknown.no-such-type"));
    }

    /** 验证预览标记和非法 disposition 回退下载，不透传任意响应头值。 */
    @Test
    void restrictsDisposition() {
        Resource resource = ResponseUtil.download(new ByteArrayInputStream(new byte[0]), "a.txt").getBody();
        assertEquals("inline", ResponseUtil.preview(resource, "a.txt")
                .getHeaders().getContentDisposition().getType());
        assertEquals("attachment", ResponseUtil.getContentDisposition("a.txt", "unexpected").getType());
    }

    /** 验证空参数及响应头换行被拒绝。 */
    @Test
    void rejectsInvalidArguments() {
        assertThrows(IllegalArgumentException.class, () -> ResponseUtil.download((InputStream) null, "a.txt"));
        assertThrows(IllegalArgumentException.class, () -> ResponseUtil.download((Path) null, "a.txt"));
        assertThrows(IllegalArgumentException.class, () -> ResponseUtil.download((Resource) null, "a.txt"));
        assertThrows(IllegalArgumentException.class, () -> ResponseUtil.getContentDisposition(" "));
        assertThrows(IllegalArgumentException.class, () -> ResponseUtil.getContentDisposition("a\r\nb.txt"));
    }

    /**
     * 验证文件和路径重载可由消息转换器写出，但不会删除调用方文件。
     * @param directory 测试专用临时目录
     * @throws IOException 测试文件读写失败
     */
    @Test
    void writesFileAndPath(@TempDir Path directory) throws IOException {
        Path path = directory.resolve("sample.txt");
        byte[] content = "hello".getBytes(StandardCharsets.UTF_8);
        Files.write(path, content);
        for (ResponseEntity<Resource> response : java.util.List.of(
                ResponseUtil.download(path, "sample.txt"), ResponseUtil.download(path.toFile(), "sample.txt"))) {
            MockHttpOutputMessage output = new MockHttpOutputMessage();
            new ResourceHttpMessageConverter().write(
                    response.getBody(), response.getHeaders().getContentType(), output);
            assertArrayEquals(content, output.getBodyAsBytes());
        }
        assertTrue(Files.exists(path));
    }

    /**
     * 验证响应构造和长度处理不消耗单次流，写出结束后由 Spring 转换器关闭。
     * @throws IOException 转换器写出失败
     */
    @Test
    void leavesStreamUnreadUntilSpringWritesAndClosesIt() throws IOException {
        TrackingInputStream stream = new TrackingInputStream();
        ResponseEntity<Resource> response = ResponseUtil.download(stream, "a.txt");
        assertEquals(0, stream.readCount);
        assertFalse(stream.closed);
        assertNull(response.getHeaders().getFirst("Content-Length"));
        MockHttpOutputMessage output = new MockHttpOutputMessage();
        new ResourceHttpMessageConverter().write(response.getBody(), MediaType.TEXT_PLAIN, output);
        assertEquals("hello", output.getBodyAsString(StandardCharsets.UTF_8));
        assertTrue(stream.closed);
    }

    /** 跟踪读取和关闭，避免 ByteArrayInputStream 的批量读取实现绕过计数。 */
    private static final class TrackingInputStream extends InputStream {
        /** 模拟文件内容。 */
        private final ByteArrayInputStream delegate = new ByteArrayInputStream(
                "hello".getBytes(StandardCharsets.UTF_8));
        /** 单字节读取次数。 */
        private int readCount;
        /** 是否已由消息转换器关闭。 */
        private boolean closed;

        /** {@inheritDoc} */
        @Override
        public int read() {
            readCount++;
            return delegate.read();
        }

        /** {@inheritDoc} */
        @Override
        public void close() throws IOException {
            closed = true;
            delegate.close();
        }
    }
}
