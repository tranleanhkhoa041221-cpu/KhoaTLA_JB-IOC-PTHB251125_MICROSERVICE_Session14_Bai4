package ra.edu;

import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class LogoutService {

    private final StringRedisTemplate redisTemplate;
    private final JwtUtils jwtUtils;

    public void logout(String token) {
        Claims claims = jwtUtils.parseToken(token);
        String jti = claims.getId();
        Date exp = claims.getExpiration();

        long ttl = exp.getTime() - System.currentTimeMillis();

        if (ttl > 0) {
            // Lưu vào Redis với TTL
            redisTemplate.opsForValue().set("blacklist:" + jti, "revoked", ttl, TimeUnit.MILLISECONDS);
        } else {
            // Token đã hết hạn, không cần lưu
            throw new RuntimeException("Token already expired");
        }
    }
}
