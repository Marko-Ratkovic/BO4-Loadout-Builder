package com.marko.bo4loadoutbuilder.entity;

import com.marko.bo4loadoutbuilder.enums.WeaponCategory;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.*;

@Entity
@Table(name = "weapons")
@Getter
@Setter
@NoArgsConstructor
public class Weapon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 100)
    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private WeaponCategory category;

    // null = this weapon has no operator mod
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "operator_mod_id")
    private Attachment operatorMod;

    @ManyToMany
    @JoinTable(name = "weapon_attachments",
            joinColumns = @JoinColumn(name = "weapon_id"),
            inverseJoinColumns = @JoinColumn(name = "attachment_id"))
    private Set<Attachment> availableAttachments = new HashSet<>();

    @Size(max = 2000)
    @Column(length = 2000)
    private String description;

    @Column(length = 512)
    private String imagePath;
}
