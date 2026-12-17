package br.com.pronto.sites.site;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.json.JsonMapper;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

@Repository
public class SiteRepository {

    private final JdbcClient jdbc;
    private final JsonMapper json;

    public SiteRepository(JdbcClient jdbc, JsonMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    public UUID inserir(String slug, SiteContent conteudo) {
        return jdbc.sql("""
                        INSERT INTO site (slug, categoria, status, conteudo)
                        VALUES (:slug, :categoria, :status, CAST(:conteudo AS jsonb))
                        RETURNING id
                        """)
                .param("slug", slug)
                .param("categoria", conteudo.categoria().name())
                .param("status", SiteStatus.PREVIA.name())
                .param("conteudo", json.writeValueAsString(conteudo))
                .query(UUID.class)
                .single();
    }

    public Optional<Site> buscarPorId(UUID id) {
        return jdbc.sql("""
                        SELECT id, slug, categoria, status, conteudo, criado_em
                        FROM site
                        WHERE id = :id
                        """)
                .param("id", id)
                .query(siteRowMapper())
                .optional();
    }

    private RowMapper<Site> siteRowMapper() {
        return (rs, numeroLinha) -> new Site(
                rs.getObject("id", UUID.class),
                rs.getString("slug"),
                Categoria.valueOf(rs.getString("categoria")),
                SiteStatus.valueOf(rs.getString("status")),
                json.readValue(rs.getString("conteudo"), SiteContent.class),
                rs.getObject("criado_em", OffsetDateTime.class)
        );
    }
}