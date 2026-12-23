package com.marko.bo4loadoutbuilder.dto;

import com.marko.bo4loadoutbuilder.entity.*;
import com.marko.bo4loadoutbuilder.enums.*;

import java.util.*;
import java.time.LocalDate;

public record LoadoutResponse(
        Long id, String name, String description, Boolean featured, String ownerUsername,
        WeaponSetup primary, WeaponSetup secondary,
        GearResponse gear, EquipmentResponse equipment, boolean specialIssue,
        int equipmentQuantity,
        List<PerkResponse> perks, List<WildcardResponse> wildcards,
        int totalPicks, LocalDate createdAt) {

    public static LoadoutResponse from(Loadout l, int totalPicks) {
        return new LoadoutResponse(
                l.getId(), l.getName(), l.getDescription(), l.getFeatured(),
                l.getOwner() == null ? null : l.getOwner().getUsername(),
                setupFor(l, WeaponSlot.PRIMARY), setupFor(l, WeaponSlot.SECONDARY),
                l.getGear() == null ? null : GearResponse.from(l.getGear()),
                l.getEquipment() == null ? null : EquipmentResponse.from(l.getEquipment()),
                l.isSpecialIssue(),
                l.getEquipmentQuantity(),
                l.getPerks().stream()
                        .sorted(Comparator.comparing(Perk::getSlot).thenComparing(Perk::getName))
                        .map(PerkResponse::from).toList(),
                l.getWildcards().stream()
                        .sorted(Comparator.comparing(Wildcard::getName))
                        .map(WildcardResponse::from).toList(),
                totalPicks,
                l.getCreatedAt().toLocalDate());
    }

    private static WeaponSetup setupFor(Loadout loadout, WeaponSlot weaponSlot) {
        Weapon weapon = weaponSlot == WeaponSlot.PRIMARY
                ? loadout.getPrimaryWeapon() : loadout.getSecondaryWeapon();
        if (weapon == null) {
            return null;
        }

        Map<AttachmentSlot, Attachment> bySlot = new EnumMap<>(AttachmentSlot.class);
        for (LoadoutAttachment row : loadout.getAttachments()) {
            if (row.getWeaponSlot() == weaponSlot) {
                bySlot.put(row.getSlot(), row.getAttachment());
            }
        }

        Attachment optic = bySlot.get(AttachmentSlot.OPTIC);
        Attachment slot4 = bySlot.get(AttachmentSlot.ATTACHMENT_4);
        boolean hasMod = slot4 != null && slot4.getType() == AttachmentType.OPERATOR_MOD;

        List<AttachmentResponse> normal = new ArrayList<>();
        for (AttachmentSlot s : EnumSet.range(AttachmentSlot.ATTACHMENT_1, AttachmentSlot.ATTACHMENT_5)) {
            Attachment a = bySlot.get(s);
            if (a != null && a.getType() != AttachmentType.OPERATOR_MOD) {
                normal.add(AttachmentResponse.from(a));
            }
        }

        return new WeaponSetup(WeaponResponse.from(weapon),
                optic == null ? null : AttachmentResponse.from(optic),
                normal,
                hasMod ? AttachmentResponse.from(slot4) : null);
    }
}
