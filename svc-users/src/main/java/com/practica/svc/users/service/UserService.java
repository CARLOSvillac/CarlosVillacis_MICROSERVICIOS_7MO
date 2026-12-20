package com.practica.svc.users.service;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import com.practica.svc.users.Repository.UserRepository;
import com.practica.svc.users.dto.UserRequest;
import com.practica.svc.users.model.User;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

@Service
public class UserService {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private StringRedisTemplate redis;

	@Autowired
	private ObjectMapper objectMapper;

	//Método que registra un usuario nuevo en PostgreSQL
	public Map<String, String> createUser(UserRequest dto) {

	    //Validar que el username no exista
	    if (userRepository.findByUsername(dto.getUsername()).isPresent()) {
	        return Map.of("error: ", "El usuario ya existe: " + dto.getUsername());
	    }

	    User user = new User();

	    //Asignar los valores que envía el cliente (el id lo genera la base de datos)
	    user.setName(dto.getName());
	    user.setUsername(dto.getUsername());
	    user.setEmail(dto.getEmail());

	    //Guardar el usuario en PostgreSQL
	    User saved;
	    try {
	        saved = userRepository.save(user);
	    } catch (DataIntegrityViolationException e) {
	        return Map.of("error: ", "El email ya está registrado: " + dto.getEmail());
	    }

	    //Borrar la lista de la cache para evitar desactualizaciones
	    redis.delete("usuarios: todos");

	    return Map.of("mensaje: ", "Usuario creado exitosamente!", "id: ", String.valueOf(saved.getId()));
	}

	//Método que busca un usuario por id, primero en Redis y luego en PostgreSQL
	public Map<String, Object> retrieveUser(Long id) {
	    String cacheKey = "usuario:" + id;

	    String cached = redis.opsForValue().get(cacheKey);

	    if (cached != null) {
	        try {
	            Map<String, Object> userFromCache = objectMapper.readValue(
	                cached, new TypeReference<Map<String, Object>>() {});
	            return Map.of("fuente: ", "CACHE Redis (~2ms)", "datos: ", userFromCache);
	        } catch (Exception e) {
	            redis.delete(cacheKey);
	        }
	    }

	    //Si no está en cache, consulta directo a PostgreSQL
	    Optional<User> userOpt = userRepository.findById(id);

	    if (userOpt.isEmpty()) {
	        return Map.of("error: ", "Usuario no encontrado: " + id);
	    }

	    User user = userOpt.get();

	    //Guardar en cache por 60 segundos
	    try {
	        String jsonUser = objectMapper.writeValueAsString(user);
	        redis.opsForValue().set(cacheKey, jsonUser, 60, TimeUnit.SECONDS);
	    } catch (Exception e) {}

	    return Map.of("fuente: ", "BASE DE DATOS POSTGRESQL", "datos: ", user);
	}
}
