package com.marko.bo4loadoutbuilder.enums;

public enum WeaponCategory {
    // primary
    ASSAULT_RIFLE(WeaponSlot.PRIMARY),
    SMG(WeaponSlot.PRIMARY),
    LMG(WeaponSlot.PRIMARY),
    TACTICAL_RIFLE(WeaponSlot.PRIMARY),
    SNIPER_RIFLE(WeaponSlot.PRIMARY),

    // secondary
    PISTOL(WeaponSlot.SECONDARY),
    LAUNCHER(WeaponSlot.SECONDARY),
    SHOTGUN(WeaponSlot.SECONDARY),
    MELEE(WeaponSlot.SECONDARY),
    SPECIAL(WeaponSlot.SECONDARY);

    private final WeaponSlot slot;

    WeaponCategory(WeaponSlot slot) {
        this.slot = slot;
    }

    public WeaponSlot getSlot() {
        return slot;
    }
}
