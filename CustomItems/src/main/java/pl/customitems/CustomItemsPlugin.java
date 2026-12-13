package pl.customitems;

import java.util.*;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.scheduler.BukkitTask;

public final class CustomItemsPlugin extends JavaPlugin implements Listener, CommandExecutor {
    private static final String GUI_TITLE = "§8Custom Crafting";
    private NamespacedKey swordKey, bowKey;
    private final Map<UUID, Long> blindnessCooldown = new HashMap<>();
    private BukkitTask regenTask;

    @Override public void onEnable() {
        swordKey = new NamespacedKey(this, "pała_denisa");
        bowKey = new NamespacedKey(this, "ukrainski_karabin");
        Objects.requireNonNull(getCommand("crafting"), "crafting command missing in plugin.yml").setExecutor(this);
        Bukkit.getPluginManager().registerEvents(this, this);
        regenTask = Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (Player p : Bukkit.getOnlinePlayers()) {
                ItemStack hand = p.getInventory().getItemInMainHand();
                if (isCustomSword(hand)) p.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 40, 0, true, false, true));
            }
        }, 1L, 20L);
        getLogger().info("CustomItems enabled.");
    }

    @Override public void onDisable() { if (regenTask != null) regenTask.cancel(); }

    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) { sender.sendMessage("Ta komenda jest tylko dla gracza."); return true; }
        openMenu(player); return true;
    }

    private void openMenu(Player p) {
        Inventory inv = Bukkit.createInventory(null, 27, GUI_TITLE);
        inv.setItem(11, menuIcon(Material.NETHERITE_SWORD, "§6Pała denisa", List.of(
            "§7Ostrość VI", "§7Regeneracja I podczas trzymania", "§7Oślepienie celu: 5 sekund", "§7Cooldown: 30 sekund", "", "§eKliknij, aby stworzyć", "§8Koszt: 1 blok netherytu + 8 bloków złota")));
        inv.setItem(15, menuIcon(Material.BOW, "§eUkraiński karabin", List.of(
            "§7Moc VI · Płomień · Nieskończoność", "", "§eKliknij, aby stworzyć", "§8Koszt: łuk z Mocą V + 4 bloki diamentu + 4 pałki Blaze")));
        p.openInventory(inv);
    }

    private ItemStack menuIcon(Material type, String name, List<String> lore) {
        ItemStack item = new ItemStack(type); ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name); meta.setLore(lore); item.setItemMeta(meta); return item;
    }

    @EventHandler public void onMenuClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player p)) return;
        if (!GUI_TITLE.equals(e.getView().getTitle())) return;
        e.setCancelled(true);
        if (e.getClickedInventory() == null || e.getClickedInventory() != e.getView().getTopInventory()) return;
        if (e.getRawSlot() == 11) craftSword(p);
        else if (e.getRawSlot() == 15) craftBow(p);
    }

    private void craftSword(Player p) {
        PlayerInventory inv = p.getInventory();
        if (count(inv, Material.NETHERITE_BLOCK) < 1 || count(inv, Material.GOLD_BLOCK) < 8) { p.sendMessage("§cBrakuje składników na Pałę denisa."); return; }
        remove(inv, Material.NETHERITE_BLOCK, 1); remove(inv, Material.GOLD_BLOCK, 8);
        give(p, makeSword()); announce(p, "Pała denisa"); p.sendMessage("§aStworzono Pałę denisa!");
    }

    private void craftBow(Player p) {
        PlayerInventory inv = p.getInventory();
        int bowSlot = findPowerFiveBow(inv);
        if (bowSlot < 0 || count(inv, Material.DIAMOND_BLOCK) < 4 || count(inv, Material.BLAZE_ROD) < 4) {
            p.sendMessage("§cPotrzebujesz łuku z Mocą V, 4 bloków diamentu i 4 pałek Blaze."); return;
        }
        ItemStack source = inv.getItem(bowSlot);
        if (source.getAmount() > 1) { source.setAmount(source.getAmount()-1); inv.setItem(bowSlot, source); }
        else inv.setItem(bowSlot, null);
        remove(inv, Material.DIAMOND_BLOCK, 4); remove(inv, Material.BLAZE_ROD, 4);
        give(p, makeBow()); announce(p, "Ukraiński karabin"); p.sendMessage("§aStworzono Ukraiński karabin!");
    }

    private ItemStack makeSword() {
        ItemStack item = new ItemStack(Material.NETHERITE_SWORD); ItemMeta meta = item.getItemMeta();
        meta.setDisplayName("§6§lPała denisa");
        meta.setLore(List.of("§7Legendarny miecz", "§7Ostrość VI", "§7Regeneracja I podczas trzymania", "§7Trafienie: oślepienie na 5 sekund", "§7Umiejętność: cooldown 30 sekund"));
        meta.getPersistentDataContainer().set(swordKey, PersistentDataType.BYTE, (byte)1);
        item.setItemMeta(meta); item.addUnsafeEnchantment(Enchantment.SHARPNESS, 6); return item;
    }

    private ItemStack makeBow() {
        ItemStack item = new ItemStack(Material.BOW); ItemMeta meta = item.getItemMeta();
        meta.setDisplayName("§e§lUkraiński karabin");
        meta.setLore(List.of("§7Łuk z barwami Ukrainy", "§7Moc VI · Płomień · Nieskończoność"));
        meta.getPersistentDataContainer().set(bowKey, PersistentDataType.BYTE, (byte)1);
        item.setItemMeta(meta); item.addUnsafeEnchantment(Enchantment.POWER, 6);
        item.addUnsafeEnchantment(Enchantment.FLAME, 1); item.addUnsafeEnchantment(Enchantment.INFINITY, 1); return item;
    }

    @EventHandler public void onHit(EntityDamageByEntityEvent e) {
        Entity damager = e.getDamager(); Entity victim = e.getEntity();
        if (!(damager instanceof Player p) || !(victim instanceof LivingEntity target) || !isCustomSword(p.getInventory().getItemInMainHand())) return;
        long now = System.currentTimeMillis(); long until = blindnessCooldown.getOrDefault(p.getUniqueId(), 0L);
        if (now < until) return;
        target.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 100, 0, true, true, true));
        blindnessCooldown.put(p.getUniqueId(), now + 30_000L);
        p.sendMessage("§8Pała denisa: §7umiejętność odnowi się za 30 sekund.");
    }

    private boolean isCustomSword(ItemStack item) { return item != null && item.hasItemMeta() && item.getItemMeta().getPersistentDataContainer().has(swordKey, PersistentDataType.BYTE); }
    private int count(PlayerInventory inv, Material material) { int n=0; for(ItemStack it:inv.getStorageContents()) if(it!=null&&it.getType()==material)n+=it.getAmount(); return n; }
    private void remove(PlayerInventory inv, Material material, int amount) {
        int left=amount; ItemStack[] contents=inv.getStorageContents();
        for(int i=0;i<contents.length&&left>0;i++){ItemStack it=contents[i];if(it==null||it.getType()!=material)continue;int take=Math.min(left,it.getAmount());it.setAmount(it.getAmount()-take);if(it.getAmount()==0)contents[i]=null;left-=take;}
        inv.setStorageContents(contents);
    }
    private int findPowerFiveBow(PlayerInventory inv) {
        ItemStack[] contents=inv.getStorageContents();
        for(int i=0;i<contents.length;i++){ItemStack it=contents[i];if(it!=null&&it.getType()==Material.BOW&&it.getEnchantmentLevel(Enchantment.POWER)>=5)return i;} return -1;
    }
    private void give(Player p, ItemStack item) { Map<Integer,ItemStack> rest=p.getInventory().addItem(item); for(ItemStack it:rest.values()) p.getWorld().dropItemNaturally(p.getLocation(),it); }
    private void announce(Player p, String item) { for(Player online:Bukkit.getOnlinePlayers()) online.sendTitle("§6§lNOWY PRZEDMIOT!", "§e"+p.getName()+" §7stworzył §f"+item, 5, 90, 5); }
}
