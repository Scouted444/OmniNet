package com.omninet.apps;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Checks a GitWeb page the way GitWeb reads it (the same rules as OmniNet's tools/omninet.py). */
public final class PageChecker {
    private static final Map<String, Set<String>> REQUIRED = Map.ofEntries(
            Map.entry("header", Set.of("text")), Map.entry("footer", Set.of("title", "sub-title", "home-page")),
            Map.entry("paragraph", Set.of("text")), Map.entry("divider", Set.of("size")), Map.entry("banner", Set.of("image")),
            Map.entry("bannerII", Set.of("banner")), Map.entry("navigation", Set.of()), Map.entry("crafting", Set.of()),
            Map.entry("furnace", Set.of()), Map.entry("brewing", Set.of()), Map.entry("anvil", Set.of()),
            Map.entry("loom", Set.of("slot-banner")), Map.entry("download", Set.of("file-app", "file-data")),
            Map.entry("redirect", Set.of("url")), Map.entry("applink", Set.of("app")), Map.entry("credits", Set.of("app")),
            Map.entry("script", Set.of("script", "runtime")));

    public static final Set<String> ICONS = Set.of(("ARROW_RIGHT ARROW_DOWN ARROW_UP ARROW_LEFT CHECK CROSS PLUS IMPORT EXPORT "
            + "NEW_FILE NEW_FOLDER LOAD COPY CUT CLIPBOARD SAVE TRASH RENAME EDIT SEARCH RELOAD CHEESE CHEVRON_RIGHT "
            + "CHEVRON_DOWN CHEVRON_UP CHEVRON_LEFT MAIL BELL LOCK UNLOCK KEY WIFI_HIGH WIFI_MED WIFI_LOW WIFI_NONE PLAY STOP "
            + "PAUSE PREVIOUS NEXT INFO WARNING ERROR VOLUME_ON VOLUME_OFF STAR_OFF STAR_HALF STAR_ON CHAT EJECT CLOCK "
            + "SHOPPING_CART SHOPPING_CART_ADD SHOPPING_CART_REMOVE USER USER_ADD USER_REMOVE COMMUNITY SHARE CONTACTS "
            + "COMPUTER PRINTER GAME_CONTROLLER CAMERA HEADPHONES TELEVISION SMART_PHONE USB INTERNAL_DRIVE EXTERNAL_DRIVE "
            + "NETWORK_DRIVE DATABASE CD BATTERY_FULL BATTERY_HALF BATTERY_LOW BATTERY_EMPTY POWER_ON POWER_OFF EARTH PICTURE "
            + "SHOP HOME THUMBS_UP_OFF THUMBS_UP_ON THUMBS_DOWN_OFF THUMBS_DOWN_ON BOOKMARK_OFF BOOKMARK_ON UNDO REDO WRENCH "
            + "HAMMER FORBIDDEN MUSIC EYE_DROPPER DOTS_VERTICAL DOTS_HORIZONTAL EXPAND SHRINK SORT FONT ALIGN_LEFT ALIGN_CENTER "
            + "ALIGN_RIGHT ALIGN_JUSTIFY COIN CASH VERIFIED BOOK_CLOSED BOOK_OPEN VIDEO_ROLL VIDEO_CAMERA LIGHT_BULB_OFF "
            + "LIGHT_BULB_ON LOCATION SEND LOGIN LOGOUT HELP HEART_OFF HEART_ON MAP BRIGHTNESS GIFT_RED GIFT_CYAN GIFT_GREEN "
            + "GIFT_BLUE CREDIT_CARD PIN VISIBILITY_OFF VISIBILITY_ON HOURGLASS OFFLINE LIVE ONLINE CONNECTING MICROPHONE "
            + "MICROPHONE_MUTE HEADPHONES_MUTE ZOOM_IN ZOOM_OUT FILE FOLDER SAVE_AS FLASHED_WARNING WARNING_GRAY").split(" "));

    private PageChecker() {
    }

    /** Problems in a page, as "line N: message" (empty if it's fine). */
    public static List<String> check(String page) {
        List<String> out = new ArrayList<>();
        String module = null;
        int moduleLine = 0;
        Set<String> keys = new java.util.HashSet<>();
        String[] lines = page.replace("\r", "").split("\n", -1);
        for (int i = 0; i <= lines.length; i++) {
            String line = i < lines.length ? lines[i] : "#";
            if (line.isEmpty()) {
                continue;
            }
            if (line.startsWith("#")) {
                if (module != null && REQUIRED.containsKey(module)) {
                    for (String req : REQUIRED.get(module)) {
                        if (!keys.contains(req)) {
                            out.add("line " + moduleLine + ": #" + module + " needs " + req + "=");
                        }
                    }
                }
                if (i == lines.length) {
                    break;
                }
                module = line.substring(1).trim();
                moduleLine = i + 1;
                keys.clear();
                if (!REQUIRED.containsKey(module)) {
                    out.add("line " + (i + 1) + ": unknown module #" + module);
                }
            } else if (module == null) {
                out.add("line " + (i + 1) + ": text before the first #module");
                return out;
            } else if (!line.contains("=")) {
                out.add("line " + (i + 1) + ": needs key=value (GitWeb won't load the page)");
                return out;
            } else {
                String key = line.substring(0, line.indexOf('='));
                String value = line.substring(line.indexOf('=') + 1);
                keys.add(key);
                if (key.startsWith("item-icon-") && !ICONS.contains(value)) {
                    out.add("line " + (i + 1) + ": " + value + " isn't a GitWeb icon");
                }
                if (key.matches("item-(link|label|icon)-\\d+")) {
                    int n = Integer.parseInt(key.substring(key.lastIndexOf('-') + 1));
                    if (n < 1 || n > 9) {
                        out.add("line " + (i + 1) + ": navigation items go from 1 to 9");
                    }
                }
            }
        }
        return out;
    }
}
