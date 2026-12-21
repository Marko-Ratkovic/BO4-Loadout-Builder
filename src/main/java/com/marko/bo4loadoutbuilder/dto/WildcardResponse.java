package com.marko.bo4loadoutbuilder.dto;

import com.marko.bo4loadoutbuilder.entity.Wildcard;
import com.marko.bo4loadoutbuilder.enums.WildcardEffect;

public record WildcardResponse(Long id, String name, WildcardEffect effect,
                               String description, String imagePath) {
    public static WildcardResponse from(Wildcard w) {
        return new WildcardResponse(w.getId(), w.getName(), w.getEffect(), w.getDescription(), w.getImagePath());
    }
}
