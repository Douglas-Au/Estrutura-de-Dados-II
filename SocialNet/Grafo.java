import java.util.List;

public interface Grafo<T> {
	int getNumeroArestas();
	double getPeso(T origem, T destino); //Procura o peso da aresta entre u, v
	boolean existeAresta(T origem, T destino); //Procura uma aresta entre (u, v)
	int getGrau(T vertice); //Retorna o numero de arestas (suponho) que o vertice possui
	List<T> getAdjacentes(T vertice); //Retorna uma lista com as arestas do vertice u
	List<T> getVertices(); //Retorna um lista com os vetices do grafo
	void removerAresta(T origem, T destino);
	void removerVertice(T vertice);
	void adicionarAresta(T origem, T destino, double peso); //Adicionar aresta com peso
	void adicionarAresta(T origem, T destino); //Adiciona uma conexão (u, v) entre dois usuários
	void adicionarVertice(T vertice); //Adiciona Perfil à rede social

}

