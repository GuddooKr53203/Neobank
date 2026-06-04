package com.neobank.config;

import org.springframework.boot.autoconfigure.orm.jpa.HibernatePropertiesCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class HibernateManualSchemaConfig {

    /**
     * Enforce manual-schema mode:
     * - Hibernate will validate entity mappings against existing DB tables.
     * - Hibernate will NOT create/update/drop tables or columns.
     */
    @Bean
    public HibernatePropertiesCustomizer hibernateDdlAutoDisableCustomizer() {
        return (Map<String, Object> props) -> {
            props.put("hibernate.hbm2ddl.auto", "validate");
            props.put("javax.persistence.schema-generation.database.action", "none");
        };
    }
}
