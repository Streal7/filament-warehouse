import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class WarehouseFileStorage {

    public static String encode(Spool spool) {
        String spoolString;
        return String.format("%s|%s|%s|%s", spool.getMaterial(), spool.getColor(), spool.getGramsLeft(), spool.getPricePerKg());
    }

    public static Spool decode(String line) {
        String[] fields = line.split("\\|", -1);
        if (fields.length != 4) {
            throw new IllegalArgumentException(
                    "Ожидалось 4 поля катушки, получено " + fields.length);
        }
        String material = fields[0];
        String color = fields[1];
        String gramsLeft = fields[2];
        String pricePerKg = fields[3];
        return new Spool(material, color, Double.parseDouble(gramsLeft), Double.parseDouble(pricePerKg));
    }

    public static void saveToFile(Path path, List<Spool> spools) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Spool spool : spools) {
            lines.add(encode(spool));
        }
        Files.write(path, lines);
    }

    public static List<Spool> loadFromFile(Path path) throws IOException {
        List<String> lines = Files.readAllLines(path);
        List<Spool> spools = new ArrayList<>();
        for (String line : lines) {
            spools.add(decode(line));
        }
        return spools;
    }

}
