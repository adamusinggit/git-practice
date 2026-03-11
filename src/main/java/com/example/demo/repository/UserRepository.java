package com.example.demo.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.demo.dto.FullUserResponseDTO;
import com.example.demo.entity.Pay;
import com.example.demo.entity.User;

import jakarta.transaction.Transactional;

//Derived methods + Modifying + Pagination
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

	// JPQL  (JPQL uses entity names)
	// starting from Java 15+, Java / Spring / JPA “text block” feature: """ - triple-quote text blocks
	// do not need string concatinate
    @Query("""
        SELECT new com.example.demo.dto.FullUserResponseDTO(
            u.userid,
            u.name,
            d.department,
            d.title,
            p.salary,
            p.rrsp,
            p.deduction
        )
        FROM User u
        LEFT JOIN u.userDetail d
        LEFT JOIN u.pay p
        WHERE u.userid = :userid
    """)
    FullUserResponseDTO findFullUserById(@Param("userid") Long userid);
    
	// Derived methods + Modifying + Pagination
    // Spring Data JPA can generate queries automatically based on method names.
    //List<User> findByAgeGreaterThan(Integer age);
    Page<User> findByAgeGreaterThan(Integer age, Pageable pageable);

    // Pagination / Sorting
    Page<User> findBySex(String sex, Pageable pageable);
    
    // findByEmail → SELECT * FROM users WHERE email = ?
    Page<User> findByEmail(String email, Pageable pageable);
    
    // Modifying Queries (@Modifying + @Transactional)
    @Transactional
    @Modifying
    @Query("UPDATE User u SET u.age = u.age + 1 WHERE u.userid = :id")
    void incrementUserAge(@Param("id") Long id);
    
    // Native SQL Queries
    @Query(value = "SELECT * FROM dbo.pays WHERE salary > :salary", nativeQuery = true)
    List<Pay> findPaysAboveSalary(@Param("salary") Double salary);
    
}