package co.uts.shoetrack.config;
import co.uts.shoetrack.repository.UserAccountRepository;
import co.uts.shoetrack.domain.UserAccount;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    @Autowired UserAccountRepository users;
    @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }
    @Bean UserDetailsService userDetailsService() {
        return email->{
            UserAccount u=users.findByEmailIgnoreCase(email).orElseThrow(()->new UsernameNotFoundException("Credenciales incorrectas"));
            boolean locked=u.lockedUntil!=null&&u.lockedUntil.isAfter(LocalDateTime.now(ZoneOffset.UTC));
            return User.withUsername(u.email).password(u.passwordHash).roles(u.role.name())
                .disabled(!u.active).accountLocked(locked).build();
        };
    }
    @Bean AuthenticationFailureHandler failedHandler() {
        return (request,response,exception)->{
            String email=request.getParameter("username");
            if(email!=null)users.findByEmailIgnoreCase(email).ifPresent(u->{
                if(u.active){
                    LocalDateTime now=LocalDateTime.now(ZoneOffset.UTC);
                    if(u.lockedUntil!=null && u.lockedUntil.isAfter(now))return;
                    if(u.firstFailureAt==null || !now.isBefore(u.firstFailureAt.plusHours(1))){
                        u.firstFailureAt=now;u.failedAttempts=0;u.lockedUntil=null;
                    }
                    u.failedAttempts++;
                    if(u.failedAttempts>=5){u.lockedUntil=now.plusHours(1);u.failedAttempts=0;u.firstFailureAt=null;}
                    users.save(u);
                }
            });
            response.sendRedirect("/login?error");
        };
    }
    @Bean AuthenticationSuccessHandler successHandler() {
        return (request,response,authentication)->{
            users.findByEmailIgnoreCase(authentication.getName()).ifPresent(u->{u.failedAttempts=0;u.firstFailureAt=null;u.lockedUntil=null;users.save(u);});
            response.sendRedirect("/panel");
        };
    }
    @Bean SecurityFilterChain filterChain(HttpSecurity http,AuthenticationSuccessHandler successHandler,AuthenticationFailureHandler failedHandler) throws Exception {
        http.authorizeHttpRequests(auth->auth.requestMatchers("/","/catalogo","/catalogo/**","/login","/recuperar","/restablecer","/css/**","/img/**","/favicon.ico").permitAll()
                .anyRequest().authenticated())
            .formLogin(form->form.loginPage("/login").successHandler(successHandler).failureHandler(failedHandler).permitAll())
            .logout(logout->logout.logoutUrl("/salir").logoutSuccessUrl("/login?logout").permitAll());
        return http.build();
    }
}
