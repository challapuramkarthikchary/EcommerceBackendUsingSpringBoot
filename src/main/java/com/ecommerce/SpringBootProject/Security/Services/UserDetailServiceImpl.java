package com.ecommerce.SpringBootProject.Security.Services;

import com.ecommerce.SpringBootProject.Repository.UserRepository.UserRepository;
import com.ecommerce.SpringBootProject.model.User;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserDetailServiceImpl  implements UserDetailsService {

    @Autowired
    UserRepository userRepository;

    @Override
    @Transactional
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUserName(username)
                .orElseThrow(()->
                        new UsernameNotFoundException("username not found"+username));
        return UserDetailsIMpl.build(user);
    }
}
