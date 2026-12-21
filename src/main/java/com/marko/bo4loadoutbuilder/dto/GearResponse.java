package com.marko.bo4loadoutbuilder.dto;

import com.marko.bo4loadoutbuilder.entity.Gear;

public record GearResponse(Long id, String name, String description, String imagePath) {
    public static GearResponse from(Gear g) {
        return new GearResponse(g.getId(), g.getName(), g.getDescription(), g.getImagePath());
    }
}
