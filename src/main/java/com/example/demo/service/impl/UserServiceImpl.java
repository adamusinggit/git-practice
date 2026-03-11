package com.example.demo.service.impl;

import com.example.demo.dto.*;
import com.example.demo.entity.User;
import com.example.demo.repository.*;
import com.example.demo.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl {//implements UserService {

	/*
	 *  @Autowired field injection does not work with final.
	    Either remove final (not recommended), or use constructor injection (recommended).
 
		Lombok generates the constructor automatically
	 */
    private final UserRepository userRepository;
    private final UserDetailRepository userDetailRepository;
    private final PayRepository payRepository;

//    @Override
    public UserResponseDTO createUser(UserRequestDTO request) {

    	/*
        User user = new User(
                request.getUserid(),
                request.getName(),
                request.getAge(),
                request.getSex(),
                request.getAddress(),
                request.getEmail()
        );
        */
        User user = User.builder()
                		.userid(request.getUserid())
		                .name(request.getName())
		                .age(request.getAge())
		                .sex(request.getSex())
		                .address(request.getAddress())
		                .email(request.getEmail())
		                .build();

        userRepository.save(user);

        return UserResponseDTO.builder()
                .userid(user.getUserid())
                .name(user.getName())
                .age(user.getAge())
                .email(user.getEmail())
                .build();
    }

    /*
     * old way
    @Override
    public FullUserResponseDTO getFullUser(Long userid) {

        User user = userRepository.findById(userid)
                .orElseThrow(() -> new RuntimeException("User not found"));

        var detail = userDetailRepository.findById(userid).orElse(null);
        var pay = payRepository.findById(userid).orElse(null);

        return FullUserResponseDTO.builder()
                .userid(user.getUserid())
                .name(user.getName())
                .department(detail != null ? detail.getDepartment() : null)
                .title(detail != null ? detail.getTitle() : null)
                .salary(pay != null ? pay.getSalary() : null)
                .rrsp(pay != null ? pay.getRrsp() : null)
                .deduction(pay != null ? pay.getDeduction() : null)
                .build();
    }
    */
    
    // use JPQL in userRepository.findFullUserById(userid)
//    @Override
    public FullUserResponseDTO getFullUser(Long userid) {

        FullUserResponseDTO dto = userRepository.findFullUserById(userid);

        if (dto == null) {
            throw new RuntimeException("User not found");
        }

        return dto;
    }
}