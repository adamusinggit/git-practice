package com.example.demo.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.FullUserDTO;
import com.example.demo.dto.FullUserResponseDTO;
import com.example.demo.entity.User;
import com.example.demo.service.UserService;

import lombok.RequiredArgsConstructor;

/*
	PUT:	create/update
			
			The entire resource is updated with the new data in the request body, 
			which means that any fields not included in the request body 
			will be overwritten with null or default values.
			
			create a new resource if it does not exist.
			
			calling the same PUT request multiple times will 
			result in the same resource state on the server.		
			
	POST:	create

			creating a new resource or adding a new entity
			
	PATCH:	update (a portion)
	
			partially update a resource. 
			It is useful when you want to update only a few fields of a resource 
			without replacing the entire resource.
 */

// Controller Layer (REST)
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/{id}")
    public FullUserDTO getFullUser(@PathVariable Long id) {
        return userService.getFullUser(id);
    }

    /*
    @GetMapping("/above-age/{age}")
    public List<User> getUsersAboveAge(@PathVariable Integer age) {
        return userService.getUsersAboveAge(age);
    }
    */
    @GetMapping("/above-age/{age}")
    public Page<FullUserResponseDTO> getUsersAboveAge(
            @PathVariable Integer age,
            Pageable pageable) {   // Spring Data Pageable
        return userService.getUsersAboveAge(age, pageable);
    }    

    // PATCH for partial updates like incrementing age. or use PUT (create/update)
    @PatchMapping("/{id}/increment-age")
    public void incrementUserAge(@PathVariable Long id) {
        userService.incrementUserAge(id);
    }

    @GetMapping("/sex/{sex}")
    public Page<User> getUsersBySex(@PathVariable String sex,
                                    @RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "10") int size) {
        return userService.getUsersBySex(sex, PageRequest.of(page, size));
    }    
    
/*
    @PostMapping
    public ApiResponse<UserResponseDTO> createUser(@RequestBody UserRequestDTO request) {

        return ApiResponse.<UserResponseDTO>builder()
                .success(true)
                .message("User created successfully")
                .data(userService.createUser(request))
                .build();
    }

    @GetMapping("/{id}/full")
    public ApiResponse<FullUserResponseDTO> getFullUser(@PathVariable Long id) {

        return ApiResponse.<FullUserResponseDTO>builder()
                .success(true)
                .message("User retrieved")
                .data(userService.getFullUser(id))
                .build();
    }
*/
    
}