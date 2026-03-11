package com.example.demo.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.FullUserDTO;
import com.example.demo.dto.FullUserResponseDTO;
import com.example.demo.entity.Pay;
import com.example.demo.entity.User;
import com.example.demo.entity.UserDetail;
import com.example.demo.repository.PayRepository;
import com.example.demo.repository.UserDetailRepository;
import com.example.demo.repository.UserRepository;

import lombok.RequiredArgsConstructor;

/* 
In modern Spring Boot projects, 
usually do NOT need a separate UserService interface + UserServiceImpl.
A single UserService class is completely fine.

If there are multiple implementation, You need interface + implementation

If you DO use interface + impl:
Put @Transactional on the implementation class, not the interface.

public interface UserService {
    UserResponseDTO createUser(UserRequestDTO request);
    FullUserResponseDTO getFullUser(Long userid);
}
*/

@Service
@RequiredArgsConstructor
@Transactional  // all public methods transactional by default
public class UserService {
    private final UserRepository userRepository;
    private final UserDetailRepository userDetailRepository;
    private final PayRepository payRepository;

    // get full info by user id
    public FullUserDTO getFullUser(Long userId) {
        User user = userRepository.findById(userId).orElseThrow();
        UserDetail detail = userDetailRepository.findById(userId).orElse(null);
        Pay pay = payRepository.findById(userId).orElse(null);

        return FullUserDTO.builder()
                .userid(user.getUserid())
                .name(user.getName())
                .age(user.getAge())
                .sex(user.getSex())
                .address(user.getAddress())
                .email(user.getEmail())
                .department(detail != null ? detail.getDepartment() : null)
                .title(detail != null ? detail.getTitle() : null)
                .superviser(detail != null ? detail.getSuperviser() : null)
                .salary(pay == null ? null : pay.getSalary())
                .rrsp(pay == null ? null : pay.getRrsp())
                .deduction(pay == null ? null : pay.getDeduction())
                .build();
    }

    /*
    public Page<User> getUsersAboveAge(Integer age, Pageable pageable) {
        return userRepository.findByAgeGreaterThan(age, pageable);
    }
     */
    
    public Page<FullUserResponseDTO> getUsersAboveAge(Integer age, Pageable pageable) {
        // 1. Fetch Page<User> from repository
        Page<User> usersPage = userRepository.findByAgeGreaterThan(age, pageable);

        // 2. Map each User to FullUserResponseDTO
        Page<FullUserResponseDTO> dtoPage = usersPage.map(user -> FullUserResponseDTO.builder()
            .userid(user.getUserid())
            .name(user.getName())
            .department(user.getUserDetail() != null ? user.getUserDetail().getDepartment() : null)
            .title(user.getUserDetail() != null ? user.getUserDetail().getTitle() : null)
            .salary(user.getPay() != null ? user.getPay().getSalary() : null)
            .rrsp(user.getPay() != null ? user.getPay().getRrsp() : null)
            .deduction(user.getPay() != null ? user.getPay().getDeduction() : null)
            .build()
        );

        return dtoPage;
    }
    
    public void incrementUserAge(Long userId) {
        userRepository.incrementUserAge(userId);
    }

    public Page<User> getUsersBySex(String sex, Pageable pageable) {
        return userRepository.findBySex(sex, pageable);
    }
}