package arnett.customItemsAPI.items.modules.callbacks.annotations;

import org.bukkit.event.EventPriority;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Called when this placement is broken, takes one Interaction parameter for the interaction broken and returns a List<ItemStack>
 *     containing each extra item to be dropped
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)

public @interface OnInteractionDropItems {

    EventPriority priority() default EventPriority.NORMAL;

}
