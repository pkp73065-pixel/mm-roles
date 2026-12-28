package mmroles;

import net.minecraft.network.chat.Component;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public final class RoleManager {
    public record Mark(String name, Role role, boolean fromServer) {}

    private static final Map<String, Mark> MARKS = new LinkedHashMap<>();

    public static void set(String name, Role role, boolean fromServer) {
        MARKS.put(name.toLowerCase(java.util.Locale.ROOT), new Mark(name, role, fromServer));
    }

    public static Mark get(String name) {
        return MARKS.get(name.toLowerCase(java.util.Locale.ROOT));
    }

    public static void remove(String name) {
        MARKS.remove(name.toLowerCase(java.util.Locale.ROOT));
    }

    public static void clear() { MARKS.clear(); }

    public static Iterable<Mark> all() { return MARKS.values(); }

    public static void readServerMessage(String text) {
        MMRolesClient.config.patterns.forEach((role, regex) -> {
            try {
                Matcher m = Pattern.compile(regex).matcher(text);
                if (m.find() && m.groupCount() >= 1) set(m.group(1), role, true);
            } catch (PatternSyntaxException ignored) {
                // wrong regex in config: skip it
            }
        });
    }

    /** Returns the name with a colored role tag, or the original if unmarked or hidden. */
    public static Component decorate(Component original, String name) {
        Mark mark = get(name);
        if (mark == null || !MMRolesClient.config.showRoles) return original;
        return Component.empty()
                .append(original)
                .append(Component.literal(" ● " + mark.role().label)
                        .withColor(MMRolesClient.config.colors.get(mark.role())));
    }
}
