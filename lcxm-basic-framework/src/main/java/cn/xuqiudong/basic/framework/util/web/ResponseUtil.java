package cn.xuqiudong.basic.framework.util.web;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.util.Assert;

import java.io.File;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

/**
 * 通用文件下载与预览响应工具，不负责生成文件或清理临时文件。
 *
 * <p>资源由 Spring MVC 延迟读取并关闭读取用的输入流。调用方不得在响应写出前关闭流或删除文件；
 * 响应构造失败时，输入流仍由调用方负责关闭。不主动读取资源长度，避免消耗单次输入流。
 * 预览仅适用于可信内容，不替代文件类型校验和访问鉴权。</p>
 *
 * @author Vic.xu
 * @since 2026-11-19
 */
public final class ResponseUtil {

    /** 禁止实例化工具类。 */
    private ResponseUtil() {
    }

    /**
     * 下载文件，不会自动删除文件。
     * @param file 待下载文件
     * @param filename 对外展示的文件名
     * @return 下载响应
     */
    public static ResponseEntity<Resource> download(File file, String filename) {
        return response(file, filename, "attachment");
    }

    /**
     * 下载路径对应的文件。
     * @param path 文件路径
     * @param filename 对外展示的文件名
     * @return 下载响应
     */
    public static ResponseEntity<Resource> download(Path path, String filename) {
        return response(path, filename, "attachment");
    }

    /**
     * 下载单次输入流，成功交给 MVC 后由 MVC 关闭；不得提前关闭或重复读取。
     * @param inputStream 待读取的输入流
     * @param filename 对外展示的文件名
     * @return 下载响应
     */
    public static ResponseEntity<Resource> download(InputStream inputStream, String filename) {
        Assert.notNull(inputStream, "inputStream must not be null");
        return download(new InputStreamResource(inputStream), filename);
    }

    /**
     * 下载资源，构造响应时不读取资源内容。
     * @param resource 可读取的资源
     * @param filename 对外展示的文件名
     * @return 下载响应
     */
    public static ResponseEntity<Resource> download(Resource resource, String filename) {
        return response(resource, filename, "attachment");
    }

    /**
     * 预览可信文件，浏览器是否展示取决于媒体类型和浏览器能力。
     * @param file 待预览文件
     * @param filename 对外展示的文件名
     * @return 内联响应
     */
    public static ResponseEntity<Resource> preview(File file, String filename) {
        return response(file, filename, "inline");
    }

    /**
     * 预览可信资源。
     * @param resource 可读取的资源
     * @param filename 对外展示的文件名
     * @return 内联响应
     */
    public static ResponseEntity<Resource> preview(Resource resource, String filename) {
        return response(resource, filename, "inline");
    }

    /**
     * 构造文件响应，不检查文件存在性；读取异常发生于 MVC 写出阶段。
     * @param file 待响应文件
     * @param filename 对外展示的文件名
     * @param disposition inline 表示预览，其余值按下载处理
     * @return 文件响应
     */
    public static ResponseEntity<Resource> response(File file, String filename, String disposition) {
        Assert.notNull(file, "file must not be null");
        return response(file.toPath(), filename, disposition);
    }

    /**
     * 构造路径对应的文件响应。
     * @param path 文件路径
     * @param filename 对外展示的文件名
     * @param disposition inline 表示预览，其余值按下载处理
     * @return 文件响应
     */
    public static ResponseEntity<Resource> response(Path path, String filename, String disposition) {
        Assert.notNull(path, "path must not be null");
        return response(new FileSystemResource(path), filename, disposition);
    }

    /**
     * 构造资源响应，不主动计算长度或关闭资源。
     * @param resource 可读取的资源
     * @param filename 对外展示的文件名
     * @param disposition inline 表示预览，其余值按下载处理
     * @return 带媒体类型和文件名的响应
     */
    public static ResponseEntity<Resource> response(Resource resource, String filename, String disposition) {
        Assert.notNull(resource, "resource must not be null");
        return ResponseEntity.ok()
                .contentType(getMediaType(filename))
                .header(HttpHeaders.CONTENT_DISPOSITION, getContentDisposition(filename, disposition).toString())
                .body(resource);
    }

    /**
     * 按文件名推断媒体类型；未知类型使用二进制类型，不校验文件实际内容。
     * @param filename 非空文件名
     * @return 媒体类型
     */
    public static MediaType getMediaType(String filename) {
        validateFilename(filename);
        return MediaTypeFactory.getMediaType(filename).orElse(MediaType.APPLICATION_OCTET_STREAM);
    }

    /**
     * 构造支持 UTF-8 文件名的下载头。
     * @param filename 非空文件名
     * @return 下载头
     */
    public static ContentDisposition getContentDisposition(String filename) {
        return getContentDisposition(filename, "attachment");
    }

    /**
     * 构造支持 UTF-8 文件名的响应头，拒绝换行以防响应头注入。
     * @param filename 非空文件名
     * @param disposition inline 表示预览，其余值按下载处理
     * @return 响应头
     * @throws IllegalArgumentException 文件名为空或包含换行
     */
    public static ContentDisposition getContentDisposition(String filename, String disposition) {
        validateFilename(filename);
        ContentDisposition.Builder builder = "inline".equalsIgnoreCase(disposition)
                ? ContentDisposition.inline() : ContentDisposition.attachment();
        return builder.filename(filename, StandardCharsets.UTF_8).build();
    }

    /**
     * 校验文件名，不将文件名作为本地路径使用。
     * @param filename 文件名
     * @throws IllegalArgumentException 文件名为空或包含换行
     */
    private static void validateFilename(String filename) {
        Assert.hasText(filename, "filename must not be blank");
        Assert.isTrue(filename.indexOf('\r') < 0 && filename.indexOf('\n') < 0,
                "filename must not contain CR or LF");
    }
}
