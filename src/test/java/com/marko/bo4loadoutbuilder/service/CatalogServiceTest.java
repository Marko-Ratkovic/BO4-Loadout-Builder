package com.marko.bo4loadoutbuilder.service;

import com.marko.bo4loadoutbuilder.entity.*;
import com.marko.bo4loadoutbuilder.enums.*;
import com.marko.bo4loadoutbuilder.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CatalogServiceTest {

    @Mock
    private PerkRepository perkRepository;
    @Mock
    private GearRepository gearRepository;
    @Mock
    private EquipmentRepository equipmentRepository;
    @Mock
    private WildcardRepository wildcardRepository;

    @InjectMocks
    private CatalogService service;

    @Test
    void findPerksReturnsThemWhenAllExist() {
        Perk perk = TestData.perk("Perk", PerkSlot.PERK_1);
        when(perkRepository.findAllById(Set.of(1L))).thenReturn(List.of(perk));

        assertThat(service.findPerks(Set.of(1L))).containsExactly(perk);
    }

    @Test
    void findPerksWithAnUnknownIdThrowsNotFound() {
        Perk perk = TestData.perk("Perk", PerkSlot.PERK_1);
        when(perkRepository.findAllById(Set.of(1L, 2L))).thenReturn(List.of(perk));

        assertThatThrownBy(() -> service.findPerks(Set.of(1L, 2L))).isInstanceOf(NotFoundException.class);
    }

    @Test
    void findWildcardsWithAnUnknownIdThrowsNotFound() {
        Wildcard wildcard = TestData.wildcard("Wildcard", WildcardEffect.NONE);
        when(wildcardRepository.findAllById(Set.of(1L, 2L))).thenReturn(List.of(wildcard));

        assertThatThrownBy(() -> service.findWildcards(Set.of(1L, 2L))).isInstanceOf(NotFoundException.class);
    }

    @Test
    void anUnknownGearThrowsNotFound() {
        when(gearRepository.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findGear(9L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void anUnknownEquipmentThrowsNotFound() {
        when(equipmentRepository.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findEquipment(9L)).isInstanceOf(NotFoundException.class);
    }
}
