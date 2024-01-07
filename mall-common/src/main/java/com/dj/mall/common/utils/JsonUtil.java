package com.dj.mall.common.utils;//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//



import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectReader;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.util.List;
import java.util.Map;

public class JsonUtil {
    private static final ObjectWriter OBJECT_MAPPER_SNAKE_CASE_WRITER;
    private static final ObjectReader OBJECT_MAPPER_SNAKE_CASE_READER;
    private static final ObjectMapper OBJECT_MAPPER;
    private static final ObjectWriter OBJECT_WRITER;
    private static final ObjectReader OBJECT_READER;
    private static final ObjectReader OBJECT_READER_IGNORE_UNKNOWN_PROPS;

    public JsonUtil() {
    }

    public static Map<String, Object> fromJson(String json) {
        try {
            return (Map)OBJECT_READER.forType(Map.class).readValue(json);
        } catch (IOException var2) {
            throw new RuntimeException(var2);
        }
    }

    public static JsonNode toJsonNode(String json) {
        try {
            return OBJECT_READER.readTree(json);
        } catch (IOException var2) {
            throw new RuntimeException(var2);
        }
    }

    public static String toJsonStringWithSnakeCaseName(Object object) {
        try {
            return OBJECT_MAPPER_SNAKE_CASE_WRITER.writeValueAsString(object);
        } catch (JsonProcessingException var2) {
            throw new RuntimeException(var2);
        }
    }

    public static String toJsonString(Object object) {
        try {
            return OBJECT_WRITER.writeValueAsString(object);
        } catch (JsonProcessingException var2) {
            throw new RuntimeException(var2);
        }
    }

    public static <T> T fromJson(String json, Class<T> clazz) {
        try {
            return OBJECT_READER.forType(clazz).readValue(json);
        } catch (IOException var3) {
            throw new RuntimeException(var3);
        }
    }

    public static <T> T fromJson(String json, Class<T> clazz, boolean ignoreUnknownProperties) {
        try {
            return ignoreUnknownProperties ? OBJECT_READER_IGNORE_UNKNOWN_PROPS.forType(clazz).readValue(json) : OBJECT_READER.forType(clazz).readValue(json);
        } catch (IOException var4) {
            throw new RuntimeException(var4);
        }
    }

    public static <T> T fromJsonWithSnakeCaseName(String json, Class<T> clazz) {
        try {
            return OBJECT_MAPPER_SNAKE_CASE_READER.forType(clazz).readValue(json);
        } catch (IOException var3) {
            throw new RuntimeException(var3);
        }
    }

    public static <T> List<T> parseJArray(String json, Class<T> clazz) {
        try {
            return (List)OBJECT_READER.forType(OBJECT_READER.getTypeFactory().constructCollectionType(List.class, clazz)).readValue(json);
        } catch (IOException var3) {
            throw new RuntimeException(var3);
        }
    }

    public static ObjectNode createJsonNode() {
        return OBJECT_MAPPER.createObjectNode();
    }

    public static ArrayNode createJsonArrayNode() {
        return OBJECT_MAPPER.createArrayNode();
    }

    static {
        ObjectMapper objectMapperSnakeCase = new ObjectMapper();
        objectMapperSnakeCase.setPropertyNamingStrategy(PropertyNamingStrategy.SNAKE_CASE);
        OBJECT_MAPPER_SNAKE_CASE_WRITER = objectMapperSnakeCase.writer();
        OBJECT_MAPPER_SNAKE_CASE_READER = objectMapperSnakeCase.reader();
        ObjectMapper objectMapperIgnoreUnknownProps = new ObjectMapper();
        objectMapperIgnoreUnknownProps.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        OBJECT_READER_IGNORE_UNKNOWN_PROPS = objectMapperIgnoreUnknownProps.reader();
        OBJECT_MAPPER = new ObjectMapper();
        OBJECT_WRITER = OBJECT_MAPPER.writer();
        OBJECT_READER = OBJECT_MAPPER.reader();
    }
}