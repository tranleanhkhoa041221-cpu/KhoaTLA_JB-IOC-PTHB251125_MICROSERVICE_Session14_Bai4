package ra.edu;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class LoginController {

    private final AuthService authService;
    private final JwtUtils jwtUtils;
    private final RefreshTokenService refreshTokenService;



    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
//        try {
//            String token = authService.authenticate(request.getUsername(), request.getPassword());
//            return ResponseEntity.ok(token);
//        } catch (RuntimeException e) {
//            return ResponseEntity.status(401).body("Unauthorized");
//        }
//    }
        User user = authService.authenticate(request.getUsername(), request.getPassword());
        String accessToken = jwtUtils.generateAccessToken(user);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getId());

        return ResponseEntity.ok(new TokenResponse(accessToken, refreshToken.getToken()));
    }
}
