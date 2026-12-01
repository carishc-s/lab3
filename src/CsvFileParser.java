import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class CsvFileParser implements FileParser {

    @Override
    public List<AddressRecord> parse(File file) throws Exception {
        List<AddressRecord> records = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {

            reader.readLine();

            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] parts = line.split(";", -1);
                if (parts.length < 4) {
                    throw new IllegalArgumentException(
                            "Некорректное количество столбцов в CSV на строке " + lineNumber);
                }

                String city = cleanValue(parts[0]);
                String street = cleanValue(parts[1]);
                String house = cleanValue(parts[2]);
                String floorRaw = cleanValue(parts[3]);

                int floor;
                try {
                    floor = Integer.parseInt(floorRaw);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException(
                            "Некорректное значение этажности '" + floorRaw + "' на строке " + lineNumber, e);
                }

                records.add(new AddressRecord(city, street, house, floor));
            }
        }

        return records;
    }

    private String cleanValue(String raw) {
        return raw.trim().replaceAll("^\"|\"$", "").trim();
    }
}