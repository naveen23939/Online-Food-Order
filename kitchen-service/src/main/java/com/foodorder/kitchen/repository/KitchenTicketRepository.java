package com.foodorder.kitchen.repository;

import com.foodorder.kitchen.entity.KitchenTicket;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KitchenTicketRepository extends JpaRepository<KitchenTicket, Long> {
}
