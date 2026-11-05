package furniture;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

public class JsonFile {
    private static Gson createGson() {
        return new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(Date.class, (JsonSerializer<Date>) (src, type, ctx) ->
                        new JsonPrimitive(Validator.formatDate(src)))
                .registerTypeAdapter(Date.class, (JsonDeserializer<Date>) (json, type, ctx) -> {
                    try {
                        return Validator.parseDate(json.getAsString());
                    } catch (Exception e) {
                        throw new JsonParseException(e.getMessage(), e);
                    }
                })
                .create();
    }

    public static List<FurnitureSet> read(String path) throws IOException {
        Gson gson = createGson();
        String json = new String(Files.readAllBytes(Paths.get(path)), StandardCharsets.UTF_8);
        List<FurnitureSet> result = new ArrayList<>();
        if (json.trim().isEmpty()) {
            return result;
        }
        JsonElement root = JsonParser.parseString(json);
        if (!root.isJsonArray()) {
            return result;
        }
        JsonArray array = root.getAsJsonArray();
        for (int i = 0; i < array.size(); i++) {
            try {
                FurnitureSet item = gson.fromJson(array.get(i), FurnitureSet.class);
                result.add(Validator.check(item));
            } catch (Exception e) {
                ErrorLog.write("JSON: элемент №" + (i + 1) + " пропущен (" + e.getMessage() + ")");
            }
        }
        return result;
    }

    public static void write(String path, Collection<FurnitureSet> items) throws IOException {
        Files.write(Paths.get(path), createGson().toJson(items).getBytes(StandardCharsets.UTF_8));
    }
}