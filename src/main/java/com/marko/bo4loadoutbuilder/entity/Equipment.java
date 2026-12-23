package com.marko.bo4loadoutbuilder.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Table(name = "equipment")
@Getter
@Setter
@NoArgsConstructor
public class Equipment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 100)
    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Min(1)
    @Max(2)
    @Column(nullable = false, columnDefinition = "integer default 1")
    private Integer maxQuantity = 1;     // 2 for items you can take twice

    @Size(max = 2000)
    @Column(length = 2000)
    private String description;

    @Column(length = 512)
    private String imagePath;
}
