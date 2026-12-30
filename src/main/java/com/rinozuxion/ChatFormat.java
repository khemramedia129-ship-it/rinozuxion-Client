package com.rinozuxion;

import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/** Changes how chat looks on your screen only; nothing extra is sent. */
public final class ChatFormat {
    public static Text apply(Text message) {
        if (!Modules.on("Chat Formatting")) return message;
        MutableText out = Text.empty();
        if (Settings.is("Chat Formatting", "time"))
            out.append(Text.literal("§7[" + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")) + "] "));
        if (Settings.is("Chat Formatting", "friends")) {
            String plain = message.getString();
            for (String name : Friends.ALL.keySet()) {
                if (!plain.matches("(?s).*(?<![A-Za-z0-9_])" + name + "(?![A-Za-z0-9_]).*")) continue;
                out.append(Text.literal("§b★ " + Friends.display(name) + " §8| "));
                break;
            }
        }
        return out.append(message);
    }
}
