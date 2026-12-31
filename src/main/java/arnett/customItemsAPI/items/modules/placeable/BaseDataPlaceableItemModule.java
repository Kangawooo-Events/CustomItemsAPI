package arnett.customItemsAPI.items.modules.placeable;

import arnett.customItemsAPI.items.ItemLibrary;
import arnett.customItemsAPI.items.modules.callbacks.annotations.events.OnLoad;
import arnett.customItemsAPI.items.modules.callbacks.annotations.events.OnRegistration;
import arnett.customItemsAPI.items.modules.callbacks.annotations.events.OnUnload;
import org.apache.commons.lang3.tuple.Pair;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;
import java.util.function.Function;

/**
 * Abstract interface intended to be defined by inheriting interfaces not extended by a class
 */
public interface BaseDataPlaceableItemModule<T> extends BasePlaceableItemModule<T> {

    HashMap<NamespacedKey, Function<UUID, Pair<Object, BaseDataPlaceableItemModule<Object>>>> placeableUUIDLibraryGetters = new HashMap<>();

    //region Placement data

    /*=================================================================================================
                        -  Placement data  -
    =================================================================================================*/


    /**
     * Gets the data container of the placed block, may return null if placed data tracking if fasle
     */
    PersistentDataContainer getPlacedItemData(T placemnet);

    /**
     * Gets ID of placement, needed so much It's just required
     * @return Unique ID belongling to placement
     */
    UUID getPlacementID(T placement);

    /**
     * Called to modify the placed item data
     * @param pdc placed Item data
     * @param placedItem item used to place
     */
    default void modifyNewPlacementItemData(PersistentDataContainer pdc, ItemStack placedItem, Player placer){}


    //endregion


    //region Tracking

    /*=================================================================================================
                    -  Tracking  -
    =================================================================================================*/

    /**
     * Gets a placement instance of this library (return null if not present) by a pUUID
     * @return Placement instance, Null if not item placeable belonging to this library
     */
    public T getLoadedPlacementByID(UUID id);

    /**
     * Called when a placement is Loaded
     */
    @OnLoad
    default void onLoad(T placement){}

    /**
     * Called when a placement is Unloaded
     */
    @OnUnload
    default void onUnload(T pacement){}

    //endregion

    //region Getting

    /*=================================================================================================
                    -  Getting  -
    =================================================================================================*/

    default Function<UUID, Object> getLoadedPlaceableByIDFunction()
    {
        return this::getSimilarPlacementIDLibrary;
    }

    /**
     * Gets the library of a given placement's UUID (return null not belonging to one)
     * @return Item Library, Null if not applicable
     */
    ItemLibrary getSimilarPlacementIDLibrary(UUID placementID);


    static Pair<Object, BaseDataPlaceableItemModule<Object>> getLoadedPlaceableFromUUID(UUID placementID)
    {
        for (var getter : placeableUUIDLibraryGetters.entrySet()) {
            var result = getter.getValue().apply(placementID);
            if (result != null)
            {
                return result;
            }
        }

        return null;
    }

    @OnRegistration
    default void registerLibraryUUIDGetters()
    {
        placeableUUIDLibraryGetters.computeIfAbsent(placementType(), (a) -> (id) ->
        {
            var placement = getLoadedPlacementByID(id);
            if(placement != null)
                return Pair.of(placement, (BaseDataPlaceableItemModule<Object>) getSimilarPlacementLibrary(placement));
            return null;
        });
    }

    //endregion

}
