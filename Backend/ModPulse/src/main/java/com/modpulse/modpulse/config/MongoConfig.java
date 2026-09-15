package com.modpulse.modpulse.config;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Date;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.data.convert.WritingConverter;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions;

@Configuration
public class MongoConfig {
    @Bean
    MongoCustomConversions mongoCustomConversions() {
        return MongoCustomConversions.create(adapter -> {
            adapter.registerConverter(OffsetDateTimeWrite.INSTANCE);
            adapter.registerConverter(OffsetDateTimeRead.INSTANCE);
        });
    }

    @WritingConverter
    enum OffsetDateTimeWrite implements Converter<OffsetDateTime, Date> {
        INSTANCE;
        public Date convert(OffsetDateTime value) { return Date.from(value.toInstant()); }
    }

    @ReadingConverter
    enum OffsetDateTimeRead implements Converter<Date, OffsetDateTime> {
        INSTANCE;
        public OffsetDateTime convert(Date value) { return value.toInstant().atOffset(ZoneOffset.UTC); }
    }
}
