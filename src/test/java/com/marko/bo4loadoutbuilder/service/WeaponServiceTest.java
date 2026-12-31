package com.marko.bo4loadoutbuilder.service;

import com.marko.bo4loadoutbuilder.entity.*;
import com.marko.bo4loadoutbuilder.enums.*;
import com.marko.bo4loadoutbuilder.dto.*;
import com.marko.bo4loadoutbuilder.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WeaponServiceTest {

    @Mock
    private WeaponRepository weaponRepository;
    @Mock
    private AttachmentRepository attachmentRepository;
    @Captor
    private ArgumentCaptor<Collection<WeaponCategory>> categories;

    @InjectMocks
    private WeaponService service;

    @Test
    void thePrimarySlotNormallyListsOnlyPrimaryCategories() {
        service.listForSlot(WeaponSlot.PRIMARY, false);

        verify(weaponRepository).findAllByCategoryInOrderByName(categories.capture());
        assertThat(categories.getValue()).containsExactlyInAnyOrder(
                WeaponCategory.ASSAULT_RIFLE, WeaponCategory.SMG, WeaponCategory.LMG,
                WeaponCategory.TACTICAL_RIFLE, WeaponCategory.SNIPER_RIFLE);
    }

    @Test
    void theSecondarySlotNormallyListsOnlySecondaryCategories() {
        service.listForSlot(WeaponSlot.SECONDARY, false);

        verify(weaponRepository).findAllByCategoryInOrderByName(categories.capture());
        assertThat(categories.getValue()).containsExactlyInAnyOrder(
                WeaponCategory.PISTOL, WeaponCategory.LAUNCHER, WeaponCategory.SHOTGUN,
                WeaponCategory.MELEE, WeaponCategory.SPECIAL);
    }

    @Test
    void aWidenedSlotListsEveryCategory() {
        service.listForSlot(WeaponSlot.PRIMARY, true);

        verify(weaponRepository).findAllByCategoryInOrderByName(categories.capture());
        assertThat(categories.getValue()).hasSize(WeaponCategory.values().length);
    }

    @Test
    void anUnknownWeaponThrowsNotFound() {
        when(weaponRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.get(999L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void attachmentsForAnUnknownWeaponThrowsNotFound() {
        when(weaponRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.attachmentsFor(999L, AttachmentType.OPTIC))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void askingForOperatorModsFromThePoolIsABadRequest() {
        assertThatThrownBy(() -> service.attachmentsFor(1L, AttachmentType.OPERATOR_MOD))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void attachmentsForReturnsTheWeaponsPool() {
        Weapon rifle = TestData.weapon("Test Rifle", WeaponCategory.ASSAULT_RIFLE);
        Attachment reflex = TestData.optic("Reflex");
        when(weaponRepository.findById(rifle.getId())).thenReturn(Optional.of(rifle));
        when(attachmentRepository.findForWeapon(rifle.getId(), AttachmentType.OPTIC))
                .thenReturn(List.of(reflex));

        List<AttachmentResponse> result = service.attachmentsFor(rifle.getId(), AttachmentType.OPTIC);

        assertThat(result).extracting(AttachmentResponse::name).containsExactly("Reflex");
    }
}
