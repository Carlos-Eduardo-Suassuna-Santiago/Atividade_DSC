package br.edu.ifrn.chamados.dto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
public final class AuthDtos {
  private AuthDtos() {}
  public record LoginRequest(@NotBlank @Email String email,@NotBlank String senha) {}
  public record RegistroRequest(@NotBlank String nome,@NotBlank @Email String email,@NotBlank String senha,@NotBlank String matricula) {}
  public record TokenResponse(String token,String tipo,long expiraEmSegundos,String email,String perfil) {}
}
