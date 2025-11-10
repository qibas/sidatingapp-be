package io.qibas.sidating_app_be.restcontroller;
 
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;
 
import io.qibas.sidating_app_be.model.UserProfile;
import io.qibas.sidating_app_be.repository.UserProfileRepository;
import io.qibas.sidating_app_be.restdto.request.security.LoginJwtRequestDTO;
import io.qibas.sidating_app_be.restdto.response.BaseResponseDTO;
import io.qibas.sidating_app_be.restdto.response.security.LoginJwtResponseDTO;
import io.qibas.sidating_app_be.security.jwt.JwtUtils;
 
import java.util.Date;
 
@RestController
@RequestMapping(value = "/api/auth")
public class AuthRestController {
 
    @Autowired
    private JwtUtils jwtUtils;
 
    @Autowired
    private AuthenticationManager authenticationManager;
 
    @Autowired
    private UserProfileRepository userRepository;
 
    @PostMapping("/login")
    public ResponseEntity<BaseResponseDTO<LoginJwtResponseDTO>> login(@RequestBody LoginJwtRequestDTO loginRequest) {
        BaseResponseDTO<LoginJwtResponseDTO> response = new BaseResponseDTO<>();
 
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword())
            );
 
            UserProfile userDetails = userRepository.findByUsername(loginRequest.getUsername());
 
            String token = jwtUtils.generateJwtToken(userDetails.getId().toString(), 
                                                    userDetails.getUsername(), 
                                                    userDetails.getEmail(), 
                                                    userDetails.getName(), 
                                                    userDetails.getRole().getRoleName());   
 
            LoginJwtResponseDTO loginResponse = new LoginJwtResponseDTO();
            loginResponse.setToken(token);
            loginResponse.setId(userDetails.getId());
            loginResponse.setUsername(userDetails.getUsername());
            loginResponse.setEmail(userDetails.getEmail());
            loginResponse.setName(userDetails.getName());
            loginResponse.setRoleName(userDetails.getRole().getRoleName());
            loginResponse.setNickname(userDetails.getNickname());
 
            response.setData(loginResponse);
            response.setStatus(200);
            response.setMessage("Login Berhasil");
            response.setTimestamp(new Date());
            return ResponseEntity.ok(response);
 
        } catch (AuthenticationException e) {
            response.setStatus(401);
            response.setMessage("Username atau Password salah!");
            response.setTimestamp(new Date());
            response.setData(null);
 
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
    }
}