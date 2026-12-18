package com.reallyresources;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.LevelResource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class ReallyResources implements ModInitializer {
    public static final String MOD_ID = "really_resources";
    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Map<String, PlayerData> PLAYERS = new LinkedHashMap<>();
    private static final Map<String, ClanData> CLANS = new LinkedHashMap<>();
    private static final Map<String, ShopItem> SHOP = createShop();
    private static MinecraftServer loadedServer;
    private static Path saveFile;

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            dispatcher.register(Commands.literal("rw")
                .executes(c -> menu(c.getSource()))
                .then(Commands.literal("help").executes(c -> menu(c.getSource())))
                .then(Commands.literal("modes").executes(c -> modes(c.getSource())))
                .then(Commands.literal("perks").executes(c -> perks(c.getSource())))
                .then(Commands.literal("rank").executes(c -> rank(c.getSource())))
                .then(Commands.literal("profile").executes(c -> profile(c.getSource())))
                .then(Commands.literal("money").executes(c -> money(c.getSource())))
                .then(Commands.literal("top").executes(c -> top(c.getSource())))
                .then(Commands.literal("daily").executes(c -> daily(c.getSource())))
                .then(Commands.literal("quest").executes(c -> quest(c.getSource()))
                    .then(Commands.literal("claim").executes(c -> claimQuest(c.getSource()))))
                .then(Commands.literal("pay")
                    .then(Commands.argument("player", StringArgumentType.word())
                        .then(Commands.argument("amount", IntegerArgumentType.integer(1, 1000000))
                            .executes(c -> pay(c.getSource(),
                                StringArgumentType.getString(c, "player"),
                                IntegerArgumentType.getInteger(c, "amount"))))))
                .then(Commands.literal("kit")
                    .then(Commands.argument("name", StringArgumentType.word())
                        .executes(c -> kit(c.getSource(), StringArgumentType.getString(c, "name")))))
                .then(Commands.literal("shop").executes(c -> shop(c.getSource()))
                    .then(Commands.literal("buy")
                        .then(Commands.argument("item", StringArgumentType.word())
                            .executes(c -> buy(c.getSource(), StringArgumentType.getString(c, "item"))))))
                .then(Commands.literal("clan")
                    .then(Commands.literal("create").then(Commands.argument("name", StringArgumentType.word())
                        .executes(c -> createClan(c.getSource(), StringArgumentType.getString(c, "name")))))
                    .then(Commands.literal("join").then(Commands.argument("name", StringArgumentType.word())
                        .executes(c -> joinClan(c.getSource(), StringArgumentType.getString(c, "name")))))
                    .then(Commands.literal("leave").executes(c -> leaveClan(c.getSource())))
                    .then(Commands.literal("info").executes(c -> clanInfo(c.getSource()))))
            )
        );
        LOGGER.info("Really Resources 0.1.0 initialized");
    }

    private static int menu(CommandSourceStack s) throws CommandSyntaxException {
        PlayerData d = dataFor(requirePlayer(s));
        tell(s, "§6§l━━━━━━━━ REALLY RESOURCES ━━━━━━━━");
        tell(s, "§e/rw modes §7— режимы; §e/rw profile §7— профиль и ранг");
        tell(s, "§e/rw money §7— баланс; §e/rw top §7— топ игроков");
        tell(s, "§e/rw daily §7— ежедневная награда; §e/rw quest §7— квест");
        tell(s, "§e/rw kit starter|pvp §7— наборы; §e/rw shop §7— магазин");
        tell(s, "§e/rw clan create|join|leave|info §7— кланы");
        tell(s, "§7Привет, §f" + d.playerName + "§7! Баланс: §6" + d.coins);
        tell(s, "§6§l━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        save(); return 1;
    }

    private static int modes(CommandSourceStack s) {
        tell(s, "§6§lРЕЖИМЫ REALLY RESOURCES");
        tell(s, "§e• Гриферское выживание §7— базы, рейды и PvP");
        tell(s, "§e• Анархия §7— свободное выживание");
        tell(s, "§e• BedWars §7— защита кроватей");
        tell(s, "§e• SkyWars §7— острова и быстрые бои");
        tell(s, "§e• Осада замка §7— командная PvP-арена");
        tell(s, "§e• Дуэли §7— бои 1 на 1");
        tell(s, "§8Это каталог режимов; арены и подбор игроков ещё не реализованы.");
        return 1;
    }

    private static int perks(CommandSourceStack s) {
        tell(s, "§6§lПРИВИЛЕГИИ");
        tell(s, "§eHERO §7— базовые наборы");
        tell(s, "§eTITAN §7— расширенные наборы");
        tell(s, "§eAVENGER §7— улучшенные инструменты");
        tell(s, "§eOVERLORD §7— расширенные команды");
        tell(s, "§eMAGISTER §7— дополнительные возможности");
        tell(s, "§eIMPERATOR §7— максимальный ранг проекта");
        tell(s, "§8Это справочные ранги; донат и платежи не подключены.");
        return 1;
    }

    private static int rank(CommandSourceStack s) throws CommandSyntaxException {
        PlayerData d = dataFor(requirePlayer(s));
        tell(s, "§6Твой ранг: §e" + d.rank);
        tell(s, "§7Уровни: HERO → TITAN → AVENGER → OVERLORD → MAGISTER → IMPERATOR");
        return 1;
    }

    private static int profile(CommandSourceStack s) throws CommandSyntaxException {
        ServerPlayer p = requirePlayer(s); PlayerData d = dataFor(p);
        tell(s, "§6§lПРОФИЛЬ §f" + d.playerName);
        tell(s, "§7Ранг: §e" + d.rank + " §7| Баланс: §6" + d.coins);
        tell(s, "§7Клан: §b" + (d.clan.isBlank() ? "нет" : d.clan));
        tell(s, "§7Стартовый квест: " + (d.questClaimed ? "§aвыполнен" : "§eдоступен"));
        save(); return 1;
    }

    private static int money(CommandSourceStack s) throws CommandSyntaxException {
        PlayerData d = dataFor(requirePlayer(s)); tell(s, "§6Баланс: §e" + d.coins + " монет"); return 1;
    }

    private static int top(CommandSourceStack s) {
        ensureLoaded(s.getServer());
        List<PlayerData> list = PLAYERS.values().stream()
            .sorted(Comparator.comparingLong((PlayerData p) -> p.coins).reversed()).limit(5).toList();
        tell(s, "§6§lТОП-5 REALLY RESOURCES");
        if (list.isEmpty()) tell(s, "§7Пока нет игроков.");
        for (int i = 0; i < list.size(); i++) tell(s, "§e" + (i + 1) + ". §f" + list.get(i).playerName + " §7— §6" + list.get(i).coins);
        return 1;
    }

    private static int daily(CommandSourceStack s) throws CommandSyntaxException {
        PlayerData d = dataFor(requirePlayer(s)); String today = LocalDate.now().toString();
        if (today.equals(d.lastDaily)) { tell(s, "§cНаграда уже получена сегодня."); return 0; }
        d.lastDaily = today; d.coins += 250; save(); tell(s, "§aПолучено §e250 монет§a!"); return 1;
    }

    private static int quest(CommandSourceStack s) throws CommandSyntaxException {
        PlayerData d = dataFor(requirePlayer(s));
        tell(s, "§6§lСТАРТОВЫЙ КВЕСТ");
        tell(s, "§7Открой меню /rw. Награда: §e500 монет");
        tell(s, "§7Статус: " + (d.questClaimed ? "§aполучена" : "§eожидает"));
        tell(s, "§e/rw quest claim §7— получить награду"); return 1;
    }

    private static int claimQuest(CommandSourceStack s) throws CommandSyntaxException {
        PlayerData d = dataFor(requirePlayer(s));
        if (d.questClaimed) { tell(s, "§cКвест уже завершён."); return 0; }
        d.questClaimed = true; d.coins += 500; save(); tell(s, "§aПолучено §e500 монет§a!"); return 1;
    }

    private static int pay(CommandSourceStack s, String name, int amount) throws CommandSyntaxException {
        ServerPlayer sender = requirePlayer(s), target = s.getServer().getPlayerList().getPlayerByName(name);
        if (target == null) { tell(s, "§cИгрок должен быть онлайн."); return 0; }
        if (sender.getUUID().equals(target.getUUID())) { tell(s, "§cНельзя переводить себе."); return 0; }
        PlayerData from = dataFor(sender), to = dataFor(target);
        if (from.coins < amount) { tell(s, "§cНедостаточно монет: " + from.coins); return 0; }
        from.coins -= amount; to.coins += amount; save();
        tell(s, "§aПереведено §e" + amount + " §aигроку §f" + name);
        target.sendSystemMessage(Component.literal("§aТебе перевели §e" + amount + " монет§a.")); return 1;
    }

    private static int kit(CommandSourceStack s, String name) throws CommandSyntaxException {
        ServerPlayer p = requirePlayer(s); PlayerData d = dataFor(p); String key = name.toLowerCase(Locale.ROOT);
        if (key.equals("starter")) {
            String today = LocalDate.now().toString();
            if (today.equals(d.lastStarterKit)) { tell(s, "§cСтартовый набор уже получен сегодня."); return 0; }
            d.lastStarterKit = today;
            give(p, Items.STONE_SWORD, 1); give(p, Items.STONE_PICKAXE, 1); give(p, Items.STONE_AXE, 1);
            give(p, Items.BREAD, 16); give(p, Items.LEATHER_HELMET, 1); give(p, Items.LEATHER_CHESTPLATE, 1);
            save(); tell(s, "§aСтартовый набор выдан."); return 1;
        }
        if (key.equals("pvp")) {
            int price = 1200; if (d.coins < price) { tell(s, "§cНужно 1200 монет."); return 0; }
            d.coins -= price; give(p, Items.IRON_SWORD, 1); give(p, Items.SHIELD, 1); give(p, Items.BOW, 1);
            give(p, Items.ARROW, 32); give(p, Items.COOKED_BEEF, 16); give(p, Items.IRON_HELMET, 1);
            give(p, Items.IRON_CHESTPLATE, 1); give(p, Items.IRON_LEGGINGS, 1); give(p, Items.IRON_BOOTS, 1);
            save(); tell(s, "§aPVP-набор куплен за §e1200 монет§a."); return 1;
        }
        tell(s, "§cДоступны наборы: starter, pvp."); return 0;
    }

    private static int shop(CommandSourceStack s) {
        tell(s, "§6§lМАГАЗИН");
        tell(s, "§e/rw shop buy sword §7— 300; apple — 250; pearl — 100; arrows — 30; obsidian — 100 монет");
        return 1;
    }

    private static int buy(CommandSourceStack s, String name) throws CommandSyntaxException {
        ServerPlayer p = requirePlayer(s); String key = name.toLowerCase(Locale.ROOT); ShopItem item = SHOP.get(key);
        if (item == null) { tell(s, "§cНет такого товара. /rw shop"); return 0; }
        PlayerData d = dataFor(p); if (d.coins < item.price) { tell(s, "§cНедостаточно монет."); return 0; }
        d.coins -= item.price; give(p, item.item, item.amount); save();
        tell(s, "§aПокупка: §f" + key + " §7за §e" + item.price + " монет§a."); return 1;
    }

    private static int createClan(CommandSourceStack s, String name) throws CommandSyntaxException {
        ServerPlayer p = requirePlayer(s); PlayerData d = dataFor(p); String key = name.toLowerCase(Locale.ROOT);
        if (!d.clan.isBlank()) { tell(s, "§cТы уже в клане."); return 0; }
        if (key.length() < 3 || key.length() > 16 || CLANS.containsKey(key)) { tell(s, "§cИмя клана должно быть уникальным и иметь 3–16 символов."); return 0; }
        ClanData c = new ClanData(); c.name = name; c.leader = p.getUUID().toString(); c.leaderName = p.getName().getString();
        c.members.add(c.leader); CLANS.put(key, c); d.clan = name; save(); tell(s, "§aКлан §b" + name + " §aсоздан!"); return 1;
    }

    private static int joinClan(CommandSourceStack s, String name) throws CommandSyntaxException {
        ServerPlayer p = requirePlayer(s); PlayerData d = dataFor(p); String key = name.toLowerCase(Locale.ROOT);
        if (!d.clan.isBlank()) { tell(s, "§cСначала выйди из текущего клана."); return 0; }
        ClanData c = CLANS.get(key); if (c == null) { tell(s, "§cТакого клана нет."); return 0; }
        c.members.add(p.getUUID().toString()); d.clan = c.name; save(); tell(s, "§aТы вступил в §b" + c.name); return 1;
    }

    private static int leaveClan(CommandSourceStack s) throws CommandSyntaxException {
        ServerPlayer p = requirePlayer(s); PlayerData d = dataFor(p);
        if (d.clan.isBlank()) { tell(s, "§cТы не состоишь в клане."); return 0; }
        String key = d.clan.toLowerCase(Locale.ROOT); ClanData c = CLANS.get(key);
        if (c != null) {
            c.members.remove(p.getUUID().toString());
            if (c.leader.equals(p.getUUID().toString()) || c.members.isEmpty()) {
                for (String id : c.members) { PlayerData m = PLAYERS.get(id); if (m != null) m.clan = ""; }
                CLANS.remove(key); tell(s, "§eТы был лидером: клан распущен.");
            } else tell(s, "§aТы покинул клан §b" + c.name);
        }
        d.clan = ""; save(); return 1;
    }

    private static int clanInfo(CommandSourceStack s) throws CommandSyntaxException {
        PlayerData d = dataFor(requirePlayer(s)); if (d.clan.isBlank()) { tell(s, "§7Ты не в клане."); return 0; }
        ClanData c = CLANS.get(d.clan.toLowerCase(Locale.ROOT));
        if (c == null) { d.clan = ""; save(); tell(s, "§cКлан не найден."); return 0; }
        tell(s, "§6§lКЛАН §b" + c.name); tell(s, "§7Лидер: §f" + c.leaderName); tell(s, "§7Участников: §e" + c.members.size()); return 1;
    }

    private static ServerPlayer requirePlayer(CommandSourceStack s) throws CommandSyntaxException {
        ServerPlayer p = s.getPlayerOrException(); ensureLoaded(s.getServer()); return p;
    }
    private static PlayerData dataFor(ServerPlayer p) {
        PlayerData d = PLAYERS.computeIfAbsent(p.getUUID().toString(), k -> new PlayerData());
        d.playerName = p.getName().getString(); return d;
    }
    private static void give(ServerPlayer p, Item i, int n) { p.getInventory().add(new ItemStack(i, n)); }
    private static void tell(CommandSourceStack s, String msg) { s.sendSuccess(() -> Component.literal(msg), false); }

    private static Map<String, ShopItem> createShop() {
        Map<String, ShopItem> m = new HashMap<>();
        m.put("sword", new ShopItem(Items.IRON_SWORD, 300, 1));
        m.put("apple", new ShopItem(Items.GOLDEN_APPLE, 250, 1));
        m.put("pearl", new ShopItem(Items.ENDER_PEARL, 100, 1));
        m.put("arrows", new ShopItem(Items.ARROW, 30, 16));
        m.put("obsidian", new ShopItem(Items.OBSIDIAN, 100, 1)); return Map.copyOf(m);
    }

    private static void ensureLoaded(MinecraftServer server) {
        if (loadedServer == server) return;
        loadedServer = server; PLAYERS.clear(); CLANS.clear();
        saveFile = server.getWorldPath(LevelResource.ROOT).resolve("really_resources.json");
        if (!Files.exists(saveFile)) return;
        try {
            SaveData state = GSON.fromJson(Files.readString(saveFile, StandardCharsets.UTF_8), SaveData.class);
            if (state != null) { if (state.players != null) PLAYERS.putAll(state.players); if (state.clans != null) CLANS.putAll(state.clans); }
        } catch (Exception e) { LOGGER.error("Could not load Really Resources data", e); }
    }
    private static void save() {
        if (saveFile == null) return;
        try {
            Files.createDirectories(saveFile.getParent()); SaveData s = new SaveData();
            s.players.putAll(PLAYERS); s.clans.putAll(CLANS);
            Files.writeString(saveFile, GSON.toJson(s), StandardCharsets.UTF_8);
        } catch (IOException e) { LOGGER.error("Could not save Really Resources data", e); }
    }

    private static final class SaveData {
        Map<String, PlayerData> players = new LinkedHashMap<>();
        Map<String, ClanData> clans = new LinkedHashMap<>();
    }
    private static final class PlayerData {
        String playerName = "Player"; long coins = 1000; String rank = "PLAYER"; String clan = "";
        String lastDaily = ""; String lastStarterKit = ""; boolean questClaimed;
    }
    private static final class ClanData {
        String name = ""; String leader = ""; String leaderName = "Unknown"; Set<String> members = new LinkedHashSet<>();
    }
    private record ShopItem(Item item, int price, int amount) {}
}
