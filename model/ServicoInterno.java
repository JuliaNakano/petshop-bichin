package model;

public class ServicoInterno extends Servico {
    private String crmv; // responsável pelo procedimento

    public ServicoInterno() { }

    public ServicoInterno(int id, String descricao, double valor, String crmv) {
        super(id, descricao, valor);
        this.crmv = crmv;
    }

    @Override
    public double valorFinalDoServico() {
        return getValor();
    }

    public String getCrmv() { return crmv; }
    public void setCrmv(String crmv) { this.crmv = crmv; }

    @Override
    public String toString() {
        return super.toString() + " | Interno | CRMV: " + crmv;
    }
}