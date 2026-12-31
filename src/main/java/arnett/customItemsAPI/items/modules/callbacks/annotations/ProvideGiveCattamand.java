package arnett.customItemsAPI.items.modules.callbacks.annotations;

import org.bukkit.event.EventPriority;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Called with registration to provide a custom give Cattamand to replace the default one.
 * Sometimes there will be multiple callbacks of this, in which the one with the highest priority will be used.
 * Default priority is LOW
 *
 * <blockquote>
 * <b>Parameters:</b><br><ol>
 *     <li><b>N/A</b> <i>Not needed to create a give command</i></li>
 * </ol></blockquote><br>
 *
 * <blockquote>
 * <b>Return:</b><br><ul>
 *     <li><b>Cattamand</b> <i>Custom give cattamand</i></li>
 * </ul></blockquote><br>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)

public @interface ProvideGiveCattamand {

    EventPriority priority() default EventPriority.LOW;

}
