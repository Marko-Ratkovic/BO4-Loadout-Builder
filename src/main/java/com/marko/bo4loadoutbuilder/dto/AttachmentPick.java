package com.marko.bo4loadoutbuilder.dto;

import com.marko.bo4loadoutbuilder.enums.AttachmentSlot;
import com.marko.bo4loadoutbuilder.enums.WeaponSlot;
import jakarta.validation.constraints.NotNull;

public record AttachmentPick(
        @NotNull WeaponSlot weaponSlot,
        @NotNull AttachmentSlot slot,
        @NotNull Long attachmentId) {
}
