package com.malgn.auth.service;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import com.malgn.auth.dto.response.LoginResponse;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class AuthService {

	private final JwtEncoder jwtEncoder;

	@Value("${jwt.access-token-minutes}")
	private long accessTokenMinutes;

	public LoginResponse issueToken(Authentication authentication) {
		Instant now = Instant.now();
		Instant exp = now.plusSeconds(accessTokenMinutes * 60);

		List<String> roles = authentication.getAuthorities().stream()
			.map(a -> Objects.requireNonNull(a.getAuthority()).replace("ROLE_", ""))
			.toList();

		JwtClaimsSet claims = JwtClaimsSet.builder()
			.issuedAt(now)
			.expiresAt(exp)
			.subject(authentication.getName())
			.claim("roles",roles)
			.build();

		JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
		String token = jwtEncoder.encode(JwtEncoderParameters.from(header,claims)).getTokenValue();

		return new LoginResponse(token, "Bearer");
	}
}
