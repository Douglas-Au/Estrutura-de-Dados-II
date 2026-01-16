import java.util.Queue;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Deque;


//Classe Implementada para Busca DFS BFS
public class Busca {
	public static int Tempo;
	public static boolean Ciclo;
	public static List<Conexao> Pontes;
	
	Busca(){
		Pontes = new ArrayList<>();
		this.Tempo = 0;
		this.Ciclo = false;
	}

	public void Largura(SocialNet g, String Data) {
		Usuario Nodo = g.EncontraUser(Data);
		Largura(g, Nodo);	
	}
	
	public void Largura(SocialNet g, Usuario Nodo) {

		if(g == null || Nodo == null) return;

		List<Usuario> Vertices = g.getVertices();
		for(Usuario Vertice: Vertices){
		
			if(Vertice == Nodo){ continue;}
			
			Vertice.Cor = 2; //Branco
			Vertice.Tempo = null; //Branco
		}
		Nodo.Cor = 1; //Cinza
		Nodo.Tempo = 0;
		Queue<Usuario> Fila = new ArrayDeque<>();
		Fila.offer(Nodo);
		Usuario V = null;
		List<Usuario> Adjacente = null;
		
		while( !Fila.isEmpty() ) {
			V = Fila.poll();
			Adjacente = V.getAmigos();			//para Cada Adjacente do Vertice
			
			for(Usuario amigo : Adjacente) {
				if(amigo.Cor == 2) {  			//Se o Adjacente for branco
					amigo.Cor = 1; 				//Pinta de Cinza;
					amigo.Tempo = V.Tempo + 1;
					amigo.Predecessor = V;
					Fila.offer(amigo);
				}
			}
			V.Cor = 0; //Pinta de Preto
		}		
	}
	
	public void Profundidade(SocialNet g){
		
		if(g == null) return;
		
		List<Usuario> Usuarios = g.getVertices();
		
		for(Usuario U: Usuarios){
			U.Cor = 2; //Branco;
			U.Predecessor = null;
			U.Tempo = 0;
			U.Tempof = 0;
		}
		Tempo = 0;
		
		for(Usuario U: Usuarios){
			if(U.Cor == 2) {
				//Implementada as duas formas de DFS uma com pilha e a outra recursiva
				//Busca.ProfundidadeVisita(g,V.Node);
				DFS(g, U);
			}
		}
		TempDescoberta(g);
	}
	
	//Com pilha
	public static void DFS(SocialNet g, Usuario Nodo) {
		Tempo += 1;
		Nodo.Tempo = Tempo;
		Nodo.Cor = 1; //Cinza;
		
		//List<Usuario> A = Nodo.getAmigos();
		Deque<Usuario> Pilha = new ArrayDeque<>();
		Pilha.push(Nodo);
		Usuario u = null;
		Usuario v = null;
		List<Usuario> Arestas = null;
		
		while( !Pilha.isEmpty() ){
			v = null;
			u = Pilha.peek();
			Arestas = u.getAmigos();
			
			for(Usuario U: Arestas){
				DefineAresta(u,U);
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
	}
	
	public void TempDescoberta(SocialNet g){
		List<Usuario> V = g.getVertices();
		//System.out.println(g.QtVertices);
		for(int i = 0; i < V.size()*2; i++){
			for(Usuario U: V){
				if(U.Tempo == i) System.out.print(U.getNome()+" "+U.Tempo+"/"+U.Tempof+"\t");
			}
		}

		System.out.println("");
		
	}
	
	//Recursiva
	public static void ProfundidadeVisita(SocialNet g, Usuario Nodo){
		Tempo += 1;
		Nodo.Low = Tempo; //Quando Descubro
		Nodo.Tempo = Tempo;
		Nodo.Cor = 1; //Cinza
		
		List<Usuario> Arestas = Nodo.getAmigos();
		
		for(Usuario v: Arestas){
			if(v.Cor == 2){
				v.Predecessor = Nodo;
				Busca.ProfundidadeVisita(g, v);
				Nodo.Low = Math.min(Nodo.Low, v.Low);
				System.out.println(Nodo.Low + "/"+ v.Low);
				if(v.Low > Nodo.Tempo){
					System.out.printf("Aresta (%s, %s) é uma ponte\n", Nodo.getNome(), v.getNome());
					Conexao C = g.getConexao(Nodo,v);
					Pontes.add(C);
				}
			
			} else if(v.Cor == 1 && v != Nodo.Predecessor) {
				System.out.println("167");
				Nodo.Low = Math.min(Nodo.Low, v.Tempo);
			}
		}

		Nodo.Cor = 0; //Pinta de Preto;
		Tempo = Tempo + 1;
		Nodo.Tempof = Tempo;
	}
	
	public void PrintPath(SocialNet g,String s, String v){
		Usuario S = g.EncontraUser(s);
		Usuario V = g.EncontraUser(v);
		PrintPath(S, V);
	}
	
	public void PrintPath(SocialNet g, Usuario s, String v){
		Usuario V = g.EncontraUser(v);
		PrintPath(s, V);
	}
	
	public void PrintPath(SocialNet g, String s, Usuario v){
		Usuario S = g.EncontraUser(s);
		PrintPath(S, v);
	}
	
	public void PrintPath(Usuario s, Usuario v){
		if(s == v){
			System.out.print(s.getNome()+" ");
		} else if(v.Predecessor == null){ 
				System.out.printf("Nenhum caminho de %c para %c existente ou caminho ainda não montado\n", s.getNome(), v.getNome());
		} else {
			PrintPath( s, v.Predecessor);
			System.out.print(v.getNome()+" ");
		}
		
	}
	
	public static void DefineAresta(Usuario u, Usuario v){
		if(v.Cor == 1) Ciclo = true;
		return;
		/*switch(v.Cor) { Apenas Imprime o Tipo de Aresta
			case 2: //Caso onde o nó encontrado é branco Portanto a aresta em questão é do tipo arvore
				//System.out.printf("Aresta (%s,%s) é do tipo arvore\n", u.getNome(), v.getNome());
				break;
			case 1: //Caso onde o nó encontrado é Cinza Portanto um cinclo foi encontrado
				Ciclo = true;
				//System.out.printf("Aresta (%s,%s) é do tipo retorno\n", u.getNome(), v.getNome());
				break;
			case 0: //Caso onde o nó encontrado é Preto Portanto a aresta em questão é do tipo cruz ou avanço
				if(u.Tempo < v.Tempo)
					System.out.printf("Aresta (%s,%s) é do tipo Avanço\n", u.getNome(), v.getNome());
				else
					System.out.printf("Aresta (%s,%s) é do tipo Cruz\n", u.getNome(), v.getNome());									
				break;
			default:
				System.out.println("Erro");
				System.exit(0);
				break;
		}	*/	  
	}

}	
