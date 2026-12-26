package Webtech.EinkaufsApp;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@SpringBootTest
class ItemServiceTest {
    @Autowired
    private ItemService service;
    // Mock statt echter Datenbank
    @MockitoBean
    private ItemRepository repository;

    @Test
    void getAllShouldReturnAllItemsFromRepository() {
        var milch = new Item("Milch", false);
        var brot = new Item("Brot", true);
        doReturn(List.of(milch, brot)).when(repository).findByOwnerOrderById("lina");
        List<Item> result = service.getAll("lina");
        assertEquals(2, result.size());
        assertEquals("Milch", result.get(0).getName());
    }

    @Test
    void saveShouldReturnSavedItemWithId() {
        var saved = new Item("Butter", false);
        saved.setId(42L);
        doReturn(saved).when(repository).save(any(Item.class));
        Item result = service.save(new Item("Butter", false), "lina");
        assertEquals(42L, result.getId());
    }

    @Test
    void updateShouldCopyAllFieldsAndSave() {
        var stored = new Item("Milch", false);
        stored.setId(1L);
        doReturn(Optional.of(stored)).when(repository).findByIdAndOwner(1L, "lina");
        // Der Mock gibt das gespeicherte Item einfach zurück
        doAnswer(invocation ->
                invocation.getArgument(0)).when(repository).save(any(Item.class));
        var changes = new Item("Hafermilch", true);
        changes.setQuantity(2);
        changes.setCategory("Milchprodukte");
        Item result = service.update(1L, changes, "lina");
        assertEquals(1L, result.getId());
        assertEquals("Hafermilch", result.getName());
        assertEquals(2, result.getQuantity());
        assertEquals("Milchprodukte", result.getCategory());
        assertTrue(result.isDone());
    }

    @Test
    void updateUnknownItemShouldThrow404() {
        doReturn(Optional.empty()).when(repository).findByIdAndOwner(99L, "lina");
        var exception = assertThrows(ResponseStatusException.class,
                () -> service.update(99L, new Item("Milch", true), "lina"));
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void deleteShouldRemoveItem() {
        var stored = new Item("Milch", false);
        stored.setId(1L);
        doReturn(Optional.of(stored)).when(repository).findByIdAndOwner(1L, "lina");
        service.delete(1L, "lina");
        verify(repository).delete(stored);
    }

    @Test
    void deleteUnknownItemShouldThrow404() {
        doReturn(Optional.empty()).when(repository).findByIdAndOwner(99L, "lina");
        assertThrows(ResponseStatusException.class, () -> service.delete(99L, "lina"));
        verify(repository, never()).delete(any(Item.class));
    }

    @Test
    void saveShouldIgnoreIdFromRequest() {
        var item = new Item("Brot", false);
        item.setId(1L);
        service.save(item, "lina");
        assertNull(item.getId());
        assertEquals("lina", item.getOwner());
        verify(repository).save(item);
    }
}
