package com.malgn.user.service;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.malgn.exception.CustomException;
import com.malgn.exception.ErrorCode;
import com.malgn.user.domain.Member;
import com.malgn.user.domain.UserRepository;

import java.util.List;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

	private final UserRepository userRepository;

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		Member user = userRepository.findByUsername(username)
			.orElseThrow(() -> new CustomException(ErrorCode.UNAUTHORIZED));

		return new User(
			user.getUsername(),
			user.getPassword(),
			List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
		);
	}
}
