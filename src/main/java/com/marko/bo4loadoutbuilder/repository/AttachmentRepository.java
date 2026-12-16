package com.marko.bo4loadoutbuilder.repository;

import com.marko.bo4loadoutbuilder.entity.Attachment;
import com.marko.bo4loadoutbuilder.enums.AttachmentType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public interface AttachmentRepository extends JpaRepository<Attachment, Long> {
    Optional<Attachment> findByName(String name);
    List<Attachment> findAllByTypeOrderByName(AttachmentType type);

    // one weapon's own optics or attachments, for the builder dropdowns
    @Query("""
            select a from Weapon w join w.availableAttachments a
            where w.id = :weaponId and a.type = :type
            order by a.name
            """)
    List<Attachment> findForWeapon(@Param("weaponId") Long weaponId,
                                   @Param("type") AttachmentType type);
}
