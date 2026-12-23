package com.marko.bo4loadoutbuilder.service;

import com.marko.bo4loadoutbuilder.dto.*;
import com.marko.bo4loadoutbuilder.entity.*;
import com.marko.bo4loadoutbuilder.enums.PerkSlot;
import com.marko.bo4loadoutbuilder.repository.*;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional(readOnly = true)
public class CatalogService {

    private final PerkRepository perkRepository;
    private final GearRepository gearRepository;
    private final EquipmentRepository equipmentRepository;
    private final WildcardRepository wildcardRepository;

    public CatalogService(PerkRepository perkRepository, GearRepository gearRepository,
                          EquipmentRepository equipmentRepository, WildcardRepository wildcardRepository) {
        this.perkRepository = perkRepository;
        this.gearRepository = gearRepository;
        this.equipmentRepository = equipmentRepository;
        this.wildcardRepository = wildcardRepository;
    }

    // slot == null lists every perk, ordered by column and then name
    public List<PerkResponse> listPerks(PerkSlot slot) {
        List<Perk> perks = slot == null
                ? perkRepository.findAll(Sort.by("slot", "name"))
                : perkRepository.findAllBySlotOrderByName(slot);
        return perks.stream().map(PerkResponse::from).toList();
    }

    public List<GearResponse> listGear() {
        return gearRepository.findAllByOrderByName().stream().map(GearResponse::from).toList();
    }

    public List<EquipmentResponse> listEquipment() {
        return equipmentRepository.findAllByOrderByName().stream().map(EquipmentResponse::from).toList();
    }

    public List<WildcardResponse> listWildcards() {
        return wildcardRepository.findAllByOrderByName().stream().map(WildcardResponse::from).toList();
    }

    // package-private entity lookups, used by LoadoutService
    Gear findGear(Long gearId) {
        return gearRepository.findById(gearId)
                .orElseThrow(() -> new NotFoundException("Gear " + gearId + " was not found."));
    }

    Equipment findEquipment(Long equipmentId) {
        return equipmentRepository.findById(equipmentId)
                .orElseThrow(() -> new NotFoundException("Equipment " + equipmentId + " was not found."));
    }

    List<Perk> findPerks(Set<Long> perkIds) {
        List<Perk> found = perkRepository.findAllById(perkIds);
        if (found.size() != perkIds.size()) {
            throw new NotFoundException("One or more perks were not found.");
        }
        return found;
    }

    List<Wildcard> findWildcards(Set<Long> wildcardIds) {
        List<Wildcard> found = wildcardRepository.findAllById(wildcardIds);
        if (found.size() != wildcardIds.size()) {
            throw new NotFoundException("One or more wildcards were not found.");
        }
        return found;
    }
}
