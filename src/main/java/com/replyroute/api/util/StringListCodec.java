package com.replyroute.api.util;

import java.util.Arrays;
import java.util.List;

public final class StringListCodec {
    private StringListCodec() {
    }

    public static String encode(List<String> values) {
        if (values == null) {
            return "";
        }
        return String.join("\n", values.stream().map(String::trim).filter(value -> !value.isBlank()).toList());
    }

    public static List<String> decode(String value) {
        if (value == null || value.isBlank()) {
            return List.of();
        }
        return Arrays.stream(value.split("\\R|,"))
                .map(String::trim)
                .filter(item -> !item.isBlank())
                .toList();
    }
}
