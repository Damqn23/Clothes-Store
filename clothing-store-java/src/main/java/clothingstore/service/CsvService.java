package clothingstore.service;

import clothingstore.model.ClothingItem;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

public class CsvService {
    public void exportProductsToCsv(List<ClothingItem> items, File targetFile) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(targetFile), StandardCharsets.UTF_8))) {
            writer.write("id,name,category,size,color,price,stock");
            writer.newLine();
            for (ClothingItem item : items) {
                writer.write(String.format(Locale.ROOT, "%d,\"%s\",\"%s\",\"%s\",\"%s\",%.2f,%d",
                        item.getId(),
                        escapeCsvValue(item.getName()),
                        escapeCsvValue(item.getCategory()),
                        escapeCsvValue(item.getSize()),
                        escapeCsvValue(item.getColor()),
                        item.getPrice(),
                        item.getStock()));
                writer.newLine();
            }
        }
    }

    private String escapeCsvValue(String value) {
        return value == null ? "" : value.replace("\"", "\"\"");
    }
}
