package pe.cinemahub.configuracion;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.List;
@Configuration
@EnableMethodSecurity
public class SeguridadConfiguracion {
    @Bean PasswordEncoder codificadorContrasena(){return new BCryptPasswordEncoder();}
    @Bean AuthenticationManager administradorAutenticacion(AuthenticationConfiguration c) throws Exception{return c.getAuthenticationManager();}
    @Bean SecurityContextRepository repositorioContexto(){return new HttpSessionSecurityContextRepository();}
    @Bean CorsConfigurationSource corsConfiguracion(){var c=new CorsConfiguration();c.setAllowedOrigins(List.of("http://localhost:3000","http://localhost:5173"));c.setAllowedMethods(List.of("GET","POST","PUT","PATCH","DELETE","OPTIONS"));c.setAllowedHeaders(List.of("*"));c.setAllowCredentials(true);var s=new UrlBasedCorsConfigurationSource();s.registerCorsConfiguration("/**",c);return s;}
    @Bean SecurityFilterChain filtros(HttpSecurity http) throws Exception {
        return http.csrf(csrf->csrf.disable()).cors(cors->{}).authorizeHttpRequests(a->a
            .requestMatchers("/api/autenticacion/**","/api/peliculas/**","/api/funciones/**","/api/productos/**","/actuator/health").permitAll()
            .anyRequest().authenticated()).httpBasic(b->b.disable()).formLogin(f->f.disable()).build();
    }
}
