package storage;

import model.*;
import java.io.*;
import java.util.*;

public class JsonStorageStrategy implements StorageStrategy {

    @Override
    public void save(List<AbstractProduct> products, String filePath) throws Exception {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("[\n");
            for (int i = 0; i < products.size(); i++) {
                AbstractProduct p = products.get(i);
                StringBuilder sb = new StringBuilder();
                sb.append("  {\n");

                if (p instanceof FoodProduct) {
                    sb.append("    \"type\": \"FOOD\",\n");
                    sb.append("    \"expiryDate\": \"").append(((FoodProduct) p).getExpiryDate()).append("\",\n");
                } else if (p instanceof ElectronicsProduct) {
                    sb.append("    \"type\": \"ELECTRONICS\",\n");
                    sb.append("    \"warrantyMonths\": ").append(((ElectronicsProduct) p).getWarrantyMonths()).append(",\n");
                }

                sb.append("    \"id\": \"").append(p.getId()).append("\",\n");
                sb.append("    \"name\": \"").append(p.getName()).append("\",\n");
                sb.append("    \"price\": ").append(p.getPrice()).append(",\n");
                sb.append("    \"quantity\": ").append(p.getQuantity()).append("\n");
                sb.append("  }");

                if (i < products.size() - 1) sb.append(",");
                writer.write(sb.toString() + "\n");
            }
            writer.write("]");
        }
    }

    @Override
    public List<AbstractProduct> load(String filePath) throws Exception {
        List<AbstractProduct> products = new ArrayList<>();
        StringBuilder content = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line);
            }
        }

        String raw = content.toString().trim();
        if (raw.equals("[]")) return products;

        String[] objects = raw.substring(1, raw.length() - 1).split("(?<=\\}),");

        for (String objStr : objects) {
            Map<String, String> values = parseJsonToMap(objStr);

            String type = values.get("type");
            String id = values.get("id");
            String name = values.get("name");
            double price = Double.parseDouble(values.get("price"));
            int qty = Integer.parseInt(values.get("quantity"));

            if ("FOOD".equals(type)) {
                products.add(new FoodProduct(id, name, price, qty, values.get("expiryDate")));
            } else {
                int warranty = Integer.parseInt(values.get("warrantyMonths"));
                products.add(new ElectronicsProduct(id, name, price, qty, warranty));
            }
        }
        return products;
    }

    private Map<String, String> parseJsonToMap(String json) {
        Map<String, String> map = new HashMap<>();
        String clean = json.replace("{", "").replace("}", "").trim();
        String[] pairs = clean.split(",\n|,\r|, ");

        for (String pair : pairs) {
            String[] kv = pair.split(":");
            if (kv.length < 2) continue;
            String key = kv[0].trim().replace("\"", "");
            String value = kv[1].trim().replace("\"", "");
            map.put(key, value);
        }
        return map;
    }
}
