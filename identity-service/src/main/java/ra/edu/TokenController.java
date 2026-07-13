package ra.edu;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class TokenController {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;


    @GetMapping("/test-token")
    public String testToken(@RequestParam String username) {
        return userRepository.findByUsername(username)
                .map(jwtUtil::generateToken)
                .orElse("User not found");
    }
}
