package edu.se.extweb.controller;



import edu.se.extweb.model.Item;
import edu.se.extweb.request.ItemCreateRequest;
import edu.se.extweb.request.ItemPageRequest;
import edu.se.extweb.request.ItemUpdateRequest;
import edu.se.extweb.response.ApiResponse;
import edu.se.extweb.service.ItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/*
  @author   george
  @project   proj-test
  @class  ItemRestController
  @version  1.0.0 
  @since 09.09.24 - 12.01
*/
@RestController
@RequestMapping("api/v1/items/")
@RequiredArgsConstructor
public class ItemRestController {

    private final ItemService itemService;
  //  private final ItemRepository repository;


    // CRUD   create read update delete

    // read all
    @GetMapping
    public List<Item> showAll() {
        return itemService.getAll();
    }

    @GetMapping("page")
    public ApiResponse<List<Item>> showPage(@RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "5") int size) {
        return itemService.getItemsPage(page, size);
    }

    @PostMapping("page")
    public ApiResponse<List<Item>> showPage(@RequestBody ItemPageRequest request) {
        return itemService.getItemsPage(request);
    }

    // read one
    @GetMapping("{id}")
    public Item showOneById(@PathVariable String id) {
        return itemService.getById(id);
    }

    @PostMapping
    public Item insert(@RequestBody Item item) {
        return itemService.create(item);
    }

    //============== request =====================
    @PostMapping("/dto")
    public Item insert(@RequestBody ItemCreateRequest request) {
        return itemService.create(request);
    }

    @PutMapping
    public Item edit(@RequestBody Item item) {
        return itemService.update(item);
    }
    //============== request =====================
    @PutMapping("/dto")
    public Item edit(@RequestBody ItemUpdateRequest request) {
        return itemService.update(request);
    }


    @DeleteMapping("{id}")
    public void delete(@PathVariable String id) {
        itemService.delById(id);
    }

}
