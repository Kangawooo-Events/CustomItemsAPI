package arnett.customItemsAPI.items.modules.callbacks.annotations;

import org.bukkit.event.EventPriority;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Called when this item is registered.
 * Must have ZERO parameters, the only info needed is the library being registered which you should already be in.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)

public @interface OnRegistration {
    EventPriority priority() default EventPriority.NORMAL;
}
