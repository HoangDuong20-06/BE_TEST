package vn.rikkei.cinemabox.customer;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import vn.rikkei.cinemabox.common.PageResponse;

@RestController
@RequestMapping("/api/customer")
public class CustomerController {
    private final CustomerService customerService;
    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }
    @GetMapping("/{id}")
    public CustomerRespon getById(@PathVariable Long id){
        return customerService.getById(id);
    }
    @PostMapping
    public CustomerRespon createCustomer(@Valid @RequestBody CustomerDTO customerDTO){
        return customerService.createCustomer(customerDTO);
    }
    @GetMapping
    public PageResponse<CustomerRespon> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return customerService.list(page, size);
    }
}
