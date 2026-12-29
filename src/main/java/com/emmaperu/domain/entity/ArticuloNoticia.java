package com.emmaperu.domain.entity;

import com.emmaperu.domain.enums.CategoriaNoticia;
import com.emmaperu.domain.enums.EstadoPublicacion;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * Noticia o artículo publicado por Emma Perú.
 * <p>
 * Alimenta la sección pública Noticias y los contenidos destacados de Inicio.
 * Contiene título, categoría editorial, extracto, contenido, imagen, tiempo de
 * lectura, estado de publicación y un enlace interno opcional. Se administra desde
 * el módulo «Noticias». El contenido se almacena como texto y la API futura definirá
 * su formato de párrafos; el enlace relacionado apunta a rutas públicas existentes.
 * No se elimina físicamente para conservar historial editorial.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
@Entity
@Table(
        name = "news_articles",
        uniqueConstraints = @UniqueConstraint(name = "uk_news_articles_slug", columnNames = "slug"),
        indexes = {
                @Index(name = "idx_news_articles_status_published", columnList = "status, published_at"),
                @Index(name = "idx_news_articles_category", columnList = "category")
        }
)
public class ArticuloNoticia extends EntidadAuditable {

    @EqualsAndHashCode.Include
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "slug", nullable = false, length = 180)
    private String slug;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 30)
    private CategoriaNoticia category;

    @Column(name = "excerpt", nullable = false, length = 500)
    private String excerpt;

    @Column(name = "content", nullable = false, columnDefinition = "longtext")
    private String content;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(name = "read_time_minutes")
    private Integer readTimeMinutes;

    @Column(name = "featured", nullable = false)
    private boolean featured;

    @Column(name = "related_route_label", length = 150)
    private String relatedRouteLabel;

    @Column(name = "related_route_path", length = 255)
    private String relatedRoutePath;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private EstadoPublicacion status;

    @Column(name = "published_at")
    private Instant publishedAt;
}
