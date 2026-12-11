package arnett.customItemsAPI.items.modules.callbacks.annotations;

import org.bukkit.event.EventPriority;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Called when this item is registered to provide a give command. Multiple fields can have this,
 * the one with the highest priority will be chosen.
 * Must have ZERO parameters, and RETURN a CATTAMAND for the give item command which will be appended to /cig
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)

public @interface ItemGiveCommand {

    EventPriority priority() default EventPriority.LOW;

}
