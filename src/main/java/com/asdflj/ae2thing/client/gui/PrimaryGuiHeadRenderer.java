package com.asdflj.ae2thing.client.gui;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.ModelSkeletonHead;
import net.minecraft.client.model.ModelVillager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.SkinManager;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;

public final class PrimaryGuiHeadRenderer {

    private static final ResourceLocation VILLAGER_TEXTURE = new ResourceLocation(
        "textures/entity/villager/villager.png");
    private static final ModelVillager VILLAGER_MODEL = new ModelVillager(0.0F);
    private static final ModelSkeletonHead PLAYER_HEAD_MODEL = new ModelSkeletonHead(0, 0, 64, 32);
    private static final Map<UUID, ResourceLocation> SKIN_CACHE = new ConcurrentHashMap<>();
    private static final Set<UUID> SKIN_LOADING = ConcurrentHashMap.newKeySet();

    private PrimaryGuiHeadRenderer() {}

    public static boolean isCustomHead(ItemStack stack) {
        return stack != null && stack.getItem() == Items.skull && stack.getItemDamage() == 3;
    }

    public static void draw(Minecraft minecraft, ItemStack stack, int x, int y) {
        if (stack == null || stack.getItem() != Items.skull || stack.getItemDamage() != 3) return;

        final NBTTagCompound tag = stack.getTagCompound();
        if (tag != null && tag.getBoolean("ae2thing:villager_head")) {
            drawVillagerHead(minecraft, x, y);
            return;
        }

        final GameProfile profile = profile(stack);
        ResourceLocation skin = profile == null ? null : skin(minecraft, profile);
        if (skin == null) {
            skin = AbstractClientPlayer.locationStevePng;
        }
        drawPlayerHead(minecraft, x, y, skin);
    }

    private static void drawPlayerHead(Minecraft minecraft, int x, int y, ResourceLocation skin) {
        GL11.glPushMatrix();
        GL11.glTranslatef(x + 8.0F, y + 8.0F, 200.0F);
        GL11.glScalef(16.0F, 16.0F, 16.0F);
        GL11.glRotatef(30.0F, 1.0F, 0F, 0.0F);
        GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
        GL11.glTranslatef(0.0F, 0.25F, 0.0F);

        drawModel(minecraft, skin, PLAYER_HEAD_MODEL.skeletonHead);
    }

    private static void drawVillagerHead(Minecraft minecraft, int x, int y) {
        GL11.glPushMatrix();
        GL11.glTranslatef(x + 8.0F, y + 8.0F, 200.0F);
        GL11.glScalef(16.0F, 16.0F, 16.0F);
        GL11.glRotatef(30.0F, 1.0F, 0F, 0.0F);
        GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
        GL11.glTranslatef(0.0F, 0.3125F, 0.0F);

        drawModel(minecraft, VILLAGER_TEXTURE, VILLAGER_MODEL.villagerHead);
    }

    private static void drawModel(Minecraft minecraft, ResourceLocation texture, ModelRenderer model) {
        final boolean depthTest = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
        final boolean cullFace = GL11.glIsEnabled(GL11.GL_CULL_FACE);
        final boolean rescaleNormal = GL11.glIsEnabled(GL12.GL_RESCALE_NORMAL);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

        minecraft.renderEngine.bindTexture(texture);
        RenderHelper.enableGUIStandardItemLighting();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        model.render(0.0625F);
        RenderHelper.disableStandardItemLighting();

        if (!rescaleNormal) GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        if (!cullFace) GL11.glDisable(GL11.GL_CULL_FACE);
        if (depthTest) GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glPopMatrix();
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
