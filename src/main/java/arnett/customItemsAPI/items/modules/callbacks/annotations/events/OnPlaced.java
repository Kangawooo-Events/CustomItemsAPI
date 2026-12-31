package arnett.customItemsAPI.items.modules.callbacks.annotations.events;

import org.bukkit.event.EventPriority;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Called when this item is placed, Called after placement is created and before item stack is updated
 *
 * <blockquote>
 * <b>Parameters:</b><br><ol>
 *     <li><b>T</b> <i>placement instance created</i></li>
 *     <li><b>ItemStack</b> <i>Item placed</i></li>
 *     <li><b>Player</b> <i>Player responsible for placement</i></li>
 * </ol></blockquote><br>
 *
 * <blockquote>
 * <b>Return:</b><br><ul>
 *     <li><b>N/A</b> <i>doesn't matter</i></li>
 * </ul></blockquote><br>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)

public @interface OnPlaced{

    EventPriority priority() default EventPriority.NORMAL;

}
