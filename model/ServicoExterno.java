package model;

public class ServicoExterno extends Servico {
    private double valorTerceirizado;

    public ServicoExterno() { }

    public ServicoExterno(int id, String descricao, double valor, double valorTerceirizado) {
        super(id, descricao, valor);
        this.valorTerceirizado = valorTerceirizado;
    }

    @Override
    public double valorFinalDoServico() {
        return getValor() + valorTerceirizado; // base + terceirizado
    }

    public double getValorTerceirizado() { return valorTerceirizado; }
    public void setValorTerceirizado(double v) { this.valorTerceirizado = v; }

    @Override
    public String toString() {
        return super.toString() + " | Externo | Terceirizado: " + valorTerceirizado;
    }
}
