package com.marko.bo4loadoutbuilder.service;

import com.marko.bo4loadoutbuilder.dto.*;
import com.marko.bo4loadoutbuilder.entity.*;
import com.marko.bo4loadoutbuilder.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoadoutServiceTest {

    @Mock
    private LoadoutRepository loadoutRepository;
    @Mock
    private UserAccountRepository userAccountRepository;
    @Mock
    private WeaponService weaponService;
    @Mock
    private CatalogService catalogService;
    @Mock
    private LoadoutValidator validator;

    @InjectMocks
    private LoadoutService service;

    private UserAccount owner;
    private Loadout loadout;
    private LoadoutRequest request;

    @BeforeEach
    void setUp() {
        owner = TestData.user(1L, "owner");
        loadout = TestData.loadout();
        loadout.setOwner(owner);
        loadout.setCreatedAt(OffsetDateTime.now());
        request = new LoadoutRequest("My class", null, null, null, null, null, 1, null, null, null);
    }

    private void saveReturnsWhatItIsGiven() {
        when(loadoutRepository.save(any(Loadout.class))).thenAnswer(invocation -> {
            Loadout saved = invocation.getArgument(0);
            saved.setCreatedAt(OffsetDateTime.now());
            return saved;
        });
    }

    // ---- reading ----

    @Test
    void anUnknownLoadoutThrowsNotFound() {
        when(loadoutRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.get(99L)).isInstanceOf(NotFoundException.class);
    }

    // ---- ownership ----

    @Test
    void aNonOwnerCannotUpdate() {
        when(loadoutRepository.findById(5L)).thenReturn(Optional.of(loadout));

        assertThatThrownBy(() -> service.update(2L, 5L, request)).isInstanceOf(ForbiddenException.class);
        verify(loadoutRepository, never()).save(any());
    }

    @Test
    void aNonOwnerCannotDelete() {
        when(loadoutRepository.findById(5L)).thenReturn(Optional.of(loadout));

        assertThatThrownBy(() -> service.delete(2L, 5L)).isInstanceOf(ForbiddenException.class);
        verify(loadoutRepository, never()).delete(any());
    }

    @Test
    void aLoadoutWithNoOwnerCannotBeChangedByAUser() {
        loadout.setOwner(null);
        when(loadoutRepository.findById(5L)).thenReturn(Optional.of(loadout));

        assertThatThrownBy(() -> service.delete(1L, 5L)).isInstanceOf(ForbiddenException.class);
    }

    @Test
    void theOwnerCanDelete() {
        when(loadoutRepository.findById(5L)).thenReturn(Optional.of(loadout));

        service.delete(1L, 5L);

        verify(loadoutRepository).delete(loadout);
    }

    // ---- validation runs before saving ----

    @Test
    void createValidatesBeforeSaving() {
        when(userAccountRepository.findById(1L)).thenReturn(Optional.of(owner));
        saveReturnsWhatItIsGiven();

        service.create(1L, request);

        InOrder order = inOrder(validator, loadoutRepository);
        order.verify(validator).validate(any(Loadout.class));
        order.verify(loadoutRepository).save(any(Loadout.class));
    }

    @Test
    void updateValidatesBeforeSaving() {
        when(loadoutRepository.findById(5L)).thenReturn(Optional.of(loadout));
        saveReturnsWhatItIsGiven();

        service.update(1L, 5L, request);

        InOrder order = inOrder(validator, loadoutRepository);
        order.verify(validator).validate(any(Loadout.class));
        order.verify(loadoutRepository).save(any(Loadout.class));
    }

    @Test
    void aRejectedLoadoutIsNotSaved() {
        when(userAccountRepository.findById(1L)).thenReturn(Optional.of(owner));
        doThrow(new BadRequestException("bad")).when(validator).validate(any(Loadout.class));

        assertThatThrownBy(() -> service.create(1L, request)).isInstanceOf(BadRequestException.class);
        verify(loadoutRepository, never()).save(any());
    }
}
