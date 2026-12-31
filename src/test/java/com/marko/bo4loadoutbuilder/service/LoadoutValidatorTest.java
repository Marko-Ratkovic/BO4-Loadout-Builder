package com.marko.bo4loadoutbuilder.service;

import com.marko.bo4loadoutbuilder.entity.*;
import com.marko.bo4loadoutbuilder.enums.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;


class LoadoutValidatorTest {

    private final LoadoutValidator validator = new LoadoutValidator();

    private Weapon rifle;      // a primary weapon
    private Weapon pistol;     // a secondary weapon
    private Loadout loadout;

    @BeforeEach
    void setUp() {
        rifle = TestData.weapon("Test Rifle", WeaponCategory.ASSAULT_RIFLE);
        pistol = TestData.weapon("Test Pistol", WeaponCategory.PISTOL);
        loadout = TestData.loadout();
    }

    // ---- helpers ----

    private void assertRejected(String messagePart) {
        assertThatThrownBy(() -> validator.validate(loadout))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining(messagePart);
    }

    private void assertAccepted() {
        assertThatCode(() -> validator.validate(loadout)).doesNotThrowAnyException();
    }

    private void addWildcard(WildcardEffect effect) {
        loadout.getWildcards().add(TestData.wildcard("Wildcard " + effect, effect));
    }

    private void addPerks(PerkSlot slot, int count) {
        for (int i = 0; i < count; i++) {
            loadout.getPerks().add(TestData.perk("Perk " + slot + " " + i, slot));
        }
    }

    // exactly 10 picks: 2 weapons, gear, equipment, 3 perks, 3 wildcards
    private void fillToTenPicks() {
        loadout.setPrimaryWeapon(rifle);
        loadout.setSecondaryWeapon(pistol);
        loadout.setGear(TestData.gear("Test Gear"));
        loadout.setEquipment(TestData.equipment("Test Equipment", 1));
        addPerks(PerkSlot.PERK_1, 1);
        addPerks(PerkSlot.PERK_2, 1);
        addPerks(PerkSlot.PERK_3, 1);
        for (int i = 1; i <= 3; i++) {
            loadout.getWildcards().add(TestData.wildcard("Wildcard " + i, WildcardEffect.NONE));
        }
    }

    // ---- pick count (#11) ----

    @Test
    void tenPicksIsAccepted() {
        fillToTenPicks();
        assertThat(validator.countPicks(loadout)).isEqualTo(10);
        assertAccepted();
    }

    @Test
    void elevenPicksIsRejected() {
        fillToTenPicks();
        Attachment grip = TestData.attachment("Grip");
        TestData.pool(rifle, grip);
        TestData.give(loadout, WeaponSlot.PRIMARY, AttachmentSlot.ATTACHMENT_1, grip);

        assertRejected("at most 10");
    }

    @Test
    void anAttachmentThatCostsTwoCountsTwo() {
        loadout.setPrimaryWeapon(rifle);
        Attachment big = TestData.attachment("Big Attachment", AttachmentType.ATTACHMENT, 2);
        TestData.give(loadout, WeaponSlot.PRIMARY, AttachmentSlot.ATTACHMENT_1, big);

        assertThat(validator.countPicks(loadout)).isEqualTo(3);       // weapon 1 + attachment 2
    }

    @Test
    void specialIssueCostsNothing() {
        loadout.setEquipment(null);
        assertThat(validator.countPicks(loadout)).isZero();
    }

    @Test
    void emptyLoadoutIsAccepted() {
        assertAccepted();
    }

    // ---- equipment (#11) ----

    @Test
    void twoCopiesOfEquipmentCostTwo() {
        loadout.setEquipment(TestData.equipment("Combat Axe", 2));
        loadout.setEquipmentQuantity(2);

        assertThat(validator.countPicks(loadout)).isEqualTo(2);
        assertAccepted();
    }

    @Test
    void aSecondCopyOfSingleUseEquipmentIsRejected() {
        loadout.setEquipment(TestData.equipment("Frag", 1));
        loadout.setEquipmentQuantity(2);

        assertRejected("only be taken once");
    }

    @Test
    void specialIssueResetsTheQuantityToOne() {
        loadout.setEquipment(null);
        loadout.setEquipmentQuantity(2);

        validator.validate(loadout);

        assertThat(loadout.getEquipmentQuantity()).isEqualTo(1);
    }

    // ---- weapons and Overkill / Underkill ----

    @Test
    void aPistolInThePrimarySlotNeedsUnderkill() {
        loadout.setPrimaryWeapon(pistol);
        assertRejected("Underkill");

        addWildcard(WildcardEffect.UNDERKILL);
        assertAccepted();
    }

    @Test
    void aRifleInTheSecondarySlotNeedsOverkill() {
        loadout.setSecondaryWeapon(rifle);
        assertRejected("Overkill");

        addWildcard(WildcardEffect.OVERKILL);
        assertAccepted();
    }

    @Test
    void overkillAndUnderkillTogetherAreRejected() {
        addWildcard(WildcardEffect.OVERKILL);
        addWildcard(WildcardEffect.UNDERKILL);

        assertRejected("can't be used together");
    }

    @Test
    void aFourthWildcardIsRejected() {
        for (int i = 0; i < 4; i++) {
            loadout.getWildcards().add(TestData.wildcard("Wildcard " + i, WildcardEffect.NONE));
        }
        assertRejected("at most 3 wildcards");
    }

    // ---- attachments (#11) ----

    @Test
    void anAttachmentOnAMissingWeaponIsRejected() {
        TestData.give(loadout, WeaponSlot.PRIMARY, AttachmentSlot.ATTACHMENT_1, TestData.attachment("Grip"));
        assertRejected("Choose a primary weapon");
    }

    @Test
    void anAttachmentOutsideTheWeaponsPoolIsRejected() {
        loadout.setPrimaryWeapon(rifle);
        TestData.give(loadout, WeaponSlot.PRIMARY, AttachmentSlot.ATTACHMENT_1, TestData.attachment("Grip"));

        assertRejected("isn't available on");
    }

    @Test
    void anOpticOutsideTheOpticSlotIsRejected() {
        loadout.setPrimaryWeapon(rifle);
        Attachment reflex = TestData.optic("Reflex");
        TestData.pool(rifle, reflex);
        TestData.give(loadout, WeaponSlot.PRIMARY, AttachmentSlot.ATTACHMENT_1, reflex);

        assertRejected("only fits the optic slot");
    }

    @Test
    void aNormalAttachmentInTheOpticSlotIsRejected() {
        loadout.setPrimaryWeapon(rifle);
        Attachment grip = TestData.attachment("Grip");
        TestData.pool(rifle, grip);
        TestData.give(loadout, WeaponSlot.PRIMARY, AttachmentSlot.OPTIC, grip);

        assertRejected("isn't an optic");
    }

    @Test
    void twoAttachmentsInOneSlotAreRejected() {
        loadout.setPrimaryWeapon(rifle);
        Attachment grip = TestData.attachment("Grip");
        Attachment stock = TestData.attachment("Stock");
        TestData.pool(rifle, grip, stock);
        TestData.give(loadout, WeaponSlot.PRIMARY, AttachmentSlot.ATTACHMENT_1, grip);
        TestData.give(loadout, WeaponSlot.PRIMARY, AttachmentSlot.ATTACHMENT_1, stock);

        assertRejected("same slot");
    }

    @Test
    void anOpticInTheOpticSlotIsAccepted() {
        loadout.setPrimaryWeapon(rifle);
        Attachment reflex = TestData.optic("Reflex");
        TestData.pool(rifle, reflex);
        TestData.give(loadout, WeaponSlot.PRIMARY, AttachmentSlot.OPTIC, reflex);

        assertAccepted();
    }

    // ---- upgrades ("II" attachments) ----

    @Test
    void anUpgradeWithoutItsBaseIsRejected() {
        loadout.setPrimaryWeapon(rifle);
        Attachment grip = TestData.attachment("Grip");
        Attachment grip2 = TestData.upgrade("Grip II", grip);
        TestData.pool(rifle, grip, grip2);
        TestData.give(loadout, WeaponSlot.PRIMARY, AttachmentSlot.ATTACHMENT_1, grip2);

        assertRejected("needs Grip equipped first");
    }

    @Test
    void anUpgradeWithItsBaseIsAccepted() {
        loadout.setPrimaryWeapon(rifle);
        Attachment grip = TestData.attachment("Grip");
        Attachment grip2 = TestData.upgrade("Grip II", grip);
        TestData.pool(rifle, grip, grip2);
        TestData.give(loadout, WeaponSlot.PRIMARY, AttachmentSlot.ATTACHMENT_1, grip);
        TestData.give(loadout, WeaponSlot.PRIMARY, AttachmentSlot.ATTACHMENT_2, grip2);

        assertAccepted();
    }

    @Test
    void aBaseOnTheOtherWeaponDoesNotCount() {
        loadout.setPrimaryWeapon(rifle);
        loadout.setSecondaryWeapon(pistol);
        Attachment grip = TestData.attachment("Grip");
        Attachment grip2 = TestData.upgrade("Grip II", grip);
        TestData.pool(pistol, grip);
        TestData.pool(rifle, grip, grip2);
        TestData.give(loadout, WeaponSlot.SECONDARY, AttachmentSlot.ATTACHMENT_1, grip);
        TestData.give(loadout, WeaponSlot.PRIMARY, AttachmentSlot.ATTACHMENT_1, grip2);

        assertRejected("needs Grip equipped first");
    }

    // ---- Gunfighter and locked slots (#39) ----

    private Attachment poolAttachment(Weapon weapon, String name) {
        Attachment attachment = TestData.attachment(name);
        TestData.pool(weapon, attachment);
        return attachment;
    }

    @Test
    void slotThreeIsLockedWithoutAGunfighter() {
        loadout.setPrimaryWeapon(rifle);
        TestData.give(loadout, WeaponSlot.PRIMARY, AttachmentSlot.ATTACHMENT_3, poolAttachment(rifle, "Grip"));

        assertRejected("locked");
    }

    @Test
    void oneGunfighterUnlocksSlotThreeButNotSlotFour() {
        loadout.setPrimaryWeapon(rifle);
        addWildcard(WildcardEffect.PRIMARY_GUNFIGHTER);
        TestData.give(loadout, WeaponSlot.PRIMARY, AttachmentSlot.ATTACHMENT_3, poolAttachment(rifle, "Grip"));
        assertAccepted();

        TestData.give(loadout, WeaponSlot.PRIMARY, AttachmentSlot.ATTACHMENT_4, poolAttachment(rifle, "Stock"));
        assertRejected("locked");
    }

    @Test
    void theNumberInAGunfighterNameDoesNotMatter() {
        loadout.setPrimaryWeapon(rifle);
        loadout.getWildcards().add(TestData.wildcard("Primary Gunfighter 2", WildcardEffect.PRIMARY_GUNFIGHTER));
        TestData.give(loadout, WeaponSlot.PRIMARY, AttachmentSlot.ATTACHMENT_3, poolAttachment(rifle, "Grip"));

        assertAccepted();
    }

    @Test
    void aPrimaryGunfighterDoesNotUnlockASecondarySlot() {
        loadout.setSecondaryWeapon(pistol);
        addWildcard(WildcardEffect.PRIMARY_GUNFIGHTER);
        TestData.give(loadout, WeaponSlot.SECONDARY, AttachmentSlot.ATTACHMENT_3, poolAttachment(pistol, "Grip"));

        assertRejected("locked");
    }

    // ---- operator mods (#39) ----

    private Attachment giveRifleAnOperatorMod() {
        Attachment mod = TestData.attachment("Bayonet", AttachmentType.OPERATOR_MOD, 2);
        rifle.setOperatorMod(mod);
        loadout.setPrimaryWeapon(rifle);
        return mod;
    }

    @Test
    void anOperatorModIsAcceptedWithOnlyItsWildcard() {
        Attachment mod = giveRifleAnOperatorMod();
        addWildcard(WildcardEffect.PRIMARY_OPERATOR_MOD);
        TestData.give(loadout, WeaponSlot.PRIMARY, AttachmentSlot.ATTACHMENT_4, mod);

        assertAccepted();
        assertThat(validator.countPicks(loadout)).isEqualTo(4);      // weapon 1 + mod 2 + wildcard 1
    }

    @Test
    void anOperatorModWithoutItsWildcardIsRejected() {
        Attachment mod = giveRifleAnOperatorMod();
        TestData.give(loadout, WeaponSlot.PRIMARY, AttachmentSlot.ATTACHMENT_4, mod);

        assertRejected("Operator Mod wildcard");
    }

    @Test
    void anOperatorModOutsideSlotFourIsRejected() {
        Attachment mod = giveRifleAnOperatorMod();
        addWildcard(WildcardEffect.PRIMARY_OPERATOR_MOD);
        TestData.give(loadout, WeaponSlot.PRIMARY, AttachmentSlot.ATTACHMENT_3, mod);

        assertRejected("slots 4 and 5");
    }

    @Test
    void anOperatorModBlocksSlotFive() {
        Attachment mod = giveRifleAnOperatorMod();
        addWildcard(WildcardEffect.PRIMARY_OPERATOR_MOD);
        TestData.give(loadout, WeaponSlot.PRIMARY, AttachmentSlot.ATTACHMENT_4, mod);
        TestData.give(loadout, WeaponSlot.PRIMARY, AttachmentSlot.ATTACHMENT_5, poolAttachment(rifle, "Grip"));

        assertRejected("attachment slot 5");
    }

    @Test
    void anotherWeaponsOperatorModIsRejected() {
        giveRifleAnOperatorMod();
        addWildcard(WildcardEffect.PRIMARY_OPERATOR_MOD);
        Attachment other = TestData.attachment("Bipod", AttachmentType.OPERATOR_MOD, 2);
        TestData.give(loadout, WeaponSlot.PRIMARY, AttachmentSlot.ATTACHMENT_4, other);

        assertRejected("doesn't have that operator mod");
    }

    // ---- perks, Perk Greed and Perk Gluttony (#39) ----

    @Test
    void twoPerksFromOneTierAreRejectedWithoutGreed() {
        addPerks(PerkSlot.PERK_1, 2);
        assertRejected("Too many");
    }

    @Test
    void perkGreedAllowsASecondPerkInThatTier() {
        addWildcard(WildcardEffect.PERK_1_GREED);
        addPerks(PerkSlot.PERK_1, 2);

        assertAccepted();
    }

    @Test
    void perkGluttonyAllowsThreePerksFromOneTier() {
        addWildcard(WildcardEffect.PERK_1_GLUTTONY);
        addPerks(PerkSlot.PERK_1, 3);

        assertAccepted();
    }

    @Test
    void aFourthPerkFromOneTierNeedsGluttonyAndGreed() {
        addWildcard(WildcardEffect.PERK_1_GLUTTONY);
        addPerks(PerkSlot.PERK_1, 4);
        assertRejected("Too many");

        addWildcard(WildcardEffect.PERK_1_GREED);
        assertAccepted();
    }

    @Test
    void anotherTiersGreedDoesNotGiveGluttonyAFourthSlot() {
        addWildcard(WildcardEffect.PERK_1_GLUTTONY);
        addWildcard(WildcardEffect.PERK_2_GREED);
        addPerks(PerkSlot.PERK_1, 4);

        assertRejected("Too many perk 1 perks");
    }

    @Test
    void fourPerksWithoutAnyGreedAreRejected() {
        addPerks(PerkSlot.PERK_1, 1);
        addPerks(PerkSlot.PERK_2, 1);
        addPerks(PerkSlot.PERK_3, 1);
        loadout.getPerks().add(TestData.perk("Extra", PerkSlot.PERK_1));

        assertRejected("Too many perks");
    }
}
