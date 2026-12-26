package Webtech.EinkaufsApp;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
@Service
public class ItemService {
    @Autowired
    private ItemRepository repo;
    public Item save(Item item, String owner) {
        item.setId(null);
        item.setOwner(owner);
        return repo.save(item);
    }
    public List<Item> getAll(String owner) {
        return repo.findByOwnerOrderById(owner);
    }
    // Wie ThingService.get beim Prof, aber mit 404 statt RuntimeException (die ergäbe 500)
    // Auch ein fremder Artikel ergibt 404, so erfährt niemand, dass es ihn gibt
    public Item get(Long id, String owner) {
        return repo.findByIdAndOwner(id, owner)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item " + id + " nicht gefunden"));
    }
    // Übernimmt alle Felder aus dem Request, die id bleibt die aus der URL
    public Item update(Long id, Item changes, String owner) {
        Item item = get(id, owner);
        item.setName(changes.getName());
        item.setQuantity(changes.getQuantity());
        item.setCategory(changes.getCategory());
        item.setDone(changes.isDone());
        return repo.save(item);
    }
    public void delete(Long id, String owner) {
        repo.delete(get(id, owner));
    }
}
