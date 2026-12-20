package dev.dungeonstudio.dungeontpa.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

import java.util.Map;

/** MiniMessage helpers for chat and dialog components. */
public final class Text {

    private static final MiniMessage MINI = MiniMessage.miniMessage();

    private Text() {
    }

    public static Component mm(String input) {
        return MINI.deserialize(input).decoration(TextDecoration.ITALIC, false);
    }

    public static Component mm(String input, TagResolver resolver) {
        return MINI.deserialize(input, resolver).decoration(TextDecoration.ITALIC, false);
    }

    public static TagResolver placeholders(Map<String, String> values) {
        TagResolver.Builder builder = TagResolver.builder();
        values.forEach((key, value) -> builder.resolver(Placeholder.unparsed(key, value == null ? "" : value)));
        return builder.build();
    }

    /** Dialog button label for a player card. */
    public static Component playerLabel(String name) {
        return Component.text("[", NamedTextColor.DARK_GRAY)
                .append(Component.text(name, NamedTextColor.WHITE))
                .append(Component.text("]", NamedTextColor.DARK_GRAY))
                .decoration(TextDecoration.ITALIC, false);
    }

    public static Component plain(String value) {
        return Component.text(value, NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false);
    }
}
