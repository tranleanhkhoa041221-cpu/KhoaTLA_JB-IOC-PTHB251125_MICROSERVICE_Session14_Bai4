package ra.edu;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

//    public String authenticate(String username, String rawPassword) {
//        return userRepository.findByUsername(username)
//                .filter(user -> passwordEncoder.matches(rawPassword, user.getPassword()))
//                .map(jwtUtil::generateToken)
//                .orElseThrow(() -> new RuntimeException("Bad credentials"));
//    }

    public User authenticate(String username, String rawPassword) {
        return userRepository.findByUsername(username)
                .filter(user -> passwordEncoder.matches(rawPassword, user.getPassword()))
                .orElseThrow(() -> new RuntimeException("Bad credentials"));
    }
}
