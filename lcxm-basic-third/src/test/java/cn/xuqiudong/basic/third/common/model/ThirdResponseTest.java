package cn.xuqiudong.basic.third.common.model;

import cn.xuqiudong.basic.third.common.util.ThirdJsonUtil;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link ThirdResponse} 和 {@link ThirdJsonUtil} 的基础行为测试。
 *
 * @author Vic.xu
 * @since 2026-11-26
 */
public class ThirdResponseTest {

    /**
     * 验证成功响应字段和 Java 时间序列化格式。
     */
    @Test
    public void successShouldContainDataAndUseIsoDate() {
        ThirdResponse<LocalDate> response = ThirdResponse.success(LocalDate.of(2026, 11, 26));

        assertTrue(response.isSuccess());
        assertEquals(ThirdResponse.SUCCESS_CODE, response.getCode());
        assertEquals("{\"code\":0,\"msg\":\"\",\"data\":\"2026-11-26\"}", ThirdJsonUtil.toJson(response));
    }

    /**
     * 验证失败响应使用默认错误码并保持完整协议字段。
     */
    @Test
    public void errorShouldUseDefaultCodeAndOmitNullData() {
        ThirdResponse<Object> response = ThirdResponse.error("token invalid");

        assertFalse(response.isSuccess());
        assertEquals(ThirdResponse.ERROR_CODE, response.getCode());
        assertEquals("{\"code\":999,\"msg\":\"token invalid\",\"data\":null}", ThirdJsonUtil.toJson(response));
    }
}
