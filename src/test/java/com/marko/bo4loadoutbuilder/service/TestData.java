package com.marko.bo4loadoutbuilder.service;

import com.marko.bo4loadoutbuilder.entity.*;
import com.marko.bo4loadoutbuilder.enums.*;

import java.util.*;

final class TestData {

    private static long nextId = 1;

    private TestData() {
    }

    private static long id() {
        return nextId++;
    }

    static Weapon weapon(String name, WeaponCategory category) {
        Weapon weapon = new Weapon();
        weapon.setId(id());
        weapon.setName(name);
        weapon.setCategory(category);
        return weapon;
    }

    static Attachment attachment(String name, AttachmentType type, int cost) {
        Attachment attachment = new Attachment();
        attachment.setId(id());
        attachment.setName(name);
        attachment.setType(type);
        attachment.setCost(cost);
        return attachment;
    }

    static Attachment attachment(String name) {
        return attachment(name, AttachmentType.ATTACHMENT, 1);
    }

    static Attachment optic(String name) {
        return attachment(name, AttachmentType.OPTIC, 1);
    }

    static Attachment upgrade(String name, Attachment base) {
        Attachment upgrade = attachment(name);
        upgrade.setRequires(base);
        return upgrade;
    }

    static Perk perk(String name, PerkSlot slot) {
        Perk perk = new Perk();
        perk.setId(id());
        perk.setName(name);
        perk.setSlot(slot);
        return perk;
    }

    static Wildcard wildcard(String name, WildcardEffect effect) {
        Wildcard wildcard = new Wildcard();
        wildcard.setId(id());
        wildcard.setName(name);
        wildcard.setEffect(effect);
        return wildcard;
    }

    static Equipment equipment(String name, int maxQuantity) {
        Equipment equipment = new Equipment();
        equipment.setId(id());
        equipment.setName(name);
        equipment.setMaxQuantity(maxQuantity);
        return equipment;
    }

    static Gear gear(String name) {
        Gear gear = new Gear();
        gear.setId(id());
        gear.setName(name);
        return gear;
    }

    static UserAccount user(long id, String username) {
        UserAccount user = new UserAccount();
        user.setId(id);
        user.setUsername(username);
        return user;
    }

    static Loadout loadout() {
        Loadout loadout = new Loadout();
        loadout.setId(id());
        loadout.setName("Test loadout");
        return loadout;
    }

    // makes these attachments available to a weapon
    static void pool(Weapon weapon, Attachment... attachments) {
        weapon.getAvailableAttachments().addAll(Arrays.asList(attachments));
    }

    // puts an attachment in a slot of one of the loadout's weapons
    static void give(Loadout loadout, WeaponSlot weaponSlot, AttachmentSlot slot, Attachment attachment) {
        LoadoutAttachment row = new LoadoutAttachment();
        row.setWeaponSlot(weaponSlot);
        row.setSlot(slot);
        row.setAttachment(attachment);
        loadout.addAttachment(row);
    }
}
