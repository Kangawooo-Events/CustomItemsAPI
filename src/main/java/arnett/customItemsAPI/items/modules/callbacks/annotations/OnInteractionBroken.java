package arnett.customItemsAPI.items.modules.callbacks.annotations;

import org.bukkit.event.EventPriority;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Called when this item is placed when the interaction is broken.
 * Must have ONE parameter, an Interaction for the broken interaction
 * respectively.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)

public @interface OnInteractionBroken {

    EventPriority priority() default EventPriority.NORMAL;

}
