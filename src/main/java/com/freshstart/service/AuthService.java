package com.freshstart.service;

import com.freshstart.dto.request.LoginRequest;
import com.freshstart.dto.request.StudentRegisterRequest;
import com.freshstart.dto.response.AuthResponse;
import com.freshstart.exception.DuplicateResourceException;
import com.freshstart.model.Student;
import com.freshstart.repository.StudentRepository;
import com.freshstart.repository.UserRepository;
import com.freshstart.security.CustomUserDetails;
import com.freshstart.security.JwtTokenProvider;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthService(UserRepository userRepository,
                       StudentRepository studentRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtTokenProvider jwtTokenProvider) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Transactional
    public AuthResponse registerStudent(StudentRegisterRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new DuplicateResourceException("An account with this email already exists");
        }
        if (studentRepository.existsByMatricNumberIgnoreCase(request.matricNumber())) {
            throw new DuplicateResourceException("An account with this matric number already exists");
        }

        Student student = new Student();
        student.setFullName(request.fullName());
        student.setEmail(request.email().toLowerCase().trim());
        student.setPasswordHash(passwordEncoder.encode(request.password()));
        student.setMatricNumber(request.matricNumber().toUpperCase().trim());
        student.setDepartment(request.department());
        student.setLevel(request.level());

        Student saved = studentRepository.save(student);
        CustomUserDetails userDetails = new CustomUserDetails(saved);
        String token = jwtTokenProvider.generateToken(userDetails);

        return new AuthResponse(token, saved.getUserId(), saved.getFullName(), saved.getEmail(), saved.getRoleType());
    }

    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        String token = jwtTokenProvider.generateToken(userDetails);

        return new AuthResponse(
                token,
                userDetails.getUserId(),
                userDetails.getUser().getFullName(),
                userDetails.getUser().getEmail(),
                userDetails.getUser().getRoleType()
        );
    }
}
