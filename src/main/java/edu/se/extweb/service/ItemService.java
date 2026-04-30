package edu.se.extweb.service;


/*
  @author   george
  @project   proj-test
  @class  ItemService
  @version  1.0.0 
  @since 09.09.24 - 12.16
*/


import edu.se.extweb.model.Item;
import edu.se.extweb.repository.ItemRepository;
import edu.se.extweb.request.ItemCreateRequest;
import edu.se.extweb.request.ItemPageRequest;
import edu.se.extweb.request.ItemUpdateRequest;
import edu.se.extweb.response.ApiResponse;
import edu.se.extweb.response.PaginationMetadata;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


/**
 *
 */
@Service
@RequiredArgsConstructor
public class ItemService {

    private final ItemRepository itemRepository;

    private List<Item> items = new ArrayList<>();

    {
        items.add(new Item( "Freddie Mercury", "A01","vocal, piano"));
        items.add(new Item( "Paul McCartney", "A02","guitar"));
        items.add(new Item( "Till Lindemann", "A03","vocal"));
        items.add(new Item( "John Lennon", "A04","piano"));
        items.add(new Item( "Brian May", "A05","solo guitar"));
        items.add(new Item( "Tarja Turunen", "A06","vocal"));
        items.add(new Item( "Roger Waters", "A07","poet"));
        items.add(new Item( "David Bowie", "A08","vocal"));
        items.add(new Item( "Mick Jagger", "A09","vocal"));
        items.add(new Item( "Robert Plant", "A10","vocal"));
        items.add(new Item( "Ozzy Osbourne", "A11","vocal"));
        items.add(new Item( "Bon Jovi", "A12","vocal"));
        items.add(new Item( "Axl Rose", "A13","vocal"));
        items.add(new Item( "Kurt Cobain", "A14","vocal"));
        items.add(new Item( "Eddie Vedder", "A15","vocal"));
        items.add(new Item( "Chris Martin", "A16","vocal"));
        items.add(new Item( "Bono", "A17","vocal"));
        items.add(new Item( "Bruce Dickinson", "A18","vocal"));
        items.add(new Item( "James Hetfield", "A19","vocal"));
        items.add(new Item( "Chester Bennington", "A20","vocal"));
        items.add(new Item( "Slipknot", "A21","vocal"));
        items.add(new Item( "Marilyn Manson", "A22","vocal"));
        items.add(new Item( "System of a Down", "A23","vocal"));
        items.add(new Item( "Linkin Park", "A24","vocal"));
        items.add(new Item( "Green Day", "A25","vocal"));
        items.add(new Item( "The Offspring", "A26","vocal"));
        items.add(new Item( "Rammstein", "A27","vocal"));
        items.add(new Item( "Nightwish", "A28","vocal"));
        items.add(new Item( "Epica", "A29","vocal"));
        items.add(new Item( "Within Temptation", "A30","vocal"));
    }

    @PostConstruct
    void init() {
      this.itemRepository.deleteAll();
      for(Item item : items) {
          create(item);
      }

    }
    //  CRUD   - create read update delete

    public List<Item> getAll() {
        return itemRepository.findAll();
    }

    public Item getById(String id) {
        return itemRepository.findById(id).get();
    }

    public Item create(Item item) {
        return itemRepository.save(item);
    }

    public Item create(ItemCreateRequest request) {
        return mapToItem(request);
    }

    public  Item update(Item item) {
        return itemRepository.save(item);
    }


    public void delById(String id) {
        itemRepository.deleteById(id);
    }

    private Item mapToItem(ItemCreateRequest request) {
        Item item = new Item(request.name(), request.code(), request.description());
        return item;
    }

    public Item update(ItemUpdateRequest request) {
        Item itemPersisted = itemRepository.findById(request.id()).orElse(null);
        if (itemPersisted != null) {
            Item itemToUpdate =
                    Item.builder()
                            .id(request.id())
                            .name(request.name())
                            .code(request.code())
                            .description(request.description())
                            .build();
            return itemRepository.save(itemToUpdate);

        }
        return null;
    }

    public List<Item> createAll(List<Item> items) {
        return itemRepository.saveAll(items);
    }

    public void deleteAll() {
       itemRepository.deleteAll();
    }

    public ApiResponse<List<Item>> getItemsPage(int page, int size) {
        return getItemsPage(new ItemPageRequest(page, size));
    }

    public ApiResponse<List<Item>> getItemsPage(ItemPageRequest request) {
        int page = request.page();
        int size = request.size();

        if (page < 0 || size <= 0) {
            return buildPageResponse(400, false, "Page must be non-negative and size must be positive",
                    page, size, 0, 0, false, false, Collections.emptyList());
        }

        long totalElements = itemRepository.count();
        int totalPages = (int) Math.ceil((double) totalElements / size);

        if (totalElements == 0) {
            return buildPageResponse(404, false, "Items list is empty",
                    page, size, 0, 0, true, true, Collections.emptyList());
        }

        if (page >= totalPages) {
            return buildPageResponse(400, false, "Page is out of range. Total pages: " + totalPages,
                    page, size, totalElements, totalPages, false, true, Collections.emptyList());
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        Page<Item> itemPage = itemRepository.findAll(pageable);

        return buildPageResponse(200, true, null,
                itemPage.getNumber(),
                itemPage.getSize(),
                itemPage.getTotalElements(),
                itemPage.getTotalPages(),
                itemPage.isFirst(),
                itemPage.isLast(),
                itemPage.getContent());
    }

    private ApiResponse<List<Item>> buildPageResponse(int code, boolean isSuccess, String errorMessage,
                                                      int number, int size, long totalElements, int totalPages,
                                                      boolean isFirst, boolean isLast, List<Item> data) {
        PaginationMetadata meta = PaginationMetadata.builder()
                .code(code)
                .isSuccess(isSuccess)
                .errorMessage(errorMessage)
                .number(number)
                .size(size)
                .totalElements(totalElements)
                .totalPages(totalPages)
                .isFirst(isFirst)
                .isLast(isLast)
                .build();

        return ApiResponse.<List<Item>>builder()
                .meta(meta)
                .data(data)
                .build();
    }


}
