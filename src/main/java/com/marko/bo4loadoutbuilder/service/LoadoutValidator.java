package com.marko.bo4loadoutbuilder.service;

import com.marko.bo4loadoutbuilder.entity.*;
import com.marko.bo4loadoutbuilder.enums.*;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class LoadoutValidator {

    static final int MAX_PICKS = 10;
    static final int MAX_WILDCARDS = 3;

    public void validate(Loadout loadout) {
        validateWildcards(loadout);
        validateWeapons(loadout);
        validateAttachments(loadout);
        validateEquipment(loadout);
        validatePerks(loadout);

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
        if (loadout.getPrimaryWeapon() != null) picks++;
        if (loadout.getSecondaryWeapon() != null) picks++;
        if (loadout.getGear() != null) picks++;
        if (loadout.getEquipment() != null) picks += loadout.getEquipmentQuantity();
        picks += loadout.getPerks().size();
        picks += loadout.getWildcards().size();
        for (LoadoutAttachment row : loadout.getAttachments()) {
            picks += row.getAttachment().getCost();
        }
        return picks;
    }

    // ---- wildcards ----

    private void validateWildcards(Loadout loadout) {
        if (loadout.getWildcards().size() > MAX_WILDCARDS) {
            throw new BadRequestException("A loadout can have at most " + MAX_WILDCARDS + " wildcards.");
        }
        if (has(loadout, WildcardEffect.OVERKILL) && has(loadout, WildcardEffect.UNDERKILL)) {
            throw new BadRequestException("Overkill and Underkill can't be used together.");
        }
    }

    // ---- weapons ----

    private void validateWeapons(Loadout loadout) {
        Weapon primary = loadout.getPrimaryWeapon();
        if (primary != null && primary.getCategory().getSlot() != WeaponSlot.PRIMARY
                && !has(loadout, WildcardEffect.UNDERKILL)) {
            throw new BadRequestException(primary.getName()
                    + " is a secondary weapon. It needs Underkill to go in the primary slot.");
        }
        Weapon secondary = loadout.getSecondaryWeapon();
        if (secondary != null && secondary.getCategory().getSlot() != WeaponSlot.SECONDARY
                && !has(loadout, WildcardEffect.OVERKILL)) {
            throw new BadRequestException(secondary.getName()
                    + " is a primary weapon. It needs Overkill to go in the secondary slot.");
        }
    }

    // ---- attachments ----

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
                validateOperatorMod(loadout, row, weapon);
                continue;               // a mod has its own rules, not the pool or Gunfighter ones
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

            validateSlotUnlocked(loadout, weaponSlot, row.getSlot());
        }
    }

    // slots 3, 4 and 5 are locked: each Gunfighter wildcard for that weapon
    // unlocks one more, in order. The wildcard's number doesn't matter.
    private void validateSlotUnlocked(Loadout loadout, WeaponSlot weaponSlot, AttachmentSlot slot) {
        int required = switch (slot) {
            case ATTACHMENT_3 -> 1;
            case ATTACHMENT_4 -> 2;
            case ATTACHMENT_5 -> 3;
            default -> 0;               // OPTIC, ATTACHMENT_1 and 2 are always open
        };
        WildcardEffect gunfighter = weaponSlot == WeaponSlot.PRIMARY
                ? WildcardEffect.PRIMARY_GUNFIGHTER : WildcardEffect.SECONDARY_GUNFIGHTER;
        if (count(loadout, gunfighter) < required) {
            throw new BadRequestException("That attachment slot is locked. Equip a Gunfighter wildcard to unlock it.");
        }
    }

    // the operator mod needs only its own wildcard, is saved in ATTACHMENT_4,
    // and fills slots 4 and 5 together
    private void validateOperatorMod(Loadout loadout, LoadoutAttachment row, Weapon weapon) {
        WeaponSlot weaponSlot = row.getWeaponSlot();
        boolean primary = weaponSlot == WeaponSlot.PRIMARY;
        WildcardEffect needed = primary
                ? WildcardEffect.PRIMARY_OPERATOR_MOD : WildcardEffect.SECONDARY_OPERATOR_MOD;

        if (!has(loadout, needed)) {
            throw new BadRequestException("An operator mod needs the "
                    + (primary ? "Primary" : "Secondary") + " Operator Mod wildcard.");
        }
        Attachment own = weapon.getOperatorMod();
        if (own == null || !own.getId().equals(row.getAttachment().getId())) {
            throw new BadRequestException(weapon.getName() + " doesn't have that operator mod.");
        }
        if (row.getSlot() != AttachmentSlot.ATTACHMENT_4) {
            throw new BadRequestException("An operator mod fills attachment slots 4 and 5.");
        }
        boolean slot5Used = loadout.getAttachments().stream()
                .anyMatch(r -> r.getWeaponSlot() == weaponSlot && r.getSlot() == AttachmentSlot.ATTACHMENT_5);
        if (slot5Used) {
            throw new BadRequestException("The operator mod uses attachment slot 5, so nothing else can go there.");
        }
    }

    // ---- equipment ----

    private void validateEquipment(Loadout loadout) {
        Equipment equipment = loadout.getEquipment();
        if (equipment == null) {
            loadout.setEquipmentQuantity(1);              // Special Issue has no second copy
        } else if (loadout.getEquipmentQuantity() > equipment.getMaxQuantity()) {
            throw new BadRequestException(equipment.getName() + " can only be taken once.");
        }
    }

    // ---- perks ----

    // 3 perk slots, plus one extra for each Perk Greed. Normally a tier fits only in its own
    // column (two with that tier's Greed). Perk Gluttony opens the three base slots to that
    // tier, but the extra slot still needs that tier's own Perk Greed.
    private void validatePerks(Loadout loadout) {
        int totalSlots = 3 + (int) Arrays.stream(PerkSlot.values())
                .filter(tier -> has(loadout, greedFor(tier))).count();
        if (loadout.getPerks().size() > totalSlots) {
            throw new BadRequestException("Too many perks. You have " + totalSlots + " perk slots.");
        }

        Map<PerkSlot, Long> perTier = loadout.getPerks().stream()
                .collect(Collectors.groupingBy(Perk::getSlot, Collectors.counting()));

        perTier.forEach((tier, used) -> {
            long extra = has(loadout, greedFor(tier)) ? 1 : 0;     // the extra slot only comes from this tier's Greed
            long capacity = (has(loadout, gluttonyFor(tier)) ? 3 : 1) + extra;
            if (used > capacity) {
                throw new BadRequestException("Too many " + tier.name().replace('_', ' ').toLowerCase()
                        + " perks. Perk Greed adds a slot and Perk Gluttony opens the others.");
            }
        });
    }

    private WildcardEffect greedFor(PerkSlot tier) {
        return switch (tier) {
            case PERK_1 -> WildcardEffect.PERK_1_GREED;
            case PERK_2 -> WildcardEffect.PERK_2_GREED;
            case PERK_3 -> WildcardEffect.PERK_3_GREED;
        };
    }

    private WildcardEffect gluttonyFor(PerkSlot tier) {
        return switch (tier) {
            case PERK_1 -> WildcardEffect.PERK_1_GLUTTONY;
            case PERK_2 -> WildcardEffect.PERK_2_GLUTTONY;
            case PERK_3 -> WildcardEffect.PERK_3_GLUTTONY;
        };
    }

    // ---- helpers ----

    private Weapon weaponFor(Loadout loadout, WeaponSlot slot) {
        return slot == WeaponSlot.PRIMARY ? loadout.getPrimaryWeapon() : loadout.getSecondaryWeapon();
    }

    private long count(Loadout loadout, WildcardEffect effect) {
        return loadout.getWildcards().stream().filter(w -> w.getEffect() == effect).count();
    }

    private boolean has(Loadout loadout, WildcardEffect effect) {
        return count(loadout, effect) > 0;
    }
}
