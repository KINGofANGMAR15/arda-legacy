package com.fizik.ardalegacy.network;

import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PacketCodecTest {
    @Test void raceSyncRoundTrip() {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        S2CRaceSync msg = new S2CRaceSync("elf", true, true, 500, 0, 1000);
        S2CRaceSync.encode(msg, buf);
        S2CRaceSync decoded = S2CRaceSync.decode(buf);
        assertEquals("elf", decoded.raceId());
        assertTrue(decoded.chosen());
        assertTrue(decoded.ringActive());
        assertEquals(500, decoded.readyAt());
        assertEquals(0, decoded.bearFormUntil());
        assertEquals(1000, decoded.serverGameTime());
    }

    @Test void raceSyncNullRaceRoundTrip() {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        S2CRaceSync.encode(new S2CRaceSync(null, false, false, 0, 0, 0), buf);
        assertNull(S2CRaceSync.decode(buf).raceId());
    }

    @Test void chooseRaceRoundTrip() {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        C2SChooseRace.encode(new C2SChooseRace("maia"), buf);
        assertEquals("maia", C2SChooseRace.decode(buf).raceId());
    }

    @Test void playerRaceSyncRoundTrip() {
        java.util.UUID id = java.util.UUID.randomUUID();
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        S2CPlayerRaceSync.encode(new S2CPlayerRaceSync(id, "troll", 300, 100), buf);
        S2CPlayerRaceSync decoded = S2CPlayerRaceSync.decode(buf);
        assertEquals(id, decoded.playerId());
        assertEquals("troll", decoded.raceId());
        assertEquals(300, decoded.bearFormUntil());
        assertEquals(100, decoded.serverGameTime());
    }
}
