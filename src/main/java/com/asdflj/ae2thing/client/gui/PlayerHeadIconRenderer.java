package com.asdflj.ae2thing.client.gui;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelSkeletonHead;
import net.minecraft.client.resources.SkinManager;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.asdflj.ae2thing.api.PrimaryGuiIconRenderer;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;

public final class PlayerHeadIconRenderer implements PrimaryGuiIconRenderer {

    private static final ModelSkeletonHead MODEL = new ModelSkeletonHead(0, 0, 64, 32);
    private static final Map<UUID, ResourceLocation> SKIN_CACHE = new ConcurrentHashMap<>();
    private static final Set<UUID> SKIN_LOADING = ConcurrentHashMap.newKeySet();

    @Override
    public boolean matches(ItemStack stack) {
        if (stack == null || stack.getItem() != Items.skull || stack.getItemDamage() != 3) return false;

        final NBTTagCompound tag = stack.getTagCompound();
        return tag == null || !tag.getBoolean("ae2thing:villager_head");
    }

    @Override
    public void draw(Minecraft minecraft, ItemStack stack, int x, int y) {
        final GameProfile profile = profile(stack);
        ResourceLocation skin = profile == null ? null : skin(minecraft, profile);
        if (skin == null) {
            skin = AbstractClientPlayer.locationStevePng;
        }

        GL11.glPushMatrix();
        GL11.glTranslatef(x + 8.0F, y + 8.0F, 200.0F);
        GL11.glScalef(16.0F, 16.0F, 16.0F);
        GL11.glRotatef(30.0F, 1.0F, 0.0F, 0.0F);
        GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
        GL11.glTranslatef(0.0F, 0.25F, 0.0F);

        HeadModelRenderer.draw(minecraft, skin, MODEL.skeletonHead);
    }

    private static GameProfile profile(ItemStack stack) {
        final NBTTagCompound tag = stack.getTagCompound();
        if (tag == null) return null;

        if (tag.hasKey("SkullOwner", 10)) {
            return NBTUtil.func_152459_a(tag.getCompoundTag("SkullOwner"));
        }

        if (tag.hasKey("SkullOwner", 8)) {
            final String name = tag.getString("SkullOwner");
            return name.isEmpty() ? null : new GameProfile(null, name);
        }

        return null;
    }

    private static ResourceLocation skin(Minecraft minecraft, GameProfile profile) {
        final UUID id = profile.getId();
        if (id == null) return null;

        final ResourceLocation cached = SKIN_CACHE.get(id);
        if (cached != null) return cached;

        final SkinManager skinManager = minecraft.func_152342_ad();
        final MinecraftProfileTexture.Type skinType = MinecraftProfileTexture.Type.SKIN;

        try {
            final Map<?, ?> textures = skinManager.func_152788_a(profile);
            if (textures != null && textures.containsKey(skinType)) {
                final ResourceLocation skin = skinManager
                    .func_152792_a((MinecraftProfileTexture) textures.get(skinType), skinType);
                SKIN_CACHE.put(id, skin);
                return skin;
            }
        } catch (Exception ignored) {}

        if (SKIN_LOADING.add(id)) {
            skinManager.func_152790_a(profile, (type, location) -> {
                if (type == MinecraftProfileTexture.Type.SKIN && location != null) {
                    SKIN_CACHE.put(id, location);
                }
                SKIN_LOADING.remove(id);
            }, true);
        }

        return null;
    }
}
