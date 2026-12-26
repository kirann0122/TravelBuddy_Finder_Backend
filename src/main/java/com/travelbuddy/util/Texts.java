package com.travelbuddy.util;

import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

public final class Texts {

    private Texts() {
    }

    /** "Kiran G V" -> "KG", "Ananya Rao" -> "AR". */
    public static String initials(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            return "?";
        }
        String[] parts = fullName.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        sb.append(Character.toUpperCase(parts[0].charAt(0)));
        if (parts.length > 1) {
            sb.append(Character.toUpperCase(parts[1].charAt(0)));
        }
        return sb.toString();
    }

    /** Trims, drops blanks and duplicates (case-insensitive) while keeping the original order. */
    public static Set<String> cleanTags(Collection<String> tags) {
        Set<String> result = new LinkedHashSet<>();
        if (tags == null) {
            return result;
        }
        Set<String> seen = new LinkedHashSet<>();
        for (String tag : tags) {
            if (tag == null) {
                continue;
            }
            String t = tag.trim();
            if (!t.isEmpty() && seen.add(t.toLowerCase())) {
                result.add(t.length() > 60 ? t.substring(0, 60) : t);
            }
        }
        return result;
    }

    public static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    public static Set<String> split(String csv) {
        return csv == null ? new LinkedHashSet<>() : cleanTags(Arrays.asList(csv.split(",")));
    }
}
