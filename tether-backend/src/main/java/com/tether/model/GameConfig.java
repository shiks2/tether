package com.tether.model;

import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Type;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "game_configs", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"project_id", "key", "environment"})
})
@Getter
@Setter
@NoArgsConstructor
public class GameConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @Column(nullable = false)
    private String key;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> value = new HashMap<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GameEnvironment environment;

}
