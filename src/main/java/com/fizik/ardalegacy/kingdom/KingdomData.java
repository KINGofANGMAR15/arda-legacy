package com.fizik.ardalegacy.kingdom;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class KingdomData extends SavedData {
    public static final String DATA_NAME = "ardalegacy_kingdoms";
    private static final String TAG_MEMBERS = "Members";
    private static final String TAG_PLAYER = "Player";
    private static final String TAG_KINGDOM = "Kingdom";
    private static final String TAG_RANK = "Rank";
    private static final String TAG_WARS = "Wars";
    private static final String TAG_HOMES = "Homes";
    private static final String TAG_DIMENSION = "Dimension";
    private static final String TAG_X = "X";
    private static final String TAG_Y = "Y";
    private static final String TAG_Z = "Z";
    private static final String TAG_LAST_LEAVE = "LastLeave";
    private static final String TAG_TIME = "Time";
    private static final String TAG_INVITES = "Invites";
    private static final String TAG_EXPIRES = "Expires";
    private static final String TAG_OWNERS = "Owners";
    private static final String TAG_SIEGES = "Sieges";
    private static final String TAG_OWNER = "Owner";
    private static final String TAG_ATTACKER = "Attacker";
    private static final String TAG_PROGRESS = "Progress";
    private static final String TAG_UPDATED = "Updated";

    private final Map<UUID, Membership> members = new HashMap<>();
    private final Set<String> wars = new HashSet<>();
    private final Map<Kingdom, Home> homes = new HashMap<>();
    private final Map<UUID, Long> lastLeave = new HashMap<>();
    private final Map<UUID, Invite> invites = new HashMap<>();
    private final Map<Kingdom, Kingdom> owners = new HashMap<>();
    private final Map<Kingdom, Siege> sieges = new HashMap<>();

    public record Membership(Kingdom kingdom, KingdomRank rank) {
    }

    public record Home(ResourceLocation dimension, BlockPos pos) {
    }

    public record Invite(Kingdom kingdom, long expiresAt) {
    }

    public record Siege(Kingdom attacker, int progress, long updatedAt) {
    }

    public static KingdomData create() {
        return new KingdomData();
    }

    public static KingdomData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                KingdomData::load, KingdomData::create, DATA_NAME);
    }

    public Membership membership(UUID player) {
        return player == null ? null : members.get(player);
    }

    public Kingdom kingdom(UUID player) {
        Membership membership = membership(player);
        return membership == null ? null : membership.kingdom();
    }

    public KingdomRank rank(UUID player) {
        Membership membership = membership(player);
        return membership == null ? null : membership.rank();
    }

    public boolean isMember(UUID player, Kingdom kingdom) {
        Membership membership = membership(player);
        return membership != null && membership.kingdom() == kingdom;
    }

    public Map<UUID, Membership> members() {
        return Map.copyOf(members);
    }

    public List<UUID> membersOf(Kingdom kingdom) {
        List<UUID> result = new ArrayList<>();
        for (Map.Entry<UUID, Membership> entry : members.entrySet()) {
            if (entry.getValue().kingdom() == kingdom) {
                result.add(entry.getKey());
            }
        }
        result.sort(Comparator.comparing(UUID::toString));
        return result;
    }

    public int count(Kingdom kingdom) {
        int count = 0;
        for (Membership membership : members.values()) {
            if (membership.kingdom() == kingdom) {
                count++;
            }
        }
        return count;
    }

    public UUID king(Kingdom kingdom) {
        for (Map.Entry<UUID, Membership> entry : members.entrySet()) {
            if (entry.getValue().kingdom() == kingdom
                    && entry.getValue().rank() == KingdomRank.KING) {
                return entry.getKey();
            }
        }
        return null;
    }

    public void setMembership(UUID player, Kingdom kingdom, KingdomRank rank) {
        if (player == null) {
            return;
        }
        if (kingdom == null || kingdom == Kingdom.NEUTRAL) {
            removeMembership(player);
            return;
        }
        if (rank == null) {
            rank = KingdomRank.MEMBER;
        }
        Membership old = members.get(player);
        if (old != null && old.kingdom() == kingdom && old.rank() == rank) {
            return;
        }
        if (old != null && old.rank() == KingdomRank.KING) {
            members.put(player, new Membership(old.kingdom(), KingdomRank.MEMBER));
        }
        if (rank == KingdomRank.KING) {
            UUID oldKing = king(kingdom);
            if (oldKing != null && !oldKing.equals(player)) {
                members.put(oldKing, new Membership(kingdom, KingdomRank.MEMBER));
            }
        }
        members.put(player, new Membership(kingdom, rank));
        invites.remove(player);
        setDirty();
    }

    public void removeMembership(UUID player) {
        if (player != null && members.remove(player) != null) {
            setDirty();
        }
    }

    public void setLastLeave(UUID player, long gameTime) {
        if (player != null) {
            lastLeave.put(player, gameTime);
            setDirty();
        }
    }

    public long lastLeave(UUID player) {
        return lastLeave.getOrDefault(player, 0L);
    }

    public boolean atWar(Kingdom first, Kingdom second) {
        if (first == null || second == null || first == second
                || first == Kingdom.NEUTRAL || second == Kingdom.NEUTRAL) {
            return false;
        }
        return wars.contains(warKey(first, second));
    }

    public List<Kingdom> warsOf(Kingdom kingdom) {
        List<Kingdom> result = new ArrayList<>();
        for (String key : wars) {
            String[] parts = key.split("\\|", 2);
            if (parts.length != 2) {
                continue;
            }
            Kingdom first = Kingdom.byId(parts[0]);
            Kingdom second = Kingdom.byId(parts[1]);
            if (first == kingdom && second != null) {
                result.add(second);
            } else if (second == kingdom && first != null) {
                result.add(first);
            }
        }
        result.sort(Comparator.comparing(Kingdom::id));
        return result;
    }

    public void declareWar(Kingdom first, Kingdom second) {
        if (first == null || second == null || first == second
                || first == Kingdom.NEUTRAL || second == Kingdom.NEUTRAL) {
            return;
        }
        if (wars.add(warKey(first, second))) {
            setDirty();
        }
    }

    public void makePeace(Kingdom first, Kingdom second) {
        if (first == null || second == null) {
            return;
        }
        if (wars.remove(warKey(first, second))) {
            setDirty();
        }
    }

    public void setHome(Kingdom kingdom, ResourceLocation dimension, BlockPos pos) {
        if (kingdom == null || dimension == null || pos == null) {
            return;
        }
        homes.put(kingdom, new Home(dimension, pos.immutable()));
        setDirty();
    }

    public Home home(Kingdom kingdom) {
        return kingdom == null ? null : homes.get(kingdom);
    }

    public void invite(UUID player, Kingdom kingdom, long expiresAt) {
        if (player != null && kingdom != null && kingdom != Kingdom.NEUTRAL) {
            invites.put(player, new Invite(kingdom, expiresAt));
            setDirty();
        }
    }

    public Invite invite(UUID player) {
        return player == null ? null : invites.get(player);
    }

    public boolean hasValidInvite(UUID player, Kingdom kingdom, long gameTime) {
        Invite invite = invites.get(player);
        if (invite == null || invite.kingdom() != kingdom) {
            return false;
        }
        if (invite.expiresAt() < gameTime) {
            invites.remove(player);
            setDirty();
            return false;
        }
        return true;
    }

    public void clearInvite(UUID player) {
        if (player != null && invites.remove(player) != null) {
            setDirty();
        }
    }

    /** Owner of a capital; defaults to the kingdom that built it. */
    public Kingdom owner(Kingdom capital) {
        if (capital == null || capital == Kingdom.NEUTRAL) {
            return null;
        }
        return owners.getOrDefault(capital, capital);
    }

    public void setOwner(Kingdom capital, Kingdom owner) {
        if (capital == null || capital == Kingdom.NEUTRAL) {
            return;
        }
        owners.put(capital, owner == null || owner == Kingdom.NEUTRAL ? capital : owner);
        setDirty();
    }

    public Siege siege(Kingdom capital) {
        return sieges.get(capital);
    }

    public Map<Kingdom, Siege> sieges() {
        return Map.copyOf(sieges);
    }

    public void startSiege(Kingdom capital, Kingdom attacker, long now) {
        if (capital == null || attacker == null || capital == attacker
                || capital == Kingdom.NEUTRAL || attacker == Kingdom.NEUTRAL) {
            return;
        }
        sieges.put(capital, new Siege(attacker, 0, now));
        setDirty();
    }

    public void updateSiege(Kingdom capital, int progress, long now) {
        Siege siege = sieges.get(capital);
        if (siege == null) {
            return;
        }
        sieges.put(capital, new Siege(siege.attacker(), Math.max(0, Math.min(100, progress)), now));
        setDirty();
    }

    public void clearSiege(Kingdom capital) {
        if (sieges.remove(capital) != null) {
            setDirty();
        }
    }

    private static String warKey(Kingdom first, Kingdom second) {
        String a = first.id();
        String b = second.id();
        return a.compareTo(b) <= 0 ? a + "|" + b : b + "|" + a;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag memberList = new ListTag();
        for (Map.Entry<UUID, Membership> entry : members.entrySet()) {
            CompoundTag member = new CompoundTag();
            member.putUUID(TAG_PLAYER, entry.getKey());
            member.putString(TAG_KINGDOM, entry.getValue().kingdom().id());
            member.putString(TAG_RANK, entry.getValue().rank().id());
            memberList.add(member);
        }
        tag.put(TAG_MEMBERS, memberList);

        ListTag warList = new ListTag();
        for (String war : wars) {
            warList.add(net.minecraft.nbt.StringTag.valueOf(war));
        }
        tag.put(TAG_WARS, warList);

        ListTag homeList = new ListTag();
        for (Map.Entry<Kingdom, Home> entry : homes.entrySet()) {
            CompoundTag home = new CompoundTag();
            home.putString(TAG_KINGDOM, entry.getKey().id());
            home.putString(TAG_DIMENSION, entry.getValue().dimension().toString());
            home.putLong(TAG_X, entry.getValue().pos().getX());
            home.putLong(TAG_Y, entry.getValue().pos().getY());
            home.putLong(TAG_Z, entry.getValue().pos().getZ());
            homeList.add(home);
        }
        tag.put(TAG_HOMES, homeList);

        ListTag leaveList = new ListTag();
        for (Map.Entry<UUID, Long> entry : lastLeave.entrySet()) {
            CompoundTag leave = new CompoundTag();
            leave.putUUID(TAG_PLAYER, entry.getKey());
            leave.putLong(TAG_TIME, entry.getValue());
            leaveList.add(leave);
        }
        tag.put(TAG_LAST_LEAVE, leaveList);

        ListTag inviteList = new ListTag();
        for (Map.Entry<UUID, Invite> entry : invites.entrySet()) {
            CompoundTag invite = new CompoundTag();
            invite.putUUID(TAG_PLAYER, entry.getKey());
            invite.putString(TAG_KINGDOM, entry.getValue().kingdom().id());
            invite.putLong(TAG_EXPIRES, entry.getValue().expiresAt());
            inviteList.add(invite);
        }
        tag.put(TAG_INVITES, inviteList);

        ListTag ownerList = new ListTag();
        for (Map.Entry<Kingdom, Kingdom> entry : owners.entrySet()) {
            CompoundTag owner = new CompoundTag();
            owner.putString(TAG_KINGDOM, entry.getKey().id());
            owner.putString(TAG_OWNER, entry.getValue().id());
            ownerList.add(owner);
        }
        tag.put(TAG_OWNERS, ownerList);

        ListTag siegeList = new ListTag();
        for (Map.Entry<Kingdom, Siege> entry : sieges.entrySet()) {
            CompoundTag siege = new CompoundTag();
            siege.putString(TAG_KINGDOM, entry.getKey().id());
            siege.putString(TAG_ATTACKER, entry.getValue().attacker().id());
            siege.putInt(TAG_PROGRESS, entry.getValue().progress());
            siege.putLong(TAG_UPDATED, entry.getValue().updatedAt());
            siegeList.add(siege);
        }
        tag.put(TAG_SIEGES, siegeList);
        return tag;
    }

    public static KingdomData load(CompoundTag tag) {
        KingdomData data = new KingdomData();
        ListTag memberList = tag.getList(TAG_MEMBERS, Tag.TAG_COMPOUND);
        for (int i = 0; i < memberList.size(); i++) {
            CompoundTag member = memberList.getCompound(i);
            if (!member.hasUUID(TAG_PLAYER)) {
                continue;
            }
            Kingdom kingdom = Kingdom.byId(member.getString(TAG_KINGDOM));
            KingdomRank rank = KingdomRank.byId(member.getString(TAG_RANK));
            if (kingdom == null || kingdom == Kingdom.NEUTRAL || rank == null) {
                continue;
            }
            data.members.put(member.getUUID(TAG_PLAYER), new Membership(kingdom, rank));
        }
        data.normaliseKings();

        ListTag warList = tag.getList(TAG_WARS, Tag.TAG_STRING);
        for (int i = 0; i < warList.size(); i++) {
            String key = warList.getString(i);
            String[] parts = key.split("\\|", 2);
            if (parts.length != 2) {
                continue;
            }
            Kingdom first = Kingdom.byId(parts[0]);
            Kingdom second = Kingdom.byId(parts[1]);
            if (first != null && second != null && first != second
                    && first != Kingdom.NEUTRAL && second != Kingdom.NEUTRAL) {
                data.wars.add(warKey(first, second));
            }
        }

        ListTag homeList = tag.getList(TAG_HOMES, Tag.TAG_COMPOUND);
        for (int i = 0; i < homeList.size(); i++) {
            CompoundTag home = homeList.getCompound(i);
            Kingdom kingdom = Kingdom.byId(home.getString(TAG_KINGDOM));
            ResourceLocation dimension = ResourceLocation.tryParse(home.getString(TAG_DIMENSION));
            if (kingdom == null || dimension == null) {
                continue;
            }
            data.homes.put(kingdom, new Home(dimension,
                    new BlockPos((int) home.getLong(TAG_X),
                            (int) home.getLong(TAG_Y),
                            (int) home.getLong(TAG_Z))));
        }

        ListTag leaveList = tag.getList(TAG_LAST_LEAVE, Tag.TAG_COMPOUND);
        for (int i = 0; i < leaveList.size(); i++) {
            CompoundTag leave = leaveList.getCompound(i);
            if (leave.hasUUID(TAG_PLAYER)) {
                data.lastLeave.put(leave.getUUID(TAG_PLAYER), leave.getLong(TAG_TIME));
            }
        }

        ListTag inviteList = tag.getList(TAG_INVITES, Tag.TAG_COMPOUND);
        for (int i = 0; i < inviteList.size(); i++) {
            CompoundTag invite = inviteList.getCompound(i);
            Kingdom kingdom = Kingdom.byId(invite.getString(TAG_KINGDOM));
            if (invite.hasUUID(TAG_PLAYER) && kingdom != null && kingdom != Kingdom.NEUTRAL) {
                data.invites.put(invite.getUUID(TAG_PLAYER),
                        new Invite(kingdom, invite.getLong(TAG_EXPIRES)));
            }
        }

        ListTag ownerList = tag.getList(TAG_OWNERS, Tag.TAG_COMPOUND);
        for (int i = 0; i < ownerList.size(); i++) {
            CompoundTag owner = ownerList.getCompound(i);
            Kingdom capital = Kingdom.byId(owner.getString(TAG_KINGDOM));
            Kingdom holder = Kingdom.byId(owner.getString(TAG_OWNER));
            if (capital != null && capital != Kingdom.NEUTRAL && holder != null) {
                data.owners.put(capital, holder);
            }
        }

        ListTag siegeList = tag.getList(TAG_SIEGES, Tag.TAG_COMPOUND);
        for (int i = 0; i < siegeList.size(); i++) {
            CompoundTag siege = siegeList.getCompound(i);
            Kingdom capital = Kingdom.byId(siege.getString(TAG_KINGDOM));
            Kingdom attacker = Kingdom.byId(siege.getString(TAG_ATTACKER));
            if (capital != null && attacker != null && capital != attacker) {
                data.sieges.put(capital, new Siege(attacker,
                        Math.max(0, Math.min(100, siege.getInt(TAG_PROGRESS))),
                        siege.getLong(TAG_UPDATED)));
            }
        }
        return data;
    }

    private void normaliseKings() {
        Set<Kingdom> seen = new HashSet<>();
        for (Map.Entry<UUID, Membership> entry : new ArrayList<>(members.entrySet())) {
            if (entry.getValue().rank() != KingdomRank.KING) {
                continue;
            }
            if (!seen.add(entry.getValue().kingdom())) {
                members.put(entry.getKey(),
                        new Membership(entry.getValue().kingdom(), KingdomRank.MEMBER));
            }
        }
    }
}
