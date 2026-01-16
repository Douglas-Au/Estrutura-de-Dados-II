import java.util.Scanner;
import java.util.*;
import java.time.LocalDate;
import java.io.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
//	-Principal
public class SocialGraphMenu{

	private static final String[] Opcoes = {"Cadastrar Usuário","Adicionar amizade","Recomendar amizades","Visualizar rede","Encontrar caminho entre usuários","Identificar comunidades","Mostrar influenciadores","Possui Ciclos"};
	private static String PainelBase = "Opções:\n\t[0] Sair";
	private static String Base = "\n\t[%d] %s";
	private static String Menu = null;

	
	private static void exibirMenu(){	
		if(Menu == null){
			for(int i = 0; i < Opcoes.length; i++) PainelBase += String.format(Base,i+1,Opcoes[i]);
			Menu = PainelBase;
		}
		System.out.println(PainelBase);
	}
	
	private static int lerOpcao(){
			Scanner sc = new Scanner(System.in);
			int ch = sc.nextInt(); System.out.flush();
			sc.nextLine();
			return ch;
	}
	
	public static void executar() throws IOException, ClassNotFoundException {
		
		SocialNet Rede = new SocialNet();
		Scanner scan = new Scanner(System.in);
		Busca B = new Busca();
		AnalisadorRedeSocial Ana = new AnalisadorRedeSocial();
		List<Set<Usuario>> Comnidades;
		
		String Origem;
		String Destino;
		Double Peso;
		
		while (true) {
			    	System.out.print("\033[H\033[2J");
				System.out.flush();
			exibirMenu();
			
			int opcao = lerOpcao();
			switch (opcao) {
				case 1:
					Usuario NewUser = NovoUser();
					if(NewUser == null) System.exit(0);
					Rede.adicionarVertice(NewUser);
					System.out.println("Usuario adcionado com sucesso");
					break;			

				case 2: // Adicionar amizade
					AdcionarAresta(Rede);
					break;
					
				case 3: // Recomendar amizades //Segundo Grau feita
					System.out.print("Nome: ");
					Origem = scan.nextLine();
					Usuario origem =  Rede.EncontraUser(Origem);
					List<Usuario> Recomendacao = Ana.recomendarAmizades(Rede, origem);
					System.out.print("Amigos de Segundo Grau: ");
					for(Usuario U: Recomendacao){
						System.out.print(U.getNome()+" ");
					}
					System.out.println("");
					break;
				case 4: // Visualizar rede
					Rede.ImprimeRede();
					break;
				case 5: // Encontrar caminho entre usuários
					System.out.print("Nome: ");
					Origem = scan.nextLine();
					System.out.print("Nome: ");
					Destino = scan.nextLine();		
					B.Largura(Rede,Origem);				
					B.PrintPath(Rede, Origem, Destino);		
					break;
					
				case 6: // Identificar comunidades
					Comnidades = Ana.identificarComunidades(Rede);
					break;
				case 7: // Mostrar influenciadores
					System.out.print("Quantidade de Seguidores: ");
					int topN = scan.nextInt();
					scan.nextLine();
					List<Usuario> influenciadores = Ana.encontrarInfluenciadores(Rede,topN);
					System.out.printf("Influenciadores:\n");
					for(Usuario u: influenciadores){
						System.out.printf("\tNome:%s Grau:%d\n",u.getNome(),u.getGrau());
					}
					break;
				case 8:
					if(Ana.possuiCiclos(Rede) == true) System.out.println("O Grafo Possui Ciclo");
					else System.out.println("O Grafo não Possui Ciclo");
					break;
				case 0:
					System.exit(0);
					break;
				case 10:
					List<Conexao> Pontes = Ana.encontrarPontes(Rede);
					for(Conexao c: Pontes){
						System.out.printf("Aresta %s %s é uma ponte ", c.getOrigem(), c.getDestino());
					}

				default:
					System.out.println("Ação não encontrada");
					break;
			}
			System.out.println("Aperte Enter Para continuar...");
			try {	System.in.read(); } catch(IOException e) {	System.err.println(e.getMessage());}
		}
	}
	
	private static 	void AdcionarAresta(SocialNet Rede) {
		Scanner scan = new Scanner(System.in);
		System.out.print("Nome: ");
		String Origem = scan.nextLine();
		System.out.print("Nome: ");
		String Destino = scan.nextLine();
		scan.nextLine();
		System.out.print("Peso (0,0 - 1,0): ");
		
		while (!scan.hasNextDouble()) {
		    System.out.println("Peso (0,0 - 1,0): ");
		    scan.next(); // descarta entrada inválida
		}
		Double Peso = scan.nextDouble();
		scan.nextLine();		
		/*Usuario origem =  Rede.EncontraUser(Origem);
		Usuario destino =  Rede.EncontraUser(Destino); //Considerando que devo adcionar amizades
		
		if(Rede.existeAresta(origem,destino)){
			System.out.println("Amizade ja existente");
			return;
		}*/
		Rede.adicionarAresta(Origem,Destino,Peso);
		//Rede.adicionarAresta(Destino,Origem,Peso); //Considerando que devo adcionar amizades. Retirar esse pedaço do codigo faz a rede ter aresta apenas (u, v) a não ser é claro que seja adciona uma (v, u);
	}
	
	public static Usuario NovoUser(){
			Scanner sc = new Scanner(System.in);
			System.out.print("Nome: ");
			String Nome = sc.nextLine();
			System.out.print("Data de Nascimento (AAAA-MM-DD): ");
			LocalDate DataDeNascimento = LocalDate.parse( sc.nextLine() );			
			System.out.print("email: ");
			String email = sc.nextLine();			
			System.out.print("Foto de Perfil: ");
			String Path = sc.nextLine();
			byte[] Foto = null;
			
			try{
				Foto = fotoPerfil(Path);
			}catch(Exception e){
				System.out.println("Foto não encontrada");
			}			
			System.out.print("Interesses (Interesse1 Interesse2 etc.): ");
			String[] interesses = sc.nextLine().split(" ");
			List<String> Interesses = Arrays.asList(interesses);
			sc.nextLine();			
			System.out.flush();
			Usuario Nuser = new Usuario(Nome, email, DataDeNascimento, Interesses, Foto);
			Nuser.getInfo();
			
			return Nuser;
	}
	
	private static byte[] fotoPerfil(String str) throws IOException {
        	Path caminho = Path.of(str);
        	byte[] imagem = Files.readAllBytes(caminho);
		return imagem;
    }
}
