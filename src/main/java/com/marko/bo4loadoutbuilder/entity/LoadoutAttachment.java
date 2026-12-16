package com.marko.bo4loadoutbuilder.entity;

import com.marko.bo4loadoutbuilder.enums.AttachmentSlot;
import com.marko.bo4loadoutbuilder.enums.WeaponSlot;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "loadout_attachments",
        uniqueConstraints = @UniqueConstraint(columnNames = {"loadout_id", "weapon_slot", "slot"}))
@Getter
@Setter
@NoArgsConstructor
public class LoadoutAttachment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "loadout_id", nullable = false)
    private Loadout loadout;

    // PRIMARY or SECONDARY
    @Enumerated(EnumType.STRING)
    @Column(name = "weapon_slot", nullable = false, length = 20)
    private WeaponSlot weaponSlot;

    // OPTIC, ATTACHMENT_1 ... ATTACHMENT_5
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AttachmentSlot slot;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "attachment_id", nullable = false)
    private Attachment attachment;
}
