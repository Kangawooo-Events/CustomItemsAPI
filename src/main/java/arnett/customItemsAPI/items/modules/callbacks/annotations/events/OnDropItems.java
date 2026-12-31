package arnett.customItemsAPI.items.modules.callbacks.annotations.events;

import org.bukkit.event.EventPriority;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Called to calculate what items a placement should drop
 *
 * <blockquote>
 * <b>Parameters:</b><br><ol>
 * <li><b>T</b> <i>placement instance dropping the items (usually when broken)</i></li>
 * </ol></blockquote><br>
 *
 * <blockquote>
 * <b>Return:</b><br><ul>
 * <li><b>List of ItemStack</b> <i>Items to drop</i></li>
 * </ul></blockquote><br>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)

public @interface OnDropItems {

    EventPriority priority() default EventPriority.NORMAL;

}
