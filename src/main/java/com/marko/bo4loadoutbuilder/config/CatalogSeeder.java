package com.marko.bo4loadoutbuilder.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.marko.bo4loadoutbuilder.entity.*;
import com.marko.bo4loadoutbuilder.enums.*;
import com.marko.bo4loadoutbuilder.repository.*;
import lombok.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class CatalogSeeder implements CommandLineRunner {

    public record AttachmentFile(
            @JsonProperty("OPTIC") List<String> optics,
            @JsonProperty("ATTACHMENT") List<String> attachments,
            @JsonProperty("OPERATOR_MOD") List<String> operatorMods,
            @JsonProperty("UPGRADES") Map<String, String> upgrades) {
    }

    public record PoolFile(List<String> pool, String operatorMod) {
    }

    private final WeaponRepository weaponRepository;
    private final AttachmentRepository attachmentRepository;
    private final ObjectMapper mapper;

    @Override
    @Transactional
    public void run(String... args) {
        seedAttachments();
        seedWeapons();
        seedPools();
    }

    private void seedAttachments() {
        AttachmentFile file = read("seed/attachments.json", new TypeReference<AttachmentFile>() { });

        file.optics().forEach(name -> createAttachment(name, AttachmentType.OPTIC, 1, null));
        file.attachments().forEach(name -> createAttachment(name, AttachmentType.ATTACHMENT, 1, null));
        file.operatorMods().forEach(name -> createAttachment(name, AttachmentType.OPERATOR_MOD, 2, null));

        // upgrades go last, because each one needs its base attachment to exist
        file.upgrades().forEach((upgrade, base) -> {
            Attachment baseRow = attachmentRepository.findByName(base).orElseThrow(() ->
                    new IllegalStateException("attachments.json: upgrade '" + upgrade
                            + "' has unknown base '" + base + "'"));
            createAttachment(upgrade, AttachmentType.ATTACHMENT, 1, baseRow);
        });
    }

    private void seedWeapons() {
        Map<String, List<String>> data =
                read("seed/weapons.json", new TypeReference<Map<String, List<String>>>() { });

        data.forEach((categoryName, names) -> {
            WeaponCategory category = WeaponCategory.valueOf(categoryName);
            for (String name : names) {
                if (weaponRepository.findByName(name).isPresent()) continue;
                Weapon weapon = new Weapon();
                weapon.setName(name);
                weapon.setCategory(category);
                weaponRepository.save(weapon);
            }
        });
    }

    private void seedPools() {
        Map<String, PoolFile> pools =
                read("seed/weapon-attachments.json", new TypeReference<Map<String, PoolFile>>() { });
        Map<String, Attachment> byName = attachmentRepository.findAll().stream()
                .collect(Collectors.toMap(Attachment::getName, Function.identity()));

        pools.forEach((weaponName, data) -> {
            Weapon weapon = weaponRepository.findByName(weaponName).orElseThrow(() ->
                    new IllegalStateException("weapon-attachments.json: unknown weapon '" + weaponName + "'"));

            Set<String> poolNames = new HashSet<>(data.pool());
            for (String name : data.pool()) {
                Attachment attachment = byName.get(name);
                if (attachment == null) {
                    throw new IllegalStateException("weapon-attachments.json: " + weaponName
                            + " lists unknown attachment '" + name + "'");
                }
                Attachment base = attachment.getRequires();
                if (base != null && !poolNames.contains(base.getName())) {
                    throw new IllegalStateException("weapon-attachments.json: " + weaponName
                            + " has '" + name + "' but not its base '" + base.getName() + "'");
                }
                weapon.getAvailableAttachments().add(attachment);
            }

            if (data.operatorMod() != null) {
                Attachment mod = byName.get(data.operatorMod());
                if (mod == null || mod.getType() != AttachmentType.OPERATOR_MOD) {
                    throw new IllegalStateException("weapon-attachments.json: " + weaponName
                            + " has an unknown operator mod '" + data.operatorMod() + "'");
                }
                weapon.setOperatorMod(mod);
            }
            weaponRepository.save(weapon);
        });
    }
    
    private void createAttachment(String name, AttachmentType type, int cost, Attachment requires) {
        if (attachmentRepository.findByName(name).isPresent()) return;
        Attachment attachment = new Attachment();
        attachment.setName(name);
        attachment.setType(type);
        attachment.setCost(cost);
        attachment.setRequires(requires);
        attachmentRepository.save(attachment);
    }
    
    private <T> T read(String path, TypeReference<T> type) {
        try (InputStream in = new ClassPathResource(path).getInputStream()) {
            return mapper.readValue(in, type);
        } catch (IOException e) {
            throw new IllegalStateException("Could not read " + path, e);
        }
    }
}
