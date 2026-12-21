package com.marko.bo4loadoutbuilder.dto;

import com.marko.bo4loadoutbuilder.entity.Attachment;
import com.marko.bo4loadoutbuilder.enums.AttachmentType;

public record AttachmentResponse(Long id, String name, AttachmentType type, Integer cost,
                                 Long requiresId, String description, String imagePath) {

    public static AttachmentResponse from(Attachment a) {
        return new AttachmentResponse(a.getId(), a.getName(), a.getType(), a.getCost(),
                a.getRequires() == null ? null : a.getRequires().getId(),
                a.getDescription(), a.getImagePath());
    }
}
