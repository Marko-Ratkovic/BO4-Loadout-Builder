package com.marko.bo4loadoutbuilder.repository;

import com.marko.bo4loadoutbuilder.entity.Weapon;
import com.marko.bo4loadoutbuilder.enums.WeaponCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public interface WeaponRepository extends JpaRepository<Weapon, Long> {
    Optional<Weapon> findByName(String name);
    List<Weapon> findAllByCategoryOrderByName(WeaponCategory category);

    // for the slot pickers: pass the primary or secondary categories (plus the
    // other group's categories when Overkill or Underkill is equipped)
    List<Weapon> findAllByCategoryInOrderByName(Collection<WeaponCategory> categories);
}
