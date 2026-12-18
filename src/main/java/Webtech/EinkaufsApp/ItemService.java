package Webtech.EinkaufsApp;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.ArrayList;
import java.util.List;
@Service
public class ItemService {
    @Autowired
    private ItemRepository repo;
    public Item save(Item item) {
        item.setId(null);
        return repo.save(item);
    }
    public List<Item> getAll() {
        List<Item> items = new ArrayList<>();
        repo.findAll().forEach(items::add);
        return items;
    }
    // Wie ThingService.get beim Prof, aber mit 404 statt RuntimeException (die ergäbe 500)
    public Item get(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item " + id + " nicht gefunden"));
    }
    // Übernimmt alle Felder aus dem Request, die id bleibt die aus der URL
    public Item update(Long id, Item changes) {
        Item item = get(id);
        item.setName(changes.getName());
        item.setQuantity(changes.getQuantity());
        item.setCategory(changes.getCategory());
        item.setDone(changes.isDone());
        return repo.save(item);
    }
    public void delete(Long id) {
        repo.delete(get(id));
    }
}