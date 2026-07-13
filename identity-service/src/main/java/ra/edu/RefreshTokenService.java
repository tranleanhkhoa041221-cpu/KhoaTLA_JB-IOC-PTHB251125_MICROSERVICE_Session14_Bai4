package ra.edu;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    @Value("${app.jwt.refresh-token-expiration}")
    private long refreshTokenDurationMs;

    @Value("${app.jwt.access-token-expiration}")
    private long accessTokenDurationMs;

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    private final JwtUtils jwtUtils;


    public TokenResponse refreshToken(String requestToken) {
        RefreshToken oldToken = refreshTokenRepository.findByToken(requestToken)
                .orElseThrow(() -> new RuntimeException("Invalid refresh token"));

        if (oldToken.getExpiryDate().before(new Date())) {
            refreshTokenRepository.delete(oldToken);
            throw new RuntimeException("Refresh token expired");
        }

        // Rotation: xóa refresh token cũ
        refreshTokenRepository.delete(oldToken);

        User user = oldToken.getUser();

        // Tạo Access Token mới
        String newAccessToken = jwtUtils.generateAccessToken(user);

        // Tạo Refresh Token mới
        RefreshToken newRefreshToken = createRefreshToken(user.getId());

        return new TokenResponse(newAccessToken, newRefreshToken.getToken());
    }

    public RefreshToken createRefreshToken(String userId) {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(userRepository.findById(userId).orElseThrow());
        refreshToken.setToken(UUID.randomUUID().toString());
        refreshToken.setExpiryDate(new Date(System.currentTimeMillis() + refreshTokenDurationMs));
        return refreshTokenRepository.save(refreshToken);
    }

    public void verifyExpiration(RefreshToken token) {
        if (token.getExpiryDate().before(new Date())) {
            refreshTokenRepository.delete(token);
            throw new RuntimeException("Refresh token expired");
        }
    }
}
