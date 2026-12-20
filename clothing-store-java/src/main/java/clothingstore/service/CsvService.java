package clothingstore.service;

import clothingstore.model.ClothingItem;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class CsvService {
    public void exportProductsToCsv(List<ClothingItem> items, File targetFile) throws Exception {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(targetFile), StandardCharsets.UTF_8))) {
            writer.write("id,name,category,size,color,price,stock");
            writer.newLine();
            for (ClothingItem item : items) {
                writer.write(String.format("%d,\"%s\",\"%s\",\"%s\",\"%s\",%.2f,%d",
                        item.getId(),
                        escape(item.getName()),
                        escape(item.getCategory()),
                        escape(item.getSize()),
                        escape(item.getColor()),
                        item.getPrice(),
                        item.getStock()));
                writer.newLine();
            }
        }
    }

    private String escape(String value) {
        return value == null ? "" : value.replace("\"", "\"\"");
    }
}
