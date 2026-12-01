package model;

public class Cliente {

    //atributos
    private int id;
    private String nome;
    private String telefone;

    //construtor
    public Cliente(){
    }

    public Cliente(int id, String nome, String telefone){
        this.id = id;
        this.nome = nome;
        this.telefone = telefone;
    }

    @Override
    public String toString() {
        return "Cliente: " + id + " - " + nome + " - " + telefone;
    }


    //verifica clientes são iguais se os id são iguais
    @Override
    public boolean equals(Object obj) {
        // mesmo objeto na memória
        if (this == obj) {
            return true;
        }
        // objeto de outra classe (ou nulo) nunca é igual
        if (!(obj instanceof Cliente)) {
            return false;
        }
    
        Cliente outroCliente = (Cliente) obj;
        return this.id == outroCliente.getId();
    }

    @Override
    //aqui nao entendi muito bem, mesmo pesquisando
    public int hashCode() {
        return id;
    }

    //metodos get
    public String getNome() {
        return nome;
    }

    public int getId() {
        return id;
    }

    public String getTelefone() {
        return telefone;
    }

    //metodos set
    public void setId(int id) {
        this.id = id;
    }
    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }
}
