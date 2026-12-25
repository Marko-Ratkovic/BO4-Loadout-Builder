package com.marko.bo4loadoutbuilder.service;

import com.marko.bo4loadoutbuilder.dto.*;
import com.marko.bo4loadoutbuilder.entity.*;
import com.marko.bo4loadoutbuilder.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class LoadoutService {

    private final LoadoutRepository loadoutRepository;
    private final UserAccountRepository userAccountRepository;
    private final WeaponService weaponService;
    private final CatalogService catalogService;
    private final LoadoutValidator validator;

    public LoadoutService(LoadoutRepository loadoutRepository,
                          UserAccountRepository userAccountRepository,
                          WeaponService weaponService,
                          CatalogService catalogService,
                          LoadoutValidator validator) {
        this.loadoutRepository = loadoutRepository;
        this.userAccountRepository = userAccountRepository;
        this.weaponService = weaponService;
        this.catalogService = catalogService;
        this.validator = validator;
    }

    @Transactional(readOnly = true)
    public LoadoutResponse get(Long loadoutId) {
        return toResponse(findLoadout(loadoutId));
    }

    @Transactional(readOnly = true)
    public List<LoadoutResponse> listFeatured() {
        return loadoutRepository.findAllByFeaturedTrueOrderByIdDesc().stream()
                .map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<LoadoutResponse> listForOwner(Long ownerId) {
        return loadoutRepository.findAllByOwnerIdOrderByIdDesc(ownerId).stream()
                .map(this::toResponse).toList();
    }

    public LoadoutResponse create(Long userId, LoadoutRequest request) {
        UserAccount owner = userAccountRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User " + userId + " was not found."));
        Loadout loadout = new Loadout();
        loadout.setOwner(owner);
        apply(loadout, request);
        validator.validate(loadout);
        return toResponse(loadoutRepository.save(loadout));
    }

    public LoadoutResponse update(Long userId, Long loadoutId, LoadoutRequest request) {
        Loadout loadout = findOwned(userId, loadoutId);

        // Delete the old attachment rows first and flush. Hibernate runs inserts before
        // deletes, so without this a re-saved slot would hit the unique constraint on
        // (loadout, weapon slot, slot).
        loadout.getAttachments().clear();
        loadoutRepository.flush();

        apply(loadout, request);
        validator.validate(loadout);
        return toResponse(loadoutRepository.save(loadout));
    }

    public void delete(Long userId, Long loadoutId) {
        loadoutRepository.delete(findOwned(userId, loadoutId));
    }

    // copies the request onto the entity, turning ids into entities
    private void apply(Loadout loadout, LoadoutRequest request) {
        loadout.setName(request.name().trim());
        loadout.setDescription(request.description());

        loadout.setPrimaryWeapon(request.primaryWeaponId() == null
                ? null : weaponService.findWeapon(request.primaryWeaponId()));
        loadout.setSecondaryWeapon(request.secondaryWeaponId() == null
                ? null : weaponService.findWeapon(request.secondaryWeaponId()));
        loadout.setGear(request.gearId() == null
                ? null : catalogService.findGear(request.gearId()));
        loadout.setEquipment(request.equipmentId() == null          // null = Special Issue
                ? null : catalogService.findEquipment(request.equipmentId()));
        loadout.setEquipmentQuantity(request.equipmentQuantity());

        loadout.getPerks().clear();
        loadout.getPerks().addAll(catalogService.findPerks(request.perkIds()));
        loadout.getWildcards().clear();
        loadout.getWildcards().addAll(catalogService.findWildcards(request.wildcardIds()));

        for (AttachmentPick pick : request.attachments()) {
            LoadoutAttachment row = new LoadoutAttachment();
            row.setWeaponSlot(pick.weaponSlot());
            row.setSlot(pick.slot());
            row.setAttachment(weaponService.findAttachment(pick.attachmentId()));
            loadout.addAttachment(row);
        }
    }

    private Loadout findLoadout(Long loadoutId) {
        return loadoutRepository.findById(loadoutId)
                .orElseThrow(() -> new NotFoundException("Loadout " + loadoutId + " was not found."));
    }

    // only the owner may change or delete a loadout
    private Loadout findOwned(Long userId, Long loadoutId) {
        Loadout loadout = findLoadout(loadoutId);
        if (loadout.getOwner() == null || !loadout.getOwner().getId().equals(userId)) {
            throw new ForbiddenException("You can only change your own loadouts.");
        }
        return loadout;
    }

    private LoadoutResponse toResponse(Loadout loadout) {
        return LoadoutResponse.from(loadout, validator.countPicks(loadout));
    }
}
