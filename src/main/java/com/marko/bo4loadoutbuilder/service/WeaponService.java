package com.marko.bo4loadoutbuilder.service;

import com.marko.bo4loadoutbuilder.dto.*;
import com.marko.bo4loadoutbuilder.entity.*;
import com.marko.bo4loadoutbuilder.enums.*;
import com.marko.bo4loadoutbuilder.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional(readOnly = true)
public class WeaponService {

    private final WeaponRepository weaponRepository;
    private final AttachmentRepository attachmentRepository;

    public WeaponService(WeaponRepository weaponRepository, AttachmentRepository attachmentRepository) {
        this.weaponRepository = weaponRepository;
        this.attachmentRepository = attachmentRepository;
    }

    /*
    * Weapons that can go in the given slot. Normally only that slot's own categories.
    * widened is true when the slot's wildcard is equipped: Overkill lets the SECONDARY
    * slot hold a primary weapon, and Underkill lets the PRIMARY slot hold a secondary
    * weapon. The slot then accepts weapons from both groups. 
    */ 
    public List<WeaponResponse> listForSlot(WeaponSlot slot, boolean widened) {
        List<WeaponCategory> categories = Arrays.stream(WeaponCategory.values())
                .filter(c -> widened || c.getSlot() == slot)
                .toList();
        return weaponRepository.findAllByCategoryInOrderByName(categories).stream()
                .map(WeaponResponse::from).toList();
    }

    public WeaponResponse get(Long weaponId) {
        return WeaponResponse.from(findWeapon(weaponId));
    }

    // One weapon's own optics (type OPTIC) or attachments (type ATTACHMENT).
    // Its operator mod is on the weapon itself, so it isn't listed here.
    public List<AttachmentResponse> attachmentsFor(Long weaponId, AttachmentType type) {
        if (type == AttachmentType.OPERATOR_MOD) {
            throw new BadRequestException("A weapon's operator mod is part of the weapon itself.");
        }
        findWeapon(weaponId);
        return attachmentRepository.findForWeapon(weaponId, type).stream()
                .map(AttachmentResponse::from).toList();
    }

    // package-private entity lookups, used by LoadoutService
    Weapon findWeapon(Long weaponId) {
        return weaponRepository.findById(weaponId)
                .orElseThrow(() -> new NotFoundException("Weapon " + weaponId + " was not found."));
    }

    Attachment findAttachment(Long attachmentId) {
        return attachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new NotFoundException("Attachment " + attachmentId + " was not found."));
    }
}
