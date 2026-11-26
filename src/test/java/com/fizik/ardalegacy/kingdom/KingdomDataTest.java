package com.fizik.ardalegacy.kingdom;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class KingdomDataTest {
    @Test void membershipRoundTrip() {
        KingdomData data = KingdomData.create();
        UUID player = UUID.randomUUID();
        data.setMembership(player, Kingdom.GONDOR, KingdomRank.STEWARD);

        KingdomData copy = KingdomData.load(data.save(new CompoundTag()));
        assertEquals(Kingdom.GONDOR, copy.kingdom(player));
        assertEquals(KingdomRank.STEWARD, copy.rank(player));
        assertEquals(1, copy.count(Kingdom.GONDOR));
    }

    @Test void onlyOneKingPerKingdom() {
        KingdomData data = KingdomData.create();
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();
        data.setMembership(first, Kingdom.ROHAN, KingdomRank.KING);
        data.setMembership(second, Kingdom.ROHAN, KingdomRank.KING);

        assertEquals(second, data.king(Kingdom.ROHAN));
        assertEquals(KingdomRank.MEMBER, data.rank(first));
        assertEquals(1, data.membersOf(Kingdom.ROHAN).stream()
                .filter(id -> data.rank(id) == KingdomRank.KING).count());
    }

    @Test void movingKingdomDemotesOldKing() {
        KingdomData data = KingdomData.create();
        UUID player = UUID.randomUUID();
        data.setMembership(player, Kingdom.EREBOR, KingdomRank.KING);
        data.setMembership(player, Kingdom.MORDOR, KingdomRank.RECRUIT);

        assertEquals(Kingdom.MORDOR, data.kingdom(player));
        assertEquals(KingdomRank.RECRUIT, data.rank(player));
        assertNull(data.king(Kingdom.EREBOR));
    }

    @Test void warsAreSymmetricAndMakePeace() {
        KingdomData data = KingdomData.create();
        data.declareWar(Kingdom.GONDOR, Kingdom.MORDOR);
        assertTrue(data.atWar(Kingdom.GONDOR, Kingdom.MORDOR));
        assertTrue(data.atWar(Kingdom.MORDOR, Kingdom.GONDOR));
        assertEquals(1, data.warsOf(Kingdom.MORDOR).size());

        data.makePeace(Kingdom.MORDOR, Kingdom.GONDOR);
        assertFalse(data.atWar(Kingdom.GONDOR, Kingdom.MORDOR));
    }

    @Test void homesAndInvitesRoundTrip() {
        KingdomData data = KingdomData.create();
        data.setHome(Kingdom.LINDON, new ResourceLocation("minecraft:overworld"),
                new BlockPos(10, 64, -20));
        UUID player = UUID.randomUUID();
        data.invite(player, Kingdom.LINDON, 5000L);

        KingdomData copy = KingdomData.load(data.save(new CompoundTag()));
        assertEquals(new BlockPos(10, 64, -20), copy.home(Kingdom.LINDON).pos());
        assertEquals(Kingdom.LINDON, copy.invite(player).kingdom());
        assertTrue(copy.hasValidInvite(player, Kingdom.LINDON, 4000L));
        assertFalse(copy.hasValidInvite(player, Kingdom.LINDON, 6000L));
    }

    @Test void neutralMeansNoKingdom() {
        KingdomData data = KingdomData.create();
        UUID player = UUID.randomUUID();
        data.setMembership(player, Kingdom.MORDOR, KingdomRank.MEMBER);
        data.setMembership(player, Kingdom.NEUTRAL, KingdomRank.MEMBER);
        assertNull(data.kingdom(player));
        assertFalse(data.members().containsKey(player));
    }

    @Test void territoryOwnersAndSiegesRoundTrip() {
        KingdomData data = KingdomData.create();
        assertEquals(Kingdom.GONDOR, data.owner(Kingdom.GONDOR));
        data.setOwner(Kingdom.GONDOR, Kingdom.MORDOR);
        assertEquals(Kingdom.MORDOR, data.owner(Kingdom.GONDOR));

        data.startSiege(Kingdom.GONDOR, Kingdom.ROHAN, 100L);
        assertEquals(Kingdom.ROHAN, data.siege(Kingdom.GONDOR).attacker());
        data.updateSiege(Kingdom.GONDOR, 140, 200L);
        assertEquals(100, data.siege(Kingdom.GONDOR).progress());

        KingdomData copy = KingdomData.load(data.save(new CompoundTag()));
        assertEquals(Kingdom.MORDOR, copy.owner(Kingdom.GONDOR));
        assertEquals(Kingdom.ROHAN, copy.siege(Kingdom.GONDOR).attacker());
        assertEquals(100, copy.siege(Kingdom.GONDOR).progress());
        assertEquals(200L, copy.siege(Kingdom.GONDOR).updatedAt());

        copy.clearSiege(Kingdom.GONDOR);
        assertNull(copy.siege(Kingdom.GONDOR));
    }
}
