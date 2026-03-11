package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.Pay;

//Native SQL example
@Repository
public interface PayRepository extends JpaRepository<Pay, Long> {

	// Native SQL Queries
	@Query(value = "SELECT * FROM dbo.pays WHERE salary > :salary", nativeQuery = true)
	List<Pay> findPaysAboveSalary(@Param("salary") Double salary);
	
}