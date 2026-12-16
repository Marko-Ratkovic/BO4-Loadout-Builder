package com.marko.bo4loadoutbuilder.repository;

import com.marko.bo4loadoutbuilder.entity.Perk;
import com.marko.bo4loadoutbuilder.enums.PerkSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public interface PerkRepository extends JpaRepository<Perk, Long> {
    Optional<Perk> findByName(String name);
    List<Perk> findAllBySlotOrderByName(PerkSlot slot);
}
