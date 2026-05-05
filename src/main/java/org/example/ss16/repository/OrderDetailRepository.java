package org.example.ss16.repository;

import org.example.ss16.service.dto.TopProductDTO;
import org.example.ss16.model.OrderDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface OrderDetailRepository extends JpaRepository<OrderDetail, Long> {

    @Query("""
            select new org.example.ss16.service.dto.TopProductDTO(
                od.product.id,
                od.product.name,
                sum(od.quantity)
            )
            from OrderDetail od
            group by od.product.id, od.product.name
            order by sum(od.quantity) desc
            """)
    List<TopProductDTO> findTopSellingProducts(org.springframework.data.domain.Pageable pageable);
}
