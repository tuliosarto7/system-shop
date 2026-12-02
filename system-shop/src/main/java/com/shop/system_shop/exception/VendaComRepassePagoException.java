package com.shop.system_shop.exception;

public class VendaComRepassePagoException extends RuntimeException {

    public VendaComRepassePagoException(){
        super("Esta venda tem repasse já pago à consignante. Desfaça o pagamento do repasse antes de cancelar a venda.");
    }

}
