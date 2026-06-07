package com.megasupply.pos_backend.service.impl;

import com.megasupply.pos_backend.dto.UserDTO;
import com.megasupply.pos_backend.entity.User;
import com.megasupply.pos_backend.repo.UserRepo;
import com.megasupply.pos_backend.service.UserService;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepo userRepo;
    private final ModelMapper modelMapper;

    public UserServiceImpl(UserRepo userRepo, ModelMapper modelMapper) {
        this.userRepo = userRepo;
        this.modelMapper = modelMapper;
    }

    @Override
    public String saveUser(UserDTO userDTO) {
        // DTO එක Entity අච්චුවට හරවනවා
        User user = modelMapper.map(userDTO, User.class);

        // 🚨 ආරක්ෂක පියවර:
        // ඇත්ත ලෝකයේදී අපි මෙතනදී password එක Encrypt (කේතනය) කරනවා.
        // දැනට අපි කෙලින්ම සේව් කරමු. පස්සේ Security ඉගෙනගන්නකොට ඒක හදමු!

        userRepo.save(user);
        return "User Saved Successfully!";
    }

    @Override
    public List<UserDTO> getAllUsers() {
        List<User> users = userRepo.findAll();
        List<UserDTO> userDTOList = new ArrayList<>();

        for (User user : users) {
            // පෙට්ටියට දාද්දී ModelMapper එක ඉබේම Password එක අතහැරලා දානවා (මොකද UserDTO එකේ password නෑ)
            userDTOList.add(modelMapper.map(user, UserDTO.class));
        }

        return userDTOList;
    }
}