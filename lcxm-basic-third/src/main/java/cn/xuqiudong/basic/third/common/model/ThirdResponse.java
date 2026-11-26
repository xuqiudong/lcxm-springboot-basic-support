package cn.xuqiudong.basic.third.common.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.io.Serializable;

/**
 * third 模块默认 HTTP 接口的统一响应。
 *
 * <p>该类型只约束模块自带的 token 接口和鉴权失败响应，业务接口可以继续使用项目自己的响应结构。</p>
 *
 * @param <T> 响应数据类型
 * @author Vic.xu
 * @since 2026-11-26
 */
@JsonInclude(JsonInclude.Include.ALWAYS)
@JsonPropertyOrder({"code", "msg", "data"})
public final class ThirdResponse<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 默认成功状态码。
     */
    public static final int SUCCESS_CODE = 0;

    /**
     * 默认失败状态码。
     */
    public static final int ERROR_CODE = 999;

    /**
     * 响应状态码，{@value #SUCCESS_CODE} 表示成功。
     */
    private int code;

    /**
     * 响应提示信息。
     */
    private String msg;

    /**
     * 响应数据。
     */
    private T data;

    /**
     * 创建供 Jackson 等序列化框架使用的空响应。
     */
    public ThirdResponse() {
    }

    private ThirdResponse(int code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    /**
     * 创建成功响应。
     *
     * @param data 响应数据
     * @param <T>  响应数据类型
     * @return 成功响应
     */
    public static <T> ThirdResponse<T> success(T data) {
        return new ThirdResponse<>(SUCCESS_CODE, "", data);
    }

    /**
     * 创建不携带数据的成功响应。
     *
     * @param <T> 响应数据类型
     * @return 成功响应
     */
    public static <T> ThirdResponse<T> success() {
        return success(null);
    }

    /**
     * 使用默认失败状态码创建失败响应。
     *
     * @param message 失败信息
     * @param <T>     响应数据类型
     * @return 失败响应
     */
    public static <T> ThirdResponse<T> error(String message) {
        return error(ERROR_CODE, message);
    }

    /**
     * 使用指定状态码创建失败响应。
     *
     * @param code    失败状态码
     * @param message 失败信息
     * @param <T>     响应数据类型
     * @return 失败响应
     */
    public static <T> ThirdResponse<T> error(int code, String message) {
        return new ThirdResponse<>(code, message, null);
    }

    /**
     * 判断响应是否成功。
     *
     * @return 状态码为 {@value #SUCCESS_CODE} 时返回 {@code true}
     */
    @JsonIgnore
    public boolean isSuccess() {
        return code == SUCCESS_CODE;
    }

    /**
     * 获取响应状态码。
     *
     * @return 响应状态码
     */
    public int getCode() {
        return code;
    }

    /**
     * 设置响应状态码。
     *
     * @param code 响应状态码
     */
    public void setCode(int code) {
        this.code = code;
    }

    /**
     * 获取响应提示信息。
     *
     * @return 响应提示信息
     */
    public String getMsg() {
        return msg;
    }

    /**
     * 设置响应提示信息。
     *
     * @param msg 响应提示信息
     */
    public void setMsg(String msg) {
        this.msg = msg;
    }

    /**
     * 获取响应数据。
     *
     * @return 响应数据
     */
    public T getData() {
        return data;
    }

    /**
     * 设置响应数据。
     *
     * @param data 响应数据
     */
    public void setData(T data) {
        this.data = data;
    }
}
