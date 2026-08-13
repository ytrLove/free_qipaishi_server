package com.qipaishi.config;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Configuration
public class JacksonConfig {

    private static final DateTimeFormatter OUT = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm");

    private static final DateTimeFormatter[] IN = {
            DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm"),
            DateTimeFormatter.ofPattern("yyyy/M/d HH:mm"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd"),
            DateTimeFormatter.ofPattern("yyyy-M-d"),
            DateTimeFormatter.ofPattern("yyyyMMddHHmmss"),
    };

    @Bean
    public Jackson2ObjectMapperBuilderCustomizer jacksonCustomizer() {
        SimpleModule module = new SimpleModule("localDateTimeModule");
        module.addSerializer(LocalDateTime.class, new LocalDateTimeSerializer(OUT));
        module.addDeserializer(LocalDateTime.class, new FlexibleLocalDateTimeDeserializer());
        return builder -> builder.modulesToInstall(module);
    }

    public static class FlexibleLocalDateTimeDeserializer extends JsonDeserializer<LocalDateTime> {
        @Override
        public LocalDateTime deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
            String text = p.getText();
            if (text == null || text.isBlank()) {
                return null;
            }
            String t = text.trim().replace("/", "-");
            for (DateTimeFormatter formatter : IN) {
                try {
                    return LocalDateTime.parse(t, formatter);
                } catch (Exception ignored) {
                }
            }
            for (DateTimeFormatter formatter : IN) {
                try {
                    return LocalDate.parse(t, formatter).atStartOfDay();
                } catch (Exception ignored) {
                }
            }
            throw new IOException("时间格式错误: " + text);
        }
    }
}
