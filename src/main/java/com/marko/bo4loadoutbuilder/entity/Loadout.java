package com.marko.bo4loadoutbuilder.entity;

import jakarta.persistence.*;
import jakarta.persistence.CascadeType;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.*;

import java.time.OffsetDateTime;
import java.util.*;

@Entity
@Table(name = "loadouts")
@Getter
@Setter
@NoArgsConstructor
public class Loadout {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String name;

    @Size(max = 2000)
    @Column(length = 2000)
    private String description;

    // shows on the homepage
    @Column(nullable = false)
    private Boolean featured = false;

    // null for admin-made meta loadouts
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    private UserAccount owner;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "primary_weapon_id")
    private Weapon primaryWeapon;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "secondary_weapon_id")
    private Weapon secondaryWeapon;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gear_id")
    private Gear gear;

    // null = Special Issue (free default, 0 cost)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipment_id")
    private Equipment equipment;

    @Min(1)
    @Max(2)
    @Column(nullable = false, columnDefinition = "integer default 1")
    private Integer equipmentQuantity = 1;     // the second copy costs 1 more pick

    @ManyToMany
    @JoinTable(name = "loadout_perks",
            joinColumns = @JoinColumn(name = "loadout_id"),
            inverseJoinColumns = @JoinColumn(name = "perk_id"))
    private Set<Perk> perks = new HashSet<>();

    @ManyToMany
    @JoinTable(name = "loadout_wildcards",
            joinColumns = @JoinColumn(name = "loadout_id"),
            inverseJoinColumns = @JoinColumn(name = "wildcard_id"))
    private Set<Wildcard> wildcards = new HashSet<>();

    @OneToMany(mappedBy = "loadout", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LoadoutAttachment> attachments = new ArrayList<>();

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private OffsetDateTime updatedAt;

    public boolean isSpecialIssue() {
        return equipment == null;
    }

    public void addAttachment(LoadoutAttachment attachment) {
        attachment.setLoadout(this);
        attachments.add(attachment);
    }
}
