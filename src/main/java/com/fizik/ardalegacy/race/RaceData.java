package com.fizik.ardalegacy.race;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.util.INBTSerializable;

import com.fizik.ardalegacy.role.SpecialRole;

import java.util.HashMap;
import java.util.Map;

public final class RaceData implements INBTSerializable<CompoundTag> {
    private static final String TAG_RACE = "Race";
    private static final String TAG_SPECIAL_ROLE = "SpecialRole";
    private static final String TAG_CHOSEN = "Chosen";
    private static final String TAG_RING_ACTIVE = "RingActive";
    private static final String TAG_RING_MODE = "RingMode";
    private static final String TAG_RING_CORRUPTION = "RingCorruption";
    private static final String TAG_RING_CORRUPTION_UPDATED = "RingCorruptionUpdated";
    private static final String TAG_RING_WRATH_READY_AT = "RingWrathReadyAt";
    private static final String TAG_RING_CALL_READY_AT = "RingCallReadyAt";
    private static final String TAG_RING_ABILITY_READY_AT = "RingAbilityReadyAt";
    private static final String TAG_LAST_RACE_CHANGE = "LastRaceChange";
    private static final String TAG_ABILITY_READY_AT = "RaceAbilityReadyAt";
    private static final String TAG_BEAR_FORM_UNTIL = "BearFormUntil";
    private static final String TAG_LIFESTEAL_UNTIL = "LifestealUntil";
    private static final String TAG_FALL_IMMUNE_UNTIL = "FallImmuneUntil";
    private static final String TAG_ARTIFACT_COOLDOWNS = "ArtifactCooldowns";
    private static final String TAG_EQUIPPED_RING = "EquippedRing";
    private static final String TAG_NAZGUL_RING = "NazgulRing";
    private static final String TAG_FAIR_FORM = "FairForm";
    private static final String TAG_SPIRIT_FORM = "SpiritForm";
    private static final String TAG_WITCH_KING = "WitchKing";
    private static final String TAG_MORGUL_DECAY = "MorgulDecay";

    private Race race;
    private SpecialRole specialRole;
    private boolean chosen;
    private boolean ringActive;
    private String ringMode;
    private int ringCorruption;
    private long ringCorruptionUpdatedAt;
    private long ringWrathReadyAt;
    private long ringCallReadyAt;
    private long ringAbilityReadyAt;
    private long lastRaceChange;
    private long raceAbilityReadyAt;
    private long bearFormUntil;
    private long lifestealUntil;
    private long fallImmuneUntil;
    private final Map<ResourceLocation, Long> artifactCooldowns = new HashMap<>();
    private String equippedRing;
    private String nazgulRing;
    private boolean fairForm;
    private boolean spiritForm;
    private boolean witchKing;
    private boolean morgulDecay;
    private Appearance appearance = Appearance.NORMAL;

    public Race getRace() {
        return race;
    }

    public void setRace(Race race) {
        this.race = race;
    }

    public SpecialRole getSpecialRole() {
        return specialRole;
    }

    public void setSpecialRole(SpecialRole specialRole) {
        this.specialRole = specialRole;
    }

    public boolean hasSpecialRole() {
        return specialRole != null;
    }

    public boolean isChosen() {
        return chosen;
    }

    public void setChosen(boolean chosen) {
        this.chosen = chosen;
    }

    public boolean isRingActive() {
        return ringActive;
    }

    public void setRingActive(boolean ringActive) {
        this.ringActive = ringActive;
    }

    public String getRingMode() {
        return ringMode;
    }

    public void setRingMode(String ringMode) {
        this.ringMode = ringMode;
    }

    public int getRingCorruption() {
        return ringCorruption;
    }

    public void setRingCorruption(int ringCorruption) {
        this.ringCorruption = Math.max(0, Math.min(10, ringCorruption));
    }

    public long getRingCorruptionUpdatedAt() {
        return ringCorruptionUpdatedAt;
    }

    public void setRingCorruptionUpdatedAt(long ringCorruptionUpdatedAt) {
        this.ringCorruptionUpdatedAt = ringCorruptionUpdatedAt;
    }

    public long getRingWrathReadyAt() {
        return ringWrathReadyAt;
    }

    public void setRingWrathReadyAt(long ringWrathReadyAt) {
        this.ringWrathReadyAt = ringWrathReadyAt;
    }

    public long getRingCallReadyAt() {
        return ringCallReadyAt;
    }

    public void setRingCallReadyAt(long ringCallReadyAt) {
        this.ringCallReadyAt = ringCallReadyAt;
    }

    public long getRingAbilityReadyAt() {
        return ringAbilityReadyAt;
    }

    public void setRingAbilityReadyAt(long ringAbilityReadyAt) {
        this.ringAbilityReadyAt = ringAbilityReadyAt;
    }

    public long getLastRaceChange() {
        return lastRaceChange;
    }

    public void setLastRaceChange(long lastRaceChange) {
        this.lastRaceChange = lastRaceChange;
    }

    public long getRaceAbilityReadyAt() {
        return raceAbilityReadyAt;
    }

    public void setRaceAbilityReadyAt(long raceAbilityReadyAt) {
        this.raceAbilityReadyAt = raceAbilityReadyAt;
    }

    public long getBearFormUntil() {
        return bearFormUntil;
    }

    public void setBearFormUntil(long bearFormUntil) {
        this.bearFormUntil = bearFormUntil;
    }

    public long getLifestealUntil() {
        return lifestealUntil;
    }

    public void setLifestealUntil(long lifestealUntil) {
        this.lifestealUntil = lifestealUntil;
    }

    public long getFallImmuneUntil() {
        return fallImmuneUntil;
    }

    public void setFallImmuneUntil(long fallImmuneUntil) {
        this.fallImmuneUntil = fallImmuneUntil;
    }

    public Map<ResourceLocation, Long> getArtifactCooldowns() {
        return artifactCooldowns;
    }

    public void setArtifactCooldown(ResourceLocation item, long readyAt) {
        artifactCooldowns.put(item, readyAt);
    }

    public boolean hasRace() {
        return race != null;
    }

    public String getEquippedRing() {
        return equippedRing;
    }

    public void setEquippedRing(String equippedRing) {
        this.equippedRing = equippedRing == null || equippedRing.isBlank() ? null : equippedRing;
    }

    public String getNazgulRing() {
        return nazgulRing;
    }

    public void setNazgulRing(String nazgulRing) {
        this.nazgulRing = nazgulRing == null || nazgulRing.isBlank() ? null : nazgulRing;
    }

    public boolean isFairForm() {
        return fairForm;
    }

    public void setFairForm(boolean fairForm) {
        this.fairForm = fairForm;
    }

    public boolean isSpiritForm() {
        return spiritForm;
    }

    public void setSpiritForm(boolean spiritForm) {
        this.spiritForm = spiritForm;
    }

    public boolean isWitchKing() {
        return witchKing;
    }

    public void setWitchKing(boolean witchKing) {
        this.witchKing = witchKing;
    }

    public boolean hasMorgulDecay() {
        return morgulDecay;
    }

    public void setMorgulDecay(boolean morgulDecay) {
        this.morgulDecay = morgulDecay;
    }

    public Appearance getAppearance() {
        return appearance;
    }

    public void setAppearance(Appearance appearance) {
        this.appearance = appearance == null ? Appearance.NORMAL : appearance;
    }

    public boolean isMaia() {
        return race == Race.MAIA;
    }

    public void copyFrom(RaceData other) {
        this.race = other.race;
        this.specialRole = other.specialRole;
        this.chosen = other.chosen;
        this.ringMode = other.ringMode;
        this.ringCorruption = other.ringCorruption;
        this.ringCorruptionUpdatedAt = other.ringCorruptionUpdatedAt;
        this.ringWrathReadyAt = other.ringWrathReadyAt;
        this.ringCallReadyAt = other.ringCallReadyAt;
        this.ringAbilityReadyAt = other.ringAbilityReadyAt;
        this.lastRaceChange = other.lastRaceChange;
        this.raceAbilityReadyAt = other.raceAbilityReadyAt;
        this.bearFormUntil = other.bearFormUntil;
        this.lifestealUntil = other.lifestealUntil;
        this.fallImmuneUntil = other.fallImmuneUntil;
        this.artifactCooldowns.clear();
        this.artifactCooldowns.putAll(other.artifactCooldowns);
        this.equippedRing = other.equippedRing;
        this.nazgulRing = other.nazgulRing;
        this.fairForm = other.fairForm;
        this.spiritForm = other.spiritForm;
        this.witchKing = other.witchKing;
        this.morgulDecay = other.morgulDecay;
        this.appearance = other.appearance;
        this.ringActive = false;
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        if (race != null) {
            tag.putString(TAG_RACE, race.id());
        }
        if (specialRole != null) {
            tag.putString(TAG_SPECIAL_ROLE, specialRole.id());
        }
        tag.putBoolean(TAG_CHOSEN, chosen);
        tag.putBoolean(TAG_RING_ACTIVE, ringActive);
        if (ringMode != null) {
            tag.putString(TAG_RING_MODE, ringMode);
        }
        tag.putInt(TAG_RING_CORRUPTION, ringCorruption);
        tag.putLong(TAG_RING_CORRUPTION_UPDATED, ringCorruptionUpdatedAt);
        tag.putLong(TAG_RING_WRATH_READY_AT, ringWrathReadyAt);
        tag.putLong(TAG_RING_CALL_READY_AT, ringCallReadyAt);
        tag.putLong(TAG_RING_ABILITY_READY_AT, ringAbilityReadyAt);
        tag.putLong(TAG_LAST_RACE_CHANGE, lastRaceChange);
        tag.putLong(TAG_ABILITY_READY_AT, raceAbilityReadyAt);
        tag.putLong(TAG_BEAR_FORM_UNTIL, bearFormUntil);
        tag.putLong(TAG_LIFESTEAL_UNTIL, lifestealUntil);
        tag.putLong(TAG_FALL_IMMUNE_UNTIL, fallImmuneUntil);

        CompoundTag cooldowns = new CompoundTag();
        for (Map.Entry<ResourceLocation, Long> entry : artifactCooldowns.entrySet()) {
            cooldowns.putLong(entry.getKey().toString(), entry.getValue());
        }
        tag.put(TAG_ARTIFACT_COOLDOWNS, cooldowns);
        if (equippedRing != null) {
            tag.putString(TAG_EQUIPPED_RING, equippedRing);
        }
        if (nazgulRing != null) {
            tag.putString(TAG_NAZGUL_RING, nazgulRing);
        }
        tag.putBoolean(TAG_FAIR_FORM, fairForm);
        tag.putBoolean(TAG_SPIRIT_FORM, spiritForm);
        tag.putBoolean(TAG_WITCH_KING, witchKing);
        tag.putBoolean(TAG_MORGUL_DECAY, morgulDecay);
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        this.race = Race.byId(tag.getString(TAG_RACE));
        this.specialRole = SpecialRole.byId(tag.getString(TAG_SPECIAL_ROLE));
        this.chosen = tag.getBoolean(TAG_CHOSEN);
        this.ringActive = tag.getBoolean(TAG_RING_ACTIVE);
        this.ringMode = tag.contains(TAG_RING_MODE) ? tag.getString(TAG_RING_MODE) : null;
        setRingCorruption(tag.getInt(TAG_RING_CORRUPTION));
        this.ringCorruptionUpdatedAt = tag.getLong(TAG_RING_CORRUPTION_UPDATED);
        this.ringWrathReadyAt = tag.getLong(TAG_RING_WRATH_READY_AT);
        this.ringCallReadyAt = tag.getLong(TAG_RING_CALL_READY_AT);
        this.ringAbilityReadyAt = tag.getLong(TAG_RING_ABILITY_READY_AT);
        this.lastRaceChange = tag.getLong(TAG_LAST_RACE_CHANGE);
        this.raceAbilityReadyAt = tag.getLong(TAG_ABILITY_READY_AT);
        this.bearFormUntil = tag.getLong(TAG_BEAR_FORM_UNTIL);
        this.lifestealUntil = tag.getLong(TAG_LIFESTEAL_UNTIL);
        this.fallImmuneUntil = tag.getLong(TAG_FALL_IMMUNE_UNTIL);

        this.artifactCooldowns.clear();
        CompoundTag cooldowns = tag.getCompound(TAG_ARTIFACT_COOLDOWNS);
        for (String key : cooldowns.getAllKeys()) {
            ResourceLocation id = ResourceLocation.tryParse(key);
            if (id != null) {
                this.artifactCooldowns.put(id, cooldowns.getLong(key));
            }
        }
        setEquippedRing(tag.contains(TAG_EQUIPPED_RING) ? tag.getString(TAG_EQUIPPED_RING) : null);
        this.nazgulRing = tag.contains(TAG_NAZGUL_RING) ? tag.getString(TAG_NAZGUL_RING) : null;
        this.fairForm = tag.getBoolean(TAG_FAIR_FORM);
        this.spiritForm = tag.getBoolean(TAG_SPIRIT_FORM);
        this.witchKing = tag.getBoolean(TAG_WITCH_KING);
        this.morgulDecay = tag.getBoolean(TAG_MORGUL_DECAY);
    }
}
