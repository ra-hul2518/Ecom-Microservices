package com.app.ecom.service;

import com.app.ecom.dto.AddressDTO;
import com.app.ecom.dto.UserRequest;
import com.app.ecom.dto.UserResponse;
import com.app.ecom.model.Address;
import com.app.ecom.model.User;
import com.app.ecom.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository userRepository;

//    Long idd= 1L;
//    private List<User>userList=new ArrayList<>();

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<UserResponse> fetchAllUsers(){

        return userRepository.findAll().stream()
                .map(user->mapToUserResponse(user))
                .collect(Collectors.toList());

    }
    public void addUser(UserRequest userRequest){
    User user = new User();
    updateUserFromRequest(user,userRequest);
        userRepository.save(user);

    }

    private void updateUserFromRequest(User user, UserRequest userRequest) {
        user.setFirstName(userRequest.getFirstName());
        user.setLastName(userRequest.getLastName());
        user.setEmail(userRequest.getEmail());
        user.setPhone(userRequest.getPhone());
        if(userRequest.getAddress()!=null){
            Address address=new Address();
            address.setState(userRequest.getAddress().getState());
            address.setStreet(userRequest.getAddress().getStreet());
            address.setCity(userRequest.getAddress().getCity());
            address.setZipcode(userRequest.getAddress().getZipcode());
            address.setCountry(userRequest.getAddress().getCountry());
            user.setAddress(address);
        }


    }

    public Optional<UserResponse> fetchUserById(Long id){
        return userRepository.findById(id)
                .map(user->mapToUserResponse(user));
    }

    public boolean updateUser(UserRequest updatedUser, Long id){
        return userRepository.findById(id)
                .map(existingUser->{
                    updateUserFromRequest(existingUser,updatedUser);
                    userRepository.save(existingUser);
                    return true;
                })
                .orElse(false);
    }

    private UserResponse mapToUserResponse(User user){
        UserResponse response=new UserResponse();


        response.setId(String.valueOf(user.getId()));
        response.setFirstName(user.getFirstName());
        response.setLastName(user.getLastName());
        response.setEmail(user.getEmail());
        response.setPhone(user.getPhone());
        response.setRole(user.getRole());

        if (user.getAddress() != null) {
            AddressDTO addressResponse = new AddressDTO();

            addressResponse.setStreet(user.getAddress().getStreet());
            addressResponse.setCity(user.getAddress().getCity());
            addressResponse.setState(user.getAddress().getState());
            addressResponse.setCountry(user.getAddress().getCountry());
            addressResponse.setZipcode(user.getAddress().getZipcode());

            response.setAddress(addressResponse);
        }

        return response;
    }
}
