package me.rexsystems.rexHolograms.command;

import me.rexsystems.rexHolograms.RexHolograms;
import me.rexsystems.rexHolograms.config.Settings;
import me.rexsystems.rexHolograms.hologram.Backgrounds;
import me.rexsystems.rexHolograms.hologram.Hologram;
import me.rexsystems.rexHolograms.hologram.HologramManager;
import me.rexsystems.rexHolograms.hologram.HologramSpec;
import me.rexsystems.rexHolograms.hologram.LineParser;
import me.rexsystems.rexHolograms.text.MessageService;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Display;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.UnaryOperator;

public final class HologramCommand implements CommandExecutor, TabCompleter {

    private static final String EDIT = "rexholograms.edit";
    private static final String LIST = "rexholograms.list";
    private static final String TELEPORT = "rexholograms.teleport";
    private static final String RELOAD = "rexholograms.reload";

    private static final int PAGE_SIZE = 10;

    private static final Map<String, String> SUBCOMMANDS = new LinkedHashMap<>();
    private static final List<String> OPTIONS = List.of("view-distance", "update-interval", "billboard",
            "background", "shadow", "see-through", "alignment", "scale", "line-spacing", "line-width", "permission");
    private static final List<String> ITEM_OPTIONS = List.of("spin", "glow", "cmd=", "scale=");
    private static final List<String> BLOCK_OPTIONS = List.of("spin", "glow", "scale=");

    static {
        SUBCOMMANDS.put("help", null);
        SUBCOMMANDS.put("create", EDIT);
        SUBCOMMANDS.put("delete", EDIT);
        SUBCOMMANDS.put("list", LIST);
        SUBCOMMANDS.put("near", LIST);
        SUBCOMMANDS.put("info", LIST);
        SUBCOMMANDS.put("addline", EDIT);
        SUBCOMMANDS.put("setline", EDIT);
        SUBCOMMANDS.put("insertline", EDIT);
        SUBCOMMANDS.put("removeline", EDIT);
        SUBCOMMANDS.put("additem", EDIT);
        SUBCOMMANDS.put("addblock", EDIT);
        SUBCOMMANDS.put("movehere", EDIT);
        SUBCOMMANDS.put("move", EDIT);
        SUBCOMMANDS.put("nudge", EDIT);
        SUBCOMMANDS.put("set", EDIT);
        SUBCOMMANDS.put("clone", EDIT);
        SUBCOMMANDS.put("rename", EDIT);
        SUBCOMMANDS.put("tp", TELEPORT);
        SUBCOMMANDS.put("reload", RELOAD);
    }

    private final RexHolograms plugin;

    public HologramCommand(RexHolograms plugin) {
        this.plugin = plugin;
    }

    private Settings settings() {
        return plugin.settings();
    }

    private HologramManager holograms() {
        return plugin.holograms();
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label,
                             @NotNull String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            return help(sender);
        }
        String sub = args[0].toLowerCase(Locale.ROOT);
        if (!SUBCOMMANDS.containsKey(sub)) {
            return help(sender);
        }
        String permission = SUBCOMMANDS.get(sub);
        if (permission != null && !sender.hasPermission(permission)) {
            send(sender, "no-permission");
            return true;
        }
        switch (sub) {
            case "create" -> create(sender, args);
            case "delete" -> delete(sender, args);
            case "list" -> list(sender, args);
            case "near" -> near(sender, args);
            case "info" -> info(sender, args);
            case "addline" -> addLine(sender, args);
            case "setline" -> setLine(sender, args);
            case "insertline" -> insertLine(sender, args);
            case "removeline" -> removeLine(sender, args);
            case "additem" -> addItem(sender, args);
            case "addblock" -> addBlock(sender, args);
            case "movehere" -> moveHere(sender, args);
            case "move" -> move(sender, args);
            case "nudge" -> nudge(sender, args);
            case "set" -> set(sender, args);
            case "clone" -> cloneHologram(sender, args);
            case "rename" -> rename(sender, args);
            case "tp" -> teleport(sender, args);
            case "reload" -> reload(sender);
            default -> help(sender);
        }
        return true;
    }

    private boolean help(CommandSender sender) {
        MessageService.send(sender, settings().prefixed("help-header"));
        for (String line : settings().help()) {
            MessageService.send(sender, line);
        }
        return true;
    }

    private void create(CommandSender sender, String[] args) {
        Player player = player(sender);
        if (player == null || !usage(sender, args, 2, "/holo create <name> [text]")) {
            return;
        }
        String name = args[1];
        if (!HologramManager.validName(name)) {
            send(sender, "invalid-name");
            return;
        }
        if (holograms().get(name) != null) {
            send(sender, "name-taken", Map.of("name", name));
            return;
        }
        String text = args.length > 2 ? join(args, 2) : settings().defaultLine().replace("{name}", name);
        Location location = player.getLocation().add(0D, settings().createHeight(), 0D);
        location.setYaw(facing(player));
        holograms().create(name, location, List.of(text));
        send(sender, "created", Map.of("name", name));
    }

    private void delete(CommandSender sender, String[] args) {
        Hologram hologram = hologram(sender, args, "/holo delete <name>");
        if (hologram == null) {
            return;
        }
        holograms().delete(hologram.name());
        send(sender, "deleted", Map.of("name", hologram.name()));
    }

    private void list(CommandSender sender, String[] args) {
        List<Hologram> all = holograms().sorted();
        if (all.isEmpty()) {
            send(sender, "list-empty");
            return;
        }
        int pages = Math.max(1, (all.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        int page = 1;
        if (args.length > 1) {
            Integer parsed = integer(args[1]);
            page = parsed == null ? 1 : parsed;
        }
        page = Math.max(1, Math.min(pages, page));
        send(sender, "list-header", Map.of("count", String.valueOf(all.size()), "page", String.valueOf(page),
                "pages", String.valueOf(pages)));
        for (Hologram hologram : all.subList((page - 1) * PAGE_SIZE, Math.min(all.size(), page * PAGE_SIZE))) {
            HologramSpec spec = hologram.spec();
            MessageService.send(sender, settings().message("list-entry"), Map.of(
                    "name", spec.name(),
                    "location", location(spec),
                    "lines", String.valueOf(spec.lines().size())));
        }
    }

    private void near(CommandSender sender, String[] args) {
        Player player = player(sender);
        if (player == null) {
            return;
        }
        double radius = 32D;
        if (args.length > 1) {
            Double parsed = number(args[1]);
            if (parsed == null || parsed <= 0D) {
                send(sender, "invalid-number", Map.of("value", args[1]));
                return;
            }
            radius = Math.min(1024D, parsed);
        }
        Location here = player.getLocation();
        String world = here.getWorld().getName();
        List<Map.Entry<Hologram, Double>> found = new ArrayList<>();
        for (Hologram hologram : holograms().sorted()) {
            HologramSpec spec = hologram.spec();
            if (!spec.world().equals(world)) {
                continue;
            }
            double distance = Math.sqrt(square(spec.x() - here.getX()) + square(spec.y() - here.getY())
                    + square(spec.z() - here.getZ()));
            if (distance <= radius) {
                found.add(Map.entry(hologram, distance));
            }
        }
        String radiusText = format(radius);
        if (found.isEmpty()) {
            send(sender, "near-empty", Map.of("radius", radiusText));
            return;
        }
        found.sort(Map.Entry.comparingByValue());
        send(sender, "near-header", Map.of("radius", radiusText, "count", String.valueOf(found.size())));
        for (Map.Entry<Hologram, Double> entry : found) {
            MessageService.send(sender, settings().message("near-entry"), Map.of(
                    "name", entry.getKey().name(),
                    "distance", format(entry.getValue())));
        }
    }

    private void info(CommandSender sender, String[] args) {
        Hologram hologram = hologram(sender, args, "/holo info <name>");
        if (hologram == null) {
            return;
        }
        HologramSpec spec = hologram.spec();
        send(sender, "info-header", Map.of("name", spec.name(), "location", location(spec)));
        MessageService.send(sender, settings().message("info-options"), Map.of(
                "view-distance", format(spec.viewDistance()),
                "update-interval", String.valueOf(spec.updateInterval()),
                "billboard", spec.billboard(),
                "scale", format(spec.scale()),
                "permission", spec.permission().isEmpty() ? "none" : spec.permission()));
        for (int i = 0; i < spec.lines().size(); i++) {
            MessageService.send(sender, settings().message("info-line"), Map.of(
                    "line", String.valueOf(i + 1),
                    "text", spec.lines().get(i)));
        }
    }

    private void addLine(CommandSender sender, String[] args) {
        Hologram hologram = hologram(sender, args, "/holo addline <name> <text>");
        if (hologram == null || !usage(sender, args, 3, "/holo addline <name> <text>")) {
            return;
        }
        appendLine(sender, hologram, join(args, 2));
    }

    private void appendLine(CommandSender sender, Hologram hologram, String line) {
        if (!roomFor(sender, hologram)) {
            return;
        }
        int index = hologram.spec().lines().size();
        holograms().edit(hologram.name(), spec -> spec.insertLine(spec.lines().size(), line));
        send(sender, "line-added", Map.of("name", hologram.name(), "line", String.valueOf(index + 1)));
    }

    private void setLine(CommandSender sender, String[] args) {
        String usage = "/holo setline <name> <line> <text>";
        Hologram hologram = hologram(sender, args, usage);
        if (hologram == null || !usage(sender, args, 4, usage)) {
            return;
        }
        Integer index = lineIndex(sender, hologram, args[2], false);
        if (index == null) {
            return;
        }
        String text = join(args, 3);
        holograms().edit(hologram.name(), spec -> spec.withLine(index, text));
        send(sender, "line-set", Map.of("name", hologram.name(), "line", String.valueOf(index + 1)));
    }

    private void insertLine(CommandSender sender, String[] args) {
        String usage = "/holo insertline <name> <line> <text>";
        Hologram hologram = hologram(sender, args, usage);
        if (hologram == null || !usage(sender, args, 4, usage)) {
            return;
        }
        Integer index = lineIndex(sender, hologram, args[2], true);
        if (index == null || !roomFor(sender, hologram)) {
            return;
        }
        String text = join(args, 3);
        holograms().edit(hologram.name(), spec -> spec.insertLine(index, text));
        send(sender, "line-inserted", Map.of("name", hologram.name(), "line", String.valueOf(index + 1)));
    }

    private void removeLine(CommandSender sender, String[] args) {
        String usage = "/holo removeline <name> <line>";
        Hologram hologram = hologram(sender, args, usage);
        if (hologram == null || !usage(sender, args, 3, usage)) {
            return;
        }
        Integer index = lineIndex(sender, hologram, args[2], false);
        if (index == null) {
            return;
        }
        if (hologram.spec().lines().size() <= 1) {
            send(sender, "last-line");
            return;
        }
        holograms().edit(hologram.name(), spec -> spec.removeLine(index));
        send(sender, "line-removed", Map.of("name", hologram.name(), "line", String.valueOf(index + 1)));
    }

    private void addItem(CommandSender sender, String[] args) {
        String usage = "/holo additem <name> <material|hand> [spin] [glow] [cmd=<n>] [scale=<n>]";
        Hologram hologram = hologram(sender, args, usage);
        if (hologram == null || !usage(sender, args, 3, usage)) {
            return;
        }
        String material;
        StringBuilder extra = new StringBuilder();
        if (args[2].equalsIgnoreCase("hand")) {
            Player player = player(sender);
            if (player == null) {
                return;
            }
            ItemStack held = player.getInventory().getItemInMainHand();
            if (held.getType().isAir()) {
                send(sender, "empty-hand");
                return;
            }
            material = held.getType().name();
            ItemMeta meta = held.getItemMeta();
            if (meta != null && meta.hasCustomModelData()) {
                extra.append(" cmd=").append(meta.getCustomModelData());
            }
        } else {
            Material parsed = Material.matchMaterial(args[2]);
            if (parsed == null || !parsed.isItem() || parsed.isAir()) {
                send(sender, "invalid-material", Map.of("value", args[2], "type", "item"));
                return;
            }
            material = parsed.name();
        }
        for (int i = 3; i < args.length; i++) {
            extra.append(' ').append(args[i]);
        }
        appendLine(sender, hologram, LineParser.ITEM + " " + material + extra);
    }

    private void addBlock(CommandSender sender, String[] args) {
        String usage = "/holo addblock <name> <material> [spin] [glow] [scale=<n>]";
        Hologram hologram = hologram(sender, args, usage);
        if (hologram == null || !usage(sender, args, 3, usage)) {
            return;
        }
        Material parsed = Material.matchMaterial(args[2]);
        if (parsed == null || !parsed.isBlock() || parsed.isAir()) {
            send(sender, "invalid-material", Map.of("value", args[2], "type", "block"));
            return;
        }
        StringBuilder line = new StringBuilder(LineParser.BLOCK + " " + parsed.name());
        for (int i = 3; i < args.length; i++) {
            line.append(' ').append(args[i]);
        }
        appendLine(sender, hologram, line.toString());
    }

    private void moveHere(CommandSender sender, String[] args) {
        Player player = player(sender);
        if (player == null) {
            return;
        }
        Hologram hologram = hologram(sender, args, "/holo movehere <name>");
        if (hologram == null) {
            return;
        }
        Location location = player.getLocation().add(0D, settings().createHeight(), 0D);
        float yaw = facing(player);
        holograms().edit(hologram.name(), spec -> spec.withPosition(location.getWorld().getName(),
                location.getX(), location.getY(), location.getZ(), yaw));
        moved(sender, hologram.name());
    }

    private void move(CommandSender sender, String[] args) {
        String usage = "/holo move <name> <x> <y> <z> [world]";
        Hologram hologram = hologram(sender, args, usage);
        if (hologram == null || !usage(sender, args, 5, usage)) {
            return;
        }
        HologramSpec current = hologram.spec();
        Location origin = sender instanceof Player player ? player.getLocation() : null;
        Double x = coordinate(sender, args[2], origin == null ? current.x() : origin.getX());
        Double y = coordinate(sender, args[3], origin == null ? current.y() : origin.getY());
        Double z = coordinate(sender, args[4], origin == null ? current.z() : origin.getZ());
        if (x == null || y == null || z == null) {
            return;
        }
        String world = current.world();
        if (args.length > 5) {
            World target = Bukkit.getWorld(args[5]);
            if (target == null) {
                send(sender, "invalid-world", Map.of("world", args[5]));
                return;
            }
            world = target.getName();
        } else if (origin != null) {
            world = origin.getWorld().getName();
        }
        String finalWorld = world;
        holograms().edit(hologram.name(), spec -> spec.withPosition(finalWorld, x, y, z, spec.yaw()));
        moved(sender, hologram.name());
    }

    private void nudge(CommandSender sender, String[] args) {
        String usage = "/holo nudge <name> <x> <y> <z>";
        Hologram hologram = hologram(sender, args, usage);
        if (hologram == null || !usage(sender, args, 5, usage)) {
            return;
        }
        Double dx = number(args[2]);
        Double dy = number(args[3]);
        Double dz = number(args[4]);
        for (int i = 2; i <= 4; i++) {
            if (number(args[i]) == null) {
                send(sender, "invalid-number", Map.of("value", args[i]));
                return;
            }
        }
        holograms().edit(hologram.name(), spec -> spec.withPosition(spec.world(), spec.x() + dx, spec.y() + dy,
                spec.z() + dz, spec.yaw()));
        moved(sender, hologram.name());
    }

    private void moved(CommandSender sender, String name) {
        Hologram updated = holograms().get(name);
        send(sender, "moved", Map.of("name", name, "location", updated == null ? "" : location(updated.spec())));
    }

    private void set(CommandSender sender, String[] args) {
        String usage = "/holo set <name> <option> <value>";
        Hologram hologram = hologram(sender, args, usage);
        if (hologram == null || !usage(sender, args, 4, usage)) {
            return;
        }
        String option = args[2].toLowerCase(Locale.ROOT);
        String value = join(args, 3).trim();
        UnaryOperator<HologramSpec> change = switch (option) {
            case "view-distance" -> {
                Double parsed = number(value);
                yield parsed == null || parsed < 4D || parsed > 512D ? null
                        : spec -> spec.withViewDistance(parsed);
            }
            case "update-interval" -> {
                Integer parsed = integer(value);
                yield parsed == null || parsed < 1 ? null : spec -> spec.withUpdateInterval(parsed);
            }
            case "billboard" -> {
                String upper = value.toUpperCase(Locale.ROOT);
                yield names(Display.Billboard.values()).contains(upper) ? spec -> spec.withBillboard(upper) : null;
            }
            case "background" -> Backgrounds.valid(value)
                    ? spec -> spec.withBackground(value.toLowerCase(Locale.ROOT)) : null;
            case "shadow" -> {
                Boolean parsed = bool(value);
                yield parsed == null ? null : spec -> spec.withShadow(parsed);
            }
            case "see-through" -> {
                Boolean parsed = bool(value);
                yield parsed == null ? null : spec -> spec.withSeeThrough(parsed);
            }
            case "alignment" -> {
                String upper = value.toUpperCase(Locale.ROOT);
                yield names(TextDisplay.TextAlignment.values()).contains(upper)
                        ? spec -> spec.withAlignment(upper) : null;
            }
            case "scale" -> {
                Double parsed = number(value);
                yield parsed == null || parsed < 0.05D || parsed > 20D ? null : spec -> spec.withScale(parsed);
            }
            case "line-spacing" -> {
                Double parsed = number(value);
                yield parsed == null || parsed < 0D || parsed > 5D ? null : spec -> spec.withLineSpacing(parsed);
            }
            case "line-width" -> {
                Integer parsed = integer(value);
                yield parsed == null || parsed < 1 ? null : spec -> spec.withLineWidth(parsed);
            }
            case "permission" -> {
                String permission = value.equalsIgnoreCase("none") ? "" : value;
                yield permission.contains(" ") ? null : spec -> spec.withPermission(permission);
            }
            default -> {
                send(sender, "invalid-option", Map.of("options", String.join(", ", OPTIONS)));
                yield null;
            }
        };
        if (!OPTIONS.contains(option)) {
            return;
        }
        if (change == null) {
            send(sender, "invalid-value", Map.of("value", value, "option", option, "hint", hint(option)));
            return;
        }
        holograms().edit(hologram.name(), change);
        send(sender, "option-set", Map.of("name", hologram.name(), "option", option, "value", value));
    }

    private static String hint(String option) {
        return switch (option) {
            case "view-distance" -> "Use 4 to 512.";
            case "update-interval", "line-width" -> "Use a whole number of 1 or more.";
            case "billboard" -> "Use center, fixed, vertical or horizontal.";
            case "background" -> "Use default, none, #RRGGBB or #AARRGGBB.";
            case "shadow", "see-through" -> "Use true or false.";
            case "alignment" -> "Use left, center or right.";
            case "scale" -> "Use 0.05 to 20.";
            case "line-spacing" -> "Use 0 to 5.";
            case "permission" -> "Use a permission node or none.";
            default -> "";
        };
    }

    private void cloneHologram(CommandSender sender, String[] args) {
        String usage = "/holo clone <name> <new name>";
        Hologram hologram = hologram(sender, args, usage);
        if (hologram == null || !usage(sender, args, 3, usage)) {
            return;
        }
        String target = args[2];
        if (!validNewName(sender, target)) {
            return;
        }
        HologramSpec copy = hologram.spec().withName(target);
        if (sender instanceof Player player) {
            Location location = player.getLocation().add(0D, settings().createHeight(), 0D);
            copy = copy.withPosition(location.getWorld().getName(), location.getX(), location.getY(),
                    location.getZ(), facing(player));
        }
        holograms().add(copy);
        send(sender, "cloned", Map.of("name", hologram.name(), "target", target));
    }

    private void rename(CommandSender sender, String[] args) {
        String usage = "/holo rename <name> <new name>";
        Hologram hologram = hologram(sender, args, usage);
        if (hologram == null || !usage(sender, args, 3, usage)) {
            return;
        }
        String target = args[2];
        boolean caseOnly = target.equalsIgnoreCase(hologram.name());
        if (!caseOnly && !validNewName(sender, target)) {
            return;
        }
        if (caseOnly && !HologramManager.validName(target)) {
            send(sender, "invalid-name");
            return;
        }
        String old = hologram.name();
        holograms().rename(old, target);
        send(sender, "renamed", Map.of("name", old, "target", target));
    }

    private void teleport(CommandSender sender, String[] args) {
        Player player = player(sender);
        if (player == null) {
            return;
        }
        Hologram hologram = hologram(sender, args, "/holo tp <name>");
        if (hologram == null) {
            return;
        }
        Location location = hologram.location();
        if (location == null) {
            send(sender, "invalid-world", Map.of("world", hologram.spec().world()));
            return;
        }
        Location target = location.clone().add(0D, -settings().createHeight(), 0D);
        target.setYaw(location.getYaw() + 180F);
        target.setPitch(0F);
        String name = hologram.name();
        player.teleportAsync(target).thenAccept(success -> {
            if (Boolean.TRUE.equals(success)) {
                send(player, "teleported", Map.of("name", name));
            }
        });
    }

    private void reload(CommandSender sender) {
        int count = plugin.reloadPlugin();
        send(sender, "reload", Map.of("count", String.valueOf(count)));
    }

    // ---- helpers ----

    private Hologram hologram(CommandSender sender, String[] args, String usage) {
        if (!usage(sender, args, 2, usage)) {
            return null;
        }
        Hologram hologram = holograms().get(args[1]);
        if (hologram == null) {
            send(sender, "unknown-hologram", Map.of("name", args[1]));
        }
        return hologram;
    }

    private boolean usage(CommandSender sender, String[] args, int needed, String usage) {
        if (args.length >= needed) {
            return true;
        }
        send(sender, "usage", Map.of("usage", usage));
        return false;
    }

    private Player player(CommandSender sender) {
        if (sender instanceof Player player) {
            return player;
        }
        send(sender, "players-only");
        return null;
    }

    private boolean validNewName(CommandSender sender, String name) {
        if (!HologramManager.validName(name)) {
            send(sender, "invalid-name");
            return false;
        }
        if (holograms().get(name) != null) {
            send(sender, "name-taken", Map.of("name", name));
            return false;
        }
        return true;
    }

    private boolean roomFor(CommandSender sender, Hologram hologram) {
        int max = settings().maxLines();
        if (hologram.spec().lines().size() >= max) {
            send(sender, "too-many-lines", Map.of("max", String.valueOf(max)));
            return false;
        }
        return true;
    }

    /**
     * @param allowEnd let the index point one past the last line, for inserting at the bottom
     * @return the zero-based index, or null after telling the sender why not
     */
    private Integer lineIndex(CommandSender sender, Hologram hologram, String input, boolean allowEnd) {
        int count = hologram.spec().lines().size();
        Integer parsed = integer(input);
        int max = allowEnd ? count + 1 : count;
        if (parsed == null || parsed < 1 || parsed > max) {
            send(sender, "invalid-line", Map.of("line", input, "count", String.valueOf(count)));
            return null;
        }
        return parsed - 1;
    }

    private Double coordinate(CommandSender sender, String input, double origin) {
        if (input.startsWith("~")) {
            String rest = input.substring(1);
            if (rest.isEmpty()) {
                return origin;
            }
            Double offset = number(rest);
            if (offset != null) {
                return origin + offset;
            }
        } else {
            Double value = number(input);
            if (value != null) {
                return value;
            }
        }
        send(sender, "invalid-number", Map.of("value", input));
        return null;
    }

    private static float facing(Player player) {
        float yaw = player.getLocation().getYaw() + 180F;
        return ((yaw % 360F) + 360F) % 360F;
    }

    private void send(CommandSender sender, String key) {
        MessageService.send(sender, settings().prefixed(key));
    }

    private void send(CommandSender sender, String key, Map<String, String> placeholders) {
        MessageService.send(sender, settings().prefixed(key), placeholders);
    }

    private static String join(String[] args, int from) {
        return String.join(" ", Arrays.copyOfRange(args, from, args.length));
    }

    private static String location(HologramSpec spec) {
        return String.format(Locale.ROOT, "%s %.1f, %.1f, %.1f", spec.world(), spec.x(), spec.y(), spec.z());
    }

    private static String format(double value) {
        if (value == Math.rint(value)) {
            return String.valueOf((long) value);
        }
        return String.format(Locale.ROOT, "%.2f", value);
    }

    private static double square(double value) {
        return value * value;
    }

    private static Double number(String input) {
        try {
            double value = Double.parseDouble(input.trim());
            return Double.isFinite(value) ? value : null;
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private static Integer integer(String input) {
        try {
            return Integer.parseInt(input.trim());
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private static Boolean bool(String input) {
        return switch (input.trim().toLowerCase(Locale.ROOT)) {
            case "true", "yes", "on" -> true;
            case "false", "no", "off" -> false;
            default -> null;
        };
    }

    private static List<String> names(Enum<?>[] values) {
        List<String> names = new ArrayList<>(values.length);
        for (Enum<?> value : values) {
            names.add(value.name());
        }
        return names;
    }

    // ---- tab completion ----

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                                @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            List<String> allowed = new ArrayList<>();
            for (Map.Entry<String, String> entry : SUBCOMMANDS.entrySet()) {
                if (entry.getValue() == null || sender.hasPermission(entry.getValue())) {
                    allowed.add(entry.getKey());
                }
            }
            return filter(allowed, args[0]);
        }
        String sub = args[0].toLowerCase(Locale.ROOT);
        String permission = SUBCOMMANDS.get(sub);
        if (!SUBCOMMANDS.containsKey(sub) || (permission != null && !sender.hasPermission(permission))) {
            return List.of();
        }
        if (args.length == 2) {
            return switch (sub) {
                case "help", "create", "reload" -> List.of();
                case "list" -> List.of();
                case "near" -> filter(List.of("16", "32", "64", "128"), args[1]);
                default -> filter(holograms().names(), args[1]);
            };
        }
        Hologram hologram = holograms().get(args[1]);
        String current = args[args.length - 1];
        return switch (sub) {
            case "setline", "removeline", "insertline" -> {
                if (hologram == null) {
                    yield List.of();
                }
                int count = hologram.spec().lines().size();
                if (args.length == 3) {
                    int max = sub.equals("insertline") ? count + 1 : count;
                    List<String> indices = new ArrayList<>();
                    for (int i = 1; i <= max; i++) {
                        indices.add(String.valueOf(i));
                    }
                    yield filter(indices, current);
                }
                if (args.length == 4 && sub.equals("setline")) {
                    Integer index = integer(args[2]);
                    if (index != null && index >= 1 && index <= count && current.isEmpty()) {
                        yield List.of(hologram.spec().lines().get(index - 1));
                    }
                }
                yield List.of();
            }
            case "additem" -> {
                if (args.length == 3) {
                    List<String> options = new ArrayList<>();
                    options.add("hand");
                    options.addAll(materials(current, true));
                    yield filter(options, current);
                }
                yield filter(ITEM_OPTIONS, current);
            }
            case "addblock" -> args.length == 3 ? materials(current, false) : filter(BLOCK_OPTIONS, current);
            case "move" -> {
                if (args.length >= 3 && args.length <= 5) {
                    yield filter(List.of("~"), current);
                }
                if (args.length == 6) {
                    yield filter(Bukkit.getWorlds().stream().map(World::getName).toList(), current);
                }
                yield List.of();
            }
            case "nudge" -> args.length <= 5 ? filter(List.of("0", "0.25", "-0.25", "1", "-1"), current) : List.of();
            case "set" -> {
                if (args.length == 3) {
                    yield filter(OPTIONS, current);
                }
                if (args.length == 4) {
                    yield filter(values(args[2].toLowerCase(Locale.ROOT)), current);
                }
                yield List.of();
            }
            default -> List.of();
        };
    }

    private static List<String> values(String option) {
        return switch (option) {
            case "billboard" -> lower(Display.Billboard.values());
            case "alignment" -> lower(TextDisplay.TextAlignment.values());
            case "background" -> List.of("default", "none", "#40000000", "#FF7F5AF0");
            case "shadow", "see-through" -> List.of("true", "false");
            case "view-distance" -> List.of("16", "32", "48", "64", "96");
            case "update-interval" -> List.of("10", "20", "40", "100");
            case "scale" -> List.of("0.5", "1", "1.5", "2");
            case "line-spacing" -> List.of("0.25", "0.3", "0.35");
            case "line-width" -> List.of("100", "200", "300");
            case "permission" -> List.of("none", "rexholograms.view.");
            default -> List.of();
        };
    }

    private static List<String> lower(Enum<?>[] values) {
        return names(values).stream().map(name -> name.toLowerCase(Locale.ROOT)).toList();
    }

    private static List<String> materials(String prefix, boolean items) {
        String upper = prefix.toUpperCase(Locale.ROOT);
        List<String> result = new ArrayList<>();
        for (Material material : Material.values()) {
            if (material.name().startsWith("LEGACY_") || material.isAir()) {
                continue;
            }
            if (items ? !material.isItem() : !material.isBlock()) {
                continue;
            }
            if (material.name().startsWith(upper)) {
                result.add(material.name().toLowerCase(Locale.ROOT));
                if (result.size() >= 50) {
                    break;
                }
            }
        }
        return result;
    }

    private static List<String> filter(List<String> options, String prefix) {
        String lower = prefix.toLowerCase(Locale.ROOT);
        List<String> result = new ArrayList<>();
        for (String option : options) {
            if (option.toLowerCase(Locale.ROOT).startsWith(lower)) {
                result.add(option);
            }
        }
        return result;
    }
}
