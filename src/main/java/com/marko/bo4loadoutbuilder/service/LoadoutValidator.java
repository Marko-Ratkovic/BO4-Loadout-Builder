package com.marko.bo4loadoutbuilder.service;

import com.marko.bo4loadoutbuilder.entity.*;
import com.marko.bo4loadoutbuilder.enums.*;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class LoadoutValidator {

    static final int MAX_PICKS = 10;
    static final int MAX_WILDCARDS = 3;

    public void validate(Loadout loadout) {
        validateWeapons(loadout);
        validateAttachments(loadout);
        validateEquipment(loadout);
        validatePerksAndWildcards(loadout);

        int picks = countPicks(loadout);
        if (picks > MAX_PICKS) {
            throw new BadRequestException("A loadout can use at most " + MAX_PICKS
                    + " picks, but this one uses " + picks + ".");
        }
    }

    // every filled slot costs 1, attachments cost their own `cost`,
    // and Special Issue (no equipment) costs 0
    public int countPicks(Loadout loadout) {
        int picks = 0;
        if (loadout.getPrimaryWeapon() != null) {
            picks++;
        }
        if (loadout.getSecondaryWeapon() != null) {
            picks++;
        }
        if (loadout.getGear() != null) {
            picks++;
        }
        if (loadout.getEquipment() != null) {
            picks += loadout.getEquipmentQuantity();
        }
        picks += loadout.getPerks().size();
        picks += loadout.getWildcards().size();
        for (LoadoutAttachment row : loadout.getAttachments()) {
            picks += row.getAttachment().getCost();
        }
        return picks;
    }

    private void validateWeapons(Loadout loadout) {
        Weapon primary = loadout.getPrimaryWeapon();
        if (primary != null && primary.getCategory().getSlot() != WeaponSlot.PRIMARY) {
            throw new BadRequestException(primary.getName() + " can't be used as a primary weapon.");
        }
        Weapon secondary = loadout.getSecondaryWeapon();
        if (secondary != null && secondary.getCategory().getSlot() != WeaponSlot.SECONDARY) {
            throw new BadRequestException(secondary.getName() + " can't be used as a secondary weapon.");
        }
    }

    private void validateAttachments(Loadout loadout) {
        Set<String> usedSlots = new HashSet<>();

        for (LoadoutAttachment row : loadout.getAttachments()) {
            WeaponSlot weaponSlot = row.getWeaponSlot();
            Attachment attachment = row.getAttachment();
            Weapon weapon = weaponFor(loadout, weaponSlot);

            if (weapon == null) {
                throw new BadRequestException("Choose a " + weaponSlot.name().toLowerCase()
                        + " weapon before adding attachments to it.");
            }
            if (!usedSlots.add(weaponSlot + ":" + row.getSlot())) {
                throw new BadRequestException("Two attachments were placed in the same slot.");
            }

            if (attachment.getType() == AttachmentType.OPERATOR_MOD) {
                throw new BadRequestException("Operator mods need the Operator Mod wildcard.");
            }
            boolean opticSlot = row.getSlot() == AttachmentSlot.OPTIC;
            if (attachment.getType() == AttachmentType.OPTIC && !opticSlot) {
                throw new BadRequestException(attachment.getName() + " is an optic and only fits the optic slot.");
            }
            if (attachment.getType() == AttachmentType.ATTACHMENT && opticSlot) {
                throw new BadRequestException(attachment.getName() + " isn't an optic.");
            }

            boolean inPool = weapon.getAvailableAttachments().stream()
                    .anyMatch(a -> a.getId().equals(attachment.getId()));
            if (!inPool) {
                throw new BadRequestException(attachment.getName() + " isn't available on " + weapon.getName() + ".");
            }

            Attachment base = attachment.getRequires();
            if (base != null) {
                boolean baseEquipped = loadout.getAttachments().stream()
                        .filter(r -> r.getWeaponSlot() == weaponSlot)
                        .anyMatch(r -> r.getAttachment().getId().equals(base.getId()));
                if (!baseEquipped) {
                    throw new BadRequestException(attachment.getName() + " needs " + base.getName()
                            + " equipped first.");
                }
            }
        }
    }

    private void validateEquipment(Loadout loadout) {
        Equipment equipment = loadout.getEquipment();
        if (equipment == null) {
            loadout.setEquipmentQuantity(1);              // Special Issue has no second copy
        } else if (loadout.getEquipmentQuantity() > equipment.getMaxQuantity()) {
            throw new BadRequestException(equipment.getName() + " can only be taken once.");
        }
    }

    private void validatePerksAndWildcards(Loadout loadout) {
        if (loadout.getWildcards().size() > MAX_WILDCARDS) {
            throw new BadRequestException("A loadout can have at most " + MAX_WILDCARDS + " wildcards.");
        }
        Set<PerkSlot> columns = EnumSet.noneOf(PerkSlot.class);
        for (Perk perk : loadout.getPerks()) {
            if (!columns.add(perk.getSlot())) {
                throw new BadRequestException("Only one perk is allowed per perk column.");
            }
        }
    }

    private Weapon weaponFor(Loadout loadout, WeaponSlot slot) {
        return slot == WeaponSlot.PRIMARY ? loadout.getPrimaryWeapon() : loadout.getSecondaryWeapon();
    }
}
