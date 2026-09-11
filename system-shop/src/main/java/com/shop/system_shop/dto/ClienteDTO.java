package com.shop.system_shop.dto;

public class ClienteDTO {
    
    private String nome;
    private String telefone;
    private String email;
    private String data_cadastro;
    private String data_nasc;

    public String getData_nasc(){
        return data_nasc;
    }

    public String setData_nasc(String data_nasc){
        this.data_nasc = data_nasc;
    }

    public String getNome() {
        return nome;
    }
    public void setNome(String nome) {
        this.nome = nome;
    }
    
    public String getTelefone() {
        return telefone;
    }
    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }
    
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }

    public String getData_cadastro() {
        return data_cadastro;
    }
    public void setData_cadastro(String data_cadastro) {
        this.data_cadastro = data_cadastro;
    }

}
