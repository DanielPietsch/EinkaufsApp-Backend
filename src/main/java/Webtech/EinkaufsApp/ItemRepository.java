package Webtech.EinkaufsApp;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ItemRepository extends CrudRepository<Item, Long> {
    List<Item> findByOwnerOrderById(String owner);

    Optional<Item> findByIdAndOwner(Long id, String owner);
}
