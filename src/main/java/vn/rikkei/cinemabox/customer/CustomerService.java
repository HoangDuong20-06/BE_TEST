package vn.rikkei.cinemabox.customer;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.rikkei.cinemabox.common.PageResponse;
import vn.rikkei.cinemabox.common.ResourceNotFoundException;

@Service
public class CustomerService {
    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }
    public CustomerRespon getById(Long id){
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng "));
        return CustomerRespon.from(customer);
    }
    public CustomerRespon createCustomer(CustomerDTO req) {
        String normalizedEmail = req.email().trim();
        if (customerRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalStateException("Email đã tồn tại: " + normalizedEmail);
        }
        String normalizedPhone = (req.phone() == null || req.phone().isBlank()) ? null : req.phone().trim();
        String normalizedLevel = (req.memberLevel() == null || req.memberLevel().isBlank()) ? "STANDARD" : req.memberLevel().trim();
        Customer customer = new Customer();
        customer.setFullName(req.fullName().trim());
        customer.setEmail(normalizedEmail);
        customer.setPhone(normalizedPhone);
        customer.setMemberLevel(normalizedLevel);
        Customer saved = customerRepository.save(customer);
        return CustomerRespon.from(saved);
    }
    @Transactional(readOnly = true)
    public PageResponse<CustomerRespon> list(int page, int size) {
        if (page < 0) {
            throw new IllegalArgumentException("page phải lớn hơn hoặc bằng 0");
        }
        if (size < 1 || size > 50) {
            throw new IllegalArgumentException("size phải trong khoảng 1..50");
        }
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
        Page<Customer> result = customerRepository.findAll(pageable);
        return PageResponse.from(result.map(CustomerRespon::from));
    }
}
