package storage;

import model.AbstractProduct;
import java.util.List;

public interface StorageStrategy {
    void save(List<AbstractProduct> products, String filePath) throws Exception;
    List<AbstractProduct> load(String filePath) throws Exception;
}