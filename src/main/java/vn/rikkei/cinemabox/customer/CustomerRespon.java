package vn.rikkei.cinemabox.customer;

import java.time.LocalDateTime;

public record CustomerRespon (
        Long id,
        String fullName,
        String email,
        String phone,
        String memberLevel,
        LocalDateTime createdAt
){
    public static CustomerRespon from (Customer c){
        return  new CustomerRespon (
                c.getId(), c.getFullName(), c.getEmail(),  c.getPhone(), c.getMemberLevel(), c.getCreatedAt()
        );
    }
}
