package com.fizik.ardalegacy.quest;

import com.fizik.ardalegacy.kingdom.Kingdom;
import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class QuestDataTest {
    @Test void twelveKingdomsHaveQuests() {
        assertEquals(12, Quest.values().length);
        for (Quest quest : Quest.values()) {
            assertEquals(quest, Quest.forKingdom(quest.kingdom()));
            assertTrue(quest.required() > 0);
            assertTrue(quest.rewardXp() > 0);
            assertTrue(quest.rewardCount() > 0);
            assertTrue(quest.translationKey().startsWith("quest.ardalegacy."));
            assertTrue(quest.descriptionKey().endsWith(".desc"));
        }
        assertNull(Quest.forKingdom(Kingdom.NEUTRAL));
        assertNull(Quest.byId("not_a_quest"));
    }

    @Test void startProgressCompleteRoundTrip() {
        QuestData data = QuestData.create();
        UUID player = UUID.randomUUID();
        Quest quest = Quest.SHIRE_HARVEST;

        assertTrue(data.start(player, quest));
        assertFalse(data.start(player, quest));
        data.setProgress(player, quest, 7);
        assertEquals(7, data.progress(player));
        data.setProgress(player, quest, 9999);
        assertEquals(quest.required(), data.progress(player));

        QuestData copy = QuestData.load(data.save(new CompoundTag()));
        assertEquals(quest, copy.active(player));
        assertEquals(quest.required(), copy.progress(player));

        copy.complete(player, quest);
        assertNull(copy.active(player));
        assertTrue(copy.isCompleted(player, quest));
        assertEquals(1, copy.completedCount(player));

        QuestData reloaded = QuestData.load(copy.save(new CompoundTag()));
        assertTrue(reloaded.isCompleted(player, quest));
        assertNull(reloaded.active(player));
    }

    @Test void progressIsClampedAndRequiresActiveQuest() {
        QuestData data = QuestData.create();
        UUID player = UUID.randomUUID();
        data.setProgress(player, Quest.MORDOR_ASHES, 5);
        assertEquals(0, data.progress(player));
        assertTrue(data.start(player, Quest.MORDOR_ASHES));
        data.setProgress(player, Quest.MORDOR_ASHES, -3);
        assertEquals(0, data.progress(player));
    }
}
