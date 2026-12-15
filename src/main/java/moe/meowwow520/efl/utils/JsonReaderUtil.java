// ------------------------------------------------------------
// moe.meowwow520.efl.utils.FileReaderUtil
// Created by MeowWow520 on 2026-12-14 at 23:09
//
// Class FileReaderUtil:
// Description: Use GSON to read .json file
// ------------------------------------------------------------

package moe.meowwow520.efl.utils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;

public final class JsonReaderUtil {

    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    private JsonReaderUtil() {}

    public static <T> T load(Path path, Class<T> type)
            throws IOException {

        try (Reader reader = Files.newBufferedReader(path)) {
            return GSON.fromJson(reader, type);
        }
    }

    public static JsonObject load(Path path)
            throws IOException {

        return load(path, JsonObject.class);
    }
}

