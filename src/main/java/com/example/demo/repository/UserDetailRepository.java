package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.UserDetail;

//JPQL example
@Repository
public interface UserDetailRepository extends JpaRepository<UserDetail, Long> {

	@Query("SELECT ud FROM UserDetail ud JOIN ud.user u WHERE u.age > :age")
	List<UserDetail> findUserDetailsByUserAge(@Param("age") Integer age);

}