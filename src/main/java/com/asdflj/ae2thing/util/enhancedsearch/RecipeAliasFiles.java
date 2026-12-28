package com.asdflj.ae2thing.util.enhancedsearch;

import static com.asdflj.ae2thing.util.enhancedsearch.RecipeAliasRegistry.addValue;
import static com.asdflj.ae2thing.util.enhancedsearch.RecipeAliasRegistry.normalize;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;

import net.minecraft.client.Minecraft;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.asdflj.ae2thing.AE2Thing;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.ModContainer;
import cpw.mods.fml.relauncher.FMLInjectionData;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import it.unimi.dsi.fastutil.objects.ObjectRBTreeSet;

@SideOnly(Side.CLIENT)
final class RecipeAliasFiles {

    private RecipeAliasFiles() {}

    private static final String ALIAS_FILE = "search_alias.txt";
    private static final String INDEX_FILE = "search_index.txt";
    private static final String INDEX_HEADER = "# key=";
    private static final String INDEX_VERSION = "# ae2thing search index v2";
    private static final String TITLE_LINE = "#title\t";
    private static final Logger LOG = LogManager.getLogger(AE2Thing.MODID);

    private static final String[] TEMPLATE = { "# AE2Things - dual interface terminal, enhanced search aliases",
        "# AE2Things - 双接口终端 强化搜索别名", "#", "# 格式 / format:   <alias> = <identifier>[, <identifier>...]", "#",
        "#   alias      = 你在搜索框 @ 后面输入的短名", "#   identifier = 被它代表的 handler id / overlay id / GT 配方分类",
        "#   一个别名可以对应多个 identifier, 用英文逗号分隔, 也可以写多行同名别名", "#", "# 例 / example:   1 = smelting",
        "#   之后输入 @1 等价于 @smelting, 只显示把 smelting 登记为催化剂的接口(原版熔炉, GT 电炉/蒸汽熔炉/工业熔炉等)", "#",
        "# 例 / example:   提取机 = gt.recipe.fluidextractor, gt.recipe.category.fluid_extractor_recycling",
        "#   基础页和派生页(回收页)一起匹配 / base page and its derived pages are matched together", "#",
        "# identifier 怎么找 / where to find it:",
        "#   NEI 页面:   IRecipeHandler#getOverlayIdentifier(), 例如 smelting / brewing",
        "#   GT 配方页:  recipeCategory.unlocalizedName, 例如 gt.recipe.assembler", "#",
        "# 搜索框的页标题与分类名由内置索引自动提供, 不需要写在这里 / page titles and category names are indexed",
        "# automatically, only write your own short names here.",
        "# 只有在\"强化搜索\"开启且查询以 @ 开头时才会用到别名 / only used by the @ query of the enhanced search.",
        "# 文件按修改时间热重载 / hot reloaded by the file modification time.", "" };

    private static File aliasFile;
    private static File indexFile;
    private static boolean aliasTemplateWritten;
    private static long aliasStamp = Long.MIN_VALUE;

    static void loadAliases(Map<String, List<String>> userAliases) {
        final File target = aliasFile();
        if (!target.isFile() && !aliasTemplateWritten) {
            aliasTemplateWritten = true;
            writeText(target, String.join(System.lineSeparator(), TEMPLATE));
        }
        final long modified = target.isFile() ? target.lastModified() : 0L;
        if (modified == aliasStamp) return;
        aliasStamp = modified;
        userAliases.clear();
        if (!target.isFile()) return;
        int lineNumber = 0;
        for (String line : readLines(target)) {
            lineNumber++;
            final String trimmed = line.trim();
            if (isComment(trimmed)) continue;
            final int equals = trimmed.indexOf('=');
            if (equals <= 0) {
                LOG.warn("{}:{} is not an 'alias = identifier' line, skipped", ALIAS_FILE, lineNumber);
                continue;
            }
            final String alias = normalize(trimmed.substring(0, equals));
            final String identifiers = trimmed.substring(equals + 1);
            if (alias.isEmpty() || identifiers.trim()
                .isEmpty()) {
                LOG.warn("{}:{} is missing the alias or the identifier, skipped", ALIAS_FILE, lineNumber);
                continue;
            }
            for (String raw : identifiers.split(",")) {
                final String identifier = raw.trim();
                if (identifier.isEmpty()) continue;
                addValue(userAliases, alias, identifier);
            }
        }
    }

    static boolean loadCache(Map<String, List<String>> index, Map<String, String> indexTitles) {
        final File target = indexFile();
        if (!target.isFile()) return false;
        final String expected = INDEX_HEADER + fingerprint();
        final Object2ObjectOpenHashMap<String, List<String>> loaded = new Object2ObjectOpenHashMap<>();
        final Object2ObjectOpenHashMap<String, String> loadedTitles = new Object2ObjectOpenHashMap<>();
        boolean matched = false;
        boolean versionOk = false;
        for (String line : readLines(target)) {
            final String trimmed = line.trim();
            if (trimmed.isEmpty()) continue;
            if (trimmed.equals(INDEX_VERSION)) {
                versionOk = true;
                continue;
            }
            if (trimmed.startsWith(TITLE_LINE)) {
                final String payload = trimmed.substring(TITLE_LINE.length());
                final int tab = payload.indexOf('\t');
                if (tab <= 0) continue;
                final String identifier = payload.substring(0, tab)
                    .trim();
                final String title = payload.substring(tab + 1)
                    .trim();
                if (!identifier.isEmpty() && !title.isEmpty()) loadedTitles.put(identifier, title);
                continue;
            }
            if (trimmed.startsWith("#")) {
                if (trimmed.equals(expected)) matched = true;
                continue;
            }
            final int equals = trimmed.indexOf('=');
            if (equals <= 0) continue;
            final String key = normalize(trimmed.substring(0, equals));
            final String identifier = trimmed.substring(equals + 1)
                .trim();
            if (key.isEmpty() || identifier.isEmpty()) continue;
            addValue(loaded, key, identifier);
        }
        if (!matched || !versionOk) return false;
        index.clear();
        index.putAll(loaded);
        indexTitles.clear();
        indexTitles.putAll(loadedTitles);
        return true;
    }

    static void saveCache(Map<String, List<String>> index, Map<String, String> indexTitles) {
        try {
            writeIndex(index, indexTitles);
        } catch (RuntimeException | LinkageError e) {
            LOG.warn("Failed to write {}", INDEX_FILE, e);
        }
    }

    private static void writeIndex(Map<String, List<String>> index, Map<String, String> indexTitles) {
        final String separator = System.lineSeparator();
        final StringBuilder builder = new StringBuilder();
        builder.append(INDEX_VERSION)
            .append(separator);
        builder.append(INDEX_HEADER)
            .append(fingerprint())
            .append(separator);
        for (String identifier : new ObjectRBTreeSet<>(indexTitles.keySet())) {
            final String title = indexTitles.get(identifier);
            if (title == null) continue;
            builder.append(TITLE_LINE)
                .append(identifier)
                .append('\t')
                .append(title)
                .append(separator);
        }
        for (String key : new ObjectRBTreeSet<>(index.keySet())) {
            for (String identifier : index.get(key)) {
                builder.append(key)
                    .append(" = ")
                    .append(identifier)
                    .append(separator);
            }
        }
        writeText(indexFile(), builder.toString());
    }

    private static String fingerprint() {
        final StringBuilder builder = new StringBuilder();
        try {
            builder.append(Minecraft.getMinecraft().gameSettings.language);
        } catch (Throwable ignored) {}
        final ObjectRBTreeSet<String> mods = new ObjectRBTreeSet<>();
        try {
            for (ModContainer mod : Loader.instance()
                .getModList()) {
                mods.add(mod.getModId() + "@" + mod.getVersion());
            }
        } catch (Throwable ignored) {}
        builder.append('|')
            .append(mods);
        return Integer.toHexString(
            builder.toString()
                .hashCode());
    }

    private static boolean isComment(String trimmed) {
        return trimmed.isEmpty() || trimmed.startsWith("#") || trimmed.startsWith(";") || trimmed.startsWith("//");
    }

    private static List<String> readLines(File target) {
        try {
            return Files.readAllLines(target.toPath(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOG.warn("Failed to read {}", target, e);
            return ObjectLists.emptyList();
        }
    }

    private static void writeText(File target, String content) {
        final File dir = target.getParentFile();
        if (dir != null && !dir.isDirectory() && !dir.mkdirs() && !dir.isDirectory()) {
            LOG.warn("Failed to create the directory {}", dir);
            return;
        }
        try {
            Files.writeString(target.toPath(), content);
        } catch (IOException e) {
            LOG.warn("Failed to write {}", target, e);
        }
    }

    private static File aliasFile() {
        if (aliasFile == null) aliasFile = new File(configDir(), ALIAS_FILE);
        return aliasFile;
    }

    private static File indexFile() {
        if (indexFile == null) indexFile = new File(configDir(), INDEX_FILE);
        return indexFile;
    }

    private static File configDir() {
        final File configDir = new File((File) FMLInjectionData.data()[6], "config");
        return new File(configDir, AE2Thing.MODID);
    }
}
