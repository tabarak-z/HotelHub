package room;

import java.nio.file.*;
import java.io.*;
import java.util.*;
import error.RoomConfigurationException;

public final class RoomLoader {

    private final Map<String, RoomFactory> factories;

    public RoomLoader(Map<String, RoomFactory> factories) {
        this.factories = Map.copyOf(factories);
    }

    public List<Room> load(Path p) {
        List<Room> out = new ArrayList<>();
        Set<Integer> numbers = new HashSet<>();

        try {
            for (String line : Files.readAllLines(p)) {
                String x = line.trim();

                if (x.isEmpty() || x.startsWith("#")) continue;

                String[] a = x.split(";", -1);

                if (a.length < 2 || a.length > 3) {
                    throw new RoomConfigurationException("Bad room line: " + x);
                }

                RoomFactory f = factories.get(a[0].trim().toUpperCase());

                if (f == null) {
                    throw new RoomConfigurationException("Unknown room type: " + a[0]);
                }

                RoomStatus s = a.length == 3
                        ? RoomStatus.valueOf(a[2].trim().toUpperCase())
                        : RoomStatus.AVAILABLE;

                int number = Integer.parseInt(a[1].trim());
                if (number <= 0 || !numbers.add(number)) throw new RoomConfigurationException("Invalid or duplicate room number: " + number);
                out.add(f.create(number, s));
            }

        } catch (IOException | IllegalArgumentException e) {
            throw new RoomConfigurationException("Cannot load rooms: " + e.getMessage());
        }

        return List.copyOf(out);
    }
}
