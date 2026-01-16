import java.time.LocalDate;
//	-Conexao
public class Conexao{
	private Usuario origem;
	private Usuario destino;
	private double forcaConexao; // peso da aresta (0.0 a 1.0)
	private LocalDate dataConexao;
	// Construtor, getters, setters
	
	Conexao(Usuario Origem, Usuario Destino, double ForcaConexao){
		this.origem = Origem;
		this.destino = Destino;
		this.forcaConexao = ForcaConexao;
	}
	
	Conexao(Usuario Origem, Usuario Destino){
		this.origem = Origem;
		this.destino = Destino;
	}
	
	public Usuario getOrigem(){
		return this.origem;
	}
	
	public Usuario getDestino(){
		return this.destino;
	}
	
	public double getPeso(){
		return this.forcaConexao;
	}
	
}
