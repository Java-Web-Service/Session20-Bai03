package com.bai03.security;

import com.bai03.entity.AppUser;
import com.bai03.repository.AppUserRepository;
import com.bai03.repository.UserTokenRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

      private final JwtTokenProvider tokenProvider;
      private final AppUserRepository userRepository;
      private final UserTokenRepository tokenRepository;

      @Override
      protected void doFilterInternal(HttpServletRequest request,
                                      HttpServletResponse response,
                                      FilterChain filterChain) throws ServletException, IOException {
          try {
              String jwt = getJwtFromRequest(request);

              if (StringUtils.hasText(jwt) && tokenProvider.validateToken(jwt)) {
                  String username = tokenProvider.getUsernameFromToken(jwt);

                  AppUser user = userRepository.findByUsername(username).orElse(null);
                  if (user != null) {
                      // Check if there is an active (non-revoked) session token for this user
                      boolean hasActiveSession = tokenRepository.existsByUserAndIsRevokedFalse(user);
                      
                      if (hasActiveSession) {
                          UserDetails userDetails = new UserPrincipal(user);
                          UsernamePasswordAuthenticationToken authentication =
                                  new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                          authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                          SecurityContextHolder.getContext().setAuthentication(authentication);
                      }
                  }
              }
          } catch (Exception ex) {
              logger.error("Could not set user authentication in security context", ex);
          }

          filterChain.doFilter(request, response);
      }

      private String getJwtFromRequest(HttpServletRequest request) {
          String bearerToken = request.getHeader("Authorization");
          if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
              return bearerToken.substring(7);
          }
          return null;
      }
}
