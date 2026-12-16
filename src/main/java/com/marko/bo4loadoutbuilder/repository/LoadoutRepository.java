package com.marko.bo4loadoutbuilder.repository;

import com.marko.bo4loadoutbuilder.entity.Loadout;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public interface LoadoutRepository extends JpaRepository<Loadout, Long> {

    // loads the single-valued relations up front so listing pages don't run one extra query per loadout
    @EntityGraph(attributePaths = {"primaryWeapon", "secondaryWeapon", "gear", "equipment",
                                   "perks", "wildcards"})
    List<Loadout> findAllByFeaturedTrueOrderByIdDesc();

    @EntityGraph(attributePaths = {"primaryWeapon", "secondaryWeapon", "gear", "equipment",
                                   "perks", "wildcards"})
    List<Loadout> findAllByOwnerIdOrderByIdDesc(Long ownerId);
}
