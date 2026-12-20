package com.practica.svc.orders.service;



import java.util.Date;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import com.practica.svc.orders.Repository.OrderRepository;
import com.practica.svc.orders.dto.OrderRequest;
import com.practica.svc.orders.model.Order;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

@Service
public class OrderService {

	@Autowired
	private OrderRepository orderRepository;

	@Autowired
	private StringRedisTemplate redis;

	@Autowired
	private ObjectMapper objectMapper;
	
	public Map<String, String> createOrder(OrderRequest dto) {
	    String id = "PED-" + UUID.randomUUID().toString();

	    Order order = new Order();

	    //Asignar valores que el usuario no proporcionara
	    order.setId(id);
	    order.setStatus("PENDIENTE..."); 
	    order.setDate(new Date().toString());
	    order.setDescription(dto.getDescription());
	    order.setUserId(dto.getUserId());

	    //Guardar el pedido en PostgreSQL
	    orderRepository.save(order);

	    //Borrar la lista de la cache para evitar desactualizaciones
	    redis.delete("pedidos: todos");

	    return Map.of("mensaje: ", "Pedido creado exitosamente!", "id: ", id);
	}
	//Método que busca un pedido por id, primero en Redis y luego en PostGRESQL
	public Map<String, Object> retrieveOrder (String id) {
	    String cacheKey = "pedido:"+id;

	    String cached = redis.opsForValue().get(cacheKey);

	    if (cached != null) {
	        try {
	            Map<String, Object> requestFromCache = objectMapper.readValue(
	                cached, new TypeReference< Map<String, Object>>() {});
	            return Map.of("fuente: ", "CACHE Redis (~2ms)", "datos: ", requestFromCache);
	        } catch (Exception e) {
	            redis.delete((cacheKey));
	        }
	    }
	    //Si no está en cache, consulta directo a postgreSQL
	    Optional<Order> orderOpt = orderRepository.findById(id);
	    
	    if (orderOpt.isEmpty()) {
	        return Map.of("error: ", "Pedido no encontrado: " + id);
	    }

	    Order order = orderOpt.get();

	    try {
	        String jsonOrder = objectMapper.writeValueAsString(order);
	        redis.opsForValue().set(cacheKey, jsonOrder, 60, TimeUnit.SECONDS);
	    } catch (Exception e) {}
	    return Map.of("fuente: ", "BASE DE DATOS POSTGRESQL", "datos: ", order);
	    }
	}
