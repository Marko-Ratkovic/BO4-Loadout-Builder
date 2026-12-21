package com.marko.bo4loadoutbuilder.dto;

import java.util.*;;

public record WeaponSetup(
        WeaponResponse weapon,
        AttachmentResponse optic,                  // null if none
        List<AttachmentResponse> attachments,      // filled slots, in slot order
        AttachmentResponse operatorMod) {          // null if none; when present, the page draws it across slots 4 and 5
}
