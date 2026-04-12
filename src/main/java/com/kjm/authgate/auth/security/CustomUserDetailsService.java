package com.kjm.authgate.auth.security;

import com.kjm.authgate.auth.entity.CloudUser;
import com.kjm.authgate.auth.repository.AuthCloudUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    //private final UserMapper userMapper;
    private final AuthCloudUserRepository authCloudUserRepository;

    @Override
    public UserDetails loadUserByUsername(String userId) throws UsernameNotFoundException {
        System.out.println(">>> loadUserByUsername 호출됨: " + userId); // 임시 추가

        CloudUser user = authCloudUserRepository.findByUserId(userId)
                .orElseThrow(() -> {
                    System.out.println(">>> 사용자 없음: " + userId); // 임시 추가
                    return new UsernameNotFoundException( "사용자 없음 : " + userId );
                });

//        if(user == null) {
//            throw new UsernameNotFoundException("사용자 없음 : " + userId);
//        }

        System.out.println(">>> 사용자 찾음, role=" + user.getRole()); // 임시 추가

        return new CustomUserPrincipal(user);
    }

}
