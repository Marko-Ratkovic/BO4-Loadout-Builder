package com.marko.bo4loadoutbuilder.dto;

import com.marko.bo4loadoutbuilder.entity.Equipment;

public record EquipmentResponse(Long id, String name, String description, String imagePath) {
    public static EquipmentResponse from(Equipment e) {
        return new EquipmentResponse(e.getId(), e.getName(), e.getDescription(), e.getImagePath());
    }
}
