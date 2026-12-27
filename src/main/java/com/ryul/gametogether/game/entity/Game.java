package com.ryul.gametogether.game.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity 
@Getter 
@NoArgsConstructor (access = AccessLevel.PROTECTED)
public class Game {
    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column (nullable = false, unique = true, length = 50)
    private String name;

    @Column (length = 50)
    private String genre;

    public Game(String gameName, String genreName) {
        this.name = gameName;
        this.genre = genreName;
    }
}
