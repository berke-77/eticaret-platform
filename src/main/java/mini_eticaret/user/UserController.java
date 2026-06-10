package mini_eticaret.user;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mini_eticaret.common.ApiResponse;
import mini_eticaret.user.dto.AuthResponse;
import mini_eticaret.user.dto.LoginRequest;
import mini_eticaret.user.dto.RegisterRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(
            @Valid @RequestBody RegisterRequest request) {

        AuthResponse response = userService.register(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Kayıt başarılı"));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request) {

        AuthResponse response = userService.login(request);
        return ResponseEntity
                .ok(ApiResponse.success(response, "Giriş başarılı"));
    }
}