package co.uts.shoetrack.service;
import co.uts.shoetrack.domain.UserAccount;
import co.uts.shoetrack.repository.UserAccountRepository;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.*;
import java.time.LocalDateTime;
import java.util.HexFormat;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class PasswordResetService {
    @Value("${app.base-url:http://localhost:8080}") String baseUrl;
    @Autowired UserAccountRepository users;
    @Autowired PasswordEncoder encoder;
    private String digest(String raw) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8))); }
        catch(Exception ex) {throw new IllegalStateException(ex);}
    }
    @Transactional
    public void request(String email) {
        users.findByEmailIgnoreCase(email==null?"":email.strip()).filter(u->u.active).ifPresent(user->{
            byte[] bytes=new byte[32];new SecureRandom().nextBytes(bytes);
            String token=HexFormat.of().formatHex(bytes);
            user.resetTokenHash=digest(token);user.resetExpiresAt=LocalDateTime.now().plusMinutes(30);users.save(user);
            try {
                Path folder=Path.of("data");Files.createDirectories(folder);
                Files.writeString(folder.resolve("recuperacion-local.txt"),
                    "RECUPERACIÓN LOCAL (solo demo; enlace de un uso, válido 30 min)"+System.lineSeparator()+
                    "Usuario: "+user.email+System.lineSeparator()+
                    baseUrl+"/restablecer?token="+token+System.lineSeparator()+System.lineSeparator(),
                    StandardOpenOption.CREATE,StandardOpenOption.APPEND);
            } catch(Exception ex) {throw new IllegalStateException("No se pudo escribir el enlace local de recuperación",ex);}
        });
    }
    @Transactional(readOnly=true)
    public boolean valid(String token) {
        if(token==null || !token.matches("[a-fA-F0-9]{64}"))return false;
        return users.findAll().stream().anyMatch(u->digest(token).equals(u.resetTokenHash)&&u.resetExpiresAt!=null&&u.resetExpiresAt.isAfter(LocalDateTime.now()));
    }
    @Transactional
    public void reset(String token,String password) {
        PasswordPolicy.validate(password);
        if(!valid(token))throw new IllegalArgumentException("Enlace inválido o vencido");
        UserAccount user=users.findAll().stream().filter(u->digest(token).equals(u.resetTokenHash)).findFirst()
            .orElseThrow(()->new IllegalArgumentException("Enlace inválido"));
        user.passwordHash=encoder.encode(password);user.resetTokenHash=null;user.resetExpiresAt=null;
        user.failedAttempts=0;user.firstFailureAt=null;user.lockedUntil=null;users.save(user);
    }
}
