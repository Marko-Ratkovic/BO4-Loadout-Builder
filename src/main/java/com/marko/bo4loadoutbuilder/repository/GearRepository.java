package com.marko.bo4loadoutbuilder.repository;

import com.marko.bo4loadoutbuilder.entity.Gear;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public interface GearRepository extends JpaRepository<Gear, Long> {
    Optional<Gear> findByName(String name);
    List<Gear> findAllByOrderByName();
}
