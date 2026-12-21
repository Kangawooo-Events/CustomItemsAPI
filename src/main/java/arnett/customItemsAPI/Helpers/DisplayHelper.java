package arnett.customItemsAPI.Helpers;

import arnett.customItemsAPI.CustomItemsAPI;
import net.kyori.adventure.text.format.NamedTextColor;
import net.minecraft.ChatFormatting;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundSetPlayerTeamPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.TeamColor;
import org.bukkit.ChatColor;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class DisplayHelper {

    //region Entity Glow

    /*=================================================================================================
                    -  Entity Glow  -
    =================================================================================================*/

    /**
     * Sends glow packet to make Entity glow for ONE player, this was origionally implemted independently but
     * now just uses GlowHelper
     * @param player Player who recieves the glow packet
     * @param entity Entity to set glow
     * @param textColor Color for the entity to glow
     */
    public static void setGlowForPlayer(Entity entity, Player player, NamedTextColor textColor) throws ReflectiveOperationException {
        System.out.println("ADDING COLLOR " + textColor + " - " + ChatColor.valueOf(textColor.toString().toUpperCase(Locale.ROOT)));
        CustomItemsAPI.singleton.getGlowHelper().setGlowing(entity, player, ChatColor.valueOf(textColor.toString().toUpperCase(Locale.ROOT)));
    }

    public static void unsetGlowForPlayer(Entity entity, Player player) throws ReflectiveOperationException {
        System.out.println("REMOVING COLLOR ");
        CustomItemsAPI.singleton.getGlowHelper().unsetGlowing(entity, player);
    }

    //endregion

}
