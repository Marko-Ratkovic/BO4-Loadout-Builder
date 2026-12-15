package com.marko.bo4loadoutbuilder.entity;

import com.marko.bo4loadoutbuilder.enums.PerkSlot;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity
@Table(name = "perks")
@Getter
@Setter
@NoArgsConstructor
public class Perk {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 100)
    @Column(nullable = false, unique = true, length = 100)
    private String name;

     // which column the perk is in either PERK_1, PERK_2, or PERK_3
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PerkSlot slot;

    @Size(max = 2000)
    @Column(length = 2000)
    private String description;

    @Column(length = 512)
    private String imagePath;
}
