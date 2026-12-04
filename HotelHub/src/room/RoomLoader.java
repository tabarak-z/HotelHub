package room;

import error.RoomConfigurationException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public final class RoomLoader {
    private final Map<String, RoomFactory> factories;

    public RoomLoader(Map<String, RoomFactory> factories) {
        Map<String, RoomFactory> normalized = new HashMap<>();
        factories.forEach((key, value) -> normalized.put(key.trim().toUpperCase(Locale.ROOT), value));
        this.factories = Map.copyOf(normalized);
    }

    public void load(Path file, RoomRepository repository) {
        try {
            int lineNumber = 0;
            for (String raw : Files.readAllLines(file)) {
                lineNumber++;
                String line = raw.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] parts = line.split(";");
                if (parts.length < 2 || parts.length > 3)
                    throw new RoomConfigurationException("line " + lineNumber + " has invalid format: " + line);
                String type = parts[0].trim().toUpperCase(Locale.ROOT);
                RoomFactory factory = factories.get(type);
                if (factory == null)
                    throw new RoomConfigurationException("no registered factory for room type " + type);
                int number;
                try { number = Integer.parseInt(parts[1].trim()); }
                catch (NumberFormatException ex) { throw new RoomConfigurationException("invalid room number on line " + lineNumber, ex); }
                RoomStatus status;
                try { status = parts.length == 3 ? RoomStatus.valueOf(parts[2].trim().toUpperCase(Locale.ROOT)) : RoomStatus.AVAILABLE; }
                catch (IllegalArgumentException ex) { throw new RoomConfigurationException("invalid room status on line " + lineNumber, ex); }
                repository.save(factory.create(number, status));
            }
        } catch (IOException ex) {
            throw new RoomConfigurationException("cannot read " + file.toAbsolutePath(), ex);
        }
    }
}
