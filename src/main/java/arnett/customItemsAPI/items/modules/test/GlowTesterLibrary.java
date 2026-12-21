package arnett.customItemsAPI.items.modules.test;

import arnett.customItemsAPI.CustomItemsAPI;
import arnett.customItemsAPI.Helpers.DisplayHelper;
import arnett.customItemsAPI.items.ItemLibrary;
import cd.arnett.caddamands.cattamands.arguments.ArgumentHelper;
import cd.arnett.caddamands.cattamands.arguments.Cattarameter;
import cd.arnett.caddamands.cattamands.cattamand.Cattamand;
import cd.arnett.caddamands.cattamands.cattamand.LiteralCattamand;
import com.mojang.brigadier.Command;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;

public class GlowTesterLibrary extends ItemLibrary {

    static NamespacedKey colorKey = new  NamespacedKey(CustomItemsAPI.singleton, "glow_color") ;

    @Override
    public String name() {
        return "glow_stick";
    }

    @Override
    public String displayName() {
        return "Glow Stick";
    }

    @Override
    public NamespacedKey identifier() {
        return new NamespacedKey(CustomItemsAPI.singleton, "glow_stick");
    }

    @Override
    public NamespacedKey itemModelKey() {
        return new NamespacedKey("minecraft", "warped_fungus_on_a_stick");
    }

    @Override
    public Material baseMaterial() {
        return Material.WARPED_FUNGUS_ON_A_STICK;
    }

    @Override
    public void onPlayerInteractWithItemAtEntity(PlayerInteractAtEntityEvent e, ItemStack item) {
        System.out.println("INTERACTION");

        var pdc = item.getPersistentDataContainer();
        if(pdc.has(colorKey, PersistentDataType.STRING)){
            String color = pdc.get(colorKey, PersistentDataType.STRING);

            if(color != null){
                var namedColor = NamedTextColor.NAMES.value(color);
                if(namedColor != null){
                    try {
                        if(!e.getRightClicked().getPersistentDataContainer().getOrDefault(colorKey, PersistentDataType.BOOLEAN, false))
                        {
                            System.out.println("ADDING COLLOR");
                            DisplayHelper.setGlowForPlayer(e.getRightClicked(), e.getPlayer(), namedColor);
                            e.getRightClicked().getPersistentDataContainer().set(colorKey, PersistentDataType.BOOLEAN, true);
                        }
                        else
                        {
                            System.out.println("REMOVING COLLOR");
                            DisplayHelper.unsetGlowForPlayer(e.getRightClicked(), e.getPlayer());
                            e.getRightClicked().getPersistentDataContainer().remove(colorKey);
                        }
                    }
                    catch (Exception ignored) {
                        ignored.printStackTrace();
                    }
                }
            }

        }

        System.out.println(item.getPersistentDataContainer().getOrDefault(colorKey, PersistentDataType.STRING, "NONE"));

    }

    @Override
    public void onPlayerInteractWithItemAtEntity(PlayerInteractAtEntityEvent e) {
        System.out.println("INTERACTION2");
    }

    @Override
    public Cattamand giveItemCommand() {
        return new LiteralCattamand(
                name(),
                "op",
                List.of(
                        new Cattarameter(
                                "color",
                                ArgumentTypes.namedColor(),
                                null,
                                (ctx) -> {
                                    NamedTextColor color = ctx.getArgument("color", NamedTextColor.class);

                                    //get the player(s) to give to
                                    ArgumentHelper.getPlayersFromArgs("receiver", ctx).forEach(player -> {
                                        ItemStack stack = getItem();

                                        stack.editPersistentDataContainer(pdc -> {
                                            pdc.set(colorKey, PersistentDataType.STRING, color.name());
                                        });

                                        player.give(stack);
                                    });

                                    //successful execution
                                    return Command.SINGLE_SUCCESS;
                                }
                        )
                ),
                context -> {

                    //get the player(s) to give to
                    ArgumentHelper.getPlayersFromArgs("receiver", context).forEach(player -> {
                        player.give(getItem());
                    });

                    //successful execution
                    return Command.SINGLE_SUCCESS;
                }
        ).setAliases(List.of(identifier().toString()));
    }
}
