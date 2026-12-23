package com.marko.bo4loadoutbuilder.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.*;

public record LoadoutRequest(
        @NotBlank @Size(max = 100) String name,
        @Size(max = 2000) String description,
        Long primaryWeaponId,                    // optional
        Long secondaryWeaponId,                  // optional
        Long gearId,                             // optional
        Long equipmentId,                        // null = Special Issue
        @Min(1) @Max(2) Integer equipmentQuantity,
        @Size(max = 6) Set<Long> perkIds,        // 3 columns, plus up to 3 Perk Greed extras
        @Size(max = 3) Set<Long> wildcardIds,
        @Valid List<AttachmentPick> attachments) {

    public LoadoutRequest {
        equipmentQuantity = equipmentQuantity == null ? 1 : equipmentQuantity;
        perkIds = perkIds == null ? Set.of() : perkIds;
        wildcardIds = wildcardIds == null ? Set.of() : wildcardIds;
        attachments = attachments == null ? List.of() : attachments;
    }
}
