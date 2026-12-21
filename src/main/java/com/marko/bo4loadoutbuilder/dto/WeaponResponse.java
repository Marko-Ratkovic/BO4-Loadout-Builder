package com.marko.bo4loadoutbuilder.dto;

import com.marko.bo4loadoutbuilder.entity.Weapon;
import com.marko.bo4loadoutbuilder.enums.WeaponCategory;
import com.marko.bo4loadoutbuilder.enums.WeaponSlot;

public record WeaponResponse(Long id, String name, WeaponCategory category, WeaponSlot slot,
                             AttachmentResponse operatorMod, String description, String imagePath) {

    public static WeaponResponse from(Weapon w) {
        return new WeaponResponse(w.getId(), w.getName(), w.getCategory(), w.getCategory().getSlot(),
                w.getOperatorMod() == null ? null : AttachmentResponse.from(w.getOperatorMod()),
                w.getDescription(), w.getImagePath());
    }
}
