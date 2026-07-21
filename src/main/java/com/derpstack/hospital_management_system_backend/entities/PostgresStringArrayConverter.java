package com.derpstack.hospital_management_system_backend.entities;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Array;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Converter
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PostgresStringArrayConverter implements AttributeConverter<List<String>, Array> {
    ApplicationContext applicationContext;
    @Override
    public Array convertToDatabaseColumn(List<String> attribute) {
        DataSource source = applicationContext.getBean(DataSource.class);

        try {
            Connection conn = source.getConnection();
            return conn.createArrayOf("varchar", attribute.toArray());

        } catch (SQLException e) {
            log.error(e.getMessage(), e);
        }

        return null;

    }

    @Override
    public List<String> convertToEntityAttribute(Array dbData) {
        List<String> list = new ArrayList<>();

        try {
            for(Object object : (Object[]) dbData.getArray()){
                list.add((String) object);
            }
        } catch (SQLException e) {
            log.error(e.getMessage(), e);
        }

        return list;

    }

}