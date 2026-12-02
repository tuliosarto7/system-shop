package com.shop.system_shop;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:migracao;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH",
        "spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect",
        "spring.jpa.hibernate.ddl-auto=validate",
        "spring.flyway.enabled=true"
})
@ActiveProfiles("h2")
class MigracaoDoBancoTests {

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void migracaoCriaAsTabelasNoEsquemaDaLojaEAsEntidadesBatemComElas() {
        assertEquals(1, tabelasChamadasVendaNoEsquema("loja"));
        assertEquals(0, tabelasChamadasVendaNoEsquema("public"));
    }

    private Integer tabelasChamadasVendaNoEsquema(String esquema) {
        return jdbc.queryForObject(
                "select count(*) from information_schema.tables where table_schema = ? and table_name = 'venda'",
                Integer.class, esquema);
    }
}
