package owl.schneeeule.toolMaster;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class OpenCommand implements CommandExecutor {
    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (commandSender instanceof Player player) {
            ToolMaster.openToolmasterInventory(player, ToolMaster.inventoryName);
            return true;
        } else if (args.length > 0) {
            Player target = Bukkit.getPlayer(args[0]);
            String inventoryName = ToolMaster.inventoryName;

            if (target == null) {
                ToolMaster.getInstance().getLogger().info("No player found with the name " + args[0]);
                return false;
            }

            if (ToolMaster.hasActivePlayer(target.getUniqueId())) {
                ToolMaster.getInstance().getLogger().info("A ToolMaster is already open for player " + target.getName());
                return true;
            }

            if (args.length > 1) {
                StringBuilder builder = new StringBuilder();
                for (int i = 1; i < args.length; i++) {
                    builder.append(args[i]).append(" ");
                }
                inventoryName = builder.toString();
            }

            ToolMaster.openToolmasterInventory(target, inventoryName);
        } else {
            ToolMaster.getInstance().getLogger().info("Usage: /toolmaster <player> (inventory name)");
        }

        return false;
    }
}
