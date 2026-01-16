import java.util.*;
import java.util.ArrayList;
import java.util.List;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.Map;

public class AnalisadorRedeSocial {
	
	// Busca em Largura (BFS) - Amigos em comum
	public List<Usuario> encontrarCaminhoConexao(Usuario origem, Usuario destino) {
		Usuario U = destino;
		List<Usuario> Caminho = new ArrayList<>();
		
		while(U != null && U != origem){
			Caminho.add(U);
			U = U.Predecessor;
		}
		if(U == null){
			System.out.printf("Não existe caminha de %s para %s", origem.getNome(), destino.getNome());
			return null;
		}
		return Caminho;
	}
	
	// Busca em Profundidade (DFS) - Exploração completa
	public Set<Usuario> explorarRedeCompleta(Usuario Nodo){
		Integer Tempo = 0;
		Nodo.Tempo = Tempo;
		Nodo.Cor = 1; //Cinza;
		
		Set<Usuario> OrigemProfundidade = new HashSet<>();
		Deque<Usuario> Pilha = new ArrayDeque<>();
		Pilha.push(Nodo);
		Usuario u = null;
		Usuario v = null;
		List<Usuario> Arestas = null;
		
		while( !Pilha.isEmpty() ){
			v = null;
			u = Pilha.peek();
			OrigemProfundidade.add(u);
			Arestas = u.getAmigos();
			
			for(Usuario U: Arestas){
				if(U.Cor == 2){
					v = U;
					break;
				}
			}
						
			if(v == null) {
				u.Cor = 0; //Pinta de Preto
				Tempo += 1;
				u.Tempof = Tempo;
				Pilha.pop();
			
			} else {
				if(v.Cor == 2) {//Se Vertice for Branco
					v.Predecessor = u;
					v.Cor = 1; //Pinta de Cinza
					Tempo += 1;
					v.Tempo = Tempo;
					Pilha.push(v);
				}
			}
		}
		return OrigemProfundidade;
	}
	
	// Recomendação por amigos em comum (2º grau)
	public List<Usuario> recomendarAmizades(SocialNet g, Usuario origem){
		List<Usuario> Recomendacao = new ArrayList<>();
		
		if(g == null || origem == null) return null;
		
		List<Usuario> Vertices = g.getVertices();
		
		for(Usuario Vertice: Vertices){
		
			if(Vertice == origem){ continue;}
			
			Vertice.Cor = 2; //Branco
			Vertice.Tempo = null; //Branco
		}
		origem.Cor = 1; //Cinza
		origem.Tempo = 0;
		Queue<Usuario> Fila = new ArrayDeque<>();
		Fila.offer(origem);
		Usuario V = null;
		List<Usuario> Adjacente = null;
		
		while( !Fila.isEmpty() ) {
			V = Fila.poll();
			Adjacente = V.getAmigos();							//para Cada Adjacente do Vertice
			
			for(Usuario amigo : Adjacente) {
				if(amigo.Cor == 2) { 						//Se o Adjacente for branco
					amigo.Cor = 1; 							//Pinta de Cinza;
					amigo.Tempo = V.Tempo + 1;
					
					if(amigo.Tempo == 2){ Recomendacao.add(amigo);}
				
					amigo.Predecessor = V;
					Fila.offer(amigo);
				}
			}
			V.Cor = 0; //Pinta de Preto
		}
		return Recomendacao;
	}
	
	// Grafo de Cointeresse (grafos bipartidos)
	public Map<String, List<Usuario>> agruparPorInteresse(SocialNet Rede){
		Map<Usuario, Set<String>> pessoaInteresses = new HashMap<>();
		
		for(Usuario v: Rede.getVertices()) 	pessoaInteresses.put(v, v.Interesses());
		
		Map<String, List<Usuario>> grafo = new HashMap<>();
		for (var entry : pessoaInteresses.entrySet()) {
		    Usuario pessoa = entry.getKey();
		    
		    for (String interesse : entry.getValue()) {
			   grafo
				  .computeIfAbsent(interesse, k -> new ArrayList<>())
				  .add(pessoa);
		    }
		}
		for (String v : grafo.keySet()) {
		    System.out.print(v + " -> ");

		    for (Usuario vizinho : grafo.get(v)) {
			   System.out.print(vizinho.getNome() + " ");
		    }
		    System.out.println();
		}
		return grafo;
	}
	
	// Componentes conexas da rede
	public List<Set<Usuario>> identificarComunidades(SocialNet Rede){
		BronKerbosch bk = new BronKerbosch(Rede);
		List<Set<Usuario>> cliques = bk.encontrarCliquesMaximas();
		cliques.sort((s1, s2) -> Integer.compare(s2.size(), s1.size()));
		int i = 1;

		for (Set<Usuario> comunidade : cliques) {
		    System.out.print("\nComunidade " + i + ": "); //+ comunidade);
		    for(Usuario v: comunidade) System.out.print(v.getNome()+" ");
		    i++;
		}	

		return cliques;
	}
	
	// Usuários mais influentes (maior grau)
	public List<Usuario> encontrarInfluenciadores(SocialNet Rede, int topN){
		List<Usuario> Influenciadores = new ArrayList<>();
		List<Usuario> Vertices = Rede.getVertices();
		
		for(Usuario u: Vertices){
			if(u.getGrau() >= topN){
				Influenciadores.add(u);
			}
		}
		return Influenciadores;
	}
	
	// Dijkstra - Força da conexão
	public Map<Usuario, Double> calcularDistanciasSocial(SocialNet g, Usuario origem){
		List<Usuario> Vertices = g.getVertices();
		
		for(Usuario U: Vertices){
			U.Predecessor = null;
			U.P = null;
		}
		origem.P = 0.0;
		PriorityQueue<Usuario> MinHeap = new PriorityQueue<>();
		
		for(Usuario V: Vertices) MinHeap.add(V);
			
		List<Usuario> G = new ArrayList<>();			
		
		while( !MinHeap.isEmpty() ){	
			Usuario M = MinHeap.poll(); MinHeap = RebuildHeap( MinHeap );
			G.add(M);
			
			for(Usuario A: M.getAmigos() ){
				Conexao C = g.getConexao(M,A);
				
				if( MinHeap.contains(A) ){
					Relax(M,A,C.getPeso());
					MinHeap = RebuildHeap( MinHeap );
				}
			}
			MinHeap = RebuildHeap( MinHeap );
		}
		Map<Usuario, Double> Mapeamento = new HashMap<>();
		
		for(Usuario V: G){
			Mapeamento.put(V,V.P);
		}
		return Mapeamento;
	}
	
	private void Relax(Usuario U, Usuario V, Double Peso){
			if(Peso == null) return;
			if(V.P == null || V.P > ( U.P + Peso ) ){
				V.P = U.P + Peso;
				V.Predecessor = U;
		}
	}
	
	// Verificar se há ciclos na rede
	public boolean possuiCiclos(SocialNet g){
			Busca B = new Busca();
			B.Profundidade(g);
			if(B.Ciclo == true)
				return true;
			return false;
	}
	
	// Detecção de pontes (arestas críticas)
	public List<Conexao> encontrarPontes(SocialNet g){
		if(g == null) return null;
		Busca B = new Busca();
		
		List<Usuario> Usuarios = g.getVertices();
		
		for(Usuario U: Usuarios){
			U.Cor = 2; //Branco;
			U.Predecessor = null;
			U.Tempo = 0;
			U.Tempof = 0;
			U.Low = 0;
		}
		
		for(Usuario U: Usuarios){
			if(U.Cor == 2) {
				B.ProfundidadeVisita(g, U);
			}
		}
		B.TempDescoberta(g);
		return B.Pontes;
	}
	
	//Árvore geradora mínima (Prim/Kruskal);
	public SocialNet encontrarRedeEssencial(SocialNet g){
		List<Usuario> Vertices = g.getVertices();
		List<Conexao> Conexoes = g.getConexoes();
		Usuario R = Vertices.get(0);
		for(Usuario U: Vertices){
			U.Predecessor = null;
			U.P = null;
		}
		R.P = 0.0;
		
		PriorityQueue<Usuario> MinHeap = new PriorityQueue<>();
		
		for(Usuario V: Vertices){
			MinHeap.add(V);
		}
		
		List<Usuario> G = new ArrayList<>();
		
		while( !MinHeap.isEmpty() ){
			
			Usuario M = MinHeap.poll(); MinHeap = RebuildHeap( MinHeap );
			G.add(M);
			
			for(Usuario A: M.getAmigos() ){
				Conexao C = g.getConexao(M,A);
				if( MinHeap.contains(A) && (A.P == null || A.P > C.getPeso() ) ){
					A.P = C.getPeso();
					A.Predecessor = M;
					MinHeap = RebuildHeap( MinHeap );
				}
			}
			MinHeap = RebuildHeap( MinHeap );

		}
		
		List<Conexao> Nc = new ArrayList<>();
		
		for(Usuario U: G){
			U.getAmigos().clear();
			if(U.Predecessor != null){
				Conexao C = g.getConexao(U.Predecessor, U);
				Nc.add(C);
			}
		}
		g.getConexoes().clear();
		for(Conexao C: Nc){
			g.adicionarAresta(C.getOrigem(), C.getDestino(), C.getPeso());
		}	

		return g;
	}
	
	private PriorityQueue<Usuario> RebuildHeap( PriorityQueue<Usuario> Heap){
		PriorityQueue<Usuario> Nheap = new PriorityQueue<>();
		while(!Heap.isEmpty()){
			Usuario C = Heap.poll();
			Nheap.add(C);
		}
		return Nheap;
	}
	
}
