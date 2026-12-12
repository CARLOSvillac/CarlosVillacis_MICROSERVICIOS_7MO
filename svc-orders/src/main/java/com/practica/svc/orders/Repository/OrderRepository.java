package com.practica.svc.orders.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.practica.svc.orders.model.Order;

public interface OrderRepository extends JpaRepository<Order, String>  {
	
}