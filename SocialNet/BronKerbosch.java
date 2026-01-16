import java.util.*;

public class BronKerbosch {

    private final SocialNet grafo;
    private final List<Set<Usuario>> cliquesMaximas = new ArrayList<>();

    public BronKerbosch(SocialNet Rede){//Map<Integer, Set<Integer>> grafo) {
        this.grafo = Rede;
    }

    public List<Set<Usuario>> encontrarCliquesMaximas() {
        Set<Usuario> R = new HashSet<>();
        Set<Usuario> P = new HashSet<>(grafo.getVertices());
        Set<Usuario> X = new HashSet<>();

        bronKerbosch(R, P, X);
        return cliquesMaximas;
    }

    private void bronKerbosch(Set<Usuario> R, Set<Usuario> P, Set<Usuario> X) {
        if (P.isEmpty() && X.isEmpty()) {
            cliquesMaximas.add(new HashSet<>(R));
            return;
        }

        Set<Usuario> pCopia = new HashSet<>(P);
        for (Usuario v : pCopia) {
            Set<Usuario> Nv = new HashSet<>(v.getAmigos());

            Set<Usuario> novoR = new HashSet<>(R);
            novoR.add(v);

            Set<Usuario> novoP = intersecao(P, Nv);
            Set<Usuario> novoX = intersecao(X, Nv);

            bronKerbosch(novoR, novoP, novoX);

            P.remove(v);
            X.add(v);
        }
    }

    private Set<Usuario> intersecao(Set<Usuario> a, Set<Usuario> b) {
        Set<Usuario> res = new HashSet<>(a);
        res.retainAll(b);
        return res;
    }
}
