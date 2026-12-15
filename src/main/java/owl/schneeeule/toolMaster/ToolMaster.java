package owl.schneeeule.toolMaster;

import com.google.common.collect.Maps;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ToolMaster extends JavaPlugin implements Listener {
    private static ToolMaster instance;
    private static HashMap<UUID, UUID> invPlayers = Maps.newHashMap();
    private static HashMap<UUID, String> activePlayers = Maps.newHashMap();
    public static String inventoryName;
    Material material;
    String lore;
    Boolean needcustomlore;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        Bukkit.getServer().getPluginManager().registerEvents(this, instance);
        inventoryName = this.getConfig().getString("inventoryname");
        material = Material.matchMaterial(this.getConfig().getString("material"));
        if (material == null) material = Material.KNOWLEDGE_BOOK; //Fallback
        lore = this.getConfig().getString("inventoryname");
        needcustomlore = this.getConfig().getBoolean("needcustomlore");

        this.getLogger().info("Enabled with Item:" + material
                + (needcustomlore ? "\nLore:" + lore : ""));
        getCommand("toolmaster").setExecutor(new OpenCommand());
    }

    public static ToolMaster getInstance() {
        return instance;
    }

    public static boolean hasActivePlayer(UUID uuid) {
        if (invPlayers.containsKey(uuid)) return true;
        if (activePlayers.containsKey(uuid)) return true;
        return false;
    }

    public static String translateColour(String message) {
        Pattern pattern = Pattern.compile("&#[a-fA-F0-9]{6}");
        Matcher matcher = pattern.matcher(message);

        while (matcher.find()) {
            String colour = message.substring(matcher.start(), matcher.end());
            message = message.replace(colour, net.md_5.bungee.api.ChatColor.of(colour.substring(1)).toString());
            matcher = pattern.matcher(message);
        }

        return ChatColor.translateAlternateColorCodes('&', message);
    }

    @EventHandler
    public void onItemInteract(PlayerInteractEvent event) {
        if (event.getAction() == Action.RIGHT_CLICK_AIR
                || event.getAction() == Action.RIGHT_CLICK_BLOCK
                || event.getAction() == Action.LEFT_CLICK_BLOCK) {
            if (event.getItem() == null) return;
            if (event.getItem().getType() != material) return;

            if (event.getPlayer().getItemInHand().getType() == material) {
                Player player = event.getPlayer();
                ItemMeta meta = event.getPlayer().getItemInHand().getItemMeta();
                if (!needcustomlore || (meta != null && meta.getLore() != null && meta.getLore().toString().startsWith("["+lore))) {
                    event.setCancelled(true);
                    if (player.isSneaking()) {
                        player.openWorkbench(null, true);
                    } else openToolmasterInventory(player, inventoryName);
                }
            }
        }
    }

    public static void openToolmasterInventory(Player p, String title) {
        Inventory inv = Bukkit.createInventory(null, 45, ToolMaster.translateColour(title));
        inv.setItem(4,new ItemStack(Material.GRINDSTONE));
        inv.setItem(11,new ItemStack(Material.ANVIL));
        inv.setItem(15,new ItemStack(Material.STONECUTTER));
        inv.setItem(22,new ItemStack(Material.CRAFTING_TABLE));
        inv.setItem(29,new ItemStack(Material.ENDER_CHEST));
        inv.setItem(33,new ItemStack(Material.ENCHANTING_TABLE));
        inv.setItem(40,new ItemStack(Material.SMITHING_TABLE));

        // Glass
        ItemStack blackGlass = new ItemStack(Material.BLACK_STAINED_GLASS_PANE);
        ItemStack grayGlass = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        inv.setItem(1, blackGlass);
        inv.setItem(2, blackGlass);
        inv.setItem(6, blackGlass);
        inv.setItem(7, blackGlass);
        inv.setItem(9, blackGlass);
        inv.setItem(10, blackGlass);
        inv.setItem(16, blackGlass);
        inv.setItem(17, blackGlass);
        inv.setItem(18, blackGlass);
        inv.setItem(26, blackGlass);
        inv.setItem(27, blackGlass);
        inv.setItem(28, blackGlass);
        inv.setItem(34, blackGlass);
        inv.setItem(35, blackGlass);
        inv.setItem(37, blackGlass);
        inv.setItem(38, blackGlass);
        inv.setItem(42, blackGlass);
        inv.setItem(43, blackGlass);

        for (int i = 0; i < inv.getSize(); i++) {
            if (inv.getItem(i) == null) inv.setItem(i, grayGlass);
        }

        invPlayers.put(p.getUniqueId(), p.getUniqueId());
        activePlayers.put(p.getUniqueId(), title);
        p.openInventory(inv);
    }

    @EventHandler
    public void onToolMasterInvInteract(InventoryClickEvent event) {
        if (event.getWhoClicked() instanceof Player) {
            Player p = (Player) event.getWhoClicked();
            UUID uuid = p.getUniqueId();
            if (invPlayers.containsKey(uuid)) {
                if (event.getClick().isKeyboardClick() || event.getClick() == ClickType.NUMBER_KEY) {
                    event.setCancelled(true);
                    p.updateInventory();
                    return;
                }

                if (event.getCurrentItem() == null) return;
                event.setCancelled(true);
                p.updateInventory();
                String invTitle = event.getView().getTitle().toString();

                ItemStack item = event.getCurrentItem();
                if (item.getType() == Material.GRINDSTONE) {
                    p.openGrindstone(null, true);
                } else if (item.getType() == Material.ANVIL) {
                    p.openAnvil(null, true);
                } else if (item.getType() == Material.STONECUTTER) {
                    p.openStonecutter(null, true);
                } else if (item.getType() == Material.CRAFTING_TABLE) {
                    p.openWorkbench(null, true);
                } else if (item.getType() == Material.ENDER_CHEST) {
                    p.openInventory(p.getEnderChest());
                } else if (item.getType() == Material.ENCHANTING_TABLE) {
                    p.openEnchanting(null, true);
                } else if (item.getType() == Material.SMITHING_TABLE) {
                    p.openSmithingTable(null, true);
                }
                if (!activePlayers.containsKey(uuid)) activePlayers.put(uuid, invTitle);
            }
            if (event.getClick().isRightClick() && activePlayers.containsKey(uuid)) {
                if (event.getInventory().getSize() < 45) {
                    if (event.getCurrentItem() != null && event.getCurrentItem().getType() != Material.AIR) return;
                    if (event.getCursor() != null && event.getCursor().getType() != Material.AIR) return;

                    if (!invPlayers.containsKey(uuid)) invPlayers.put(uuid, uuid);
                    openToolmasterInventory(p, activePlayers.get(uuid));
                }
            }
        }
    }

    @EventHandler
    public void onInventoryCloseEvent(InventoryCloseEvent event) {
        if (event.getInventory().getType() == InventoryType.WORKBENCH) return;
        if (event.getInventory().getType() == InventoryType.ANVIL) return;
        if (event.getInventory().getType() == InventoryType.GRINDSTONE) return;
        if (event.getInventory().getType() == InventoryType.STONECUTTER) return;
        if (event.getInventory().getType() == InventoryType.ENDER_CHEST) return;
        if (event.getInventory().getType() == InventoryType.ENCHANTING) return;
        if (event.getInventory().getType() == InventoryType.SMITHING) return;

        Player p = (Player) event.getPlayer();
        if (p == null) return;
        UUID uuid = p.getUniqueId();

        if (invPlayers.containsKey(uuid)) invPlayers.remove(uuid);
        if (activePlayers.containsKey(uuid)) activePlayers.remove(uuid);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        UUID uuid = event.getPlayer().getUniqueId();
        if (invPlayers.containsKey(uuid)) invPlayers.remove(uuid);
        if (activePlayers.containsKey(uuid)) activePlayers.remove(uuid);
    }

}
