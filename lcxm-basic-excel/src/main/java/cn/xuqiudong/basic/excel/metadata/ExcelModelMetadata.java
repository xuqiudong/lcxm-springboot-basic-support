package cn.xuqiudong.basic.excel.metadata;

import cn.xuqiudong.basic.excel.annotation.ExcelColumn;
import cn.xuqiudong.basic.excel.convert.ExcelValueConverter;
import cn.xuqiudong.basic.excel.convert.NoopExcelValueConverter;
import cn.xuqiudong.basic.excel.exception.ExcelException;
import cn.xuqiudong.basic.excel.exception.ExcelExceptionCategory;
import lombok.Getter;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 缓存 Excel DTO 的不可变反射元数据，供默认实现和定制实现共同复用。
 *
 * <p>缓存只保存字段、构造器和注解等类级信息，不保存请求配置、单元格值或
 * 转换结果，避免不同调用之间互相影响。</p>
 *
 * @author Vic.xu
 * @since 2026-11-20
 */
public final class ExcelModelMetadata {

    /**
     * 按 DTO 类型保存线程安全的元数据快照。
     */
    private static final Map<Class<?>, ExcelModelMetadata> CACHE = new ConcurrentHashMap<>();

    /**
     * DTO 及其父类中可参与 Excel 映射的实例字段。
     */
    private final List<FieldMetadata> fields;

    /**
     * DTO 无参构造器；仅在导入创建对象时使用。
     */
    private final Constructor<?> constructor;

    /**
     * 根据已经解析的字段和构造器创建元数据快照。
     *
     * @param fields      字段元数据
     * @param constructor DTO 无参构造器，可以为空
     */
    private ExcelModelMetadata(List<FieldMetadata> fields, Constructor<?> constructor) {
        this.fields = List.copyOf(fields);
        this.constructor = constructor;
    }

    /**
     * 解析或取得指定 DTO 类型的缓存元数据。
     *
     * @param modelClass DTO 类型
     * @return 可复用的不可变元数据
     */
    public static ExcelModelMetadata of(Class<?> modelClass) {
        return CACHE.computeIfAbsent(modelClass, ExcelModelMetadata::parse);
    }

    /**
     * 返回 DTO 字段元数据。
     *
     * @return 不可变字段元数据列表
     */
    public List<FieldMetadata> fields() {
        return fields;
    }

    /**
     * 按字段名查找元数据。
     *
     * @param fieldName DTO 字段名称
     * @return 字段元数据
     * @throws ExcelException 字段不存在时抛出
     */
    public FieldMetadata requiredField(String fieldName) {
        return fields.stream()
                .filter(metadata -> metadata.getField().getName().equals(fieldName))
                .findFirst()
                .orElseThrow(() -> new ExcelException(
                        ExcelExceptionCategory.CONFIGURATION,
                        "DTO 不存在字段: " + fieldName));
    }

    /**
     * 创建一个新的 DTO 对象。
     *
     * @param <T> DTO 类型
     * @return 新 DTO 对象
     * @throws ReflectiveOperationException 构造器调用失败时抛出
     */
    @SuppressWarnings("unchecked")
    public <T> T newInstance() throws ReflectiveOperationException {
        if (constructor == null) {
            throw new ExcelException(
                    ExcelExceptionCategory.CONFIGURATION,
                    "导入 DTO 必须提供无参构造器");
        }
        return (T) constructor.newInstance();
    }

    /**
     * 扫描 DTO 继承层级并创建一次性元数据快照。
     *
     * @param modelClass DTO 类型
     * @return 元数据快照
     */
    private static ExcelModelMetadata parse(Class<?> modelClass) {
        List<FieldMetadata> fields = new ArrayList<>();
        // 子类字段先于父类字段；静态和 transient 字段不属于 DTO 数据列。
        for (Class<?> type = modelClass; type != null && type != Object.class;
             type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())
                        || Modifier.isTransient(field.getModifiers())) {
                    continue;
                }
                field.setAccessible(true);
                /*
                 * 无注解字段同样缓存，以便定制实现或显式列定义按字段名引用。
                 */
                fields.add(new FieldMetadata(field, field.getAnnotation(ExcelColumn.class)));
            }
        }
        return new ExcelModelMetadata(fields, findConstructor(modelClass));
    }

    /**
     * 查找并准备 DTO 无参构造器；导出 DTO 可以没有该构造器。
     *
     * @param modelClass DTO 类型
     * @return 无参构造器，不存在时返回 {@code null}
     */
    private static Constructor<?> findConstructor(Class<?> modelClass) {
        try {
            Constructor<?> result = modelClass.getDeclaredConstructor();
            result.setAccessible(true);
            return result;
        } catch (NoSuchMethodException exception) {
            return null;
        }
    }

    /**
     * 单个 DTO 字段及其 Excel 注解元数据。
     *
     * @author Vic.xu
     * @since 2026-12-08
     */
    @Getter
    public static final class FieldMetadata {

        /**
         * DTO 字段。
         */
        private final Field field;

        /**
         * Excel 列注解；字段未标注时为 {@code null}。
         */
        private final ExcelColumn annotation;

        /**
         * 创建字段元数据。
         *
         * @param field      DTO 字段
         * @param annotation Excel 列注解，可以为空
         */
        private FieldMetadata(Field field, ExcelColumn annotation) {
            this.field = field;
            this.annotation = annotation;
        }

        /**
         * 为本次操作创建注解声明的字段转换器。
         *
         * <p>转换器实例不进入全局缓存，避免有状态转换器在并发请求间共享。</p>
         *
         * @return 字段转换器；未配置时返回 {@code null}
         */
        public ExcelValueConverter<?> newConverter() {
            if (annotation == null
                    || annotation.converter() == NoopExcelValueConverter.class) {
                return null;
            }
            try {
                return annotation.converter().getDeclaredConstructor().newInstance();
            } catch (ReflectiveOperationException exception) {
                throw new ExcelException(
                        ExcelExceptionCategory.CONFIGURATION,
                        "无法创建字段转换器: " + annotation.converter().getName(),
                        exception);
            }
        }
    }
}
