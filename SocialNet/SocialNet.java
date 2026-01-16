import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.io.*;

public class SocialNet implements Grafo<Usuario>{

	private List<Usuario> Usuarios; //Lista com os vertices do grafo
	private List<Conexao> Conexoes;
	private int[][] MatrizAd; //Matriz de adjacencias do grafo
	
	SocialNet(){
		Usuarios = new ArrayList<>();
		Conexoes = new ArrayList<>();
		MatrizAd = null;
	}
	
	@Override	
	public void adicionarVertice(Usuario vertice) { //Adiciona Perfil à rede social
		Usuarios.add(vertice); //Supostamente adciona uma vertice no grafo
	}
	
	public void adicionarAresta(String origem, String destino){
		Usuario Origem = EncontraUser(origem);
		if(Origem == null){System.out.println("Usuario origem não encontrado"); return;}
		Usuario Destino = EncontraUser(destino);
		if(Destino == null){System.out.println("Usuario destino não encontrado");  return;}
		adicionarAresta(Origem, Destino);
	}
	
	@Override
	public void adicionarAresta(Usuario origem, Usuario destino){
		if(existeAresta(origem,destino)){System.out.println("Já existe uma amizade"); return;}
		Conexao NovaConexao = new Conexao(origem,destino);
		Conexoes.add(NovaConexao);
		List<Usuario> Amigos = origem.getAmigos();
		Amigos.add(destino);
		destino.Grau++;
		System.out.println("Amizade registrada");	
	
	} //Adiciona uma conexão (u, v) entre dois usuários
	

	public void adicionarAresta(String origem, String destino, double peso){
		Usuario Origem = EncontraUser(origem);
		if(Origem == null){System.out.println("Usuario origem não encontrado"); return;}
		Usuario Destino = EncontraUser(destino);
		if(Destino == null){System.out.println("Usuario destino não encontrado");  return;}
		adicionarAresta(Origem, Destino, peso);
	}
	
	@Override
	public void adicionarAresta(Usuario origem, Usuario destino, double peso){ //Adicionar aresta com peso
			if(existeAresta(origem,destino)){
				System.out.println("Amizade ja existente");
				return;
			}
			Conexao NovaConexao = new Conexao(origem,destino,peso);
			Conexoes.add(NovaConexao);
			List<Usuario> Amigos = origem.getAmigos();
			destino.Grau++;
			Amigos.add(destino);
	}
	
	@Override
	public void removerVertice(Usuario vertice){ Usuarios.remove(vertice);	}
	
	@Override
	public void removerAresta(Usuario origem, Usuario destino){
	
		Conexao aresta = null;
		List<Usuario> O = origem.getAmigos();
		List<Usuario> D = destino.getAmigos();
		D.remove(O);
		O.remove(D);
		
		for(Conexao c: Conexoes){
			if(c.getOrigem() == origem && c.getDestino() == destino) {
				aresta = c;
				break;
			}
		}
		System.out.printf("Aresta (%s, %s) removida", origem.getNome(), destino.getNome());
		Conexoes.remove(aresta);
	}
	
	@Override
	public List<Usuario> getVertices(){ //Retorna um lista com os vetices do grafo
		return this.Usuarios;
	}
	
	@Override
	public List<Usuario> getAdjacentes(Usuario vertice){ //Retorna uma lista com as arestas do vertice u
		List<Usuario> adjacentes = vertice.getAmigos();
		return adjacentes;
	}
	
	@Override
	public int getGrau(Usuario vertice){ //Retorna o numero de arestas (suponho) que o vertice possui
		return vertice.getGrau();	
	}
	
	@Override
	public boolean existeAresta(Usuario origem, Usuario destino){ //Procura uma aresta entre (u, v)
		Conexao aresta = null;
		for(Conexao c: Conexoes){
			if(c.getOrigem() == origem && c.getDestino() == destino) {
				aresta = c;
				break;
			}
		}

    		if(aresta == null) return false;
    		return true;
	}
	
	@Override
	public double getPeso(Usuario origem, Usuario destino){ //Procura o peso da aresta entre u, v
		double peso = 0.0;
		
		for(Conexao c: Conexoes){
			if(c.getOrigem() == origem && c.getDestino() == destino) {
				peso = c.getPeso();
				break;
			}
		}
		
		return peso;
	}
	
	public int getNumeroVertices() { return Usuarios.size(); }
	
	@Override
	public int getNumeroArestas(){
		return Conexoes.size();
	}
	
	private void MontagemMatriz(){
		int Matriz[][] = new int[this.getNumeroVertices()][this.getNumeroVertices()];
		Usuario U;
		Usuario V;
		for(int i = 0; i < getNumeroVertices(); i++){
			U = Usuarios.get(i);
			for(int j = 0; j < getNumeroVertices(); j++){
				V = Usuarios.get(j);
				if(existeAresta(U,V)){
					Matriz[i][j] = 1;
				}else{
					Matriz[i][j] = 0;
				}
			}
		}	
		MatrizAd = Matriz;
	}
	
	public void ImprimeRede(){
		for(Usuario U: Usuarios){
			System.out.print(U.getNome()+": ");
			List<Usuario> Amigos = U.getAmigos();
			for(Usuario A: Amigos){
				Conexao C = getConexao(U,A);
				System.out.print(A.getNome()+"("+C.getPeso()+") ");
			}
			System.out.println("");
		}
		
		MontagemMatriz();
		
		System.out.println("\nMatriz de adjacencia:");
		for(Usuario U: Usuarios){
			System.out.print(" "+U.getNome());
		}
		Usuario U;
		Usuario V;
		for(int i = 0; i < getNumeroVertices(); i++){
			U = Usuarios.get(i);
			System.out.print("\n");
			System.out.print(U.getNome()+" ");
			for(int j = 0; j < getNumeroVertices(); j++){
				V = Usuarios.get(j);
				System.out.print(+MatrizAd[i][j]+" ");
			}
		}
			System.out.print("\n");
	}
	
	public Usuario EncontraUser(String Chave){
		Usuario Buscado = null;
		for(Usuario U: Usuarios){
			if(U.getNome().equals(Chave))
				return U;
		}
		return null;
	}
	
	public Conexao getConexao(Usuario origem, Usuario destino){
		for(Conexao C: Conexoes){
			if(C.getOrigem() == origem && C.getDestino() == destino){
				return C;
			}
		}
		return null;
	}
	
	public List<Conexao> getConexoes(){
		return Conexoes;
	}
	
}
