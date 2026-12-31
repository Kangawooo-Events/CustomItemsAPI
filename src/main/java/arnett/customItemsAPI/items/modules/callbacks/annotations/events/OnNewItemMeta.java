package arnett.customItemsAPI.items.modules.callbacks.annotations.events;

import org.bukkit.event.EventPriority;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Calls method to make changes to ItemMeta<br>
 * MUST have ONE ItemMeta parameter.
 */

/**
 * Called to make changes to a new item's ItemMeta
 *
 * <blockquote>
 * <b>Parameters:</b><br><ol>
 *     <li><b>ItemMeta</b> <i>New Item's current item meta (maybe passed from other onNewItemMeta callbacks)</i></li>
 * </ol></blockquote><br>
 *
 * <blockquote>
 * <b>Return:</b><br><ul>
 *     <li><b>ItemMeta</b> <i>Item meta to be set on item (or passed to other OnNewItemMeta)</i></li>
 * </ul></blockquote><br>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)

public @interface OnNewItemMeta {

    EventPriority priority() default EventPriority.NORMAL;

}
