package storage;

import model.AbstractProduct;
import model.FoodProduct;
import model.ElectronicsProduct;
import java.io.*;
import java.util.*;

public class CsvStorageStrategy implements StorageStrategy {

    @Override
    public void save(List<AbstractProduct> products, String filePath) throws Exception {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            writer.println("TYPE,ID,NAME,PRICE,QUANTITY,SPECIAL");
            for (AbstractProduct product : products) {
                if (product instanceof FoodProduct) {
                    FoodProduct fp = (FoodProduct) product;
                    writer.printf("ЕДА,%s,%s,%.2f,%d,%s%n",
                            fp.getId(), fp.getName(), fp.getPrice(),
                            fp.getQuantity(), fp.getExpiryDate());
                } else if (product instanceof ElectronicsProduct) {
                    ElectronicsProduct ep = (ElectronicsProduct) product;
                    writer.printf("ЭЛЕКТРОНИКА,%s,%s,%.2f,%d,%d%n",
                            ep.getId(), ep.getName(), ep.getPrice(),
                            ep.getQuantity(), ep.getWarrantyMonths());
                }
            }
        }
    }

    @Override
    public List<AbstractProduct> load(String filePath) throws Exception {
        List<AbstractProduct> products = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line = reader.readLine(); // skip header
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length < 6) continue;

                String type = parts[0];
                String id = parts[1];
                String name = parts[2];
                double price = Double.parseDouble(parts[3]);
                int quantity = Integer.parseInt(parts[4]);
                String special = parts[5];

                if (type.equals("ЕДА")) {
                    products.add(new FoodProduct(id, name, price, quantity, special));
                } else if (type.equals("ЭЛЕКТРОНИКА")) {
                    products.add(new ElectronicsProduct(id, name, price, quantity, Integer.parseInt(special)));
                }
            }
        }
        return products;
    }
}