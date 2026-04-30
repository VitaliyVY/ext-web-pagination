package edu.se.extweb;

import edu.se.extweb.model.Item;
import edu.se.extweb.request.ItemPageRequest;
import edu.se.extweb.response.ApiResponse;
import edu.se.extweb.response.PaginationMetadata;
import edu.se.extweb.service.ItemService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;



@SpringBootTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ItemServiceTest {


    @Autowired
    private ItemService underTest;

    private void fillDatabase() {
        underTest.deleteAll();
        List<Item> testItems = new ArrayList<>();
        for (int i = 1; i <= 30; i++) {
            Item item = new Item("Item " + i, "A" + String.format("%02d", i), "Description " + i);
            item.setId("id-" + String.format("%02d", i));
            testItems.add(item);
        }
        underTest.createAll(testItems);
    }

    @BeforeEach
    void setUp() {
        fillDatabase();
    }

    @AfterEach
    void tearsDown(){
    }


    @Test
    void whenGetAllItemsListThenSizeIs30() {
        int size = underTest.getAll().size();
        assertEquals(30, size);
    }

    // 1. Happy path тест - отримання першої сторінки з 5 елементами
    @Test
    void whenGetFirstPageWithSize5ThenReturn5Items() {
        // Даємо запит: нульова сторінка, по 5 елементів
        ItemPageRequest request = new ItemPageRequest(0, 5);
        ApiResponse<List<Item>> response = underTest.getItemsPage(request);

        // Перевіряємо base metadata
        assertNotNull(response);
        assertNotNull(response.getMeta());
        assertTrue(response.getMeta() instanceof PaginationMetadata);
        PaginationMetadata paginationMeta = (PaginationMetadata) response.getMeta();

        assertEquals(200, paginationMeta.getCode());
        assertTrue(paginationMeta.isSuccess());
        assertNull(paginationMeta.getErrorMessage());

        // Перевіряємо pagination metadata
        assertEquals(0, paginationMeta.getNumber());
        assertEquals(5, paginationMeta.getSize());
        assertEquals(30, paginationMeta.getTotalElements());
        assertEquals(6, paginationMeta.getTotalPages());

        // Перевіряємо, що це перша сторінка
        assertTrue(paginationMeta.isFirst());
        assertFalse(paginationMeta.isLast());

        // Перевіряємо вміст
        assertNotNull(response.getData());
        assertEquals(5, response.getData().size());
        assertEquals("A30", response.getData().get(0).getCode());
    }

    // 2. Тест з розміром сторінки 7 - перевірка останньої сторінки
    @Test
    void whenGetPageWithSize7ThenLastPageHas2Items() {
        // Даємо запит: четверта сторінка (індекс 4), по 7 елементів
        // 30 елементів / 7 = 5 сторінок (0-4), на останній 2 елементи
        ApiResponse<List<Item>> response = underTest.getItemsPage(4, 7);

        PaginationMetadata paginationMeta = (PaginationMetadata) response.getMeta();

        // Перевіряємо, що це остання сторінка
        assertEquals(4, paginationMeta.getNumber());
        assertEquals(7, paginationMeta.getSize());
        assertEquals(30, paginationMeta.getTotalElements());
        assertEquals(5, paginationMeta.getTotalPages());
        assertFalse(paginationMeta.isFirst());
        assertTrue(paginationMeta.isLast());
        assertEquals(2, response.getData().size()); // на останній сторінці 2 елементи
        assertEquals("A02", response.getData().get(0).getCode());
        assertEquals("A01", response.getData().get(1).getCode());
    }

    // 3. Тест з пустим списком - перевірка коли немає елементів
    @Test
    void whenNoItemsThenReturnEmptyPage() {
        // Видаляємо всі елементи
        underTest.deleteAll();

        // Даємо запит на першу сторінку
        ApiResponse<List<Item>> response = underTest.getItemsPage(0, 5);
        PaginationMetadata paginationMeta = (PaginationMetadata) response.getMeta();

        // Перевіряємо, що повертається порожня сторінка, а не null
        assertNotNull(response);
        assertEquals(404, paginationMeta.getCode());
        assertFalse(paginationMeta.isSuccess());
        assertNotNull(paginationMeta.getErrorMessage());
        assertTrue(paginationMeta.getErrorMessage().contains("empty"));
        assertEquals(0, paginationMeta.getTotalElements());
        assertEquals(0, paginationMeta.getTotalPages());
        assertEquals(0, response.getData().size());
        assertTrue(response.getData().isEmpty());
    }

    // 4. Тест на обробку невалідного номера сторінки
    @Test
    void whenRequestNonExistentPageThenReturnEmptyPage() {
        // Всього 30 елементів, 5 на сторінку = 6 сторінок (0-5)
        // Запитуємо 10-ту сторінку, якої не існує
        ApiResponse<List<Item>> response = underTest.getItemsPage(10, 5);
        PaginationMetadata paginationMeta = (PaginationMetadata) response.getMeta();

        // Має повернути порожню сторінку
        assertNotNull(response);
        assertEquals(400, paginationMeta.getCode());
        assertFalse(paginationMeta.isSuccess());
        assertNotNull(paginationMeta.getErrorMessage());
        assertTrue(paginationMeta.getErrorMessage().contains("out of range"));
        assertEquals(10, paginationMeta.getNumber());
        assertEquals(5, paginationMeta.getSize());
        assertEquals(30, paginationMeta.getTotalElements());
        assertEquals(6, paginationMeta.getTotalPages());
        assertEquals(0, response.getData().size());
        assertTrue(response.getData().isEmpty());
    }

    // 5. Тест перевірки вмісту сторінки (сортування)
    @Test
    void whenGetPageThenItemsSortedByIdDesc() {
        // Даємо запит: нульова сторінка, по 5 елементів
        ApiResponse<List<Item>> response = underTest.getItemsPage(0, 5);

        // Перевіряємо, що елементи відсортовані по id (DESC)
        List<Item> content = response.getData();
        assertEquals(5, content.size());

        assertEquals("id-30", content.get(0).getId());
        assertEquals("A30", content.get(0).getCode());
        assertEquals("id-26", content.get(4).getId());
        assertEquals("A26", content.get(4).getCode());
    }

    // 6. Тест на від'ємний номер сторінки
    @Test
    void whenPageIsNegativeThenReturnErrorResponse() {
        ApiResponse<List<Item>> response = underTest.getItemsPage(-1, 5);
        PaginationMetadata paginationMeta = (PaginationMetadata) response.getMeta();

        assertNotNull(response);
        assertNotNull(response.getData());
        assertEquals(400, paginationMeta.getCode());
        assertFalse(paginationMeta.isSuccess());
        assertNotNull(paginationMeta.getErrorMessage());
        assertTrue(paginationMeta.getErrorMessage().contains("Page must be non-negative"));
        assertEquals(-1, paginationMeta.getNumber());
        assertEquals(5, paginationMeta.getSize());
        assertTrue(response.getData().isEmpty());
    }

    // 7. Тест на нульовий розмір сторінки
    @Test
    void whenPageSizeIsZeroThenReturnErrorResponse() {
        ApiResponse<List<Item>> response = underTest.getItemsPage(0, 0);
        PaginationMetadata paginationMeta = (PaginationMetadata) response.getMeta();

        assertNotNull(response);
        assertNotNull(response.getData());
        assertEquals(400, paginationMeta.getCode());
        assertFalse(paginationMeta.isSuccess());
        assertNotNull(paginationMeta.getErrorMessage());
        assertTrue(paginationMeta.getErrorMessage().contains("size must be positive"));
        assertEquals(0, paginationMeta.getNumber());
        assertEquals(0, paginationMeta.getSize());
        assertTrue(response.getData().isEmpty());
    }

}
