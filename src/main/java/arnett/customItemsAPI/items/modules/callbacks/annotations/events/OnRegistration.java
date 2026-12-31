package arnett.customItemsAPI.items.modules.callbacks.annotations.events;

import org.bukkit.event.EventPriority;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Called when this item is Registered
 *
 * <blockquote>
 * <b>Parameters:</b><br><ol>
 *     <li><b>NONE</b> <i>No info required, you are already in the class being registered</i></li>
 * </ol></blockquote><br>
 *
 * <blockquote>
 * <b>Return:</b><br><ul>
 *     <li><b>N/A</b> <i>doesn't matter</i></li>
 * </ul></blockquote><br>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)

public @interface OnRegistration {
    EventPriority priority() default EventPriority.NORMAL;
}
