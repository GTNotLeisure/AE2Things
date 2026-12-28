package com.asdflj.ae2thing.client.gui.container;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Objects;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.IChatComponent;

import com.asdflj.ae2thing.AE2Thing;
import com.asdflj.ae2thing.network.SPacketInterfaceRecipeMapUpdate;
import com.asdflj.ae2thing.network.SPacketInterfaceSuffixUpdate;
import com.asdflj.ae2thing.util.Ae2Reflect;
import com.asdflj.ae2thing.util.enhancedsearch.ActiveRecipeMapResolver;

import appeng.api.util.IInterfaceViewable;
import appeng.container.implementations.ContainerInterfaceTerminal;
import appeng.helpers.ICustomNameObject;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;

final class InterfaceMetadataSync {

    private static final int SUFFIX_INTERVAL = 20;
    private static final int RECIPE_MAP_INTERVAL = 40;

    private Field trackerIdField;
    private final Long2ObjectMap<SentMetadata> sent = new Long2ObjectOpenHashMap<>();
    private int ticks;
    private boolean initial = true;
    private int generation;

    void tick(ContainerInterfaceTerminal terminal, EntityPlayerMP player) {
        final boolean suffixes = ++ticks % SUFFIX_INTERVAL == 0;
        final boolean maps = initial || ticks == RECIPE_MAP_INTERVAL;
        initial = false;
        if (ticks == RECIPE_MAP_INTERVAL) ticks = 0;
        if (suffixes || maps) sync(terminal, player, suffixes, maps, false);
    }

    void resendRecipeMaps(ContainerInterfaceTerminal terminal, EntityPlayerMP player) {
        sync(terminal, player, false, true, true);
    }

    private void sync(ContainerInterfaceTerminal terminal, EntityPlayerMP player, boolean suffixes, boolean maps,
        boolean forceRefresh) {
        final Changes changes = scan(Ae2Reflect.getTracked(terminal), suffixes, maps, forceRefresh);
        if (!changes.suffixes.isEmpty()) {
            AE2Thing.proxy.netHandler.sendTo(new SPacketInterfaceSuffixUpdate(changes.suffixes), player);
        }
        if (!changes.recipeMaps.isEmpty()) {
            AE2Thing.proxy.netHandler.sendTo(new SPacketInterfaceRecipeMapUpdate(changes.recipeMaps), player);
        }
    }

    Changes scan(Map<?, ?> tracked, boolean suffixes, boolean maps, boolean forceRefresh) {
        final Changes changes = new Changes();
        final ActiveRecipeMapResolver resolver = new ActiveRecipeMapResolver(maps, forceRefresh);
        if (maps) generation++;
        int visited = 0;
        for (Map.Entry<?, ?> entry : tracked.entrySet()) {
            if (!(entry.getKey() instanceof IInterfaceViewable host)) continue;
            final boolean readSuffix = suffixes && host instanceof ICustomNameObject custom && custom.hasCustomName();
            if (!maps && !(host instanceof ICustomNameObject)) continue;
            final long id = trackerId(entry.getValue());
            if (id < 0) continue;
            SentMetadata previous = sent.get(id);
            if (suffixes && !readSuffix && previous != null && previous.suffix != null) {
                if (!previous.suffix.isEmpty()) changes.addSuffix(id, "");
                previous.name = null;
                previous.suffix = null;
            }
            if (!maps && !readSuffix) continue;
            final var current = resolver.resolve(host, readSuffix);
            if (previous == null) {
                if (!readSuffix && current.recipeMapId() == null) continue;
                previous = new SentMetadata();
                sent.put(id, previous);
            }
            if (readSuffix) {
                final String name = host.getRawName();
                final String suffix = current.suffix() == null ? ""
                    : IChatComponent.Serializer.func_150696_a(current.suffix());
                if (!Objects.equals(previous.name, name) || !suffix.equals(previous.suffix)) {
                    previous.name = name;
                    previous.suffix = suffix;
                    changes.addSuffix(id, suffix);
                }
            }
            if (maps) {
                visited++;
                previous.generation = generation;
                final String mapId = current.recipeMapId();
                if (!Objects.equals(previous.recipeMapId, mapId) || forceRefresh && mapId != null) {
                    changes.addRecipeMap(id, mapId == null ? "" : mapId);
                    previous.recipeMapId = mapId;
                }
            }
        }
        if (maps && visited != sent.size()) sent.values()
            .removeIf(state -> state.generation != generation);
        return changes;
    }

    private long trackerId(Object tracker) {
        if (tracker == null) return -1;
        try {
            if (trackerIdField == null || trackerIdField.getDeclaringClass() != tracker.getClass()) {
                final Field field = tracker.getClass()
                    .getDeclaredField("id");
                field.setAccessible(true);
                trackerIdField = field;
            }
            return trackerIdField.getLong(tracker);
        } catch (ReflectiveOperationException ignored) {
            return -1;
        }
    }

    private static final class SentMetadata {

        private String name;
        private String suffix;
        private String recipeMapId;
        private int generation;
    }

    static final class Changes {

        Long2ObjectMap<String> suffixes = Long2ObjectMaps.emptyMap();
        Long2ObjectMap<String> recipeMaps = Long2ObjectMaps.emptyMap();

        private void addSuffix(long id, String suffix) {
            if (suffixes.isEmpty()) suffixes = new Long2ObjectOpenHashMap<>();
            suffixes.put(id, suffix);
        }

        private void addRecipeMap(long id, String mapId) {
            if (recipeMaps.isEmpty()) recipeMaps = new Long2ObjectOpenHashMap<>();
            recipeMaps.put(id, mapId);
        }
    }
}
