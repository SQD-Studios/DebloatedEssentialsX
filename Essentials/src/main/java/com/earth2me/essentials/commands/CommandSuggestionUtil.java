package com.earth2me.essentials.commands;

import com.google.common.collect.ImmutableList;

import java.util.List;

final class CommandSuggestionUtil {
    static final List<String> COMMON_DURATIONS = ImmutableList.of("1", "60", "600", "3600", "86400");
    static final List<String> COMMON_DATE_DIFFS = ImmutableList.of("1m", "15m", "1h", "3h", "12h", "1d", "1w", "1mo", "1y");

    private CommandSuggestionUtil() {
    }
}
