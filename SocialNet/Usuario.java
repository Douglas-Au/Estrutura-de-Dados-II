import java.time.LocalDate;
import java.util.*;

public class Usuario  implements Comparable<Usuario>{
	private String id;
	private String nome;
	private String email;
	private LocalDate dataNascimento;
	private byte[] fotoPerfil;
	private List<String> interesses;
	private List<Usuario> Amigos;
	// Construtor, getters, setters, equals, hashCode, toString

	//Conjunto de Objetos imortante para analise de Grafos
	public int Grau;
	public int Cor;
	public Usuario Predecessor;
	public Integer Tempo;
	public Integer Tempof;
	public Integer Low;
	public Double P;	
	
	Usuario(String Nome, String Email, LocalDate Data, List<String> Interesses, byte[] Foto){
		this.nome = Nome;
		this.email = Email;
		this.dataNascimento = Data;
		this.interesses = Interesses;
		this.fotoPerfil = Foto;
		this.Grau = 0;
		this.Amigos = new ArrayList<>();
	}
	
	public List<Usuario> getAmigos(){ return this.Amigos; }
	
	public int getGrau(){ return this.Grau; }
	
	public String getNome(){	return this.nome; }

	public void getInfo(){
		String Informacao = ("Usuario:\n\nNome:\t"+ nome +"\nEmail:\t"+ email +"\nData de Nascimento:\t"+ dataNascimento+"\nInteresses:\t");
		System.out.print(Informacao);
		for(String str: interesses)
			System.out.print(str+" ");
		System.out.println("");
	}
	
	public Set<String> Interesses(){
		return new HashSet<>(this.interesses);
	}
		
	@Override //Importante para Aplicação da fila de prioridade
	public int compareTo(Usuario outra) {
		if(this.P == null ) return Double.compare(100.00, 0.1);
		else if(outra.P == null) return Double.compare(0.1, 100.00);
		return Double.compare(this.P, outra.P);
	}
}
