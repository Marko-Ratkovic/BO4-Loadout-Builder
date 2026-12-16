package com.marko.bo4loadoutbuilder.repository;

import com.marko.bo4loadoutbuilder.entity.Wildcard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public interface WildcardRepository extends JpaRepository<Wildcard, Long> {
    Optional<Wildcard> findByName(String name);
    List<Wildcard> findAllByOrderByName();
}
