package com.marko.bo4loadoutbuilder.dto;

import com.marko.bo4loadoutbuilder.entity.Perk;
import com.marko.bo4loadoutbuilder.enums.PerkSlot;

public record PerkResponse(Long id, String name, PerkSlot slot, String description, String imagePath) {
    public static PerkResponse from(Perk p) {
        return new PerkResponse(p.getId(), p.getName(), p.getSlot(), p.getDescription(), p.getImagePath());
    }
}
