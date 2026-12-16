package br.edu.ifrn.chamados.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.Collection;
import java.util.List;

@Entity @Table(name = "usuarios", uniqueConstraints = @UniqueConstraint(name = "uk_usuario_email", columnNames = "email"))
public class Usuario implements UserDetails {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, length = 150) private String nome;
    @Column(nullable = false, length = 180) private String email;
    @Column(nullable = false, length = 30) private String matricula;
    @Column(nullable = false, length = 100) private String senha;
    @Column(nullable = false) private boolean ativo = true;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private TipoUsuario tipo;
    @JsonIgnore @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "setor_id") private Setor setor;
    protected Usuario() {}
    public Usuario(String nome, String email, String matricula, String senha, TipoUsuario tipo, Setor setor) { this.nome=nome; this.email=email; this.matricula=matricula; this.senha=senha; this.tipo=tipo; this.setor=setor; }
    public Long getId(){return id;} public String getNome(){return nome;} public void setNome(String v){nome=v;}
    public String getEmail(){return email;} public void setEmail(String v){email=v;} public String getMatricula(){return matricula;} public void setMatricula(String v){matricula=v;}
    public TipoUsuario getTipo(){return tipo;} public void setTipo(TipoUsuario v){tipo=v;} public Setor getSetor(){return setor;} public void setSetor(Setor v){setor=v;}
    public String getSenha(){return senha;} public void setSenha(String v){senha=v;}
    public boolean isAtivo(){return ativo;} public void setAtivo(boolean v){ativo=v;}
    @Override public Collection<? extends GrantedAuthority> getAuthorities(){return List.of(new SimpleGrantedAuthority("ROLE_"+tipo.name()));}
    @Override public String getPassword(){return senha;}
    @Override public String getUsername(){return email;}
    @Override public boolean isEnabled(){return ativo;}
}
