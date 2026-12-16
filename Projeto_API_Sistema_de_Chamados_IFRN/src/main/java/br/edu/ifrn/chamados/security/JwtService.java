package br.edu.ifrn.chamados.security;
import br.edu.ifrn.chamados.model.Usuario;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.function.Function;
@Service
public class JwtService {
 private final SecretKey key; private final long expiration;
 public JwtService(@Value("${app.jwt.secret}") String secret,@Value("${app.jwt.expiration-ms}") long expiration){key=Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));this.expiration=expiration;}
 public String generate(Usuario u){Date now=new Date(), exp=new Date(now.getTime()+expiration);return Jwts.builder().subject(u.getUsername()).claim("perfil",u.getTipo().name()).issuedAt(now).expiration(exp).signWith(key).compact();}
 public String username(String token){return claim(token,Claims::getSubject);}
 public boolean valid(String token,String username){try{return username.equals(username(token))&&!expired(token);}catch(JwtException|IllegalArgumentException e){return false;}}
 public long expirationSeconds(){return expiration/1000;}
 private boolean expired(String token){return claim(token,Claims::getExpiration).before(new Date());}
 private <T>T claim(String token,Function<Claims,T> f){return f.apply(Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload());}
}
