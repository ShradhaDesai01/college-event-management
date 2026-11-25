package com.college.events.service;
import com.college.events.dto.AuthDtos.*;
import com.college.events.model.*;
import com.college.events.repo.UserRepository;
import com.college.events.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
@Service
public class AuthService {
 private final UserRepository users; private final PasswordEncoder encoder; private final JwtService jwt;
 public AuthService(UserRepository u,PasswordEncoder e,JwtService j){users=u;encoder=e;jwt=j;}
 public AuthResponse register(RegisterRequest r){
  if(users.existsByEmail(r.email().toLowerCase())) throw new ResponseStatusException(HttpStatus.CONFLICT,"Email is already registered");
  AppUser u=new AppUser();u.setFullName(r.fullName().trim());u.setEmail(r.email().toLowerCase());u.setPasswordHash(encoder.encode(r.password()));u.setRole(Role.STUDENT);users.save(u);return response(u);
 }
 public AuthResponse login(LoginRequest r){
  AppUser u=users.findByEmail(r.email().toLowerCase()).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid email or password"));
  if(!encoder.matches(r.password(),u.getPasswordHash())) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid email or password");
  return response(u);
 }
 private AuthResponse response(AppUser u){return new AuthResponse(jwt.generate(u.getEmail(),u.getRole().name()),"Bearer",u.getId(),u.getFullName(),u.getEmail(),u.getRole().name());}
}
